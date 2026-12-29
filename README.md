# KK Fishing - Android

Aplikasi Android untuk manajemen kolam ikan dan pemesanan kantin.

## Tech Stack

- Kotlin
- Jetpack Compose + Material 3
- MVVM (ViewModel + StateFlow)
- Navigation Compose
- StateFlow / Coroutines
- Retrofit + OkHttp + Gson
- DataStore (token)

## Arsitektur (WAJIB MVVM)

```
Compose Screen  ->  ViewModel (StateFlow<UiState>)  ->  Repository  ->  Retrofit/API
```

- Layar (Compose) **tidak pernah** memanggil Repository/Retrofit langsung; hanya memanggil ViewModel.
- Semua layar memakai `UiState`: `Loading`, `Success(data)`, `Empty`, `Error(pesan)` (lihat `ui/UiState.kt`).
- Dependency dibuat di satu tempat: `core/ServiceLocator.kt`.
- Error jaringan (`IOException`, timeout, `UnknownHostException`, HTTP error) ditangkap ViewModel dan
  diubah menjadi `UiState.Error` lewat `Throwable.pesanRamah()` — aplikasi tidak crash.

| Layar | ViewModel | State |
|---|---|---|
| Splash | `SplashViewModel` | StateFlow tujuan (HOME/LOGIN) |
| Login | `AuthViewModel` | `AuthUiState` (loading/user/error) |
| Register | `AuthViewModel` | `AuthUiState` |
| Home | `HomeViewModel` | StateFlow user + logout |
| Booking | `BookingViewModel` | `UiState<BookingUi>` |
| Kelola Kolam | `KolamViewModel` | `UiState<List<Kolam>>` |
| Canteen | `CanteenViewModel` | `UiState<CanteenUi>` |
| Keranjang | `KeranjangViewModel` | `UiState<KeranjangUi>` |
| Pesanan | `OrderViewModel` | `UiState<List<Pesanan>>` |
| Kasir | `CashierViewModel` | `UiState<List<Pesanan>>` + pesan |
| Transaksi | `TransaksiViewModel` | `UiState<List<Transaksi>>` + filter |
| Akun Staf | `StafViewModel` | `UiState<List<StafAkun>>` + filter |
| Profil | `ProfilViewModel` | `UiState<User>` + pesan |
| Kelola Produk | `ProdukViewModel` | `UiState<ProdukUi>` + pesan |
| Dashboard & Laporan | `DashboardViewModel` | `UiState<DashboardUi>` + filter tanggal/metode |

## Setup

```powershell
cd "D:/COOLYEAh/SEMESTER 5/PAM/KK-Fishing-Android"

# Build
./gradlew build

# Run di emulator
./gradlew installDebug
```

## Alur Aplikasi

