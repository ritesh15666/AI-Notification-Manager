from pydantic import BaseModel, Field
from typing import Optional, List
from datetime import datetime

class ContactCreate(BaseModel):
    name: str
    phone_number: str
    relationship: Optional[str] = "Family"
    priority: Optional[int] = 1

class ContactUpdate(BaseModel):
    name: Optional[str] = None
    phone_number: Optional[str] = None
    relationship: Optional[str] = None
    priority: Optional[int] = None

class ContactResponse(BaseModel):
    id: str
    name: str
    phone_number: str
    relationship: Optional[str] = None
    priority: int
    is_verified: bool
    created_at: datetime

    class Config:
        from_attributes = True

class EmergencyEventCreate(BaseModel):
    trigger_type: str = Field(..., description="sos, shake, or voice")
    latitude: Optional[float] = None
    longitude: Optional[float] = None

class EmergencyEventResponse(BaseModel):
    id: str
    trigger_type: str
    status: str
    latitude: Optional[float] = None
    longitude: Optional[float] = None
    map_link: Optional[str] = None
    contacts_notified: bool
    created_at: datetime
    resolved_at: Optional[datetime] = None

    class Config:
        from_attributes = True

class SharingLinkCreate(BaseModel):
    protection_id: str
    allow_download: Optional[bool] = True
    expires_in_days: Optional[int] = 7

class SharingLinkResponse(BaseModel):
    id: str
    protection_id: str
    token: str
    share_url: str
    allow_download: bool
    access_count: int
    expires_at: Optional[datetime] = None
    created_at: datetime

    class Config:
        from_attributes = True
