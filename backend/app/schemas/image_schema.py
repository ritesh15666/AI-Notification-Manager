from pydantic import BaseModel, Field
from datetime import datetime
from typing import Optional

class ProtectImageRequest(BaseModel):
    invisible_watermark: Optional[bool] = True
    ownership_fingerprint: Optional[bool] = True
    remove_metadata: Optional[bool] = False
    protection_strength: Optional[str] = "standard"

class ImageProtectionResponse(BaseModel):
    protection_id: str
    image_id: str
    original_filename: str
    protected_image_url: str
    sha256_hash: str
    original_sha256: Optional[str] = None
    perceptual_hash: str
    original_phash: Optional[str] = None
    watermark_status: str
    watermark_version: Optional[str] = "v2.0"
    protection_status: Optional[str] = "SUCCESS"
    file_size: int
    image_format: str
    metadata_removed: bool
    created_at: datetime

    class Config:
        from_attributes = True

class VerifyResponse(BaseModel):
    protection_id: str
    image_id: Optional[str] = None
    valid: bool
    watermark_detected: bool
    fingerprint_match: bool
    message: str
    confidence: float