1. Splash (memulihkan sesi dari DataStore) → Home bila token masih valid, selain itu Login
2. Login → Home (menu berbeda per role: Customer / Kasir / Admin)
3. Customer: Booking Kolam → Canteen → Keranjang → Buat Pesanan → Pesanan Saya
4. Admin: setujui booking, kelola kolam + tarif, catat transaksi, kelola akun staf
5. Kasir: Pesanan Masuk (proses status, batalkan sebelum DIPROSES)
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
| 21 | MVVM penuh: ViewModel + StateFlow semua layar, sesi & refresh token otomatis, network security config | ✅ (belum di-build di sini) |
| 22 | Layar booking (customer buat, admin setujui), kelola kolam + tarif, kasir batal pesanan, akun staf | ✅ (belum di-build di sini) |
| 23 | Fase 3: Dashboard & laporan pendapatan (admin) — kartu ringkasan, filter tanggal/metode, grafik batang per hari/bulan, rincian transaksi LUNAS | ✅ (belum di-build di sini) |
| 24 | Fase 4: layar Profil (semua role), Kelola Produk + foto (Photo Picker), unggah bukti bayar transaksi TRANSFER, dialog konfirmasi nonaktifkan staf | BELUM DIBUILD (kode selesai, verifikasi statis saja) |
| 25 | Polish input & navigasi: semua tanggal/jam pakai DatePicker/TimePicker (booking, dashboard, transaksi), ikon profil di kanan atas, snackbar konfirmasi tambah ke keranjang + jumlah item | BELUM DIBUILD (verifikasi statis) |
| 26 | Fix booking customer (daftar kolam selalu tampil) + admin kelola detail kolam: jenis pemancingan, jumlah lapak, harga/jam, durasi per sesi (jam selesai otomatis) | BELUM DIBUILD (verifikasi statis) |
| 27 | Jadwal sesi mancing dari admin (SESI: Sesi 1 14:00–17:00, Sesi 2 20:00–23:00) + kolam KILOAN buka terus (bayar per kg) | BELUM DIBUILD (verifikasi statis) |
| 28 | Jam operasional KILOAN (jam buka/tutup) + kuota sesi + booking memakai endpoint ketersediaan (sisa kuota, sesi penuh/lewat dinonaktifkan), jam kedatangan kiloan opsional | BELUM DIBUILD (verifikasi statis) |
| 29 | Data usaha final: harga SESI per sesi (Rp100.000) vs KILOAN per kg (Rp35.000), format rupiah Indonesia di semua layar, dialog Booking Baru final (sesi + sisa kuota, ringkasan harga) | BELUM DIBUILD (verifikasi statis) |
| 30 | Fase 5: logout mencabut refresh token di server (`POST /api/auth/logout`) + checklist uji menyeluruh | BELUM DIBUILD (verifikasi statis) |
| 31 | Review Fase 5: input **berat (kg)** pada form transaksi admin untuk booking kiloan, kolom **pencarian booking** (kode/kolam/customer), input **nomor lapak** saat buat pesanan, tampilan nama kolam & customer di daftar booking | BELUM DIBUILD (verifikasi statis) |
| 32 | Tema warna mengikuti referensi desain pemilik: netral terang (putih/slate) + aksen **teal #0D9488**, kartu rounded 16dp; menu & judul **"Kantin"** (sebelumnya "Canteen") | BELUM DIBUILD (verifikasi statis) |
| 33 | Beranda bergaya kartu per role: customer (booking aktif + badge status, daftar kolam, aksi cepat), admin (statistik dashboard + menu cepat), kasir (pesanan menunggu/berjalan) + **bottom navigation**; komponen `StatusBadge`, tanggal "Sel, 29 Des 2026"; server mengirim `sesiNama` pada daftar booking | BELUM DIBUILD (verifikasi statis) |
| 34 | **RBAC versi 3**: KASIR kelola booking (setujui/mulai/selesai + dialog terima pembayaran TUNAI/TRANSFER/bayar nanti, berat kg untuk KILOAN), Transaksi kasir (tandai lunas + metode, bukti hanya TRANSFER); ADMIN Dashboard bergrafik batang **Compose Canvas** 7/30 hari + kartu pendapatan/jumlah booking/pesanan, menu data master (kolam, sesi, kategori, produk, akun staf), booking & pesanan baca saja, tanpa menu Transaksi; ADMIN tetap 403 di backend untuk aksi kasir | BELUM DIBUILD (verifikasi statis) |

> Backend test lolos (208 tes). **Android belum pernah di-build di environment agen ini (tidak ada JDK/Android SDK)** —
> build & uji di Android Studio wajib dilakukan sebelum demo.

## Cara Menguji Refresh Token (poin 9)

1. **Sesi pulih saat aplikasi dibuka**
   - Login sebagai admin/customer → tutup aplikasi (swipe dari recents) → buka lagi.
   - Splash memanggil `GET /api/profile` dengan token dari DataStore; bila valid langsung masuk Home.
   - Kalau token tidak ada/kedaluwarsa + refresh token mati → otomatis ke Login.

2. **Access token kedaluwarsa → ditukar otomatis (401 + Authenticator)**
   - Di backend `KK-Fishing-Backend/.env` set `JWT_EXPIRES_IN=1m`, lalu restart `npm run dev`.
   - Login di aplikasi, tunggu > 1 menit, buka layar Canteen/Pesanan lalu tekan Refresh.
   - Request pertama gagal 401, OkHttp `Authenticator` memanggil `POST /api/auth/refresh`,
     menyimpan token baru ke DataStore, lalu **mengulang request sekali** → data tetap tampil.

