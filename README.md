# Astrology Analiz — Ücretsiz Android & Backend

Bu repo iki ana bileşenden oluşur:

- `android/`: Jetpack Compose ile yazılmış Android uygulaması. Ücretsiz mock abonelik ve
  AdMob entegrasyonu içerir; premium akış DataStore ile simüle edilir.
- `server/`: FastAPI tabanlı backend. Ücretli API anahtarları gerektirmez; yerel
  açık kaynak LLM (ör. `llama-cpp-python`) veya otomatik mock metinler ile çalışır.

## Hızlı Başlangıç

1. Backend için [server/README.md](server/README.md) dosyasını takip et.
2. Android tarafında `android/` dizinini Android Studio ile açabilir veya yerel
   Gradle kurulumunla `gradle assembleDebug` komutunu çalıştırabilirsin.
3. Emülatörde backend URL’sini `BuildConfig.BASE_URL` (varsayılan `https://yourdomain.com`)
   değerini düzenleyerek özelleştir.

## Ücretsiz Kalma Stratejisi

- Backend varsayılan olarak LLM modeli olmadan deterministik cevaplar üretir.
- Premium abonelik akışı test amaçlıdır; gerçek Google Play Billing entegrasyonu
  eklenebilir ancak zorunlu değildir.
- AdMob kimlikleri placeholder olarak bırakıldı. Gerçek yayın öncesi kendi ID’lerinle
  güncelle.