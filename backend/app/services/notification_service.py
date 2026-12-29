import os
import requests
import logging

logger = logging.getLogger(__name__)

class NotificationService:
    FCM_ENDPOINT = "https://fcm.googleapis.com/fcm/send"

    @staticmethod
    def send_fcm_notification(device_token: str, title: str, body: str, data_payload: dict = None) -> bool:
        server_key = os.getenv("FCM_SERVER_KEY", "")
        if not server_key or not device_token:
            logger.warning("FCM Server Key or device token missing. Notification simulation recorded.")
            return False

        headers = {
            "Content-Type": "application/json",
            "Authorization": f"key={server_key}"
        }

        payload = {
            "to": device_token,
            "notification": {
                "title": title,
                "body": body,
                "sound": "default"
            },
            "data": data_payload or {}
        }

        try:
            response = requests.post(NotificationService.FCM_ENDPOINT, json=payload, headers=headers, timeout=10)
            if response.status_code == 200:
                logger.info("FCM Notification sent successfully.")
                return True
            else:
                logger.error(f"FCM notification failed with status {response.status_code}: {response.text}")
                return False
        except Exception as e:
            logger.error(f"FCM notification exception: {str(e)}")
            return False