3. **Refresh token gagal → sesi dihapus, kembali ke Login**
   - Login, lalu di DB hapus token-nya: `DELETE FROM refresh_tokens WHERE user_id = <id>;`
     (atau cabut `REFRESH_SECRET` di .env lalu restart backend).
   - Setelah access token kedaluwarsa, buka layar apa pun yang memanggil API.
   - Aplikasi menampilkan Login kembali (event `AuthEvents.sesiBerakhir`) dan token di DataStore dibersihkan.

## Alur Navigasi

```
Splash -> (sesi valid ? Home : Login)
Login ⇄ Register
Home -> Booking | Kolam (admin) | Staf (admin) | Canteen -> Keranjang -> Pesanan
     -> Kasir (kasir/admin) | Transaksi (admin) | Logout -> Login
```

## Dependency

Lihat `gradle/libs.versions.toml`:

- Retrofit 2.11.0 + converter-gson, OkHttp logging 4.12.0, Gson 2.11.0
- DataStore preferences 1.1.1 (token)
- Compose BOM 2024.02.02, Navigation Compose 2.9.0, lifecycle 2.7.0
- **Tema warna** (`ui/theme/Color.kt` + `Theme.kt`): palet referensi desain — latar `#F8FAFC`,
  kartu `#FFFFFF`, garis `#E2E8F0`, teks `#0F172A`/`#64748B`, aksen teal `#0D9488`
  (primaryContainer `#CCFBF1`), aksen hangat `#F59E0B`, hijau status `#22C55E`, merah error `#EF4444`.
  Mode gelap tetap tersedia (slate + teal `#2DD4BF`). Sudut kartu 16dp (`Shapes`).
- **Coil 2.7.0 (`io.coil-kt:coil-compose`)** — ditambahkan di Fase 4, dideklarasikan di
  `gradle/libs.versions.toml` dan `app/build.gradle.kts`. Alasan: satu-satunya cara ringan
  memuat gambar dari URL `/uploads/...` di Compose (`AsyncImage`), sudah termasuk cache,
  tanpa permission tambahan. Tanpa library ini kita harus menulis loader + cache sendiri.

## Cara Uji Manual Format Rupiah & Dialog Booking Final (Hari 29)

1. **Format rupiah** — semua harga tampil `Rp100.000`, `Rp35.000`, `Rp12.500` (titik ribuan,
   tanpa `.0`, tanpa spasi setelah `Rp`). Cek di: Home (pendapatan), Kelola Kolam (tarif),
   Kantin (harga produk), Keranjang, Pesanan, Kasir, Transaksi, dan Laporan.
   Tidak boleh ada lagi teks seperti `Rp 40000.0/jam`.
2. **Daftar kolam di dialog Booking** — hanya dua kolam dari API: **Galatama Lele** dan
   **Ikan Mas Kiloan**. Galatama: "Rp100.000 / sesi · 3 jam per sesi" + "20 lapak".
   Kiloan: "Rp35.000 / kg · buka 08.00 sampai 23.00 · dibayar setelah ditimbang" **tanpa** jumlah lapak.
3. **Galatama + tanggal** — muncul "Sesi 1 (14.00 sampai 17.00) · sisa 20" dan
   "Sesi 2 (20.00 sampai 23.00) · sisa 20". Sesi penuh/sudah lewat tampil non-aktif dengan alasan.
   Teks "Pilih salah satu sesi di atas." hanya muncul bila memang ada sesi.
4. **Ringkasan sebelum Simpan** — SESI: "Total Rp100.000"; KILOAN:
   "Dibayar per kg setelah ditimbang (Rp35.000/kg)". Angka final tetap dari server.
5. **Kiloan** — tanpa pilih sesi; "Jam kedatangan (opsional)" di antara 08.00–23.00.

## Cara Uji Manual Jam Operasional & Kuota (Hari 28)

1. **Form kolam admin**
   - Kelola Kolam & Tarif → "Ubah" kolam **Ikan Mas Kiloan**: pilih sistem `KILOAN` →
     muncul **Jam buka** & **Jam tutup** (TimePicker 24 jam). Kosongkan salah satu → simpan
     ditolak "Jam buka dan jam tutup wajib diisi untuk kolam KILOAN".
   - Pindah ke sistem `SESI` → field jam operasional hilang (jam mengikuti sesi).
   - Label harga ikut berubah: "Harga sewa per jam (Rp)" vs "Harga per kg (Rp)".
