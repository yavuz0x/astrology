from __future__ import annotations

import random
from datetime import datetime
from typing import List

from fastapi import APIRouter, Depends, HTTPException

from ..schemas import (
    BirthdateAnalyzeRequest,
    BirthdateAnalyzeResponse,
    BirthdatePremiumRequest,
    BirthdatePremiumResponse,
    ErrorResponse,
    NameAnalyzeRequest,
    NameAnalyzeResponse,
    TransitItem,
)
from ..services.ai import AstroAIClient, get_ai_client
from ..services.prompts import (
    build_birthdate_premium_prompt,
    build_birthdate_prompt,
    build_name_prompt,
    default_highlights,
)

router = APIRouter(prefix="/api/analyze", tags=["analyze"])


@router.post(
    "/name",
    response_model=NameAnalyzeResponse,
    responses={400: {"model": ErrorResponse}},
)
async def analyze_name(
    payload: NameAnalyzeRequest, ai_client: AstroAIClient = Depends(get_ai_client)
) -> NameAnalyzeResponse:
    if not payload.fullname.strip():
        raise HTTPException(status_code=400, detail="Ad soyad zorunludur.")

    prompt = build_name_prompt(payload.fullname, payload.locale)
    result = ai_client.generate(prompt, max_tokens=350)
    return NameAnalyzeResponse(analysis=result.text)


@router.post(
    "/birthdate",
    response_model=BirthdateAnalyzeResponse,
    responses={400: {"model": ErrorResponse}},
)
async def analyze_birthdate(
    payload: BirthdateAnalyzeRequest, ai_client: AstroAIClient = Depends(get_ai_client)
) -> BirthdateAnalyzeResponse:
    _validate_birthdate(payload.birthdate)
    prompt = build_birthdate_prompt(payload.birthdate)
    result = ai_client.generate(prompt, max_tokens=350)
    summary, highlights = _split_summary_and_highlights(result.text)
    if not highlights:
        highlights = default_highlights()
    return BirthdateAnalyzeResponse(summary=summary, highlights=highlights)


@router.post(
    "/birthdate/premium",
    response_model=BirthdatePremiumResponse,
    responses={400: {"model": ErrorResponse}},
)
async def analyze_birthdate_premium(
    payload: BirthdatePremiumRequest, ai_client: AstroAIClient = Depends(get_ai_client)
) -> BirthdatePremiumResponse:
    _validate_birthdate(payload.birthdate)
    prompt = build_birthdate_premium_prompt(payload.birthdate, payload.range)
    result = ai_client.generate(prompt, max_tokens=900)
    transits = _build_transits(payload.birthdate)
    return BirthdatePremiumResponse(report=result.text, transits=transits)


def _validate_birthdate(birthdate: str) -> None:
    try:
        datetime.strptime(birthdate, "%Y-%m-%d")
    except ValueError as exc:  # pragma: no cover - validation guard
        raise HTTPException(status_code=400, detail="Geçersiz doğum tarihi formatı.") from exc


def _split_summary_and_highlights(text: str) -> tuple[str, List[str]]:
    lines = [line.strip() for line in text.splitlines() if line.strip()]
    if not lines:
        return ("Kişisel enerjilerini dengeleyerek ilerlemeni destekleyen içgörüler mevcut.", [])

    bullet_prefixes = ("-", "•", "*", "—")
    highlights: List[str] = []
    summary_parts: List[str] = []
    for line in lines:
        if line.startswith(bullet_prefixes):
            highlights.append(line.lstrip("-•*— "))
        elif any(kw in line.lower() for kw in ["güç", "enerji", "denge", "vizyon"]):
            highlights.append(line)
        else:
            summary_parts.append(line)

    summary = " ".join(summary_parts[:2]) if summary_parts else lines[0]
    return summary, highlights[:5]


def _build_transits(birthdate: str) -> List[TransitItem]:
    date_obj = datetime.strptime(birthdate, "%Y-%m-%d")
    base_seed = date_obj.year + date_obj.month * 13 + date_obj.day * 7
    random_dates = [
        (3, "kariyer"),
        (5, "ilişkiler"),
        (7, "finans"),
        (9, "kişisel gelişim"),
        (11, "sağlık"),
    ]
    safe_day = min(date_obj.day, 28)
    transits: List[TransitItem] = []
    for offset, theme in random_dates[:3]:
        start = date_obj.replace(year=date_obj.year + 1)
        period_start = start.replace(
            month=((start.month + offset - 1) % 12) + 1,
            day=safe_day,
        )
        period_end = period_start.replace(
            month=((period_start.month + 1 - 1) % 12) + 1,
            day=safe_day,
        )
        description = _transit_description(theme, base_seed + offset)
        transits.append(
            TransitItem(
                date=f"{period_start:%Y-%m-%d} - {period_end:%Y-%m-%d}",
                theme=theme,
                description=description,
            )
        )
    return transits


def _transit_description(theme: str, seed: int) -> str:
    random.seed(seed)
    suggestions = {
        "kariyer": [
            "Yeni proje tekliflerine açık ol, liderlik rolü gündeme gelebilir.",
            "Yetkinliklerini göstermek için eğitim veya sertifika desteği al.",
        ],
        "ilişkiler": [
            "Duygularını net şekilde ifade et, yanlış anlaşılmaları çözebilirsin.",
            "Yeni tanışmalara kalbini aç, önemli bir bağ güçlenebilir.",
        ],
        "finans": [
            "Bütçe planını güncelle, beklenmedik bir fırsat ortaya çıkabilir.",
            "Yatırım kararlarını iki aşamalı doğrulamayla ilerlet.",
        ],
        "kişisel gelişim": [
            "Meditasyon veya nefes çalışmalarıyla zihinsel berraklık kazan.",
            "Kısa bir eğitim programı vizyonunu tazeleyecek.",
        ],
        "sağlık": [
            "Beslenme düzenine dikkat ederek enerjini dengede tut.",
            "Uyku rutini ve hafif egzersizlerle bedenini destekle.",
        ],
    }
    bucket = suggestions.get(theme, ["Kendine karşı nazik ol, sezgilerini dinle."])
    return random.choice(bucket)
