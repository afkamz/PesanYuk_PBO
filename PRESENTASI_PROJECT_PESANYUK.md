# Materi Presentasi Final Project PBO: PesanYuk POS

> **Judul Aplikasi:** PesanYuk — Restaurant Point of Sale (POS)  
> **Bahasa Pemrograman:** Java (JDK) + Java Swing & Graphics2D  
> **Program Studi:** D3 Teknik Informatika PSDKU Lamongan  
> **Mata Kuliah:** Praktikum Pemrograman Berorientasi Objek (PBO)

---

## 1. Gambaran Umum Aplikasi

**PesanYuk POS** adalah aplikasi kasir dan manajemen restoran berbasis desktop (Java Swing) dengan fallback mode terminal (CLI). Aplikasi ini dirancang untuk menangani alur operasional restoran secara terstruktur mulai dari:

1. **Autentikasi Role (`Kasir` dan `Admin`)** melalui `LoginPanel`.
2. **Pembuatan Pesanan & Alokasi Meja Otomatis (*Best-Fit*)** di menu `Kasir` (atas nama pemesan, keranjang pesanan, PPN 10%).
3. **Antrean Pembayaran Pesanan Aktif** di menu `Pembayaran` — selama pesanan belum dibayar, meja tetap berstatus **terpakai**; setelah dibayar atau dibatalkan, meja otomatis **dikosongkan**.
4. **Pembayaran Polimorfik (`Tunai` dan `QRIS`)** serta pencetakan struk digital (`ReceiptDialog`).
5. **Manajemen Menu (Grid Kartu CRUD + Auto-ID)** dan **Manajemen Meja** oleh `Admin`.
6. **Persistensi Data (File Handling)** sehingga menu, status meja, pesanan aktif, dan riwayat transaksi tetap tersimpan meskipun aplikasi ditutup.

---

## 2. Arsitektur Sistem (Layered Architecture)

Aplikasi menerapkan **arsitektur berlapis (*Layered Architecture*)** yang memisahkan tampilan (*UI*), logika bisnis (*Manager*), entitas data (*Model*), penanganan error (*Exception*), dan penyimpanan file (*Util*).

```text
+-------------------------------------------------------------------+
|                     ENTRY POINT (Main.java)                       |
|        Default: Launch GUI (MainFrame) | Opsional: --cli          |
+-------------------------------------------------------------------+
                                  |
                                  v
+-------------------------------------------------------------------+
|               PRESENTATION LAYER (com.pesanyuk.gui)               |
|  MainFrame, LoginPanel, SidebarPanel, KasirViewPanel,             |
|  PembayaranViewPanel, AdminMenuViewPanel, AdminMejaViewPanel,     |
|  RiwayatViewPanel, PaymentDialog, ReceiptDialog, MenuFormDialog   |
+-------------------------------------------------------------------+
          |                                         |
          v                                         v
+-----------------------------------+   +---------------------------+
| BUSINESS LOGIC (com.pesanyuk.manager) | | UTIL (com.pesanyuk.util)  |
|  - MenuManager                    |   |  - FileHandler            |
|  - MejaManager                    |   |    (menu.txt, meja.txt,   |
|  - OrderManager                   |   |     pesanan_aktif.txt,    |
+-----------------------------------+   |     transaksi.txt)        |
          |                             +---------------------------+
          v
+-------------------------------------------------------------------+
|               DOMAIN / MODEL LAYER (com.pesanyuk.model)           |
|  MenuItem (abstract), Makanan, Minuman, Meja, Order, OrderItem,   |
|  Pembayaran (interface), PembayaranTunai, PembayaranQRIS,         |
|  Transaksi                                                        |
+-------------------------------------------------------------------+
          |
          v
+-------------------------------------------------------------------+
|            EXCEPTION LAYER (com.pesanyuk.exception)               |
|  InputTidakValidException, MenuNotFoundException,                 |
|  TidakAdaMejaException, UangKurangException                       |
+-------------------------------------------------------------------+
```

