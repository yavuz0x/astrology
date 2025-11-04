from datetime import datetime
from typing import List


def build_name_prompt(fullname: str, locale: str = "tr") -> str:
    return (
        "Kullanıcı adı-soyadı: {fullname}. Türkçe olarak, profesyonel ve etkileyici bir üslupla şunları üret:\n"
        "2 cümlelik vurucu özet,\n"
        "İlk 3 kişilik gücü (her biri 1-2 cümle),\n"
        "2 zayıf yön (1 cümle),\n"
        "2 yaşam tavsiyesi (uygulanabilir, 1 cümle). Ton: psikolojik, çarpıcı, akılda kalıcı. Maks 350 token."
    ).format(fullname=fullname.strip())


def build_birthdate_prompt(birthdate: str) -> str:
    return (
        "Kullanıcı doğum tarihi: {birthdate}. Türkçe, profesyonel astro-numerolojik üslup."
        " Kısa numerolojik profil, kişilik etkileri ve bugün itibarıyla önümüzdeki döneme dair"
        " 1-2 genel transit uyarısı ver. Madde madde yaz. Maks 350 token."
    ).format(birthdate=birthdate)


def build_birthdate_premium_prompt(birthdate: str, range_: str) -> str:
    now = datetime.utcnow().strftime("%Y-%m-%d")
    return (
        "Kullanıcı doğum tarihi: {birthdate}. Türkçe, profesyonel astro-numerolojik üslup."
        " Kullanıcının temel numerolojik profili, kişilik etkileri, ve önümüzdeki 12 ay için"
        " tarih-temalı transit tahminleri üret. Her transit için: tarih aralığı, hangi yaşantı"
        " alanında etki (aşk/kariyer/sağlık/para/kişisel gelişim), kısa eylem önerisi."
        " Sonuçları net, madde madde ver. Maks 900 token. Bugünün tarihi: {today}."
        " Rapor aralığı: {range_}."
    ).format(birthdate=birthdate, today=now, range_=range_)


def default_highlights() -> List[str]:
    return [
        "Sorumluluk bilinci yüksek ve çevresine güven aşılıyor.",
        "Yeni fikirlere açık, yaratıcı çözümler üretebiliyor.",
        "İnisiyatif almaktan çekinmiyor, liderlik potansiyeli yüksek.",
    ]
