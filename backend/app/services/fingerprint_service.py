import hashlib
from PIL import Image

class FingerprintService:
    @staticmethod
    def generate_sha256(file_bytes: bytes) -> str:
        """
        Generates an exact cryptographic SHA-256 hash for file integrity verification.
        """
        return hashlib.sha256(file_bytes).hexdigest()

    @staticmethod
    def generate_perceptual_hash(img: Image.Image) -> str:
        """
        Generates a perceptual hash (pHash) to detect visual similarity even after resizing or minor compression.
        """
        try:
            img_resized = img.convert("L").resize((8, 8), Image.Resampling.LANCZOS)
            pixels = list(img_resized.getdata())
            avg = sum(pixels) / max(len(pixels), 1)
            bits = "".join(["1" if p > avg else "0" for p in pixels])
            return hex(int(bits, 2))[2:].zfill(16)
        except Exception:
            return "0000000000000000"
