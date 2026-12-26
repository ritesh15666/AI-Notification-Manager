import os
from PIL import Image

class MetadataService:
    @staticmethod
    def inspect_metadata(img_path: str) -> dict:
        """
        Inspects and extracts EXIF metadata from an image file for privacy analysis.
        """
        try:
            img = Image.open(img_path)
            exif_data = img.getexif()
            metadata = {}
            if exif_data:
                for tag_id, value in exif_data.items():
                    tag = Image.ExifTags.TAGS.get(tag_id, tag_id)
                    metadata[str(tag)] = str(value)
            return {
                "has_exif": len(metadata) > 0,
                "metadata_count": len(metadata),
                "details": metadata
            }
        except Exception as e:
            return {"has_exif": False, "error": str(e)}

    @staticmethod
    def remove_metadata(img_path: str, output_path: str) -> bool:
        """
        Removes all EXIF and sensitive metadata to ensure image privacy protection.
        """
        try:
            img = Image.open(img_path)
            # Create a clean image without EXIF data
            data = list(img.getdata())
            clean_img = Image.new(img.mode, img.size)
            clean_img.putdata(data)
            clean_img.save(output_path, quality=95)
            return True
        except Exception:
            return False
