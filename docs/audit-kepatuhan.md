# Audit Kepatuhan — Android KK Fishing

Tanggal audit: 29 Desember 2026
Repo: `KK-Fishing-Android` (branch `master`)
Commit: `git rev-list --count HEAD` = **81**
Status build: **BELUM DIBUILD** di environment audit (tidak ada JDK/Android SDK). Semua butir yang butuh build ditandai BELUM DIBUILD, bukan PASS.

## Ringkasan Status

| Area | Status | Catatan |
|---|---|---|
| A. Kode/praktik terlarang (Android) | SESUAI (statis) | 0 temuan Room/XML/logging/cleartext |
| B. Syarat dosen (Android) | SESUAI (statis), BELUM DIBUILD | lihat tabel B |
| C. Keputusan terkunci | MENYIMPANG pada menu admin/kasir | mengikuti RBAC versi 3 |
| D. Tes | BELUM DIBUILD | tidak ada unit/UI test Android |
| E. Checklist manual | tersedia | README "Cara Uji Manual RBAC versi 3 (Hari 31)" |

---

## A. Kode dan Praktik Terlarang

### A-1. Room Database

```
grep -rn "androidx.room\|@Entity\|@Dao\|@Database\|ksp(\|kapt(" app/ build.gradle.kts settings.gradle.kts gradle/
```

Hasil: **0 temuan**. Dependency di `gradle/libs.versions.toml` tidak memuat Room; tidak ada `ksp`/`kapt`.

Status: **SESUAI**.

### A-2. XML UI / ViewBinding / findViewById / Fragment

```
find app/src/main/res -maxdepth 2 -type d
grep -rn "findViewById\|setContentView\|ViewBinding\|DataBinding\|R.layout" app/src/main/java app/build.gradle.kts
git ls-files app/src/main/res
```

Hasil: direktori `res` hanya `drawable/`, `mipmap-*`, `values/`, `xml/` — **tidak ada `res/layout`**. File XML ter-track: `colors.xml`, `strings.xml`, `themes.xml`, `backup_rules.xml`, `data_extraction_rules.xml`, `network_security_config.xml`, ikon launcher — semuanya kategori yang diizinkan. Grep ViewBinding/DataBinding/findViewById/setContentView/R.layout → **0 temuan**. `grep androidx.fragment|AppCompatActivity` → **0 temuan** (hanya `ComponentActivity` + Compose).

Status: **SESUAI**.

### A-3. UI memanggil Retrofit/repository langsung

```
grep -rn "data\.remote\|data\.repository\|ApiClient\|Retrofit" --include="*Screen.kt" app/src/main/java
grep -rn "data\.remote\|data\.repository\|Retrofit" app/src/main/java/com/kkfishing/app/ui
```

Hasil: **0 temuan di `*Screen.kt`**. Di `ui/UiState.kt` hanya ada referensi tipe `com.kkfishing.app.data.remote.ApiException` untuk menerjemahkan error menjadi pesan (bukan panggilan jaringan). Alur `Screen -> ViewModel -> Repository -> Retrofit` konsisten (lihat tabel B-2).

Status: **SESUAI**.

### A-4. Token di DataStore; tidak ada token/password di Log/Toast

```
grep -rn "SharedPreferences\|Log\.\|println(\|System.out\|Toast" app/src/main/java   -> 0 temuan
```

- `data/local/TokenStore.kt` memakai `preferencesDataStore(name = "auth_tokens")` (DataStore Preferences) sebagai sumber utama.
- `data/local/TokenMemory.kt` hanya cermin di memori untuk OkHttp Authenticator, dengan komentar eksplisit "Sumber permanennya tetap DataStore".
- Tidak ada `Log`/`println`/`Toast` di seluruh `app/src/main/java`.

Status: **SESUAI** (statis).

### A-5. HttpLoggingInterceptor level

```
grep -rn "HttpLoggingInterceptor\|Level\." app/src/main/java
```

Hasil: `ApiClient.kt:22` → `level = HttpLoggingInterceptor.Level.BASIC` (tidak BODY/HEADERS).

Status: **SESUAI**.

### A-6. Cleartext traffic

```
grep -rn "usesCleartextTraffic\|cleartextTrafficPermitted" app/src/main app/build.gradle.kts
```

Hasil: `res/xml/network_security_config.xml` → `base-config cleartextTrafficPermitted="false"`, hanya `domain-config cleartextTrafficPermitted="true"` untuk `10.0.2.2` dan `localhost`. Tidak ada `android:usesCleartextTraffic="true"`.

Status: **SESUAI**.

### A-7. Sisa debug & kode mati