### Pembagian Package:
| Package | Tanggung Jawab | Daftar Class |
|---|---|---|
| `com.pesanyuk` | Entry point aplikasi (GUI & CLI) | `Main` |
| `com.pesanyuk.model` | Representasi objek bisnis & aturan dasar | `MenuItem`, `Makanan`, `Minuman`, `Meja`, `Order`, `OrderItem`, `Pembayaran`, `PembayaranTunai`, `PembayaranQRIS`, `Transaksi` |
| `com.pesanyuk.manager` | Pengelolaan koleksi data & logika bisnis | `MenuManager`, `MejaManager`, `OrderManager` |
| `com.pesanyuk.exception` | Custom exception untuk validasi & error bisnis | `InputTidakValidException`, `MenuNotFoundException`, `TidakAdaMejaException`, `UangKurangException` |
| `com.pesanyuk.util` | Baca/tulis data persisten ke file `.txt` | `FileHandler` |
| `com.pesanyuk.gui` | Antarmuka pengguna modern (Swing + Graphics2D) | `MainFrame`, `LoginPanel`, `SidebarPanel`, `KasirViewPanel`, `PembayaranViewPanel`, `AdminMenuViewPanel`, `AdminMejaViewPanel`, `RiwayatViewPanel`, `PaymentDialog`, `ReceiptDialog`, `MenuFormDialog`, `UITheme`, `VectorIcons`, `PrimaryButton`, `SecondaryButton`, `StepperButton`, `RoundedPanel`, `BadgeLabel`, `SearchField` |

---

## 3. Alur Bisnis Utama Sistem

### A. Alur Pemesanan hingga Pelunasan (Kasir)
1. **Kasir** memilih jumlah tamu lalu menekan **Cari meja** -> `MejaManager.alokasiMeja(jumlahTamu)` mencari meja kosong dengan kapasitas terkecil yang mencukupi (*Best-Fit*). Status meja berubah menjadi `terisi = true`.
2. Kasir memilih menu dari grid kartu ke keranjang, mengisi **Atas Nama Pemesan**, lalu menekan **Buat Pesanan**.
3. Sistem memanggil `OrderManager.tambahPesananAktif(order)` dan menyimpan kondisi meja serta pesanan aktif ke `data/meja.txt` dan `data/pesanan_aktif.txt`.
4. Kasir membuka menu **Pembayaran** di sidebar kiri (`PembayaranViewPanel`) untuk melihat daftar pesanan yang belum dibayar.
5. Ketika tombol **Bayar Sekarang** ditekan -> `PaymentDialog` terbuka (pilih **Tunai** atau **QRIS**) -> memanggil `OrderManager.prosesBayar(order, pembayaran)`.
6. Setelah pembayaran valid:
   - Objek `Transaksi` dibuat dan ditambahkan ke `riwayatTransaksi`.
   - `order` dihapus dari `pesananAktif`.
   - `MejaManager.kosongkanMeja(...)` mengembalikan status meja menjadi `terisi = false` (**kosong**).
   - `FileHandler` menyimpan ulang `transaksi.txt`, `meja.txt`, dan `pesanan_aktif.txt`.
   - `ReceiptDialog` menampilkan struk digital.

### B. Alur Startup & Persistensi Data
Saat `MainFrame` dijalankan, method `inisialisasiData()` memuat seluruh data dari folder `data/`:
1. `FileHandler.muatMenu()` -> mengisi `MenuManager` (jika kosong, inisialisasi menu default).
2. `FileHandler.muatMeja()` -> mengisi `MejaManager` (jika kosong, inisialisasi 8 meja default).
3. `FileHandler.muatTransaksi(mejaManager)` -> mengisi riwayat transaksi di `OrderManager` dan menyinkronkan counter `TRX-...`.
4. `FileHandler.muatPesananAktif(mejaManager, menuManager)` -> mengisi daftar pesanan aktif di `OrderManager`, menandai meja terkait tetap terpakai, dan menyinkronkan counter `ORD-...`.

---

## 4. Implementasi Konsep OOP dalam Kode

