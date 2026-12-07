from datetime import date
from enum import Enum
from typing import Optional
from pydantic import BaseModel, Field


class Frequency(str, Enum):
    ONE_TIME = "ONE_TIME"
    MONTHLY = "MONTHLY"
    QUARTERLY = "QUARTERLY"
    ANNUALLY = "ANNUALLY"
    OTHER = "OTHER"


class PaymentTerm(BaseModel):
    description: str = Field(description="What the payment is for, e.g. 'Minimum guarantee'")
    amount: Optional[float] = Field(None, description="Numeric amount, no currency symbol")
    currency: Optional[str] = Field(None, description="ISO 4217 code, e.g. USD, EUR, INR")
    frequency: Optional[Frequency] = None
    due_date: Optional[date] = Field(None, description="ISO date if a specific due date exists")
    evidence: Optional[str] = Field(None, description="Short verbatim snippet (max 25 words) supporting this term")


class RevenueShare(BaseModel):
    party: str = Field(description="Party receiving the share")
    percentage: Optional[float] = Field(None, description="Percentage 0-100")
    basis: Optional[str] = Field(None, description="What it is calculated on, e.g. 'net revenue'")
    evidence: Optional[str] = None


class ContractTerms(BaseModel):
    contract_title: Optional[str] = None
    parties: list[str] = Field(default_factory=list)
    effective_date: Optional[date] = None
    end_date: Optional[date] = None
    renewal_date: Optional[date] = None
    auto_renew: Optional[bool] = None
    payment_terms: list[PaymentTerm] = Field(default_factory=list)
    revenue_shares: list[RevenueShare] = Field(default_factory=list)
    missing_fields: list[str] = Field(
        default_factory=list,
        description="Important fields you could not find in the document",
    )
    confidence: float = Field(0.0, ge=0, le=1, description="Overall extraction confidence 0-1")