```
grep -rn "TODO\|FIXME\|Color.Green" app/src/main/java   -> 0 temuan
grep -rln "pancing\|hasilPancing" app/src/main/java app/src/main/res   -> 0 temuan
```

Catatan jujur: **import tak terpakai tidak dapat dipastikan tanpa build** (kompiler yang melaporkan). Setelah redesign grafik/beranda ada beberapa import yang mungkin tidak terpakai (mis. `Box`, `background`) — hanya warning, bukan error. Tidak ada file contoh bawaan, tidak ada layar hasil pancing.

Status: **SESUAI** (dengan catatan di atas).

### A-8. Kredensial/URL rahasia di kode/resource

```
grep -rn "password\|secret\|10.0.2.2\|localhost" app/src/main/res app/src/main/java/com/kkfishing/app/core/Konfigurasi.kt
```

Hasil: hanya `BASE_URL = "http://10.0.2.2:3000/"` (alamat backend emulator, bukan rahasia) dan aturan network security config. Tidak ada password/token/API key.

Status: **SESUAI**.

---

## B. Syarat Dosen

| # | Syarat | Status | Bukti (statis) |
|---|---|---|---|
| B-1 | Jetpack Compose | SESUAI (statis) / BELUM DIBUILD | `app/build.gradle.kts:40-47` (compose BOM 2024.02.02, material3, activity-compose); semua layar `@Composable` |
| B-2 | MVVM (UI -> ViewModel -> Repository -> Retrofit) | SESUAI (statis) / BELUM DIBUILD | 18 layar, 17 ViewModel (Login & Register berbagi `AuthViewModel`); tabel di bawah |
| B-3 | Navigation Compose | SESUAI (statis) / BELUM DIBUILD | `navigation/AppNavGraph.kt` (NavHost, 20 destination), `Screen.kt` |
| B-4 | Login & Register | SESUAI (statis) / BELUM DIBUILD | `presentation/auth/{LoginScreen,RegisterScreen,AuthViewModel}.kt`; backend `POST /api/auth/register|login` |
| B-5 | JWT access + refresh (termasuk tukar otomatis saat 401) | SESUAI (statis) / BELUM DIBUILD | `data/remote/ApiClient.kt`: `Authenticator` (baris 74) menukar refresh token lewat `refreshRetrofit`, mengulang request sekali; gagal → `AuthEvents.sesiBerakhir` → `AppNavGraph` kembali ke Login; token dipulihkan dari DataStore saat aplikasi dibuka (`SplashViewModel`) |
| B-6 | Role-based authorization backend | SESUAI (backend) | lihat `docs/audit-kepatuhan.md` repo backend (matriks route) |
| B-7 | Minimal 4 entitas berelasi (FK) | **TIDAK SESUAI (backend)** | lihat audit backend bagian B — FK minim; menunggu keputusan |
| B-8 | 5 fitur CRUDS + matriks | SESUAI (backend) | matriks CRUDS di audit backend |
| B-9 | REST API + JSON | SESUAI | Retrofit + Gson, `data/remote/*Api.kt` |
| B-10 | PostgreSQL | SESUAI (backend) | audit backend |
| B-11 | Room tidak ada | SESUAI | A-1 |
| B-12 | Local file storage (upload, validasi, gitignore) | SESUAI (statis) / BELUM DIBUILD | `Multipart.kt`, `TransaksiRepository.uploadBukti`, `ProdukViewModel` (JPEG/PNG maks 2 MB dari Photo Picker); folder `uploads/` di `.gitignore` backend |
| B-13 | UI hanya Compose | SESUAI | A-2 |
| B-14 | Validasi input & error handling | SESUAI (statis) / BELUM DIBUILD | validasi di ViewModel (mis. `BookingKelolaViewModel`, `KeranjangViewModel`, `TransaksiViewModel`), `UiState` Loading/Success/Error/Empty, `pesanRamah()` |
| B-15 | README progres jujur | SESUAI | `README.md` menandai setiap hari "BELUM DIBUILD (verifikasi statis)" jika belum dibuild |
| B-16 | Jumlah commit ≥30 | SESUAI | 81 commit |
| B-17 | Riwayat commit wajar | SESUAI (catatan) | commit per hari/fase, pesan sesuai isi; beberapa commit hari ini menyusul untuk RBAC v3 |

### Peta layar → ViewModel

