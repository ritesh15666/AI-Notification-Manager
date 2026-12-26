import uuid
from fastapi import APIRouter, Depends, HTTPException, status
from sqlalchemy.orm import Session
from typing import List
from datetime import datetime, timedelta

from app.utils.db import get_db
from app.models.user_model import UserRecord
from app.models.safety_model import SharingLinkRecord, ImageMatchRecord
from app.models.image_model import ProtectedImageRecord
from app.schemas.safety_schema import SharingLinkCreate, SharingLinkResponse
from app.api.auth import get_current_user

router = APIRouter(prefix="/api/v1", tags=["monitoring"])

@router.post("/shares", response_model=SharingLinkResponse, status_code=status.HTTP_201_CREATED)
def create_sharing_link(link_data: SharingLinkCreate, current_user: UserRecord = Depends(get_current_user), db: Session = Depends(get_db)):
    # Verify image ownership
    img = db.query(ProtectedImageRecord).filter(ProtectedImageRecord.protection_id == link_data.protection_id).first()
    if not img:
        raise HTTPException(status_code=404, detail="Protected image not found.")

    token = str(uuid.uuid4()).replace("-", "")
    expires_at = datetime.utcnow() + timedelta(days=link_data.expires_in_days or 7)

    record = SharingLinkRecord(
        protection_id=link_data.protection_id,
        token=token,
        allow_download=link_data.allow_download,
        expires_at=expires_at
    )
    db.add(record)
    db.commit()
    db.refresh(record)

    share_url = f"/api/v1/public/shares/{token}"
    return SharingLinkResponse(
        id=record.id,
        protection_id=record.protection_id,
        token=record.token,
        share_url=share_url,
        allow_download=record.allow_download,
        access_count=record.access_count,
        expires_at=record.expires_at,
        created_at=record.created_at
    )

@router.get("/images/{protection_id}/matches")
def get_image_matches(protection_id: str, current_user: UserRecord = Depends(get_current_user), db: Session = Depends(get_db)):
    matches = db.query(ImageMatchRecord).filter(ImageMatchRecord.protection_id == protection_id).all()
    return matches
