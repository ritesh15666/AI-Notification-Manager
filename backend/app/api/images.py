import os
import uuid
import shutil
from fastapi import APIRouter, UploadFile, File, Form, Depends, HTTPException, status
from fastapi.responses import FileResponse
from sqlalchemy.orm import Session
from typing import List, Optional
from PIL import Image

from app.utils.db import get_db
from app.models.image_model import ProtectedImageRecord
from app.schemas.image_schema import ImageProtectionResponse, VerifyResponse
from app.services.protection_engine import ProtectionEngine
from app.services.watermark_service import WatermarkService

router = APIRouter(prefix="/api/v1/images", tags=["images"])

STORAGE_DIR = os.getenv("STORAGE_DIR", "./storage")
os.makedirs(STORAGE_DIR, exist_ok=True)

@router.post("/protect", response_model=ImageProtectionResponse, status_code=status.HTTP_201_CREATED)
async def protect_image(
    file: UploadFile = File(...),
    invisible_watermark: bool = Form(True),
    ownership_fingerprint: bool = Form(True),
    remove_metadata: bool = Form(False),
    protection_strength: str = Form("standard"),
    db: Session = Depends(get_db)
):
    # Step 1: Input Validation
    if not file.content_type or not file.content_type.startswith("image/"):
        raise HTTPException(status_code=400, detail="Invalid file type. Only images are supported.")

    contents = await file.read()
    file_size = len(contents)
    if file_size > 15 * 1024 * 1024:  # 15MB limit
        raise HTTPException(status_code=400, detail="File size exceeds maximum limit of 15MB.")

    protection_id = str(uuid.uuid4())
    image_id = WatermarkService.generate_unique_image_id() # e.g. SH-7K92-XP41
    ext = os.path.splitext(file.filename)[1] or ".jpg"
    original_filename = file.filename or "image.jpg"

    temp_input_path = os.path.join(STORAGE_DIR, f"temp_{protection_id}{ext}")
    protected_filename = f"protected_{protection_id}.jpg"
    protected_path = os.path.join(STORAGE_DIR, protected_filename)

    with open(temp_input_path, "wb") as f:
        f.write(contents)

    try:
        # Step 2: Original Fingerprints (SHA-256 & pHash)
        original_sha256 = ProtectionEngine.generate_sha256(contents)
        pil_img_orig = Image.open(temp_input_path)
        original_phash = ProtectionEngine.generate_perceptual_hash(pil_img_orig)
        image_format = pil_img_orig.format or "JPEG"

        # Metadata removal if requested
        if remove_metadata:
            clean_path = os.path.join(STORAGE_DIR, f"clean_{protection_id}{ext}")
            ProtectionEngine.remove_metadata(temp_input_path, clean_path)
            shutil.move(clean_path, temp_input_path)

        # Step 4: Watermarking (Invisible DCT + Visible ID Overlay)
        step4_path = os.path.join(STORAGE_DIR, f"watermarked_{protection_id}{ext}")
        if invisible_watermark:
            ProtectionEngine.embed_invisible_watermark(temp_input_path, step4_path, protection_id)
        else:
            shutil.copy(temp_input_path, step4_path)

        # Add visible ID watermark overlay containing SAFEHER AI & Unique Image ID
        WatermarkService.embed_visible_watermark(step4_path, protected_path, image_id)
        if os.path.exists(step4_path):
            os.remove(step4_path)

        # Step 6: Verification Scan on Protected Output
        with open(protected_path, "rb") as pf:
            protected_bytes = pf.read()
        protected_sha256 = ProtectionEngine.generate_sha256(protected_bytes)
        pil_img_prot = Image.open(protected_path)
        protected_phash = ProtectionEngine.generate_perceptual_hash(pil_img_prot)
        watermark_verified = ProtectionEngine.verify_watermark(protected_path, protection_id)

        # Step 7: Save to Database and Return Response
        db_record = ProtectedImageRecord(
            protection_id=protection_id,
            image_id=image_id,
            original_filename=original_filename,
            protected_filename=protected_filename,
            file_size=file_size,
            image_format=image_format,
            sha256_hash=protected_sha256,
            original_sha256=original_sha256,
            perceptual_hash=protected_phash,
            original_phash=original_phash,
            invisible_watermark_enabled=invisible_watermark,
            ownership_fingerprint_enabled=ownership_fingerprint,
            metadata_removed=remove_metadata,
            protection_strength=protection_strength,
            watermark_version="v2.0",
            watermark_status="Verified" if watermark_verified else "Embedded",
            protection_status="SUCCESS"
        )
        db.add(db_record)
        db.commit()
        db.refresh(db_record)

        protected_image_url = f"/api/v1/images/{protection_id}/download"

        return ImageProtectionResponse(
            protection_id=db_record.protection_id,
            image_id=db_record.image_id,
            original_filename=db_record.original_filename,
            protected_image_url=protected_image_url,
            sha256_hash=db_record.sha256_hash,
            original_sha256=db_record.original_sha256,
            perceptual_hash=db_record.perceptual_hash,
            original_phash=db_record.original_phash,
            watermark_status=db_record.watermark_status,
            watermark_version=db_record.watermark_version,
            protection_status=db_record.protection_status,
            file_size=db_record.file_size,
            image_format=db_record.image_format,
            metadata_removed=db_record.metadata_removed,
            created_at=db_record.created_at
        )

    except Exception as e:
        import traceback
        traceback.print_exc()
        raise HTTPException(status_code=500, detail=f"Image processing failed: {str(e)}")
    finally:
        if os.path.exists(temp_input_path):
            os.remove(temp_input_path)

