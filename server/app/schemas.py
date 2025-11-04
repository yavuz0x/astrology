from typing import List, Optional

from pydantic import BaseModel, Field


class NameAnalyzeRequest(BaseModel):
    fullname: str = Field(min_length=1)
    userId: Optional[str] = None
    locale: str = Field(default="tr")


class NameAnalyzeResponse(BaseModel):
    status: str = Field(default="ok")
    analysis: str


class BirthdateAnalyzeRequest(BaseModel):
    birthdate: str = Field(pattern=r"^\d{4}-\d{2}-\d{2}$")
    userId: Optional[str] = None


class BirthdateAnalyzeResponse(BaseModel):
    status: str = Field(default="ok")
    summary: str
    highlights: List[str]


class TransitItem(BaseModel):
    date: str
    theme: str
    description: str


class BirthdatePremiumRequest(BirthdateAnalyzeRequest):
    range: str = Field(default="monthly", pattern=r"^(monthly|yearly)$")


class BirthdatePremiumResponse(BaseModel):
    status: str = Field(default="ok")
    report: str
    transits: List[TransitItem]


class ErrorResponse(BaseModel):
    status: str = Field(default="error")
    message: str
