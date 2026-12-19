# KK Fishing - Android

Aplikasi Android untuk manajemen kolam ikan dan pemesanan kantin.

## Tech Stack

- Kotlin
- Jetpack Compose + Material 3
- MVVM
- Navigation Compose
- StateFlow / Coroutines
- Retrofit + OkHttp + Gson
- DataStore (token)

## Setup

```powershell
# Buka folder project
cd "D:/COOLYEAh/SEMESTER 5/PAM/KK-Fishing-Android"

# Build
./gradlew build

# Run di emulator
./gradlew installDebug
```

## Alur Aplikasi

1. Splash (1.5 detik) → Login
2. Login → Home
3. Home → Canteen (lihat menu, tambah ke keranjang)
4. Canteen → Keranjang → Buat Pesanan (link ke booking + kolam)
5. Pesanan → Kasir (update status)
6. Logout → Login

## Status Per Hari

| Hari | Fitur | Status |
|---|---|---|
| 1 | Init, repo, skeleton, README, docs/analisis | ✅ |
| 2 | Compose + Theme + icons-extended | ✅ |
| 3 | Navigation Compose (Splash → Login ⇄ Register → Home → Logout) | ✅ |
| 4 | UI Login (form + validasi) | ✅ |
| 5 | UI Register (form + validasi) | ✅ |
| 6 | (Backend) Setup database PostgreSQL + Sequelize + User model | ✅ |
| 7 | (Backend) Register/login API + refresh token | ✅ |
| 8 | (Backend) JWT middleware + admin routes | ✅ |
| 9 | (Backend) Profile + Kolam CRUDS | ✅ |
| 10 | (Backend) Booking API | ✅ |
| 11 | Canteen (Kategori + Produk + Keranjang) backend + Android | ✅ |
| 12 | Integrated orders (pesanan from cart) + cashier screen | ✅ |
| 13 | Transaksi + hasil pancing (backend + Android) | ✅ |
| 14 | Testing + README + final audit | ✅ |
| 15 | Navigation routes transaksi + hasil pancing (Android) | ✅ |
| 16 | Final docs + UI polish | ✅ |
| 17 | Final audit + submission | ✅ |
| 18 | Auth connect ke backend (Retrofit + DataStore + ViewModel) + fix ResponseData | ✅ |
| 19 | Canteen + Keranjang screens + wire semua navigation | ✅ |
| 20 | Testing backend (auth validation) + README final | ✅ |

> Catatan: backend test lolos (6/6). Android belum bisa di-build di environment ini (tidak ada JDK), jadi build final verifikasi di Android Studio.

## Alur Navigasi

```
Splash (1.5s) → Login ⇄ Register
Login → Home → Canteen → Keranjang → Pesanan → Kasir → Logout → Login
```

## Dependency

Lihat `gradle/libs.versions.toml`.

## Catatan

- Remote URL: `https://github.com/STARZYYY12/0012_KK-Fishingg.git`
- Emulator: Pixel 6 API 37
- Backend: `http://10.0.2.2:3000`