2. **Kuota sesi**
   - Pada kolam SESI → "Atur Sesi" → isi **Kuota peserta** (mis. 20) saat tambah/ubah sesi.
   - Daftar sesi menampilkan "Kuota: 20".
3. **Booking SESI (memakai ketersediaan)**
   - Login customer → Booking Kolam → "Booking Baru" → pilih Galatama Lele → pilih tanggal.
   - Muncul chip sesi: "Sesi 1 · 14:00-17:00 · sisa 20".
   - Sesi yang sudah dimulai / penuh tampil non-aktif dengan alasannya
     ("sesi sudah dimulai", "kuota penuh").
   - Pilih sesi → Simpan → jam booking = jam sesi, total dari server (Rp50.000 × 3 jam).
4. **Booking KILOAN**
   - Pilih Ikan Mas Kiloan → teks menunjukkan jam operasional 08:00-23:00 + sisa kuota.
   - "Jam kedatangan (opsional)" boleh dikosongkan (tombol "Kosongkan") → Simpan → booking
     total Rp 0; kalau diisi di luar 08:00–23:00 backend menolak dengan pesan yang jelas.
5. **Setelah jam tutup** — ubah jam perangkat/tes backend setelah 23:00 → booking kiloan
   hari itu ditolak "Kolam sudah tutup untuk hari ini (WIB)".

## Cara Uji Manual Jadwal Sesi & Kolam Kiloan (Hari 27)

Data demo setelah `npm run seed` di backend:
```
KF001 Galatama Lele      SESI   Rp100.000 / sesi  (3 jam per sesi)
      Sesi 1 14.00-17.00 · Sesi 2 20.00-23.00 (kuota 20)
KF003 Ikan Mas Kiloan    KILOAN Rp35.000 / kg    buka 08.00-23.00
```

1. **Admin mengatur jadwal sesi**
   - Home admin → "Kelola Kolam & Tarif" → pada kolam sistem SESI tekan **"Atur Sesi"**.
   - "Tambah" → nama "Sesi 1", jam mulai 14:00, jam selesai 17:00, Aktif → Simpan.
   - Tambah lagi "Sesi 2" 20:00–23:00.
   - Coba tambah sesi 16:00–18:00 → harus ditolak: "jam sesi bertabrakan dengan sesi lain yang aktif".
   - "Nonaktifkan" salah satu sesi → sesi itu tidak bisa dipilih customer.
2. **Customer booking memakai sesi**
   - Login customer → Booking Kolam → "Booking Baru" → pilih "Kolam Galatama Lele".
   - Muncul pilihan **Sesi mancing (jam ditentukan admin)**: "Sesi 1 · 14:00-17:00".
   - Pilih Sesi 1 → teks berubah "Jam booking mengikuti sesi: 14:00 - 17:00" dan tidak ada isian jam manual.
   - Pilih tanggal → Simpan → booking dibuat dengan jam 14:00–17:00 dan total dari server
     **Rp100.000 per sesi** (tidak dikali durasi).
   - Booking kedua di sesi + tanggal yang sama → ditolak "Kamu sudah punya booking di sesi ini…".
3. **Kolam kiloan (buka terus)**
   - Pilih "Kolam Ikan Mas Kiloan" → muncul keterangan "Buka terus · Rp35000/kg" dan hanya isian **Jam datang**.
   - Simpan → booking tanpa biaya sewa (total 0), keterangan "bayar per kg di kasir".
   - Admin: Transaksi → catat transaksi untuk booking itu → boleh bernilai Rp 0.
4. **Ubah sistem kolam**
   - "Ubah" kolam → pilih sistem SESI atau KILOAN → Simpan. Label harga ikut berubah
     ("Harga sewa per jam" vs "Harga per kg"), dan durasi per sesi hanya muncul untuk SESI.

## Cara Uji Manual Booking Customer & Detail Kolam (Hari 26)

1. **Booking sebagai customer (bug lama: kolam tidak muncul)**
   - Login customer (akun yang belum pernah booking) → "Booking Kolam".
   - Daftar booking kosong itu wajar; tombol top bar "Booking Baru" tetap ada.
   - Klik "Booking Baru" → **daftar kolam harus muncul** dengan detail:
     `Jenis pemancingan: Nila · 42 lapak` dan `Rp 10000/jam · 1 jam per sesi`.
   - Pilih kolam → jam selesai otomatis terisi = jam mulai + durasi kolam (mis. pilih KF001
     durasi 1 jam, jam mulai 08:00 → jam selesai 09:00). Bisa diubah manual lewat dialog jam.
   - Isi tanggal (kalender) → "Simpan" → muncul notifikasi total harga dari server.
