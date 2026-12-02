# Materi & Narasi Demo Aplikasi di Depan Dosen — PesanYuk POS

> **Dokumen Pendukung:**  
> - Materi Presentasi & Arsitektur: `PRESENTASI_PROJECT_PESANYUK.md`  
> - Laporan Hasil Uji: `BLACKBOX_TESTING_PESANYUK.md`  
> **Tim:** Kelompok 6 (3 Anggota — Anggota 1, Anggota 2, Anggota 3)

---

## 1. Persiapan Sebelum Demo Dimulai

Pastikan terminal berada di direktori `PesanYuk_PBO` dan jalankan aplikasi versi terbaru:

```bash
java -cp bin com.pesanyuk.Main
```

*(Jika ingin memastikan kompilasi bersih sebelum maju presentasi:)*
```bash
javac -encoding UTF-8 -d bin src/com/pesanyuk/model/*.java src/com/pesanyuk/manager/*.java src/com/pesanyuk/exception/*.java src/com/pesanyuk/util/*.java src/com/pesanyuk/gui/*.java src/com/pesanyuk/*.java
```

---

## 2. Narasi Live Demo Aplikasi (Step-by-Step)

### Tahap 1 — Pembukaan & Halaman Login *(Anggota 1)*
**Aksi di layar:** Aplikasi terbuka di halaman `LoginPanel`.

> **Narasi Anggota 1:**  
> *"Assalamu'alaikum warahmatullahi wabarakatuh. Bapak/Ibu dosen, sekarang kami akan mendemonstrasikan aplikasi **PesanYuk POS** secara langsung. Aplikasi ini memiliki dua peran pengguna yaitu **Kasir** dan **Admin**, yang hak akses serta menu sidebar-nya menyesuaikan role saat login. Pertama, kami akan masuk sebagai **Kasir**."*

**Aksi di layar:** Pilih role **Kasir**, masukkan username `kasir` (dan password jika diminta), lalu klik masuk.

---

### Tahap 2 — Alokasi Meja Best-Fit & Pembuatan Pesanan di Kasir *(Anggota 3)*
**Aksi di layar:** Di halaman `Kasir`, atur stepper **Jumlah tamu** menjadi `3`, lalu klik tombol **Cari meja**.

> **Narasi Anggota 3:**  
> *"Di halaman Kasir, langkah pertama adalah mengalokasikan meja berdasarkan jumlah tamu. Ketika kami atur jumlah tamu menjadi 3 orang dan menekan **Cari meja**, sistem menjalankan algoritma **Best-Fit** di `MejaManager.alokasiMeja(3)` — yaitu memilih meja kosong dengan kapasitas terkecil yang mencukupi, sehingga sistem memilih **Meja #3 (kapasitas 4 orang)** dan langsung menandainya terpakai."*

**Aksi di layar:**
1. Tambahkan **1 makanan** (misal *Nasi Goreng Spesial*) dan **1 minuman** (misal *Es Teh Manis*).
2. Di **Keranjang Pesanan**, ubah dropdown **Level Pedas** menjadi `Ekstra Pedas` dan **Ukuran** minuman menjadi `L`.
3. Isi kolom **Atas Nama Pemesan** (misal `Andi`), lalu klik **Buat Pesanan**.

> **Narasi Anggota 3:**  
> *"Selanjutnya kasir memilih menu dari katalog grid 3 kolom — seluruh gambar menu dimuat dari file gambar asli di folder `assets/menu/`. Di keranjang pesanan, kasir dapat menyesuaikan **Level Pedas** makanan dan **Ukuran Minuman (S/M/L)** sesuai permintaan pelanggan. Perhatikan saat ukuran minuman diubah ke **L**, harga otomatis bertambah Rp 3.000 melalui method polimorfik `Minuman.hitungHarga()`, dan PPN 10% ikut terhitung otomatis. Setelah nama pemesan diisi, kami klik **Buat Pesanan** — pesanan masuk ke antrean aktif dan meja tetap berstatus terpakai sampai dibayar."*

---

### Tahap 3 — Antrean Menu Pembayaran, Uji Error Uang Kurang & Pelunasan *(Anggota 2 & Anggota 3)*
**Aksi di layar:** Klik menu **Pembayaran** di sidebar kiri (`PembayaranViewPanel`).

> **Narasi Anggota 2:**  
> *"Pesanan atas nama Andi tadi sekarang muncul di menu **Pembayaran** dengan status **Belum Bayar - Meja Terpakai**, lengkap dengan rincian level pedas dan ukuran yang dipilih. Di sini kita akan menguji dua skenario: pertama pembayaran tunai dengan nominal kurang, dan kedua pembayaran yang valid."*

**Aksi di layar:**
1. Klik **Bayar Sekarang** -> pilih **Tunai** -> masukkan nominal lebih kecil dari total -> klik konfirmasi.
2. Tunjukkan dialog peringatan error (`UangKurangException`).
3. Masukkan nominal tunai yang cukup (atau pilih **QRIS**) -> klik konfirmasi -> tampil `ReceiptDialog` (Struk Digital).

> **Narasi Anggota 2:**  
> *"Saat nominal uang tunai kurang, sistem menangkap `UangKurangException` dan menampilkan pesan kekurangan uangnya tanpa membuat aplikasi crash. Sekarang ketika kami bayar dengan nominal yang cukup, transaksi langsung diproses oleh `OrderManager.prosesBayar()` secara polimorfik, struk digital ditampilkan, data disimpan ke `data/transaksi.txt`, dan **Meja #3 otomatis dikosongkan kembali** untuk tamu berikutnya."*

---

