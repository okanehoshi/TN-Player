# TN Player

TN Player adalah pemutar video Android yang mengutamakan aksesibilitas bagi pengguna tunanetra dan pengguna TalkBack.

## Fondasi saat ini

- Pemutaran video lokal melalui Android Storage Access Framework.
- Dukungan format yang dapat diputar oleh Media3, termasuk MP4 dan MKV yang kompatibel.
- Antarmuka gelap dengan navigasi dan status yang diumumkan kepada TalkBack.
- GitHub Actions untuk membangun APK debug dan menyimpan APK sebagai artifact.

## Rencana pengembangan

- Ekstraksi teks subtitle hardsub menggunakan OCR yang berjalan sepenuhnya offline.
- Penyimpanan hasil OCR sebagai subtitle digital yang dapat dibaca TalkBack.
- Sinkronisasi subtitle digital dengan waktu pemutaran video.

OCR hardsub dan sinkronisasi belum diimplementasikan pada fondasi awal ini.

## Build

GitHub Actions menjalankan `gradle assembleDebug` pada setiap push ke branch `main`. APK tersedia pada artifact bernama `TN-Player-debug` jika build berhasil.