| Layar | ViewModel |
|---|---|
| `SplashScreen` | `SplashViewModel` |
| `LoginScreen`, `RegisterScreen` | `AuthViewModel` |
| `HomeScreen` (beranda per role) | `HomeViewModel` |
| `BookingScreen` (customer) | `BookingViewModel` |
| `BookingKelolaScreen` (kasir/admin) | `BookingKelolaViewModel` |
| `CanteenScreen` (Kantin) | `CanteenViewModel` |
| `KeranjangScreen` | `KeranjangViewModel` |
| `OrderScreen` (pesanan customer) | `OrderViewModel` |
| `CashierScreen` (pesanan kasir/admin) | `CashierViewModel` |
| `TransaksiScreen` (kasir) | `TransaksiViewModel` |
| `DashboardScreen` (admin) | `DashboardViewModel` |
| `KolamScreen` | `KolamViewModel` |
| `SesiScreen` | `SesiViewModel` |
| `KategoriScreen` | `KategoriViewModel` |
| `ProdukScreen` | `ProdukViewModel` |
| `StafScreen` | `StafViewModel` |
| `ProfilScreen` | `ProfilViewModel` |

---

## C. Penyimpangan dari "Keputusan Terkunci"

> Sama seperti backend: pesan pemilik "PERUBAHAN HAK AKSES (VERSI 3)" menyatakan menggantikan bagian "Keputusan terkunci" pada audit mana pun. Aplikasi mengikuti versi 3. Mohon konfirmasi bila teks C (Admin yang mencatat transaksi & mengubah status booking) yang dimaksud.

| Butir | Kondisi aplikasi | Status |
|---|---|---|
| Admin mencatat transaksi | Admin tidak punya menu Transaksi; menu Transaksi hanya untuk KASIR | MENYIMPANG dari teks C, sesuai v3 |
| Admin mengubah status booking | Daftar Booking admin read-only (tanpa tombol Setujui/Mulai/Selesai/Batal) | MENYIMPANG dari teks C, sesuai v3 |
| Kasir memproses pesanan | Menu Pesanan Masuk (Terima/Proses/Siap/Selesai/Batal) | SESUAI |
| Customer batal booking hanya PENDING | Tombol batal muncul sesuai status; server menolak selain PENDING | SESUAI |
| Customer tanpa transaksi/laporan | Tidak ada menu transaksi/laporan untuk customer | SESUAI |
| Dua jenis kolam | `BookingScreen` membedakan SESI & KILOAN (chip sesi, info kg) | SESUAI |
| Total dihitung server | UI hanya menampilkan; request tidak mengirim total | SESUAI |

---

## D. Tes

- Android **BELUM DIBUILD**; tidak ada unit test/instrumentation test di repo.
- Verifikasi yang dilakukan: pembacaan kode, pencarian `grep`, dan pengecekan keseimbangan kurung pada file yang diubah. Ini **bukan** bukti kompilasi.
- Perintah yang harus dijalankan pemilik:

```
./gradlew assembleDebug
./gradlew installDebug
```

---

## E. Checklist Uji Manual (ringkas)

Detail ada di `README.md` bagian **"Cara Uji Manual RBAC versi 3 (Hari 31)"**:
1. Kasir: Booking → Setujui → Mulai (dialog TUNAI/TRANSFER/Bayar nanti) → Selesai KILOAN (berat + bayar); Transaksi → tandai lunas + metode, bukti hanya TRANSFER; Pesanan Masuk sampai Selesai.
2. Admin: Dashboard (kartu pendapatan, jumlah booking/pesanan, grafik batang Canvas 7/30 hari), Daftar Booking & Pesanan baca saja, Kategori/Kolam/Sesi/Produk/Akun Staf, tanpa menu Transaksi.
3. Customer: booking baru, batal saat Pending, Kantin → keranjang → Buat Pesanan (pilih booking otomatis, kolam tampil, isi nomor lapak), lihat pesanan.
4. Format rupiah Indonesia di semua layar.
5. Uji 403 via Postman (admin POST transaksi, kasir GET laporan).

---

## F. Tidak dapat diverifikasi

- Kompilasi & runtime (tidak ada JDK/SDK di environment ini).
- Import tak terpakai dan warning compiler.
- Perilaku Authenticator/refresh token di perangkat (hanya bukti kode).
- Tampilan grafik Canvas dan dialog pembayaran (hanya bukti kode).

## G. Kesimpulan

Android **belum bisa dinyatakan siap** karena belum pernah dibuild/dijalankan di environment ini. Secara statis tidak ada pelanggaran bagian A (Room, XML UI, akses repository dari UI, log token, cleartext, kredensial). Setelah `assembleDebug` lulus dan checklist manual dijalankan, barulah butir B dapat dinaikkan dari "SESUAI (statis)" menjadi terbukti.
