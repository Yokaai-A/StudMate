# CHANGELOG_FIXES — StudMate

Terbaru di atas. Tulis entri hanya setelah fix terverifikasi.

> 2026-11-28: struktur dipisah. Path `app/...` di entri lama sekarang berada di `frontend/app/...`, dan `nexiera-backend/` sekarang `backend/`.
> Compose kini memakai `name: studmate` dan volume tetap `studmate-pgdata`, jadi mengganti nama folder backend tidak lagi membuat database baru yang kosong.

### Fix #5 — "Tidak dapat terhubung ke server" lagi setelah install ulang: Fix #4 belum lengkap (izin runtime tak pernah diminta)
| | |
|---|---|
| Tanggal | 2026-11-29 |
| File | `mobile/app/.../MainActivity.kt`, `util/LocalNetworkAccess.kt` (baru), `data/remote/ApiClient.kt` |
| Masalah | Login dengan akun demo menampilkan "Tidak dapat terhubung ke server StudMate". Log: `SocketTimeoutException: failed to connect to /10.0.2.2 (port 4000) after 10000ms`. Database, backend, dan emulator semuanya hidup. |
| Akar | Regresi dari **Fix #4**. `ACCESS_LOCAL_NETWORK` adalah *runtime permission* (grup Nearby devices), jadi deklarasi di manifest saja tidak cukup. Fix #4 "terverifikasi" karena izinnya diberikan manual lewat `adb pm grant`, dan pemberian itu hilang saat Android Studio menginstall ulang aplikasi (`granted=false`). |
| Fix | `MainActivity` meminta izin saat dibuka bila Android 17+ dan `API_BASE_URL` alamat lokal/privat. Setelah izin diberikan, aplikasi langsung sync ulang. Bila izin ditolak, `apiCall` menampilkan arahan untuk membuka Setelan, bukan "periksa koneksi internet". |
| Verifikasi | Emulator API 37, izin dicabut dulu (`pm revoke` + hapus flag): dialog izin muncul otomatis, ketuk Allow → `granted=true` → akun demo Raka: `POST /mobile/auth/login` 200 (1020 ms), `GET /mobile/sync` 200 (167 ms, 54 KB), Beranda tampil "Hai, Raka". |
| Pelajaran | Jangan memverifikasi fix izin dengan `adb pm grant`: itu melewati alur yang dialami pengguna. Uji dari install bersih. |
| Log Keyword | Tidak dapat terhubung ke server, SocketTimeoutException, ACCESS_LOCAL_NETWORK, runtime permission, LocalNetworkAccess |
| Deploy | Belum di-commit |

### Fix #4 — Aplikasi tidak bisa menghubungi backend lokal di Android 17: koneksi timeout
| | |
|---|---|
| Tanggal | 2026-11-28 |
| File | `app/src/main/AndroidManifest.xml` |
| Masalah | Login dari aplikasi timeout ke `http://10.0.2.2:4000` (`SocketTimeoutException after 10000ms`), padahal `nc -z 10.0.2.2 4000` dari `adb shell` berhasil dan curl dari host → 200. |
| Akar | Android 17 (API 37) memblokir akses aplikasi ke alamat jaringan lokal/privat tanpa izin `ACCESS_LOCAL_NETWORK`. Proses shell tidak terkena aturan ini. |
| Fix | Tambah `<uses-permission android:name="android.permission.ACCESS_LOCAL_NETWORK" />`. |
| Verifikasi | Emulator API 37: sebelum = 2/2 login timeout; sesudah = `POST /mobile/auth/login` 200 (983 ms) lalu `GET /mobile/sync` 200 (419 ms, 52 KB). |
| Pelajaran | Kalau `adb shell` bisa konek tetapi aplikasi tidak, curigai izin per-UID (local network / cleartext), bukan firewall. |
| Log Keyword | SocketTimeoutException, 10.0.2.2, ACCESS_LOCAL_NETWORK, studmate-backend-redesign |
| Deploy | Belum di-commit |

### Fix #3 — Presensi: sesi yang dipilih tutor kembali ke sesi pertama setelah tiap check-in
| | |
|---|---|
| Tanggal | 2026-11-28 |
| File | `ui/screens/AttendanceScannerScreen.kt` |
| Masalah | Pilihan sesi di-reset setiap kali data sesi dimuat ulang. |
| Akar | `remember(sessions) { mutableStateOf(sessions.first().id) }` dibuat ulang setiap `sessions` berubah, dan sekarang data berubah setelah setiap sync. |
| Fix | `rememberSaveable` + `LaunchedEffect` yang hanya mengisi default (sesi belum selesai berikutnya) bila pilihan kosong atau tidak valid. |
| Verifikasi | Build & kompilasi OK; dari pembacaan kode, pilihan bertahan setelah sync. Uji klik check-in di emulator: PENDING. |
| Pelajaran | State UI jangan di-key ke data yang di-refresh dari server. |
| Log Keyword | selectedSessionId, remember(sessions) |
| Deploy | Belum di-commit |

### Fix #2 — Edit kelas menghapus benefit, tag, dan cover
| | |
|---|---|
| Tanggal | 2026-11-28 |
| File | `ui/viewmodel/ClassBuilderViewModel.kt` |
| Masalah | Menyimpan kelas hasil edit mengosongkan `benefits`, `tags`, dan `coverUri`. |
| Akar | `BuilderUiState` tidak punya field tersebut, sehingga `ClassEntity` baru selalu dibuat dengan list kosong. |
| Fix | Tambah field ke state, muat dari kelas yang diedit, dan kirim saat disimpan. Ada juga editor benefit di langkah Format. |
| Verifikasi | Kompilasi OK. Endpoint `PUT /api/mobile/organizer/classes` menyimpan `benefits`/`facilities` (smoke test backend 40/40). Uji edit di emulator: PENDING. |
| Pelajaran | Form edit harus memuat semua kolom entity, termasuk yang tidak tampil. |
| Log Keyword | ClassBuilderViewModel, benefits kosong |
| Deploy | Belum di-commit |

### Fix #1 — Filter "Hari Ini"/tanggal di Beranda tidak berpengaruh
| | |
|---|---|
| Tanggal | 2026-11-28 |
| File | `ui/viewmodel/DiscoverViewModel.kt` |
| Masalah | Chip tanggal mengubah `FilterState.dateFrom/dateTo`, tetapi daftar kelas tidak berubah. |
| Akar | `filteredClasses` tidak pernah memeriksa `dateFrom`/`dateTo`. |
| Fix | Kelas yang sudah berakhir sebelum `dateFrom` atau baru mulai setelah `dateTo` disaring. Chip diganti menjadi "Minggu ini". |
| Verifikasi | Kompilasi OK; uji di emulator: PENDING. |
| Pelajaran | — |
| Log Keyword | dateFrom, Hari Ini, Minggu ini |
| Deploy | Belum di-commit |
