from __future__ import annotations

import random
from dataclasses import dataclass
from typing import Optional

try:
    from llama_cpp import Llama  # type: ignore
except ImportError:  # pragma: no cover - optional dependency
    Llama = None  # type: ignore

from ..config import Settings, get_settings


@dataclass
class AIResult:
    text: str


class AstroAIClient:
    def __init__(self, settings: Optional[Settings] = None) -> None:
        self.settings = settings or get_settings()
        self._llm: Optional[Llama] = None  # type: ignore[assignment]
        if self.settings.llm_model_path and Llama is None:
            raise ImportError(
                "llama-cpp-python is not installed but APP_LLM_MODEL_PATH is set."
            )

    def _ensure_model(self) -> Optional[Llama]:  # type: ignore[valid-type]
        if self._llm is not None:
            return self._llm
        if not self.settings.llm_model_path:
            return None
        self._llm = Llama(  # type: ignore[call-arg]
            model_path=self.settings.llm_model_path,
            n_ctx=self.settings.llm_context_window,
            n_threads=self.settings.llm_threads,
            n_gpu_layers=self.settings.llm_gpu_layers,
            verbose=False,
        )
        return self._llm

    def generate(self, prompt: str, max_tokens: Optional[int] = None) -> AIResult:
        model = self._ensure_model()
        if model is None:
            if not self.settings.allow_mock_generation:
                raise RuntimeError(
                    "No LLM model configured and mock generation disabled."
                )
            return AIResult(text=self._mock_generate(prompt))

        completion = model.create_completion(  # type: ignore[call-arg]
            prompt=prompt,
            max_tokens=max_tokens or self.settings.llm_max_tokens,
            temperature=self.settings.llm_temperature,
            top_p=self.settings.llm_top_p,
        )
        text = completion["choices"][0]["text"].strip()
        return AIResult(text=text)

    @staticmethod
    def _mock_generate(prompt: str) -> str:
        random.seed(hash(prompt))
        sample_strengths = [
            "Sezgisel liderlik",
            "Yaratıcı problem çözme",
            "Derin empati",
            "Detaylara hakimiyet",
            "Analitik bakış açısı",
        ]
        sample_weaknesses = [
            "Aşırı düşünüp kararsız kalma",
            "Zaman zaman duygularını geri plana atma",
            "Mükemmeliyetçilik nedeniyle gecikme",
        ]
        sample_advice = [
            "Her hafta düzenli nefes egzersizleri planla.",
            "Fikirlerini küçük notlarla görünür hale getir.",
            "Kendine kısa vadeli ulaşılabilir hedefler belirle.",
            "Zor kararları paylaşacağın güvenilir bir çevre oluştur.",
        ]
        strengths = random.sample(sample_strengths, 3)
        weaknesses = random.sample(sample_weaknesses, 2)
        advice = random.sample(sample_advice, 2)
        return (
            "Özet: İçsel potansiyelini dönüştürmeye hazır, sezgisel bir kişilik.\n\n"
            + "Güçlü Yönler:\n- "
            + "\n- ".join(strengths)
            + "\n\nZayıf Yönler:\n- "
            + "\n- ".join(weaknesses)
            + "\n\nYaşam Tavsiyeleri:\n- "
            + "\n- ".join(advice)
        )


def get_ai_client() -> AstroAIClient:
    return AstroAIClient()
