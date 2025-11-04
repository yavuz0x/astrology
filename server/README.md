# Astrology Analyze Backend (Free LLM)

Bu backend FastAPI tabanlıdır ve tamamen ücretsiz kalmak isteyen senaryolar için
tasarlanmıştır. Varsayılan olarak `llama-cpp-python` aracılığıyla yerel bir açık
kaynak modeli (ör. `phi-3-mini-4k-instruct` veya `aya-23-8b`) kullanır. Eğer
henüz bir model indirmediysen, sistem deterministik "mock" yanıtlarla çalışmaya
devam eder; böylece mobil uygulama geliştirme sürecinde hiçbir ücretli API'ye
ihtiyaç duyulmaz.

## Özellikler

- `/api/analyze/name` — İsim analizi metni üretir.
- `/api/analyze/birthdate` — Numerolojik kısa özet ve öne çıkan özellikleri
  döner.
- `/api/analyze/birthdate/premium` — Ayrıntılı rapor ve en az üç transit
  aralığı üretir.
- Tüm uçlar Türkçe içerik üretir.
- `APP_ALLOW_MOCK_GENERATION=true` ise model dosyası olmadan da tahmini içerik
  üretir (ücretsiz prototipleme için ideal).

## Kurulum

```bash
cd server
python -m venv .venv
source .venv/bin/activate
pip install -r requirements.txt
cp .env.example .env
```

### Ücretsiz LLM indirme

1. Bir açık kaynak model seç (ör. [microsoft/Phi-3-mini-4k-instruct-gguf](https://huggingface.co/microsoft/Phi-3-mini-4k-instruct-gguf)).
2. İndirilecek dosyayı seç: `phi-3-mini-4k-instruct-q4.gguf` CPU üzerinde
   çalıştırmak için uygundur.
3. Dosyayı sunucunda bir klasöre koy ve `.env` içinde `APP_LLM_MODEL_PATH`
   değerini bu dosyaya göre güncelle.

Model dosyası bulunmazsa backend otomatik olarak mock metinler üretir; böylece
geliştirme aşamasında hiçbir maliyet oluşmaz.

## Çalıştırma

```bash
uvicorn app.main:app --reload --host 0.0.0.0 --port 8000
```

Mobil uygulama emülatöründen erişmek için `http://10.0.2.2:8000` adresini
kullanabilirsin.

## Docker (isteğe bağlı)

Yakında eklenecek. Docker imajı da yalnızca ücretsiz açık kaynak modeller
kullanacak şekilde yapılandırılacaktır.
