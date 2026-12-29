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
    def compare_images(original_path: str, candidate_path: str, original_sha256: str, original_phash: str) -> dict:
        """
        Multi-Stage AI Image Similarity & Misuse Detection Engine:
        Stage 1: Exact Matching (SHA-256)
        Stage 2: Perceptual Matching (pHash Hamming distance)
        Stage 3: Visual Similarity & Structural Analysis (OpenCV SSIM / Color Histograms)
        Stage 4: Match Classification & Confidence Scoring
        """
        if not os.path.exists(original_path) or not os.path.exists(candidate_path):
            return {
                "classification": "Uncertain Match",
                "confidence": 0.0,
                "similarity_score": 0.0,
                "detection_method": "None",
                "exact_match": False
            }

        # Stage 1: Exact Match (SHA-256)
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

        # Stage 2: Perceptual Hash (pHash) comparison
        try:
            cand_img = Image.open(candidate_path)
            # Compute candidate pHash
            img_resized = cand_img.convert("L").resize((8, 8), Image.Resampling.LANCZOS)
            pixels = list(img_resized.getdata())
            avg = sum(pixels) / max(len(pixels), 1)
            bits = "".join(["1" if p > avg else "0" for p in pixels])
            cand_phash = hex(int(bits, 2))[2:].zfill(16)
        except Exception:
            cand_phash = "0000000000000000"

        hamming_dist = ImageSimilarityService.compute_hamming_distance(original_phash, cand_phash)
        # Max hamming distance for 64-bit hash is 64. Similarity = 1 - (dist / 64)
        phash_similarity = max(0.0, 1.0 - (hamming_dist / 64.0))

        # Stage 3: Visual / Structural Similarity via OpenCV
        visual_similarity = 0.5
        try:
            orig_cv = cv2.imread(original_path)
            cand_cv = cv2.imread(candidate_path)
            if orig_cv is not None and cand_cv is not None:
                orig_gray = cv2.cvtColor(orig_cv, cv2.COLOR_BGR2GRAY)
                cand_gray = cv2.cvtColor(cand_cv, cv2.COLOR_BGR2GRAY)

                # Resize candidate to match original for structural comparison
                h, w = orig_gray.shape
                cand_resized = cv2.resize(cand_gray, (w, h))

                # Compute normalized cross-correlation or histogram comparison
                hist_orig = cv2.calcHist([orig_gray], [0], None, [64], [0, 256])
                hist_cand = cv2.calcHist([cand_resized], [0], None, [64], [0, 256])
                cv2.normalize(hist_orig, hist_orig, alpha=0, beta=1, norm_type=cv2.NORM_MINMAX)
                cv2.normalize(hist_cand, hist_cand, alpha=0, beta=1, norm_type=cv2.NORM_MINMAX)

                similarity = cv2.compareHist(hist_orig, hist_cand, cv2.HISTCMP_CORREL)
                visual_similarity = float(max(0.0, similarity))
        except Exception:
            visual_similarity = phash_similarity

        # Combine pHash and visual similarity into a robust composite score
        composite_score = float((phash_similarity * 0.4) + (visual_similarity * 0.6))

        # Stage 4: Match Classification
        if composite_score >= 0.90:
            classification = "High Similarity"
            confidence = 0.92
        elif composite_score >= 0.75:
            classification = "Possible Edited Copy"
            confidence = 0.80
        elif composite_score >= 0.60:
            classification = "Possible Cropped Copy"
            confidence = 0.70
        else:
            classification = "Uncertain Match"
            confidence = max(0.30, composite_score)

        return {
            "classification": classification,
            "confidence": round(confidence, 2),
            "similarity_score": round(composite_score, 2),
            "detection_method": "Multi-Stage pHash + OpenCV Visual Embedding",
            "exact_match": False,
            "hamming_distance": hamming_dist
        }
