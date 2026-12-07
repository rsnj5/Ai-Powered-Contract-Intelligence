import logging

from fastapi import FastAPI, File, HTTPException, UploadFile

from .extractor import extract_terms
from .schema import ContractTerms

logging.basicConfig(level=logging.INFO)
log = logging.getLogger("ai-service")

app = FastAPI(title="Contract Extraction Service", version="0.1.0")

MAX_BYTES = 15 * 1024 * 1024


@app.get("/health")
def health():
    return {"status": "ok"}


@app.post("/extract", response_model=ContractTerms)
async def extract(file: UploadFile = File(...)):
    if file.content_type != "application/pdf":
        raise HTTPException(415, "Only PDF files are supported")

    data = await file.read()
    if len(data) > MAX_BYTES:
        raise HTTPException(413, "File too large (max 15 MB)")

    try:
        return extract_terms(data)
    except ValueError as e:
        raise HTTPException(422, str(e))
    except Exception:
        log.exception("Extraction failed")
        raise HTTPException(502, "Extraction failed")