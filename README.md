# CardFolio

Aplikasi Android untuk mendata koleksi kartu Pokémon TCG fisik. Kolektor dapat mencari kartu, mencatat kartu yang dimiliki, menyusun wishlist, dan memantau kelengkapan setiap ekspansi.

**Nofila Faza Viranza · 0132 · Kelas C**
Pengembangan Aplikasi Mobile 2026 · Universitas Muhammadiyah Yogyakarta

[Repository API](https://github.com/FazaViranza/0132_API_CardFolio) · [Riwayat mobile](https://github.com/FazaViranza/0132_CardFolio/commits/master/) · [Progres mingguan](#4-progres-mingguan)

## Tampilan aplikasi

Mode demo di emulator Android pada 26 Desember 2026. Pilih gambar untuk melihat ukuran penuh.

| Home | Catalog | Detail |
| --- | --- | --- |
| <img src="docs/screens/home.png" width="230" alt="Progres ekspansi dan kartu terbaru"> | <img src="docs/screens/catalog.png" width="230" alt="Katalog dan pilihan filter"> | <img src="docs/screens/detail.png" width="230" alt="Detail Mew beserta nomor dan rarity"> |

| Collection | Wishlist | Profile |
| --- | --- | --- |
| <img src="docs/screens/collection.png" width="230" alt="Koleksi menurut rarity"> | <img src="docs/screens/wishlist.png" width="230" alt="Kartu yang dicari"> | <img src="docs/screens/profile.png" width="230" alt="Tema dan statistik akun demo"> |

## 1. Ruang lingkup dan status fitur

Acuan pengembangan adalah **CARDFOLIO-SRS-v0.1** tertanggal 29 November 2026. CardFolio berfokus pada pencatatan koleksi fisik. Katalog bersama memuat 5.447 kartu dari 27 ekspansi berbahasa Inggris, dari Lost Origin sampai Delta Reign. Setiap akun memiliki koleksi dan wishlist sendiri.

| Modul SRS | Fitur yang sudah diimplementasikan |
| --- | --- |
| AUTH | Registrasi, login, validasi input, akses JWT, pembaruan sesi, rotasi refresh token dan logout |
| CAT | Pencarian nama, ID atau nomor kartu, filter ekspansi, tipe, rarity dan kepemilikan, serta pengurutan terpisah |
| DET | Nomor, ekspansi, kategori, rarity, gambar, tampilan layar penuh, efek miring saat digeser dan pesan kartu tidak ditemukan |
| COL | Tambah, tampilkan, cari, ubah catatan dan hapus kartu. Lima kartu per baris dengan pengelompokan awal menurut rarity |
| WIS | Tambah, tampilkan, cari, ubah catatan dan hapus kartu. Kartu yang diperoleh otomatis keluar dari wishlist |
| DASH | Jumlah koleksi dan wishlist, kartu terbaru, progres ekspansi serta pintasan navigasi |
| PRO | Informasi akun, perubahan nama, statistik dan pilihan tema navy–emas atau terang |

[Audit CRUDS](AUDIT_CRUDS.md) merinci lima fitur. Kolektor mengelola Collection, Wishlist dan Saved Filters. Admin mengelola kartu dan ekspansi. Saved Filters tersimpan di perangkat. Lihat [naskah demo dan latihan wawancara](docs/PRESENTASI.md).

## 2. Menjalankan aplikasi

1. Buka repository ini di Android Studio dengan JDK 25 dan Android SDK 37.0. Batas minimum perangkat adalah Android 7.0 (API 24).
2. Jalankan Gradle Sync lalu pilih varian debug. Katalog bawaan tersedia di repository mobile sehingga build tidak memerlukan checkout API.
3. Untuk mencoba tanpa server, pilih **Try demo**. Saat pertama kali dibuka, akun demo berisi 10 kartu koleksi dan dua entri wishlist. Perubahan demo tersimpan di perangkat. Gambar yang belum tersimpan di cache memerlukan internet.
4. Untuk akun terdaftar, pilih **Create account** atau masuk. Build standar menggunakan [API HTTPS](https://cardfolio-api-0132.vercel.app/health) di Vercel dengan PostgreSQL Supabase. Buka Profile untuk menyegarkan koleksi setelah perubahan di perangkat lain.
5. Untuk server lokal, jalankan [backend](https://github.com/FazaViranza/0132_API_CardFolio) lalu gunakan Gradle property CARDFOLIO_API_BASE_URL=http://10.0.2.2:4000/ pada emulator. Build ulang setelah mengganti URL.

**Perubahan identitas Android pada 25 Desember.** ID lokal adalah `com.example.cardfolio` dan ID HTTPS adalah `com.example.cardfolio.cloud`. Android memperlakukannya sebagai instalasi terpisah. Cache, sesi, preferensi tema, dan data demo dari instalasi sebelumnya tidak berpindah otomatis. Untuk mengambil kembali data akun terdaftar, masuk ke server dan database yang sama.

### Alur penggunaan

- **Home** menampilkan progres. Pilih **Explore set** untuk membuka katalog pada ekspansi tertentu.
- Di **Catalog**, cari nama atau nomor seperti `#TG5`. Tekan kartu untuk melihat detail, geser untuk memiringkan, lalu ketuk untuk memperbesar.
- Pilih **Add to wishlist** untuk menandai kartu yang dicari. Setelah mendapatkannya, pilih **Add to collection**.
- Di **Collection**, buka menu pengelompokan untuk memilih rarity, ekspansi, kategori, atau semua kartu. **View all** memperluas grup yang berisi lebih dari satu baris.
- Di **Profile**, gunakan **Edit profile** untuk mengganti nama atau **Appearance** untuk mengganti tema.

## 3. Arsitektur dan pengujian

- Kotlin, Jetpack Compose, MVVM, Navigation Compose dan Material 3.
- Retrofit dan OkHttp untuk pertukaran JSON dengan API. Penyimpanan token menggunakan EncryptedSharedPreferences.
- CardListRepository menulis ID koleksi, wishlist dan catatan ke `binder_<id>.json` per akun dengan AtomicFile. Token tersimpan terpisah. Aplikasi tidak menggunakan Room.
- Coil memuat gambar dari [Limitless](https://limitlesstcg.com/cards). Katalog lokal menggabungkan [Delta Reign](app/src/main/java/com/example/cardfolio/data/catalog/DeltaReignCatalog.kt) dan [data ekspansi](app/src/main/assets/expansions.tsv).

Pada 26 Desember 2026, 15 unit test, 8 tes instrumentasi standar pada masing-masing dari dua emulator, 1 tes admin dan 4 tahap sinkronisasi lulus. Tes API juga lulus. Dua emulator bertukar data melalui HTTPS saat deployment dan melalui API lokal terisolasi dalam rangkaian P3. Sinkronisasi diuji setelah login atau refresh. HP fisik dan kualitas visual efek 3D belum diverifikasi.

Jika 10.0.2.2 mengalami timeout, gunakan pemetaan ADB berikut untuk build debug. Ulangi pemetaan setelah emulator dimulai ulang.

```powershell
adb reverse tcp:4000 tcp:4000
.\gradlew.bat "-PCARDFOLIO_API_BASE_URL=http://127.0.0.1:4000/" :app:installDebug
```

Untuk P3 lengkap, siapkan dua emulator yang sudah menyala, akun cloud dalam keadaan logout, serta [backend lokal](https://github.com/FazaViranza/0132_API_CardFolio#3-pengujian) dengan PostgreSQL lokal yang boleh membuat database. Sesuaikan lokasi repo dan serial dari adb devices. Skrip memasang APK uji, menjalankan tes API, admin dan pertukaran data A–B–A–B, kemudian menjalankan tes standar. Gradle connectedDebugAndroidTest sendiri hanya menjalankan bagian standar.

```powershell
.\run-p3.ps1 -ApiDirectory "D:\PAM AKHIR\0132_API_CardFolio" -DeviceA emulator-5554 -DeviceB emulator-5556
```

Perintah untuk Windows dari root repository mobile

```powershell
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:compileDebugAndroidTestKotlin
```

Di Linux atau macOS gunakan `bash gradlew` sebagai pengganti `.\gradlew.bat`. Jalankan `:app:connectedDebugAndroidTest` pada perangkat atau emulator dengan sesi awal sudah logout untuk menguji navigasi dan perubahan tema.

## 4. Progres mingguan

Rekap diperbarui 26 Desember 2026. Tanggal commit dikonversi ke WIB. Rentang pertemuan dikelompokkan berdasarkan minggu kalender Senin–Minggu, dengan periode terakhir dibatasi tenggat 30 Desember. Nomor pertemuan merupakan pemetaan kalender, bukan bukti kehadiran.

Sebelum pemisahan repository, terdapat 60 commit di `master`. Perubahan dari branch [feature/full-cardfolio-build](https://github.com/FazaViranza/0132_CardFolio/tree/33178fe2750ed4c4a7a12fb964ba02dbfec50877) juga dicantumkan bila relevan. Minggu tanpa commit tidak diisi dengan pekerjaan dari tanggal lain.

### Pertemuan 9 · 9–15 November

- **12 Nov** — Inisialisasi proyek [2e16cae](https://github.com/FazaViranza/0132_CardFolio/commit/2e16caed764b9bc20f98e4d0a4f86a83bce465f3), Dashboard [2ca6a38](https://github.com/FazaViranza/0132_CardFolio/commit/2ca6a38b1ab0470c1362590d79fc7f25697c4b0d) dan navigasi awal [322d7fb](https://github.com/FazaViranza/0132_CardFolio/commit/322d7fbe6d2e19f7b1699e0f96ef242dff224f36).
- **12 Nov** — Model kartu [198aeaa](https://github.com/FazaViranza/0132_CardFolio/commit/198aeaaa7f4a1616ba93810efcafc867fad5806e), katalog Delta Reign [2afc902](https://github.com/FazaViranza/0132_CardFolio/commit/2afc902bffaa30729e5b28535ceb10b5b8a2adf1), filter elemen [cf4a844](https://github.com/FazaViranza/0132_CardFolio/commit/cf4a8447027f92cb072c31e45b25d123fb281fb2) dan detail bergambar [7fed894](https://github.com/FazaViranza/0132_CardFolio/commit/7fed8945461b5a0e987eac67530108e1722e37c4).
- **12 Nov** — Penyimpanan daftar lokal [8c0348f](https://github.com/FazaViranza/0132_CardFolio/commit/8c0348f5fbdd193816801a573c1b79a13c58e90e) dan integrasi Collection serta Wishlist dengan ViewModel [780ee98](https://github.com/FazaViranza/0132_CardFolio/commit/780ee984bdb272bb5f6ae0edeec2b1c68c927609).

### Pertemuan 10 · 16–22 November

Tidak ditemukan commit pada periode ini dalam riwayat yang diperiksa.

### Pertemuan 11 · 23–29 November

- **29 Nov** — Autentikasi API [28bce42](https://github.com/FazaViranza/0132_CardFolio/commit/28bce42ae8bf55ee6efbe9cfa70c0fe7382287b2), penyimpanan token Android [1b5a6cb](https://github.com/FazaViranza/0132_CardFolio/commit/1b5a6cb27e16de7834ff07f4c2e20af94c87d12a) dan pembaruan daftar pribadi setelah autentikasi [a15d40b](https://github.com/FazaViranza/0132_CardFolio/commit/a15d40b68eb05127e8d42d5f155aff2775ffc0d5).
- **29 Nov** — Pencarian pada daftar pribadi [ef2ae2c](https://github.com/FazaViranza/0132_CardFolio/commit/ef2ae2c9ccdba2c27d77cc53e24a462c0dae94f6), ringkasan akun [2845c9c](https://github.com/FazaViranza/0132_CardFolio/commit/2845c9c90aa66514e35c6cb4d5de742b8af735c8) dan integrasi aplikasi dengan backend di master [f7928c5](https://github.com/FazaViranza/0132_CardFolio/commit/f7928c51dd45699a2e478fa85df589e3f5ed23c7).

### Pertemuan 12 · 30 November–6 Desember

Tidak ditemukan commit pada periode ini dalam riwayat yang diperiksa.

### Pertemuan 13 · 7–13 Desember

Tidak ditemukan commit pada periode ini dalam riwayat yang diperiksa.

### Pertemuan 14 · 14–20 Desember

Tidak ditemukan commit pada periode ini dalam riwayat yang diperiksa.

### Pertemuan 15 · 21–27 Desember

- **22 Des** — Akun demo, pemisahan data per pengguna dan tes integrasi PostgreSQL [cba818d](https://github.com/FazaViranza/0132_CardFolio/commit/cba818d33cd4f20603687b7c69b70b16f82c1c4a).
- **24 Des** — Grid lima kartu [cfd9bfd](https://github.com/FazaViranza/0132_CardFolio/commit/cfd9bfd74dedc3ec97c62ff245af408f8a1fa4bb), penambahan ekspansi [afaf3cb](https://github.com/FazaViranza/0132_CardFolio/commit/afaf3cb9ba21674bd7159e8a866a6c8c877d2cb9), penyempurnaan antarmuka [3c7f1dc](https://github.com/FazaViranza/0132_CardFolio/commit/3c7f1dc201d45d462569c99f2ff01da147dfa6e9) dan resource XML [b146e73](https://github.com/FazaViranza/0132_CardFolio/commit/b146e7323d1ffe9d9da26a8a4e063389e691fb07).
- **24 Des** — Interaksi kartu 3D [f3d4644](https://github.com/FazaViranza/0132_CardFolio/commit/f3d464497ccebbfdd648ea9c4c4216529d77da35) dan pemuatan gambar cadangan [c056e43](https://github.com/FazaViranza/0132_CardFolio/commit/c056e43b3029356e3b477cbf3ec1794a5ea08889).
- **25 Des** — Pemindahan kartu dari wishlist [0d17ee1](https://github.com/FazaViranza/0132_CardFolio/commit/0d17ee1b30c5584cc108d9e2de050b2a3c4c2925), editor nama [a79a15d](https://github.com/FazaViranza/0132_CardFolio/commit/a79a15d37a860b58618553df97abb251840ceb84), pemisahan filter dan sort serta grup koleksi [86de299](https://github.com/FazaViranza/0132_CardFolio/commit/86de299fd1fe7cf23abd1db1e3d04c0767f66df4).
- **25 Des** — Tema navy–emas [9d665f3](https://github.com/FazaViranza/0132_CardFolio/commit/9d665f343d0c7ad24dd09a790bd59ef7696bf475), metadata katalog [b85d8e8](https://github.com/FazaViranza/0132_CardFolio/commit/b85d8e8d2d6ed293f35e95c5df3f480b4d63d374), Navigation Compose [bf28788](https://github.com/FazaViranza/0132_CardFolio/commit/bf287883959acf8aca2096841591cd83b8efef18) dan kode tes UI [a66f90a](https://github.com/FazaViranza/0132_CardFolio/commit/a66f90a062dae84134bda2ff8ff4aae2780af0e2).
- **25 Des** — Penamaan final [a8ea92e](https://github.com/FazaViranza/0132_CardFolio/commit/a8ea92e652f8b487f58117ca281669813d2132e2), aset katalog mandiri [99d7462](https://github.com/FazaViranza/0132_CardFolio/commit/99d746267fa7498ab94ab7774be43765cb3f704f), identitas Android [48cb71f](https://github.com/FazaViranza/0132_CardFolio/commit/48cb71f1ff52b5cb3dc35cee63132f640fecd745), penyesuaian tes [422b7dc](https://github.com/FazaViranza/0132_CardFolio/commit/422b7dc8ab95fd2bd0fd1c02cb838b5268c4d073) dan [pemisahan API](https://github.com/FazaViranza/0132_API_CardFolio/commit/693b69be3268ab84d2127154cad4337ec54b976c). Commit pemindahan file pada tanggal ini merupakan migrasi kode yang sudah ada.

- **25 Des** — [API HTTPS default](https://github.com/FazaViranza/0132_CardFolio/commit/a4f4a79), [uji dua emulator](https://github.com/FazaViranza/0132_CardFolio/commit/7347ae6) dan verifikasi 5.447 kartu. Hasil lengkap ada di bagian 3.

- **26 Des** — Menambahkan indikator pemuatan dan cadangan gambar ukuran penuh jika thumbnail gagal. Memeriksa tampilan enam layar demo, menjalankan ulang P3 dan memverifikasi 5.447 ID unik melalui API produksi.

### Pertemuan 16 · 28–30 Desember

Periode belum berlangsung saat rekap dibuat. Rencana 28–30 Desember mencakup pemeriksaan perangkat fisik, latihan demo dan pencatatan hasil aktual beserta bukti.