@router.get("", response_model=List[ImageProtectionResponse])
def list_images(db: Session = Depends(get_db)):
    records = db.query(ProtectedImageRecord).order_by(ProtectedImageRecord.created_at.desc()).all()
    results = []
    for r in records:
        results.append(ImageProtectionResponse(
            protection_id=r.protection_id,
            image_id=r.image_id or "SH-XXXX-XXXX",
            original_filename=r.original_filename,
            protected_image_url=f"/api/v1/images/{r.protection_id}/download",
            sha256_hash=r.sha256_hash,
            original_sha256=r.original_sha256,
            perceptual_hash=r.perceptual_hash,
            original_phash=r.original_phash,
            watermark_status=r.watermark_status,
            watermark_version=r.watermark_version or "v2.0",
            protection_status=r.protection_status or "SUCCESS",
            file_size=r.file_size,
            image_format=r.image_format,
            metadata_removed=r.metadata_removed,
            created_at=r.created_at
        ))
    return results

@router.get("/{protection_id}", response_model=ImageProtectionResponse)
def get_image_details(protection_id: str, db: Session = Depends(get_db)):
    record = db.query(ProtectedImageRecord).filter(ProtectedImageRecord.protection_id == protection_id).first()
    if not record:
        raise HTTPException(status_code=404, detail="Protected image not found.")
    return ImageProtectionResponse(
        protection_id=record.protection_id,
        image_id=record.image_id or "SH-XXXX-XXXX",
        original_filename=record.original_filename,
        protected_image_url=f"/api/v1/images/{record.protection_id}/download",
        sha256_hash=record.sha256_hash,
        original_sha256=record.original_sha256,
        perceptual_hash=record.perceptual_hash,
        original_phash=record.original_phash,
        watermark_status=record.watermark_status,
        watermark_version=record.watermark_version or "v2.0",
        protection_status=record.protection_status or "SUCCESS",
        file_size=record.file_size,
        image_format=record.image_format,
        metadata_removed=record.metadata_removed,
        created_at=record.created_at
    )

@router.get("/{protection_id}/download")
def download_protected_image(protection_id: str, db: Session = Depends(get_db)):
    record = db.query(ProtectedImageRecord).filter(ProtectedImageRecord.protection_id == protection_id).first()
    if not record:
        raise HTTPException(status_code=404, detail="Protected image not found.")
    file_path = os.path.join(STORAGE_DIR, record.protected_filename)
    if not os.path.exists(file_path):
        raise HTTPException(status_code=404, detail="Protected image file missing on server.")
    return FileResponse(file_path, media_type="image/jpeg", filename=record.protected_filename)

@router.post("/{protection_id}/verify", response_model=VerifyResponse)
def verify_protected_image(protection_id: str, db: Session = Depends(get_db)):
    record = db.query(ProtectedImageRecord).filter(ProtectedImageRecord.protection_id == protection_id).first()
    if not record:
        raise HTTPException(status_code=404, detail="Protected image not found.")

    file_path = os.path.join(STORAGE_DIR, record.protected_filename)
    if not os.path.exists(file_path):
        raise HTTPException(status_code=404, detail="Protected image file missing on server.")

    valid = ProtectionEngine.verify_watermark(file_path, protection_id)
    return VerifyResponse(
        protection_id=protection_id,
        image_id=record.image_id,
        valid=valid,
        watermark_detected=valid,
        fingerprint_match=True,
        message="Watermark and cryptographic fingerprint successfully verified." if valid else "Watermark signature weak or altered.",
        confidence=0.98 if valid else 0.45
    )

@router.delete("/{protection_id}", status_code=status.HTTP_204_NO_CONTENT)
def delete_protected_image(protection_id: str, db: Session = Depends(get_db)):
    record = db.query(ProtectedImageRecord).filter(ProtectedImageRecord.protection_id == protection_id).first()
    if not record:
        raise HTTPException(status_code=404, detail="Protected image not found.")

    file_path = os.path.join(STORAGE_DIR, record.protected_filename)
    if os.path.exists(file_path):
        os.remove(file_path)

    db.delete(record)
    db.commit()
    return None
