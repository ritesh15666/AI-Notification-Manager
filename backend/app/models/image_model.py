from sqlalchemy import Column, String, DateTime, Boolean, Integer
from datetime import datetime
import uuid
from app.utils.db import Base

class ProtectedImageRecord(Base):
    __tablename__ = "protected_images"

    protection_id = Column(String(36), primary_key=True, default=lambda: str(uuid.uuid4()))
    image_id = Column(String(20), unique=True, index=True, nullable=False) # e.g. SH-7K92-XP41
    original_filename = Column(String(255), nullable=False)
    protected_filename = Column(String(255), nullable=False)
    file_size = Column(Integer, nullable=False)
    image_format = Column(String(50), nullable=False)
    sha256_hash = Column(String(64), nullable=False) # Protected SHA-256
    original_sha256 = Column(String(64), nullable=True)
    perceptual_hash = Column(String(64), nullable=False) # Protected pHash
    original_phash = Column(String(64), nullable=True)
    invisible_watermark_enabled = Column(Boolean, default=True)
    ownership_fingerprint_enabled = Column(Boolean, default=True)
    metadata_removed = Column(Boolean, default=False)
    protection_strength = Column(String(50), default="standard")
    watermark_version = Column(String(20), default="v2.0")
    watermark_status = Column(String(50), default="Verified")
    protection_status = Column(String(50), default="SUCCESS")
    created_at = Column(DateTime, default=datetime.utcnow)
