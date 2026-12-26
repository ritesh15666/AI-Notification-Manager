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
    original_filename: str
    protected_image_url: str
    sha256_hash: str
    perceptual_hash: str
    watermark_status: str
    file_size: int
    image_format: str
    metadata_removed: bool
    created_at: datetime

    class Config:
        from_attributes = True

class VerifyResponse(BaseModel):
    protection_id: str
    valid: bool
    watermark_detected: bool
    fingerprint_match: bool
    message: str
    confidence: float
