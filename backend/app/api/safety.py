import uuid
from fastapi import APIRouter, Depends, HTTPException, status
from sqlalchemy.orm import Session
from typing import List
from datetime import datetime

from app.utils.db import get_db
from app.models.user_model import UserRecord
from app.models.safety_model import EmergencyContactRecord, EmergencyEventRecord
from app.schemas.safety_schema import (
    ContactCreate, ContactUpdate, ContactResponse,
    EmergencyEventCreate, EmergencyEventResponse
)
from app.api.auth import get_current_user

router = APIRouter(prefix="/api/v1/safety", tags=["safety"])

@router.get("/contacts", response_model=List[ContactResponse])
def get_contacts(current_user: UserRecord = Depends(get_current_user), db: Session = Depends(get_db)):
    return db.query(EmergencyContactRecord).filter(EmergencyContactRecord.user_id == current_user.id).all()

@router.post("/contacts", response_model=ContactResponse, status_code=status.HTTP_201_CREATED)
def add_contact(contact: ContactCreate, current_user: UserRecord = Depends(get_current_user), db: Session = Depends(get_db)):
    record = EmergencyContactRecord(
        user_id=current_user.id,
        name=contact.name,
        phone_number=contact.phone_number,
        relationship=contact.relationship,
        priority=contact.priority
    )
    db.add(record)
    db.commit()
    db.refresh(record)
    return record

@router.delete("/contacts/{contact_id}", status_code=status.HTTP_204_NO_CONTENT)
def delete_contact(contact_id: str, current_user: UserRecord = Depends(get_current_user), db: Session = Depends(get_db)):
    record = db.query(EmergencyContactRecord).filter(
        EmergencyContactRecord.id == contact_id,
        EmergencyContactRecord.user_id == current_user.id
    ).first()
    if not record:
        raise HTTPException(status_code=404, detail="Contact not found.")
    db.delete(record)
    db.commit()
    return None

@router.post("/events", response_model=EmergencyEventResponse, status_code=status.HTTP_201_CREATED)
def trigger_emergency_event(event: EmergencyEventCreate, current_user: UserRecord = Depends(get_current_user), db: Session = Depends(get_db)):
    map_link = None
    if event.latitude and event.longitude:
        map_link = f"https://www.google.com/maps?q={event.latitude},{event.longitude}"

    record = EmergencyEventRecord(
        user_id=current_user.id,
        trigger_type=event.trigger_type,
        latitude=event.latitude,
        longitude=event.longitude,
        map_link=map_link,
        contacts_notified=True
    )
    db.add(record)
    db.commit()
    db.refresh(record)
    return record

@router.get("/events", response_model=List[EmergencyEventResponse])
def get_emergency_events(current_user: UserRecord = Depends(get_current_user), db: Session = Depends(get_db)):
    return db.query(EmergencyEventRecord).filter(EmergencyEventRecord.user_id == current_user.id).order_by(EmergencyEventRecord.created_at.desc()).all()

@router.patch("/events/{event_id}/resolve", response_model=EmergencyEventResponse)
def resolve_emergency_event(event_id: str, current_user: UserRecord = Depends(get_current_user), db: Session = Depends(get_db)):
    record = db.query(EmergencyEventRecord).filter(
        EmergencyEventRecord.id == event_id,
        EmergencyEventRecord.user_id == current_user.id
    ).first()
    if not record:
        raise HTTPException(status_code=404, detail="Emergency event not found.")

    record.status = "resolved"
    record.resolved_at = datetime.utcnow()
    db.commit()
    db.refresh(record)
    return record