| Konsep OOP | Implementasi di PesanYuk | Penjelasan Singkat |
|---|---|---|
| **Class & Object** | 39 class Java yang saling berkolaborasi (`Order`, `Meja`, `MenuItem`, `Transaksi`, dll.) | Setiap entitas restoran dimodelkan menjadi class tersendiri dengan tanggung jawab jelas. |
| **Constructor** | Constructor berparameter di `MenuItem`, `Makanan`, `Minuman`, `Order`, `Transaksi`, `Meja` | Memastikan objek langsung berada dalam kondisi valid saat dibuat (validasi di constructor). |
| **Encapsulation** | Seluruh atribut bertipe `private` dengan akses melalui `getter` & `setter` tervalidasi | Contoh: `MenuItem.setHarga(harga)` menolak harga `< 0` dengan `InputTidakValidException`. |
| **Abstraction** | `public abstract class MenuItem` dan `public interface Pembayaran` | `MenuItem` mendefinisikan kontrak `hitungHarga(int qty)`, `getKategori()`, `getAtributKhusus()`. `Pembayaran` mendefinisikan kontrak `bayar(double total)`, `getNamaMetode()`, `getDetailPembayaran()`. |
| **Inheritance** | `Makanan extends MenuItem` dan `Minuman extends MenuItem` | Kedua subclass mewarisi `id`, `nama`, `harga`, lalu menambahkan atribut khusus (`tingkatPedas` pada `Makanan`, `ukuran` S/M/L pada `Minuman`). |
| **Polymorphism** | 1. Method Overriding `hitungHarga(int qty)`<br>2. Interface Polymorphism `Pembayaran` | `Minuman.hitungHarga(qty)` menambahkan biaya Rp 3.000 jika ukuran `L`, sedangkan `Makanan` langsung `harga * qty`. `OrderManager.prosesBayar(order, pembayaran)` memanggil `pembayaran.bayar(total)` tanpa peduli apakah implementasinya `PembayaranTunai` atau `PembayaranQRIS`. |
| **Exception Handling** | `try-catch` + 4 Custom Exception (`extends Exception`) | Menangani error bisnis secara spesifik: uang kurang (`UangKurangException`), meja penuh (`TidakAdaMejaException`), menu tidak ada (`MenuNotFoundException`), input salah (`InputTidakValidException`). |
| **Collection Framework** | `ArrayList<MenuItem>`, `ArrayList<Meja>`, `ArrayList<Order>`, `ArrayList<Transaksi>`, `LinkedHashMap<MenuItem, Integer>` | `ArrayList` menyimpan daftar data dinamis; `LinkedHashMap` menjaga urutan item yang dimasukkan ke keranjang kasir; `Collections.unmodifiableList()` melindungi list agar tidak dimodifikasi sembarangan dari luar manager. |
| **File Handling** | `BufferedWriter`, `BufferedReader`, `FileWriter`, `FileReader`, `Files.createDirectories` | Membaca dan menulis data ke `data/menu.txt`, `data/meja.txt`, `data/pesanan_aktif.txt`, dan `data/transaksi.txt` dengan format CSV titik koma (`;`). |

---

## 5. Daftar Fungsi / Method Java yang Digunakan

### A. Layer Model (`com.pesanyuk.model`)
1. **`MenuItem` (Abstract Class)**
   - `getId()`, `setId(String)` — akses & validasi ID menu.
   - `getNama()`, `setNama(String)` — akses & validasi nama menu.
   - `getHarga()`, `setHarga(double)` — akses & validasi harga (`>= 0`).
   - `abstract hitungHarga(int qty)` — kontrak perhitungan harga per kuantitas.
   - `abstract getKategori()` & `abstract getAtributKhusus()` — kontrak kategori & atribut spesifik.
2. **`Makanan` & `Minuman` (Subclass)**
   - `Makanan.hitungHarga(int qty)` -> mengembalikan `getHarga() * qty`.
   - `Minuman.getTambahanUkuran()` -> mengembalikan `3000.0` untuk ukuran `"L"`, dan `0.0` untuk `"S"`/`"M"`.
   - `Minuman.hitungHarga(int qty)` -> mengembalikan `(getHarga() + getTambahanUkuran()) * qty`.
3. **`Meja`**
   - `Meja(int nomor, int kapasitas, boolean terisi)` — inisialisasi meja dan status keterisian.
   - `isTerisi()`, `setTerisi(boolean)` — mengecek dan mengubah status meja.
