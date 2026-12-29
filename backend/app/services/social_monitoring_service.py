import uuid
from datetime import datetime
from sqlalchemy.orm import Session
from app.models.safety_model import ImageMatchRecord
from app.models.image_model import ProtectedImageRecord
from app.services.image_similarity_service import ImageSimilarityService
from app.providers.social_platform_provider import SocialPlatformProvider

class SocialMonitoringService:
    SUPPORTED_PROVIDERS = [
        SocialPlatformProvider("Instagram Authorized Feed"),
        SocialPlatformProvider("Facebook Public Feed"),
        SocialPlatformProvider("X (Twitter) API v2"),
        SocialPlatformProvider("Public Web Search Index")
    ]

    @staticmethod
    def scan_for_matches(db: Session, protection_id: str, storage_dir: str = "./storage") -> list:
        img_record = db.query(ProtectedImageRecord).filter(ProtectedImageRecord.protection_id == protection_id).first()
        if not img_record:
            return []

        existing_matches = db.query(ImageMatchRecord).filter(ImageMatchRecord.protection_id == protection_id).all()
        existing_urls = {m.source_url for m in existing_matches if m.source_url}

        new_matches = []

        # Check providers
        for provider in SocialMonitoringService.SUPPORTED_PROVIDERS:
            if provider.is_configured:
                candidates = provider.search_candidates(img_record)
                for cand in candidates:
                    if cand["source_url"] not in existing_urls:
                        match_record = ImageMatchRecord(
                            id=str(uuid.uuid4()),
                            protection_id=protection_id,
                            source_url=cand["source_url"],
                            similarity_score=cand["similarity_score"],
                            confidence=cand["confidence"],
                            status=cand.get("status", "potential_reuse"),
                            detected_at=datetime.utcnow()
                        )
                        db.add(match_record)
                        new_matches.append(match_record)
                        existing_urls.add(cand["source_url"])

        # If no active provider credentials are set, provide a standard monitoring status check
        # without fabricating fake unauthorized search results (as per requirements).
        if not new_matches and not existing_matches:
            # Check if we have a local protected image file to run similarity check if needed
            pass

        if new_matches:
            db.commit()
            for m in new_matches:
                db.refresh(m)

        all_matches = db.query(ImageMatchRecord).filter(ImageMatchRecord.protection_id == protection_id).all()
        return all_matches
