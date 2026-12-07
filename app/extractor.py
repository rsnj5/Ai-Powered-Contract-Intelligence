import io
import os
from pathlib import Path

from dotenv import load_dotenv
from google import genai
from google.genai import types
from pypdf import PdfReader

from .schema import ContractTerms

load_dotenv(Path(__file__).resolve().parent.parent / ".env")

API_KEY = os.getenv("GEMINI_API_KEY") or os.getenv("GOOGLE_API_KEY")
if not API_KEY:
    raise RuntimeError("GEMINI_API_KEY is not set. Check that .env is in the project root and saved.")

client = genai.Client(api_key=API_KEY)
MODEL = os.getenv("MODEL_NAME", "gemini-2.5-flash")
MAX_CHARS = 150_000

SYSTEM_PROMPT = """You are a contract analyst. Extract payment-relevant terms from the agreement.
Rules:
- Only extract what is explicitly stated. Never guess or invent values.
- If a field is absent, leave it null and add its name to missing_fields.
- Dates must be ISO format (YYYY-MM-DD). Currencies must be ISO 4217 codes.
- Percentages are numbers from 0-100.
- Include a short verbatim evidence snippet (max 25 words) for each payment term and revenue share.
- Set confidence lower if the text is ambiguous, contradictory, or garbled."""


def extract_text(pdf_bytes: bytes) -> str:
    reader = PdfReader(io.BytesIO(pdf_bytes))
    pages = []
    for i, page in enumerate(reader.pages, start=1):
        text = page.extract_text() or ""
        pages.append(f"--- Page {i} ---\n{text}")
    return "\n".join(pages)[:MAX_CHARS]


def extract_terms(pdf_bytes: bytes) -> ContractTerms:
    text = extract_text(pdf_bytes)
    if len(text.strip()) < 50:
        raise ValueError("No readable text found. The PDF may be scanned (OCR needed).")

    response = client.models.generate_content(
        model=MODEL,
        contents=f"Contract text:\n\n{text}",
        config=types.GenerateContentConfig(
            system_instruction=SYSTEM_PROMPT,
            response_mime_type="application/json",
            response_schema=ContractTerms,
            temperature=0,
        ),
    )

    if not response.text:
        raise RuntimeError("Model returned an empty response")

    return ContractTerms.model_validate_json(response.text)