# StudMate — Aplikasi Belajar

Aplikasi Android (Kotlin, Jetpack Compose) untuk mencari dan mengelola kelas pendampingan mata kuliah.
Data disimpan di **PostgreSQL** lewat backend **NestJS**. Room di aplikasi hanya dipakai sebagai cache.

## Struktur folder

```
StudMate/
├── backend/     NestJS + Prisma + PostgreSQL (API mobile ada di src/mobile)
├── mobile/      Aplikasi Android: buka folder ini di Android Studio
├── docs/        Dokumentasi fitur dan panduan
├── CHANGELOG_FIXES.md
└── README.md
```

## Menjalankan (pengembangan)

1. **Database**: `cd backend && docker compose up -d`. Perintah ini menjalankan Postgres 16 di port 5435
   (container `studmate-postgres`, volume `studmate-pgdata`).
2. **Backend** (di folder `backend/`):
   ```bash
   npm install
   npx prisma migrate deploy
   npm run prisma:seed:studmate   # akun demo, kata sandi: studmate123
   npm run build && npm start     # http://localhost:4000/api
   ```
3. **Aplikasi**: buka folder `mobile/` di Android Studio lalu Run
   (atau `cd mobile && ./gradlew installDebug`). Emulator memakai `http://10.0.2.2:4000/api/`.
   Untuk HP fisik, isi `API_BASE_URL=http://<IP-laptop>:4000/api/` di `mobile/local.properties`.
   Login Google butuh `GOOGLE_WEB_CLIENT_ID` (sama dengan `GOOGLE_CLIENT_ID` di backend).

Pembayaran escrow, pencairan dana, dan unggah KTM masih **simulasi**.
