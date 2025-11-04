from functools import lru_cache
from pathlib import Path
from typing import Optional

from pydantic import BaseModel, Field


class Settings(BaseModel):
    app_name: str = Field(default="Astrology Analyze Backend")
    env: str = Field(default="development")
    llm_model_path: Optional[str] = Field(
        default=None, description="Local path to GGUF model file for llama.cpp"
    )
    llm_context_window: int = Field(default=2048)
    llm_gpu_layers: int = Field(default=0)
    llm_threads: int = Field(default=4)
    llm_temperature: float = Field(default=0.8)
    llm_top_p: float = Field(default=0.9)
    llm_max_tokens: int = Field(default=512)
    allow_mock_generation: bool = Field(default=True)

    class Config:
        env_file = ".env"
        env_prefix = "APP_"


@lru_cache
def get_settings() -> Settings:
    settings = Settings()  # type: ignore[arg-type]
    if settings.llm_model_path:
        path = Path(settings.llm_model_path)
        if not path.exists():
            raise FileNotFoundError(
                f"Configured LLM model path does not exist: {settings.llm_model_path}"
            )
    return settings
