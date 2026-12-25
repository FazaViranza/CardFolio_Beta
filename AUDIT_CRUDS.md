# Audit CRUDS Cardfolio

Pedoman Project Akhir PAM 2026 halaman 3 bagian D nomor 5–6 meminta minimal empat entitas terhubung dan lima fitur yang masing-masing mendukung Create, Read, Update, Delete, Search. Matriks ini menghitung satu fitur per jenis data yang bisa dikelola di Android.

| Fitur | Create | Read | Update | Delete | Search |
| --- | --- | --- | --- | --- | --- |
| Collection | Add to collection | Daftar dan detail | Edit collection note | Remove | Nama, nomor, ID |
| Wishlist | Add to wishlist | Daftar dan detail | Edit wishlist note | Remove from wishlist | Nama, nomor, ID |
| Card Management | Add dengan ID unik | Daftar dan detail katalog | Edit atribut kartu | Konfirmasi jika tidak dipakai | Nama atau ID |
| Expansion Management | Add kode dan nama | Daftar beserta jumlah kartu | Edit nama per kode | Konfirmasi jika kosong | Nama atau kode |
| Saved Filters | Save current filter | Daftar dan Apply | Edit nama atau ganti kriteria | Delete dan konfirmasi | Nama filter |

**Hasil teknis 5 dari 5 fitur memiliki 25 operasi.** Dua fitur memerlukan akun admin. Saved Filters memakai penyimpanan lokal. Penerimaan akhir pengelompokan fitur merupakan kewenangan penguji.

## Pemetaan dan demonstrasi

- SRS 3.4 dan 3.5 mengatur kepemilikan, daftar dan perubahan tampilan. Buka detail kartu tersimpan untuk mengedit catatan pribadi sampai 200 unit UTF-16. Catatan mengikuti kartu dari Wishlist ke Collection. Hapus entri untuk menghapus catatannya. API memeriksa identitas dari token.
- SRS 2.3, 3.2, 6.1 dan ISS-04 mendasari pilihan implementasi antarmuka admin. Masuk sebagai admin, buka Profile → Manage expansions, buat kode uji dan cari kodenya. Ubah nama. Di Manage cards buat kartu dengan kode tadi, cari dan edit. Hapus kartu uji sebelum menghapus ekspansi. Kolektor biasa tidak melihat menu ini dan API menolak akses mereka.
- SRS 3.2 mendasari perluasan pencarian. Di Catalog, tentukan query, ekspansi, tipe, rarity, status atau urutan. Pilih Saved filters → Save current filter. Untuk mengubah kriteria, atur filter baru di Catalog, buka Saved filters → Edit lalu centang Replace criteria with current filters. Apply memulihkan kombinasi. Data berupa JSON atomik per ID akun di perangkat, tanpa sinkronisasi cloud.
- Implementasi tambahan tersebut tidak mengubah dokumen SRS. Profile, Dashboard, Detail dan login tidak dihitung sebagai fitur CRUDS tambahan.

## Relasi dan integritas

Lima entitas ditampilkan melalui profil, katalog, daftar pribadi dan pengelolaan ekspansi. users dan pokemon_cards terhubung melalui collection_entries dan wishlist_entries. pokemon_cards mengacu ke expansions. Nama yang tersimpan di kartu mengikuti pembaruan melalui foreign key komposit. Satu nama ekspansi dapat memiliki beberapa kode subset. Pengeditan berlaku per kode.

Migrasi lokal mempertahankan 5.447 baris kartu dengan 34 kode dan 27 nama berbeda. Perbandingan SHA-256 atas ekspor CSV semua kolom yang diurutkan menurut ID sebelum dan setelah migrasi menghasilkan nilai sama.

## Bukti uji

- Backend test/api.mjs memeriksa alur akun, otorisasi, edit catatan, perpindahan kartu, pencarian, perubahan nama ekspansi, duplikasi dan penolakan penghapusan data terpakai.
- CardfolioNavigationTest menguji navigasi, tema, daftar pribadi dan Saved Filters. BinderFileTest memeriksa pemisahan cache dan filter lokal.
- AdminFlowTest menggunakan API tes pada port 14613 dan akun sementara. Tes ini dilewati bila fixture khusus tidak tersedia. Jangan menjalankannya pada database aplikasi.
- Pengujian akun kolektor lewat API dan demo Android dilakukan terpisah. Pengujian sinkronisasi lintas perangkat tetap menjadi bagian P3.