### Tahap 4 — Demo Role Admin (Kelola Menu Grid, Auto-ID, Upload Gambar & Kelola Meja) *(Anggota 3)*
**Aksi di layar:** Klik **Keluar** di sidebar kiri, lalu login sebagai **Admin**.

> **Narasi Anggota 3:**  
> *"Sekarang kami masuk sebagai **Admin**. Di halaman **Kelola Menu**, tampilan sudah menggunakan grid kartu 4 kolom lengkap dengan fitur tambah, edit, hapus, filter kategori, dan pencarian. Saat kami klik **+ Tambah menu**, perhatikan **ID Menu terisi otomatis** (`M...` untuk Makanan dan `D...` untuk Minuman) sehingga admin tidak perlu mengetik ID manual. Admin juga bisa mengunggah foto menu asli lewat tombol **Pilih Gambar...**, yang otomatis disalin ke folder `assets/menu/`."*

**Aksi di layar:** Buka **Kelola Meja** dan **Riwayat** secara singkat untuk menunjukkan status meja dan rekap transaksi.

---

### Tahap 5 — Demo Persistensi Data (File Handling) *(Anggota 2)*
**Aksi di layar:** Tutup jendela aplikasi (`X`), lalu jalankan kembali `java -cp bin com.pesanyuk.Main` dan buka menu **Riwayat**.

> **Narasi Anggota 2:**  
> *"Terakhir, untuk membuktikan bahwa seluruh data tersimpan secara persisten, kami tutup aplikasi sepenuhnya lalu membukanya kembali. Bisa dilihat bahwa daftar menu beserta fotonya, status meja, dan riwayat transaksi tadi tetap ada karena `FileHandler` membaca ulang file `menu.txt`, `meja.txt`, `pesanan_aktif.txt`, dan `transaksi.txt` saat startup."*

---

## 3. Narasi Penjelasan Black-Box Testing

*(Bagian ini dibawakan setelah live demo, sambil menunjukkan file `BLACKBOX_TESTING_PESANYUK.md`.)*

### A. Penjelasan Metode & Hasil Fungsional *(Anggota 2)*
> **Narasi Anggota 2:**  
> *"Untuk memastikan kualitas sistem sebelum finalisasi, kami juga menjalankan pengujian **Black-Box Testing** menggunakan pendekatan **Equivalence Partitioning** dan **Boundary Value Analysis** — mencakup skenario positif maupun skenario negatif (input salah/batas ekstrem).*  
> *Pada pengujian fungsional (`BB-01` sampai `BB-14`), seluruh **14 skenario dinyatakan PASS (100%)**. Pengujian tersebut memverifikasi:*  
> - *CRUD menu, Auto-ID (`M006`/`D006`), penyimpanan path gambar, serta penolakan ID duplikat dan harga negatif (`InputTidakValidException`).*  
> - *Alokasi meja Best-Fit (`3` tamu ke `Meja #3` kapasitas `4`) dan penolakan tamu melebihi kapasitas (`TidakAdaMejaException`).*  
> - *Pembuatan pesanan aktif atas nama pemesan, perhitungan PPN 10% + tambahan ukuran L Rp 3.000, validasi uang kurang (`UangKurangException`), pelunasan, pembatalan pesanan, hingga uji **save & reload** seluruh file `.txt` di `FileHandler`."*

### B. Penjelasan Pengujian Implementasi Materi OOP *(Anggota 1)*
> **Narasi Anggota 1:**  
> *"Selain fungsionalitas bisnis, kami juga melakukan pengujian Black-Box khusus terhadap **6 pilar materi PBO** (`OOP-01` sampai `OOP-06`), dan hasilnya **6/6 PASS (100%)**, sehingga total keseluruhan pengujian adalah **20/20 PASS (100%)**:*  
> 1. ***Class & Object (`OOP-01`):** Memastikan instansiasi objek `Meja`, `Makanan`, `Minuman`, dan `Order` berjalan valid melalui constructor berparameter.*  
> 2. ***Encapsulation (`OOP-02`):** Memastikan seluruh field di `MenuItem` bertipe `private` dan setter `setHarga(-1000)` ditolak dengan `InputTidakValidException`.*  
> 3. ***Inheritance (`OOP-03`):** Memastikan `Makanan` dan `Minuman` mewarisi atribut serta method dari `MenuItem`.*  
> 4. ***Polymorphism (`OOP-04`):** Memastikan `hitungHarga(2)` menghasilkan nilai berbeda untuk `Makanan` (`50.000`) dan `Minuman` ukuran `L` (`16.000`), serta interface `Pembayaran` dapat memproses `PembayaranTunai` maupun `PembayaranQRIS`.*  
> 5. ***Abstraction (`OOP-05`):** Memastikan `MenuItem` dideklarasikan sebagai `abstract class` dan `Pembayaran` sebagai `interface`.*  
> 6. ***Exception Handling & Collection (`OOP-06`):** Memastikan keempat Custom Exception tertangkap tepat serta `Collections.unmodifiableList` melindungi koleksi menu dari modifikasi ilegal."*

---

## 4. Penutup Demo *(Anggota 1)*

> **Narasi Penutup:**  
> *"Demikian demonstrasi aplikasi **PesanYuk POS** dan pemaparan hasil **Black-Box Testing** dari kelompok kami. Secara keseluruhan, aplikasi sudah berjalan stabil, menerapkan seluruh konsep PBO secara fungsional, dan lulus 20 dari 20 skenario pengujian. Terima kasih atas perhatiannya, kami persilakan apabila ada pertanyaan atau masukan dari Bapak/Ibu dosen. Wassalamu'alaikum warahmatullahi wabarakatuh."*
