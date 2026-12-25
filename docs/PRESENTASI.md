# CardFolio · Panduan presentasi dan wawancara

Nofila Faza Viranza · 0132 · Kelas C · PAM 2026

## Persiapan

Buka aplikasi pada dua emulator. Gunakan akun uji kolektor yang sama dan pilih satu kartu yang belum dimiliki. Periksa koneksi serta gambar sebelum tampil. Jika jaringan bermasalah, gunakan Try demo untuk alur lokal dan jelaskan batasnya. Gunakan database uji untuk demonstrasi admin.

## Naskah demo lima menit

### 0.00–0.35 · Masalah kolektor

“Saat mencari kartu fisik, saya perlu tahu kartu mana yang sudah saya punya dan versi mana yang masih saya cari. CardFolio membedakan kartu melalui kode ekspansi dan nomor kartu.”

Buka Home. Tunjukkan jumlah kartu koleksi dan progres satu ekspansi. Bedakan jumlah milik akun dari 5.447 kartu dalam katalog bersama.

### 0.35–1.25 · Menemukan kartu

Cari DLR-008 di Catalog dan buka Shaymin. Tunjukkan nomor serta ekspansinya. Geser gambar untuk memperlihatkan kemiringan, lalu kembali ke hasil pencarian. Kosongkan pencarian, pilih satu ekspansi dan simpan filter sebagai “Target saya”. Ganti nama, cari, terapkan dan hapus filter. Tunjukkan bahwa Sort mengubah urutan hasil.

### 1.25–2.35 · Perubahan dari wishlist ke koleksi

Di A, pilih kartu yang belum dimiliki, tambahkan ke Wishlist dan beri catatan “Cari saat bazar”. Di B, segarkan dari Profile. Cari kartu yang sama dan baca catatannya. Tambahkan ke Collection lalu ubah catatan menjadi “Dapat di bazar”. Segarkan A dan perlihatkan kartu di Collection sekaligus hilangnya entri Wishlist. Ubah pengelompokan dari rarity ke ekspansi.

“Server menyimpan pemindahan dalam satu transaksi. Perangkat lain melihat perubahan setelah data dimuat ulang.”

### 2.35–3.20 · Akses admin

Tunjukkan menu Profile kolektor, lalu gunakan lingkungan admin uji. Buat ekspansi sementara, tambahkan kartu, cari lewat ID dan ubah nama. Hapus kartu sebelum menghapus ekspansi. Jelaskan mengapa server menolak penghapusan data yang masih dirujuk. Jika waktu terbatas, tunjukkan [matriks operasi](../AUDIT_CRUDS.md) dan hasil AdminFlowTest.

### 3.20–4.15 · Aliran data

“Compose menampilkan state dari ViewModel. Saat saya mengubah catatan, Retrofit mengirim PATCH dengan access token. Express memeriksa akun dan memperbarui entri di PostgreSQL. Android menyimpan salinan daftar per akun agar bisa dibaca lagi.”

Buka CardfolioViewModel dan CardListRepository. Tunjukkan perbedaan catatan pribadi dengan atribut kartu yang berlaku untuk semua kolektor.

### 4.15–5.00 · Bukti dan batas pengujian

“Pada 26 Desember, 15 unit test lulus. Delapan tes standar lulus di masing-masing emulator. Tes admin juga lulus. Dalam empat tahap sinkronisasi, A membuat data, B mengubahnya, A menghapusnya dan B memastikan data sudah hilang.”

Tunjukkan [skrip P3](../run-p3.ps1). Jelaskan bahwa tes integrasi terakhir memakai PostgreSQL sementara. Pengujian HTTPS terpisah dilakukan saat deployment. Pengujian perangkat fisik masih direncanakan.

## Latihan wawancara teknis

**Bagaimana membuktikan lima CRUDS?** Collection dan Wishlist mengubah catatan melalui PATCH. Saved Filters dapat mengganti nama atau kriteria secara lokal. Admin mengubah nama ekspansi dan atribut kartu. Tunjukkan pencarian serta penghapusan pada tiap fitur.

**Mengapa dua akun bisa menyimpan kartu yang sama?** Kartu merupakan referensi bersama. Entri koleksi dan wishlist menghubungkan pengguna dengan kartu. API mengambil identitas dari sesi yang tervalidasi. Uji isolasi memastikan perubahan akun pertama tidak memengaruhi akun kedua.

**Apa yang terjadi jika pemindahan gagal di tengah jalan?** Transaksi dibatalkan agar perubahan parsial tidak tersimpan. Periksa kembali kedua daftar setelah koneksi pulih.

**Bagaimana membedakan 401, 403 dan 409?** Sesi tidak valid menghasilkan 401. Kolektor yang meminta operasi admin mendapat 403. Penghapusan ekspansi yang masih digunakan menghasilkan 409.

**Apa fungsi rotasi refresh token?** Ketika sesi diperbarui, server menerbitkan refresh token baru dan menolak token lama. Setelah logout, tes memastikan token yang dicabut juga ditolak.

**Apa yang tetap tersedia secara lokal?** Katalog bawaan, filter tersimpan dan file JSON per akun. AtomicFile membantu menjaga salinan sebelumnya jika penulisan gagal. Gambar yang belum masuk cache memerlukan internet.

**Mengapa tes admin dan sinkronisasi dipisah?** Admin membutuhkan akun khusus dan data yang boleh dihapus. Sinkronisasi membutuhkan dua emulator dan urutan operasi tertentu. Runner membuat database sementara, menjalankan keduanya dan membersihkan lingkungan uji.

**Apakah tes kemiringan membuktikan tampilan 3D mulus?** Tes memeriksa arah dan batas rotasi sesuai ukuran kartu. Kelancaran animasi dan kualitas gambar masih perlu diamati langsung di perangkat.
