# 0045_CaboxBooking

Aplikasi mobile **Cabox Booking** — reservasi dan manajemen layanan photobox berbasis Android.
Dibangun 100% menggunakan **Kotlin + Jetpack Compose** dengan arsitektur **MVVM**, **Navigation Compose**, dan integrasi REST API backend (`0045_API_CaboxBooking`).

> Identitas mahasiswa: Gandhi Muhammad Bagas Saputra (20240140045) — Mata Kuliah Pengembangan Aplikasi Mobile (PAM) 2026.

## Tech Stack
- **UI**: Kotlin, Jetpack Compose, Material Design 3
- **Navigasi**: Navigation Compose (role-based UI untuk `Customer` dan `Admin`)
- **State Management**: MVVM (`ViewModel`, `StateFlow`, Kotlin Coroutines)
- **Networking**: Retrofit 2, OkHttp 4 (JWT interceptor & refresh token otomatis)
- **Penyimpanan Lokal**: DataStore Preferences (sesi token JWT) & internal storage `filesDir/bukti_bayar` (salinan bukti pembayaran). **Tanpa Room/SQLite.**
- **Media**: Coil & Android Photo Picker (`PickVisualMedia`)

## Konfigurasi & Menjalankan
1. Pastikan **backend** `0045_API_CaboxBooking` dan MySQL XAMPP sudah berjalan.
2. Sesuaikan `BASE_URL` di `app/build.gradle.kts`:
   - Emulator Android: `"http://10.0.2.2:3000/"`
   - HP asli (satu jaringan Wi-Fi): `"http://<IP-LAPTOP>:3000/"`
3. Buka folder ini di **Android Studio**, tunggu Gradle Sync, lalu tekan **Run**.

## Struktur Arsitektur (MVVM)
```
app/src/main/java/com/example/booking/
├── data/
│   ├── local/       # TokenStore (DataStore Preferences)
│   ├── model/       # DTO request & response API
│   ├── remote/      # ApiService, ApiClient (JWT + Refresh), ApiResult
│   └── repository/  # Auth, User, Paket, Jadwal, Booking, Pembayaran
├── di/              # AppContainer
├── ui/
│   ├── admin/       # Kelola Booking, Pengguna, Paket, Jadwal, Verifikasi Bayar
│   ├── auth/        # Login, Register, AuthViewModel
│   ├── booking/     # Form, Riwayat, Detail Booking
│   ├── components/  # Komponen UI reusable & Dialog konfirmasi
│   ├── navigation/  # CaboxNavGraph & Floating Pill Bottom Bar
│   ├── paket/       # Katalog & Detail Paket
│   ├── pembayaran/  # Upload Bukti Bayar & Riwayat Pembayaran
│   ├── profile/     # Lihat & ubah nama profil, Logout
│   └── theme/       # Warna brand Cabox (#EC7488 Coral, #F8F5F2 Cream), Shapes, Type
└── util/            # Formatters (Rupiah, tanggal WIB) & FileUtils (validasi 2MB, salinan lokal)
```

## Status Progres Fitur
- [x] Setup project Android Studio, dependency, dan tema Cabox minimalis
- [x] Model data DTO, utilitas format Rupiah/WIB, dan FileUtils
- [x] DataStore sesi JWT, Retrofit, interceptor Bearer, dan refresh token otomatis
- [x] Autentikasi (Login, Register, Logout) & validasi form
- [x] Navigasi role-based (Customer & Admin) dengan floating pill bottom bar
- [x] Profil pengguna (lihat, ubah nama, logout dengan konfirmasi)
- [x] Katalog Paket & Detail Paket (pencarian, foto Coil)
- [x] Form Booking (pilih paket, tanggal, slot tersedia, anti double booking 409)
- [x] Riwayat Booking, Detail Booking, dan Pembatalan (dialog konfirmasi)
- [x] Pembayaran (metode, nominal terkunci, upload JPG/PNG ≤ 2 MB, salinan lokal)
- [x] Riwayat Pembayaran (baca salinan lokal dulu, fallback ke server)
- [x] Admin: Kelola Booking (cari kode/nama, filter, tandai Selesai/Batal/Hapus)
- [x] Admin: Kelola Pengguna (CRUDS)
- [x] Admin: Kelola Paket (CRUDS + upload foto)
- [x] Admin: Kelola Jadwal/Slot (CRUDS + filter tanggal & lokasi)
- [x] Admin: Verifikasi Pembayaran (Lunas / Ditolak wajib alasan / Hapus Ditolak)
- [ ] Uji end-to-end di emulator & persiapan presentasi/wawancara

## Log Progres Mingguan
- **Minggu 1 (22–26 Des 2026)**: Backend `0045_API_CaboxBooking` selesai (5 tabel MySQL, JWT, RBAC, CRUDS, transaksi booking, upload multer). Inisialisasi project Android, tema coral-cream, Retrofit + refresh token, Login, Register, navigasi awal.
- **Minggu 2 (27 Des 2026)**: Menyelesaikan seluruh repository, FileUtils, layar Customer (Profil, Paket, Booking, Pembayaran + salinan lokal), seluruh layar Admin (CRUDS & verifikasi), dan README.
