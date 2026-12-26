from sqlalchemy import Column, String, DateTime, Boolean, Float, ForeignKey, Integer
from datetime import datetime
import uuid
from app.utils.db import Base

class EmergencyContactRecord(Base):
    __tablename__ = "emergency_contacts"

    id = Column(String(36), primary_key=True, default=lambda: str(uuid.uuid4()))
    user_id = Column(String(36), ForeignKey("users.id"), nullable=False)
    name = Column(String(255), nullable=False)
    phone_number = Column(String(50), nullable=False)
    relationship = Column(String(100), nullable=True)
    priority = Column(Integer, default=1)
    is_verified = Column(Boolean, default=True)
    created_at = Column(DateTime, default=datetime.utcnow)

class EmergencyEventRecord(Base):
    __tablename__ = "emergency_events"

    id = Column(String(36), primary_key=True, default=lambda: str(uuid.uuid4()))
    user_id = Column(String(36), ForeignKey("users.id"), nullable=False)
    trigger_type = Column(String(50), nullable=False) # "sos", "shake", "voice"
    status = Column(String(50), default="active") # "active", "resolved"
    latitude = Column(Float, nullable=True)
    longitude = Column(Float, nullable=True)
    map_link = Column(String(500), nullable=True)
    contacts_notified = Column(Boolean, default=False)
    created_at = Column(DateTime, default=datetime.utcnow)
    resolved_at = Column(DateTime, nullable=True)

class SharingLinkRecord(Base):
    __tablename__ = "sharing_links"

    id = Column(String(36), primary_key=True, default=lambda: str(uuid.uuid4()))
    protection_id = Column(String(36), ForeignKey("protected_images.protection_id"), nullable=False)
    token = Column(String(64), unique=True, index=True, nullable=False)
    allow_download = Column(Boolean, default=True)
    access_count = Column(Integer, default=0)
    expires_at = Column(DateTime, nullable=True)
    created_at = Column(DateTime, default=datetime.utcnow)

class ImageMatchRecord(Base):
    __tablename__ = "image_matches"

    id = Column(String(36), primary_key=True, default=lambda: str(uuid.uuid4()))
    protection_id = Column(String(36), ForeignKey("protected_images.protection_id"), nullable=False)
    source_url = Column(String(500), nullable=True)
    similarity_score = Column(Float, nullable=False)
    confidence = Column(Float, nullable=False)
    status = Column(String(50), default="potential_reuse")
    detected_at = Column(DateTime, default=datetime.utcnow)
