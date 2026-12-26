# SafeHer AI - Python Backend

FastAPI backend providing image protection (invisible watermarking, cryptographic SHA-256 fingerprinting, perceptual hashing, and metadata stripping) and secure management APIs.

## Setup & Running

1. Install dependencies:
   ```bash
   pip install -r requirements.txt
   ```
2. Run the server:
   ```bash
   uvicorn app.main:app --reload --host 0.0.0.0 --port 8000
   ```
3. Run tests:
   ```bash
   pytest
   ```