4. **`Order` & `OrderItem`**
   - `Order(String idOrder, String namaPemesan, int jumlahTamu, Meja meja)` — membuat pesanan dengan waktu pesan otomatis (`LocalDateTime.now()`).
   - `tambahItem(MenuItem item, int qty)` — menambah item ke `daftarItem` (jika item & atribut sama sudah ada, qty diakumulasi).
   - `hapusItem(String menuId)` — menghapus item dengan `removeIf(...)`.
   - `hitungSubtotal()`, `hitungPajak()` (`TARIF_PAJAK = 0.10`), `hitungTotal()` (`subtotal + pajak`).
5. **`Pembayaran` (Interface), `PembayaranTunai`, `PembayaranQRIS`**
   - `PembayaranTunai.bayar(double total)` — mengecek `uangDiterima < total` (melempar `UangKurangException` jika kurang) dan menghitung `kembalian`.
   - `PembayaranQRIS()` — menghasilkan kode referensi unik menggunakan `UUID.randomUUID()`.
   - `PembayaranQRIS.bayar(double total)` — memverifikasi pembayaran QRIS dan mengubah `terkonfirmasi = true`.
6. **`Transaksi`**
   - `getWaktuFormat()` — memformat `LocalDateTime` dengan `DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")`.
   - `generateStruk()` — menyusun struk teks terformat menggunakan `StringBuilder` dan `String.format`.

### B. Layer Manager (`com.pesanyuk.manager`)
1. **`MenuManager`**
   - `tambah(MenuItem)`, `ubah(String id, MenuItem baru)`, `hapus(String id)` — operasi CRUD menu dengan pengecekan duplikasi ID.
   - `cariById(String id)` & `cari(String kataKunci)` — pencarian berdasarkan ID, nama, atau kategori.
   - `generateNextId(boolean isMakanan)` — menghasilkan ID otomatis (`M001`, `M002`, ..., `D001`, `D002`, ...) berdasarkan nomor urut terbesar yang ada.
2. **`MejaManager`**
   - `alokasiMeja(int jumlahTamu)` — algoritma **Best-Fit**: mencari meja kosong (`!m.isTerisi()`) dengan `kapasitas >= jumlahTamu` dan kapasitas paling kecil (`bestMeja`), lalu menandainya `setTerisi(true)`. Melempar `TidakAdaMejaException` jika penuh.
   - `kosongkanMeja(int nomor)` — mengembalikan `setTerisi(false)`.
3. **`OrderManager`**
   - `generateNextOrderId()` — menghasilkan ID order berurutan (`ORD-001`, `ORD-002`, ...).
   - `tambahPesananAktif(Order)` & `getDaftarPesananAktif()` — mengelola antrean pesanan yang belum dibayar.
   - `prosesBayar(Order, Pembayaran)` — memanggil `pembayaran.bayar(total)` secara polimorfik, membuat `Transaksi` (`TRX-yyyyMMdd-xxx`), menghapus order dari `pesananAktif`, menambah ke `riwayatTransaksi`, dan memanggil `mejaManager.kosongkanMeja(...)`.
   - `batalkanOrder(Order)` — menghapus order dari `pesananAktif` dan mengosongkan meja.
   - `muatRiwayatTransaksi(List<Transaksi>)` & `muatPesananAktif(List<Order>)` — memulihkan data dari file dan menyinkronkan counter ID.

### C. Layer Utility (`com.pesanyuk.util.FileHandler`)
- `simpanMenu(...)` & `muatMenu()` — simpan/baca `data/menu.txt`.
- `simpanMeja(...)` & `muatMeja()` — simpan/baca `data/meja.txt`.
- `simpanTransaksi(...)` & `muatTransaksi(MejaManager)` — simpan/baca `data/transaksi.txt`.
- `simpanPesananAktif(...)` & `muatPesananAktif(MejaManager, MenuManager)` — simpan/baca `data/pesanan_aktif.txt` beserta relasi item menu (`id:qty`) dan meja.