2. **Detail kolam sebagai admin**
   - Login admin → "Kelola Kolam & Tarif" → "Ubah" pada kolam.
   - Ubah: Jenis pemancingan (chip Nila/Lele/Mas/Patin atau ketik sendiri), Jumlah lapak,
     Harga sewa per jam, Durasi per sesi (chip 1-4 jam atau ketik 1-24), Status.
   - Simpan → daftar menampilkan "Tarif: Rp …/jam · N jam per sesi" dan "Jumlah lapak: N lapak".
   - Uji validasi: durasi 0 atau 25 → pesan "Durasi per sesi harus 1-24 jam"; harga 0 →
     "Tarif per jam wajib lebih dari 0".
3. **Efek ke customer**: setelah admin mengubah durasi kolam jadi 2 jam, form booking customer
   otomatis mengisi jam selesai = jam mulai + 2 jam saat kolam itu dipilih.

## Cara Uji Manual Polish Input & Navigasi (Hari 25)

Semua tanggal/jam sekarang dipilih lewat dialog, tidak diketik manual:

1. **Booking (customer)** — Home → "Booking Kolam" → "Booking Baru":
   - Tanggal sudah terisi hari ini; klik ikon kalender → pilih tanggal lain → ikon "Pilih".
   - "Jam mulai"/"Jam selesai" → dialog jam 24 jam → pilih jam. Format yang terkirim tetap `HH:mm`.
2. **Dashboard (admin)** — "Dari"/"Sampai" pakai kalender, klik "Terapkan".
3. **Transaksi (admin)** — "Dari"/"Sampai" juga kalender.
4. **Ikon profil** — di Home, pojok kanan atas ada ikon orang; ketuk → layar Profil Saya.
   Menu "Profil Saya" di daftar menu sudah dihapus (hanya lewat ikon).
5. **Canteen** — ketuk "+ Tambah" pada produk:
   - Muncul snackbar di bawah: "Nasi Goreng berhasil ditambahkan ke keranjang".
   - Label tombol kanan atas berubah jadi "Keranjang (1)", "Keranjang (2)", dst.
   - Produk stok 0 → tombol "Habis" dan tidak bisa ditekan.

## Checklist Uji Manual Fase 5 lanjutan (wajib di Android Studio)

Status: **BELUM DIBUILD** — verifikasi statis saja.

1. **Transaksi kiloan (admin)** — Transaksi → "Catat Transaksi" → pilih BOOKING → isi ID booking kolam kiloan
   (Ikan Mas Kiloan) → isi **Berat (kg)**, mis. `2` → Simpan. Pesan harus menampilkan
   "Transaksi TRXxxx tercatat (Rp70.000 · berat 2.0 kg)". Isi berat `0` atau kosongkan → server menolak
   dengan pesan jelas (bukan crash). Booking SESI + isi berat → ditolak 400.
2. **Pencarian booking** — layar Booking: ketik kode booking (`KF…`) → daftar menyempit; admin bisa mencari
   nama customer; customer mencari kode milik orang lain → daftar kosong (bukan data orang lain).
   Kartu booking menampilkan nama kolam (dan nama customer untuk admin).
3. **Nomor lapak** — Kantin → Keranjang → "Buat Pesanan" → isi ID booking, ID kolam, **Nomor Lapak** (mis. 3)
   → Simpan. Kosongkan nomor lapak → tombol Simpan non-aktif. Isi 999 → server menolak
   "nomorLapak harus bilangan bulat 1-<kapasitas>".
4. **Refresh token** — set `JWT_EXPIRES_IN=1m` di `.env` backend, restart, login di emulator, tunggu > 1 menit,
   lalu buka Booking/Dashboard: aplikasi harus tetap bekerja **tanpa login ulang**. Hapus baris
   `refresh_tokens` user di DB lalu ulangi → aplikasi kembali ke Login tanpa crash.
