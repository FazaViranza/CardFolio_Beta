# Audit CRUDS Cardfolio

Pedoman Project Akhir PAM 2026 halaman 3, bagian D nomor 5–6, membedakan empat entitas terhubung dari lima fitur dengan CRUDS penuh. Audit ini menghitung operasi yang tersedia melalui aplikasi Android. Operasi yang hanya ada di API ditandai terpisah.

| Fitur dan bagian SRS | Create | Read | Update | Delete | Search |
| --- | --- | --- | --- | --- | --- |
| Collection 3.4 | Tambah kartu | Daftar dan detail | Catatan pribadi | Hapus entri | Pencarian kartu dalam koleksi |
| Wishlist 3.5 | Tambah kartu | Daftar dan detail | Catatan pribadi | Hapus entri | Pencarian kartu dalam wishlist |
| Catalog 3.2 | API admin | Daftar dan detail | API admin | API admin | Kata kunci dan filter |
| Profile 3.7 | Registrasi akun 3.1 | Profil sendiri | Nama | Belum ada | Belum ada |
| Dashboard 3.6 | Tidak ada | Ringkasan | Tidak ada | Tidak ada | Tidak ada |

**Hasil 2 dari 5 di Android.** Katalog mencakup kelima operasi di tingkat API jika akses kolektor dan administrator diperhitungkan bersama. SRS ISS-04 belum menetapkan antarmuka admin. Registrasi hanya dihitung sekali. Logout tidak menghapus akun. Dashboard menghitung data turunan. Detail kartu memakai entitas katalog yang sama.

Empat entitas yang terhubung adalah users (profil), pokemon_cards (katalog), collection_entries dan wishlist_entries (daftar pribadi dan catatan). Kedua tabel entri merujuk users dan pokemon_cards. SavedCardList.kt membatasi kartu berdasarkan ID di daftar sebelum menjalankan matchingCards.

## Perubahan dan batasan

REQ-COL-03/04/07 dan REQ-WIS-03/04/07 mengatur identitas pemilik, daftar pengguna aktif dan pembaruan tampilan. Catatan opsional merupakan keputusan implementasi tambahan. Dokumen SRS tetap sama.

Buka detail kartu yang sudah disimpan, pilih Edit wishlist note atau Edit collection note lalu Save changes. Kosongkan untuk menghapus catatan. Cancel membatalkan edit. Catatan mengikuti perpindahan ke Collection dan hilang jika entri dihapus. Urutan dan jumlah kartu tidak berubah saat catatan diedit.

Jalankan sql/schema.sql pada database lama sebelum memperbarui API. Kedua ALTER TABLE memakai IF NOT EXISTS. PATCH /api/collection/{cardId} dan PATCH /api/wishlist/{cardId} menerima {"note":"Binder 2"}. Batas 200 unit UTF-16. Server menentukan pemilik dari token dan mengembalikan 404 bila entri tidak dimiliki. GET daftar menyertakan note. Cache lokal dipisahkan per akun.

## Bukti pengujian

- test/api.mjs menguji autentikasi, pembatasan pemilik, validasi, baca ulang, pengosongan, penambahan berulang dan perpindahan catatan di PostgreSQL.
- CardfolioNavigationTest menguji edit, pindah, batal dan hapus di mode demo Android. BinderFileTest menguji pembacaan ulang, pemulihan dan isolasi cache.
- Pengujian UI demo dan API dijalankan terpisah. Sinkronisasi catatan lewat dua perangkat yang login belum diuji.

Untuk memenuhi target berikutnya, konfirmasikan penilaian katalog admin serta ruang lingkup dua fitur tambahan. Menambah pencarian pengguna atau penghapusan akun memerlukan keputusan produk dan privasi tersendiri.