### D. Layer GUI & Library Java yang Digunakan (`com.pesanyuk.gui`)
- **Layout & Navigasi (`javax.swing`, `java.awt`):**
  - `CardLayout` pada `MainFrame` (berpindah antara `CARD_LOGIN` dan `CARD_DASHBOARD`, serta antar halaman `NAV_KASIR`, `NAV_PEMBAYARAN`, `NAV_MENU`, `NAV_MEJA`, `NAV_RIWAYAT`).
  - `BorderLayout`, `GridLayout`, `BoxLayout`, `FlowLayout`, `GridBagLayout` untuk tata letak responsif.
- **Custom Rendering (`Graphics2D`):**
  - `RoundedPanel`, `PrimaryButton`, `SecondaryButton`, `StepperButton`, `BadgeLabel` meng-override `paintComponent(Graphics g)` dengan `RenderingHints.KEY_ANTIALIASING` untuk sudut melengkung (*rounded*) dan efek hover.
  - `VectorIcons` menggambar seluruh ikon UI secara vektor (`drawRoundRect`, `drawArc`, `drawLine`, `fillOval`) agar tajam di berbagai resolusi dan bebas masalah glyph font.
- **Event & Interaktivitas (`java.awt.event`, `javax.swing.event`):**
  - `ActionListener` untuk tombol aksi, filter kategori, dan navigasi sidebar.
  - `MouseAdapter` untuk efek hover dan klik kartu/ikon edit/hapus.
  - `DocumentListener` untuk fitur pencarian *real-time* di Kasir, Pembayaran, Admin Menu, dan Riwayat.
  - `SwingUtilities.invokeLater(...)` di `MainFrame.main()` untuk menjalankan GUI secara aman di *Event Dispatch Thread (EDT)*.

---

## 6. Poin Penting untuk Tanya-Jawab Presentasi

1. **Kenapa memakai `abstract class MenuItem` dan bukan class biasa?**  
   Karena `MenuItem` adalah konsep umum (tidak pernah ada objek "menu tanpa jenis"). Setiap menu pasti berupa `Makanan` atau `Minuman` yang memiliki aturan perhitungan harga berbeda (`hitungHarga(qty)`), sehingga `MenuItem` dijadikan *abstract class* untuk memaksa setiap subclass mengimplementasikan method tersebut.
2. **Di mana letak Polymorphism yang paling terlihat?**  
   Ada dua tempat utama:
   - Pada `MenuItem.hitungHarga(int qty)` saat kasir menghitung subtotal `Makanan` vs `Minuman` (ukuran `L` otomatis +Rp 3.000).
   - Pada `OrderManager.prosesBayar(Order, Pembayaran)` yang menerima tipe interface `Pembayaran`, sehingga logika pembayaran tidak perlu diubah jika suatu saat ditambah metode baru (misal *Debit* atau *E-Wallet*).
3. **Bagaimana cara kerja alokasi meja otomatis?**  
   `MejaManager.alokasiMeja(jumlahTamu)` memakai prinsip *Best-Fit*: mencari semua meja yang masih kosong (`!isTerisi()`) dan berkapasitas `>= jumlahTamu`, lalu memilih meja dengan kapasitas paling pas (terkecil yang memenuhi) agar meja besar tetap tersedia untuk rombongan tamu yang lebih banyak.
4. **Bagaimana menjaga agar status meja dan pesanan sinkron?**  
   Saat pesanan dibuat di menu `Kasir`, meja langsung ditandai terisi dan order masuk ke `pesananAktif` (`data/pesanan_aktif.txt`). Meja hanya kembali kosong jika pesanan diselesaikan di menu `Pembayaran` (`prosesBayar`) atau dibatalkan (`batalkanOrder`), dan perubahan langsung ditulis ke `data/meja.txt`.

---

## 7. Prompt Canva Lengkap (Siap Pakai untuk Canva AI / Magic Design)

Salin seluruh teks di dalam blok kode berikut ke **Canva Presentations (Magic Design)** untuk langsung menghasilkan dek slide presentasi yang rapi dan konsisten dengan tema aplikasi **PesanYuk POS**:

```text
Buatkan presentasi profesional dan modern berjudul "PesanYuk POS — Sistem Kasir Restoran Berbasis Java OOP" untuk Final Project Mata Kuliah Praktikum Pemrograman Berorientasi Objek (PBO), Program Studi D3 Teknik Informatika PSDKU Lamongan.

Gaya Visual & Desain:
- Tema warna: Dark Slate Charcoal (#262D35), Warm Orange (#EA580C / #F59E0B), Putih Bersih (#FFFFFF), dan Abu-abu Lembut (#F9FAFB) — konsisten dengan UI aplikasi PesanYuk.
- Gaya layout: Minimalis, bersih, berbasis kartu (rounded cards), diagram alur yang jelas, ikon vektor modern, dan teks ringkas berbentuk poin (tidak terlalu padat).
- Rasio: 16:9 Widescreen, total 11 slide.

Struktur & Isi Tiap Slide:

Slide 1 — Cover / Judul
- Judul Besar: PesanYuk POS
- Subjudul: Aplikasi Point of Sale Restoran Berbasis Java Swing & Konsep OOP
- Informasi: Final Project Praktikum Pemrograman Berorientasi Objek (PBO) | D3 Teknik Informatika PSDKU Lamongan
- Visual: Ilustrasi ikon restoran/tudung saji (cloche) warna oranye di atas latar gelap (#262D35).

Slide 2 — Latar Belakang & Permasalahan
- Judul: Mengapa PesanYuk POS Dibangun?
- Poin masalah di restoran konvensional:
  1. Pencatatan pesanan dan perhitungan pajak masih manual & rawan salah hitung.
  2. Sulit melacak ketersediaan meja yang kosong atau sedang terpakai.
  3. Riwayat transaksi tidak tersimpan permanen jika aplikasi ditutup.
- Solusi: Aplikasi desktop Java dengan alokasi meja otomatis, pembayaran fleksibel, dan File Handling.

Slide 3 — Fitur Utama Aplikasi (Role Kasir & Admin)
- Judul: Fitur Utama Berdasarkan Role Pengguna
- Kolom Kiri (Role Kasir):
  - Katalog Menu Grid 3 Kolom + Filter Kategori & Pencarian Real-time
  - Alokasi Meja Otomatis (Best-Fit) berdasarkan jumlah tamu
  - Keranjang Pesanan + Input Atas Nama Pemesan -> Buat Pesanan
  - Menu Pembayaran (Antrean Pesanan Aktif): Tunai & QRIS + Struk Digital
  - Riwayat Transaksi & Statistik Pendapatan
- Kolom Kanan (Role Admin):
  - Kelola Menu (Grid Kartu 4 Kolom, CRUD, Auto-ID M001/D001)
  - Kelola Meja (Monitoring status terisi/kosong, Tambah & Reset Meja)
  - Riwayat Transaksi Keseluruhan

Slide 4 — Arsitektur Sistem (Layered Architecture)
- Judul: Arsitektur Berlapis (Modular & Terstruktur)
- Diagram 5 Layer dari atas ke bawah:
  1. Entry Point: Main.java (Default GUI, opsi --cli)
  2. Presentation Layer (com.pesanyuk.gui): MainFrame, LoginPanel, KasirViewPanel, PembayaranViewPanel, AdminMenuViewPanel, PaymentDialog, ReceiptDialog
  3. Business Logic Layer (com.pesanyuk.manager): MenuManager, MejaManager, OrderManager
  4. Domain / Model Layer (com.pesanyuk.model): MenuItem, Makanan, Minuman, Meja, Order, OrderItem, Pembayaran, Transaksi
  5. Utility & Exception Layer: FileHandler (.txt) & 4 Custom Exception

Slide 5 — Alur Bisnis Sistem (Pemesanan hingga Pelunasan)
- Judul: Alur Operasional PesanYuk POS
- Diagram alur horizontal 5 langkah:
  1. Pilih Jumlah Tamu -> Alokasi Meja Best-Fit (Meja jadi Terpakai)
  2. Pilih Menu + Isi Nama Pemesan -> Klik "Buat Pesanan"
  3. Pesanan Masuk ke Menu Pembayaran (data/pesanan_aktif.txt)
  4. Proses Bayar (Tunai / QRIS) -> Cetak Struk & Catat Riwayat
  5. Meja Otomatis Dikosongkan (Tersedia untuk tamu berikutnya)

Slide 6 — Implementasi OOP: Abstraction & Inheritance
- Judul: Penerapan Abstraction & Inheritance
- Struktur Class Diagram ringkas:
  - Abstract Class MenuItem: atribut private (id, nama, harga) + abstract method hitungHarga(qty), getKategori(), getAtributKhusus().
  - Subclass Makanan extends MenuItem: atribut tingkatPedas, hitungHarga = harga * qty.
  - Subclass Minuman extends MenuItem: atribut ukuran (S/M/L), tambahan +Rp 3.000 untuk ukuran L.
- Highlight: Constructor berparameter & Encapsulation (validasi di setter).

Slide 7 — Implementasi OOP: Polymorphism & Interface
- Judul: Penerapan Polymorphism pada Pembayaran & Harga
- Dua contoh nyata di sistem:
  1. Method Overriding: hitungHarga(qty) menghasilkan perhitungan berbeda untuk Makanan dan Minuman ukuran L.
  2. Interface Polymorphism: Interface Pembayaran (bayar(total), getNamaMetode(), getDetailPembayaran()) diimplementasikan oleh PembayaranTunai (hitung kembalian & cek uang kurang) dan PembayaranQRIS (generate referensi UUID).
- Keuntungan: OrderManager.prosesBayar() cukup memanggil pembayaran.bayar(total) tanpa tergantung jenis metodenya.

Slide 8 — Exception Handling & Collection Framework
- Judul: Keandalan Sistem: Exception Handling & Collection
- Bagian Kiri (4 Custom Exception):
  - InputTidakValidException: validasi input kosong/negatif
  - MenuNotFoundException: ID menu tidak ditemukan
  - TidakAdaMejaException: semua meja penuh/kapasitas kurang
  - UangKurangException: uang tunai kurang dari total tagihan
- Bagian Kanan (Collection Framework):
  - ArrayList: daftar menu, meja, pesanan aktif, dan riwayat transaksi
  - LinkedHashMap: keranjang belanja kasir menjaga urutan item
  - Collections.unmodifiableList: melindungi data internal manager

Slide 9 — Fungsi Java & Persistensi Data (File Handling)
- Judul: Persistensi Data dengan File Handling (data/*.txt)
- Penjelasan FileHandler.java menggunakan BufferedWriter & BufferedReader:
  - data/menu.txt: simpanMenu() & muatMenu()
  - data/meja.txt: simpanMeja() & muatMeja()
  - data/pesanan_aktif.txt: simpanPesananAktif() & muatPesananAktif()
  - data/transaksi.txt: simpanTransaksi() & muatTransaksi()
- Manfaat: Data menu, status meja, pesanan yang belum dibayar, dan riwayat transaksi tetap aman meskipun aplikasi ditutup.

Slide 10 — Antarmuka GUI Modern (Java Swing + Graphics2D)
- Judul: Desain Antarmuka & Fungsi Java GUI
- Highlight teknologi UI:
  - CardLayout pada MainFrame untuk navigasi cepat antar halaman
  - Custom Graphics2D (RoundedPanel, PrimaryButton, StepperButton, VectorIcons) dengan Anti-Aliasing
  - DocumentListener untuk pencarian real-time & SwingUtilities.invokeLater untuk Event Dispatch Thread (EDT)
- Placeholder ruang untuk menyisipkan screenshot halaman Login, Kasir, Pembayaran, dan Admin Menu.

Slide 11 — Kesimpulan & Penutup
- Judul: Kesimpulan
- Poin ringkas:
  - PesanYuk POS berhasil menerapkan seluruh prinsip OOP (Encapsulation, Abstraction, Inheritance, Polymorphism) secara fungsional.
  - Arsitektur modular memisahkan UI, logika bisnis, model, dan penyimpanan file.
  - Siap digunakan untuk operasional kasir restoran secara persisten dan aman dari kesalahan input.
- Penutup: "Terima Kasih — Sesi Tanya Jawab & Demo Aplikasi"
```