5. **Regresi** — login 3 role, booking SESI/KILOAN, kantin, pesanan kasir, transaksi + bukti, dashboard, profil,
   akun staf, kelola kolam + sesi.

## Checklist Uji Manual Fase 5 (wajib di Android Studio)

Status: **BELUM DIBUILD** — semua perubahan Fase 5 di sisi Android hanya diverifikasi statis.

1. **Build** `./gradlew assembleDebug` (atau Run di Android Studio). Backend jalan di `localhost:3000`, emulator memakai `http://10.0.2.2:3000/`.
2. **Logout mencabut token** — login → Profil → Logout. Di backend:
   `SELECT count(*) FROM refresh_tokens WHERE user_id = <id user>;` → harus berkurang/0.
   Lalu coba refresh token lama lewat Postman (`POST /api/auth/refresh`) → harus **401**.
3. **Keranjang hanya milik sendiri** — login 2 akun customer di 2 emulator/perangkat berbeda:
   keranjang A tidak muncul di B; admin/kasir tidak punya akses keranjang (403).
4. **Alur status booking** — admin: setujui booking (DISETUJUI) → BERLANGSUNG → SELESAI.
   Tombol yang mencoba lompat status (mis. langsung SELESAI dari PENDING) harus menampilkan pesan error dari server, bukan sukses diam-diam.
5. **404 bukan 403** — panggil endpoint ngawur dari Postman (`GET /api/tidak-ada`) → 404, bukan "Akses ditolak".
6. **Semua layar tetap jalan** (regresi manual): login 3 role, booking SESI & KILOAN, kantin + keranjang, pesanan kasir, transaksi + bukti bayar, dashboard/laporan, profil, akun staf, kelola kolam + sesi.

## Checklist Uji Manual Fase 4 (wajib di Android Studio)

Status Android Fase 4: **BELUM DIBUILD** oleh agen (tidak ada JDK/Android SDK). Jalankan:

```
./gradlew assembleDebug      # kirim error compile kalau ada
./gradlew installDebug
```

Lalu uji manual:

1. **Profil (semua role)**
   - Login customer → menu "Profil Saya": nama, email, role, status tampil.
   - Ubah nama → "Simpan Nama" aktif hanya bila nama ≥3 karakter dan berbeda → simpan → nama berubah.
   - Logout dari layar Profil → kembali ke Login.
2. **Akun staf (Admin)**
   - Menu "Akun Staf" → Tambah akun KASIR → akun muncul di daftar.
   - Nonaktifkan → muncul dialog konfirmasi → setelah ya, status NONAKTIF.
   - Coba login akun tsb → "Akun tidak aktif".
   - Aktifkan lagi → login berhasil.
   - Cari nama/email + filter role Admin/Kasir.
3. **Kelola Produk + foto (Admin)**
   - Menu "Kelola Produk" → Tambah produk (pilih kategori, harga, stok) → muncul di daftar.
   - "Pilih Foto" → Photo Picker terbuka → pilih gambar → thumbnail muncul (dari URL `/uploads/produk/...`).
   - Pilih gambar > 2 MB atau non-JPEG/PNG → pesan error, tidak crash.
   - Hapus produk → dikonfirmasi → produk + fotonya hilang dari daftar.
4. **Bukti bayar (Admin, transaksi TRANSFER)**
   - Buat transaksi TRANSFER → tombol "Unggah Bukti" muncul (transaksi TUNAI tidak punya tombol ini).
   - Pilih gambar → "Bukti bayar tersimpan" → gambar bukti tampil di kartu.
   - "Ganti Bukti" → gambar lama diganti.
5. **Error/edge**
   - Matikan backend → buka Profil/Produk → tampil state Error + tombol "Coba lagi" (tidak crash).
   - Tanpa login (setelah logout) → semua endpoint terlindungi (401 → kembali ke Login).

## Catatan

- Remote URL: `https://github.com/STARZYYY12/0012_KK-Fishing.git` (branch `master`)
- Emulator: Pixel 6 API 37
- Backend: `http://10.0.2.2:3000` (cleartext hanya diizinkan untuk host ini + localhost lewat
  `res/xml/network_security_config.xml`; `usesCleartextTraffic` global sudah dihapus)
- Token: access 15 menit, refresh 7 hari; disimpan di DataStore + cermin di memori (`TokenMemory`)
- Tarif kolam (`kolam.harga`) wajib > 0, kalau tidak server menolak booking (400)


