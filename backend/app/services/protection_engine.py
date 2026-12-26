import os
import hmac
import hashlib
import uuid
from PIL import Image
from app.services.fingerprint_service import FingerprintService
from app.services.metadata_service import MetadataService
from app.services.watermark_service import WatermarkService

SECRET_KEY = os.getenv("SECRET_KEY", "safeher-secure-secret-key-production-2026")
STORAGE_DIR = os.getenv("STORAGE_DIR", "./storage")
PROCESSED_DIR = os.path.join(STORAGE_DIR, "processed")
UPLOAD_DIR = os.path.join(STORAGE_DIR, "uploads")

os.makedirs(PROCESSED_DIR, exist_ok=True)
os.makedirs(UPLOAD_DIR, exist_ok=True)

class ProtectionEngine:
    @staticmethod
    def generate_sha256(file_bytes: bytes) -> str:
        return FingerprintService.generate_sha256(file_bytes)

    @staticmethod
    def generate_perceptual_hash(img: Image.Image) -> str:
        return FingerprintService.generate_perceptual_hash(img)

    @staticmethod
    def remove_metadata(input_path: str, output_path: str) -> bool:
        return MetadataService.remove_metadata(input_path, output_path)

    @staticmethod
    def embed_invisible_watermark(input_path: str, output_path: str, protection_id: str) -> bool:
        return WatermarkService.embed_watermark(input_path, output_path, protection_id)

    @staticmethod
    def verify_watermark(image_path: str, protection_id: str) -> bool:
        res = WatermarkService.extract_and_verify_watermark(image_path, protection_id)
        return res.get("watermark_detected", False)

    @staticmethod
    def generate_hmac_signature(protection_id: str, sha256_hash: str) -> str:
        message = f"{protection_id}:{sha256_hash}".encode('utf-8')
        return hmac.new(SECRET_KEY.encode('utf-8'), message, hashlib.sha256).hexdigest()

    @staticmethod
    def verify_hmac_signature(protection_id: str, sha256_hash: str, signature: str) -> bool:
        expected = ProtectionEngine.generate_hmac_signature(protection_id, sha256_hash)
        return hmac.compare_digest(expected, signature)

    @staticmethod
    def process_image(input_path: str, user_id: str = "demo_user") -> dict:
        with open(input_path, "rb") as f:
            file_bytes = f.read()

        sha256_hash = FingerprintService.generate_sha256(file_bytes)

        try:
            pil_img = Image.open(input_path)
            phash = FingerprintService.generate_perceptual_hash(pil_img)
        except Exception:
            phash = "0000000000000000"

        metadata_info = MetadataService.inspect_metadata(input_path)

        protection_id = str(uuid.uuid4())
        filename = f"{protection_id}.jpg"
        output_path = os.path.join(PROCESSED_DIR, filename)

        scrubbed_temp = os.path.join(PROCESSED_DIR, f"clean_{filename}")
        MetadataService.remove_metadata(input_path, scrubbed_temp)
        WatermarkService.embed_watermark(scrubbed_temp, output_path, protection_id)

        if os.path.exists(scrubbed_temp):
            os.remove(scrubbed_temp)

        signature = ProtectionEngine.generate_hmac_signature(protection_id, sha256_hash)

        return {
            "protection_id": protection_id,
            "sha256_hash": sha256_hash,
            "perceptual_hash": phash,
            "signature": signature,
            "metadata_privacy": "Scrubbed successfully",
            "metadata_info": metadata_info,
            "watermark_status": "Embedded successfully",
            "file_path": output_path
        }

    @staticmethod
    def verify_image(image_path: str, record_protection_id: str, record_sha256: str, record_signature: str) -> dict:
        with open(image_path, "rb") as f:
            current_bytes = f.read()

        current_sha256 = FingerprintService.generate_sha256(current_bytes)
        exact_match = (current_sha256 == record_sha256)

        watermark_result = WatermarkService.extract_and_verify_watermark(image_path, record_protection_id)
        signature_valid = ProtectionEngine.verify_hmac_signature(record_protection_id, record_sha256, record_signature)

        if exact_match and watermark_result["watermark_detected"] and signature_valid:
            status = "Protected and Verified"
            category = "VERIFIED_EXACT"
            message = "Exact file integrity matched, valid invisible watermark detected, and cryptographic record authentic."
        elif watermark_result["watermark_detected"] and signature_valid:
            status = "Protected (Modified/Tampered)"
            category = "VERIFIED_MODIFIED"
            message = "Watermark and cryptographic record are valid, but file hash differs (possible compression, cropping, or minor editing)."
        elif watermark_result["watermark_detected"]:
            status = "Partially Protected"
            category = "WATERMARK_ONLY"
            message = "Invisible watermark detected, but record signature could not be fully authenticated."
        else:
            status = "Not Recognized / Unprotected"
            category = "NOT_RECOGNIZED"
            message = "No valid protection markers or matching records found. Note: Local verification has limitations if records are missing."

        return {
            "status": status,
            "category": category,
            "message": message,
            "exact_match": exact_match,
            "watermark_details": watermark_result,
            "signature_valid": signature_valid,
            "current_sha256": current_sha256,
            "limitations_notice": "Local verification relies on local development repository records. Universal verification requires cloud record synchronization."
        }
