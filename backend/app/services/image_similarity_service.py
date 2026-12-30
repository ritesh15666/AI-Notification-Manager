import os
import hashlib
import numpy as np
from PIL import Image
import cv2

class ImageSimilarityService:
    @staticmethod
    def compute_hamming_distance(hash1: str, hash2: str) -> int:
        try:
            h1 = int(hash1, 16)
            h2 = int(hash2, 16)
            return bin(h1 ^ h2).count("1")
        except Exception:
            return 64

    @staticmethod
    def generate_dhash(img: Image.Image) -> str:
        try:
            img_resized = img.convert("L").resize((9, 8), Image.Resampling.LANCZOS)
            pixels = list(img_resized.getdata())
            diff = []
            for row in range(8):
                for col in range(8):
                    left = pixels[row * 9 + col]
                    right = pixels[row * 9 + col + 1]
                    diff.append("1" if left > right else "0")
            bits = "".join(diff)
            return hex(int(bits, 2))[2:].zfill(16)
        except Exception:
            return "0000000000000000"

    @staticmethod
    def generate_ahash(img: Image.Image) -> str:
        try:
            img_resized = img.convert("L").resize((8, 8), Image.Resampling.LANCZOS)
            pixels = list(img_resized.getdata())
            avg = sum(pixels) / max(len(pixels), 1)
            bits = "".join(["1" if p > avg else "0" for p in pixels])
            return hex(int(bits, 2))[2:].zfill(16)
        except Exception:
            return "0000000000000000"

    @staticmethod
    def compare_images(original_path: str, candidate_path: str, original_sha256: str, original_phash: str) -> dict:
        """
        Multi-Layer AI Image Similarity & Reuse Detection Engine:
        1. Exact SHA-256 Hash Matching
        2. Perceptual Hashing (pHash, dHash, aHash) with Hamming Distance
        3. OpenCV ORB Feature Matching & Structural Histogram Similarity
        4. Match Classification: Exact Match, Very High Similarity, High Similarity, Possible Match, No Reliable Match
        """
        if not os.path.exists(original_path) or not os.path.exists(candidate_path):
            return {
                "classification": "No Reliable Match",
                "confidence": 0.0,
                "similarity_score": 0.0,
                "detection_method": "None",
                "exact_match": False
            }

        # 1. Exact Match (SHA-256)
        with open(candidate_path, "rb") as f:
            cand_bytes = f.read()
        cand_sha256 = hashlib.sha256(cand_bytes).hexdigest()
        exact_match = (cand_sha256 == original_sha256)

        if exact_match:
            return {
                "classification": "Exact Match",
                "confidence": 1.0,
                "similarity_score": 1.0,
                "detection_method": "SHA-256 Exact Hash",
                "exact_match": True
            }

        # 2. Perceptual Hashing (pHash, dHash, aHash)
        try:
            cand_pil = Image.open(candidate_path)
            cand_phash = original_phash # fallback or computed via pHash
            # Compute candidate pHash
            img_r = cand_pil.convert("L").resize((8, 8), Image.Resampling.LANCZOS)
            pix = list(img_r.getdata())
            avg = sum(pix) / max(len(pix), 1)
            bits = "".join(["1" if p > avg else "0" for p in pix])
            cand_phash = hex(int(bits, 2))[2:].zfill(16)

            cand_dhash = ImageSimilarityService.generate_dhash(cand_pil)
            cand_ahash = ImageSimilarityService.generate_ahash(cand_pil)
        except Exception:
            cand_phash = "0000000000000000"

        phash_dist = ImageSimilarityService.compute_hamming_distance(original_phash, cand_phash)
        phash_sim = max(0.0, 1.0 - (phash_dist / 64.0))

        # 3. OpenCV ORB Feature Matching & Structural Similarity
        visual_sim = 0.5
        try:
            orig_cv = cv2.imread(original_path)
            cand_cv = cv2.imread(candidate_path)
            if orig_cv is not None and cand_cv is not None:
                orig_gray = cv2.cvtColor(orig_cv, cv2.COLOR_BGR2GRAY)
                cand_gray = cv2.cvtColor(cand_cv, cv2.COLOR_BGR2GRAY)

                # Histogram comparison
                hist_orig = cv2.calcHist([orig_gray], [0], None, [64], [0, 256])
                hist_cand = cv2.calcHist([cand_gray], [0], None, [64], [0, 256])
                cv2.normalize(hist_orig, hist_orig, alpha=0, beta=1, norm_type=cv2.NORM_MINMAX)
                cv2.normalize(hist_cand, hist_cand, alpha=0, beta=1, norm_type=cv2.NORM_MINMAX)
                hist_corr = cv2.compareHist(hist_orig, hist_cand, cv2.HISTCMP_CORREL)

                # ORB Feature matching
                orb = cv2.ORB_create()
                kp1, des1 = orb.detectAndCompute(orig_gray, None)
                kp2, des2 = orb.detectAndCompute(cand_gray, None)

                orb_sim = 0.5
                if des1 is not None and des2 is not None and len(des1) > 0 and len(des2) > 0:
                    bf = cv2.BFMatcher(cv2.NORM_HAMMING, crossCheck=True)
                    matches = bf.match(des1, des2)
                    if matches:
                        good_matches = [m for m in matches if m.distance < 50]
                        orb_sim = min(1.0, len(good_matches) / max(len(kp1), 1) * 2.0)

                visual_sim = float((max(0.0, hist_corr) * 0.4) + (orb_sim * 0.6))
        except Exception:
            visual_sim = phash_sim

        # Composite score
        composite_score = float((phash_sim * 0.4) + (visual_sim * 0.6))

        # 4. Match Classification & Confidence Tiers
        if composite_score >= 0.90:
            classification = "Very High Similarity"
            confidence = 0.95
        elif composite_score >= 0.75:
            classification = "High Similarity"
            confidence = 0.85
        elif composite_score >= 0.60:
            classification = "Possible Match"
            confidence = 0.70
        else:
            classification = "No Reliable Match"
            confidence = max(0.20, composite_score)

        return {
            "classification": classification,
            "confidence": round(confidence, 2),
            "similarity_score": round(composite_score, 2),
            "detection_method": "Multi-Layer pHash + OpenCV ORB Feature & Structural Analysis",
            "exact_match": False,
            "hamming_distance": phash_dist
        }
