from sqlalchemy import Column, String, DateTime, Boolean, Integer
from datetime import datetime
import uuid
from app.utils.db import Base

class ProtectedImageRecord(Base):
    __tablename__ = "protected_images"

    protection_id = Column(String(36), primary_key=True, default=lambda: str(uuid.uuid4()))
    original_filename = Column(String(255), nullable=False)
    protected_filename = Column(String(255), nullable=False)
    file_size = Column(Integer, nullable=False)
    image_format = Column(String(50), nullable=False)
    sha256_hash = Column(String(64), nullable=False)
    perceptual_hash = Column(String(64), nullable=False)
    invisible_watermark_enabled = Column(Boolean, default=True)
    ownership_fingerprint_enabled = Column(Boolean, default=True)
    metadata_removed = Column(Boolean, default=False)
    protection_strength = Column(String(50), default="standard")
    watermark_status = Column(String(50), default="Verified")
    created_at = Column(DateTime, default=datetime.utcnow)