## Cara Uji Manual RBAC versi 3 (Hari 31) — jalankan setelah `assembleDebug`

Pastikan backend jalan (`npm run dev` di `KK-Fishing-Backend`) dan database sudah di-seed
(`npm run seed`). Login memakai akun staf dari `.env` (lihat README backend).

### KASIR

1. Beranda → menu **Booking** (atau tab "Booking" di bawah).
   - Daftar booking tampil dengan kode, kolam · customer, tanggal (mis. "Sel, 29 Des 2026"),
     sesi, total, dan badge status. Kolom cari bisa memakai kode / nama customer / nama kolam.
   - Booking **PENDING** → tombol **Setujui** dan **Batal** → status berubah jadi Disetujui.
   - Booking **DISETUJUI (SESI)** → tombol **Mulai** → muncul dialog
     "Terima pembayaran Rp100.000" dengan pilihan **TUNAI**, **TRANSFER**, dan **Bayar nanti**.
     - Pilih TUNAI/TRANSFER → booking jadi Berlangsung dan transaksi LUNAS tercatat.
     - Pilih Bayar nanti → transaksi BELUM_LUNAS tanpa metode.
   - Booking **BERLANGSUNG (KILOAN)** → tombol **Selesai** → dialog input **Berat (kg)**
     (wajib > 0, boleh pakai koma) + pilihan TUNAI / TRANSFER / Bayar nanti.
     Total dihitung server (berat × Rp35.000). Berat kosong/0 → pesan error, tidak terkirim.
2. Menu **Transaksi** → daftar transaksi + filter status/metode/tanggal.
   - "Tandai Lunas" → dialog pilih **TUNAI** / **TRANSFER** → status LUNAS, metode tersimpan.
   - Transaksi TRANSFER → tombol **Unggah Bukti** (Photo Picker). Transaksi TUNAI tidak punya tombol ini.
3. Menu **Pesanan Masuk** → Terima → Proses → Siap → Selesai. Saat Selesai, transaksi pesanan
   otomatis tercatat (cek di menu Transaksi).

### ADMIN

1. Beranda → **Dashboard & Laporan** = layar utama.
   - Kartu: pendapatan hari ini/bulan ini, belum lunas, booking menunggu, pesanan berjalan,
     **jumlah booking**, **jumlah pesanan**.
   - Chip **7 hari** / **30 hari** → grafik batang (Compose Canvas) tergambar ulang;
     hari tanpa pendapatan tetap tampil sebagai batang kosong (nilai 0).
   - Total periode + jumlah transaksi lunas + rincian transaksi.
2. **Daftar Booking** → hanya melihat (tidak ada tombol Setujui/Mulai/Selesai/Batal).
3. **Pesanan** → daftar semua pesanan tanpa tombol proses (baca saja).
4. Menu data master: **Kelola Kolam** (termasuk jadwal sesi), **Kategori** (tambah/ubah/hapus),
   **Kelola Produk**, **Akun Staf**.
5. **Tidak ada menu Transaksi** untuk admin (sesuai RBAC versi 3).

### CUSTOMER (tidak berubah)

1. Booking kolam baru, batalkan hanya saat Pending, Kantin + keranjang + Buat Pesanan.
   - Dialog **Buat Pesanan** tidak lagi meminta ID booking / ID kolam: booking yang sudah
     **Disetujui/Berlangsung** muncul sebagai daftar pilihan (kode · nama kolam · tanggal/sesi),
     kolam ditampilkan mengikuti booking tersebut, dan customer hanya mengisi **Nomor Lapak**
     (1..kapasitas kolam; lapak yang didapat sebelum sesi dimulai).
   - Kalau belum ada booking disetujui: muncul pesan dan tombol Simpan nonaktif.
2. Semua harga tampil format rupiah Indonesia (Rp100.000 / sesi, Rp35.000 / kg).

### Uji 403 (pengaman sebenarnya ada di backend)

- Login admin → panggil `PATCH /api/bookings/{id}/status` lewat menu (tidak ada tombolnya);
  bila dipaksa lewat Postman, server membalas **403**.
- Login kasir → buka `/api/laporan/pendapatan` (Postman) → **403**.
- Login admin → GET `/api/transaksi` → **403**.
