# Laporan Hasil Uji Black-Box Testing — PesanYuk POS

> **Aplikasi:** PesanYuk — Restaurant Point of Sale (POS)  
> **Metode Pengujian:** Black-Box Testing (*Equivalence Partitioning* & *Boundary Value Analysis*)  
> **Tanggal Pengujian:** 2 Desember 2026  
> **Lingkungan Uji:** Java JDK (`javac -encoding UTF-8 -d bin`), Eksekusi Terisolasi `BlackBoxTestSuite`

---

## 1. Tujuan Pengujian

Pengujian *Black-Box* dilakukan untuk memverifikasi kesesuaian fungsionalitas aplikasi **PesanYuk POS** berdasarkan input dan output yang diharapkan tanpa melihat struktur internal kode, mencakup:
1. Pengelolaan data menu (CRUD, Auto-ID, validasi input, gambar menu, pencarian).
2. Pengelolaan dan alokasi meja otomatis (*Best-Fit*) serta penolakan kondisi penuh.
3. Alur pemesanan kasir (pilihan level pedas, ukuran S/M/L, PPN 10%, nama pemesan, antrean pesanan aktif).
4. Alur pembayaran (`PembayaranTunai` & `PembayaranQRIS`), validasi uang kurang, pembatalan pesanan, serta pengosongan meja otomatis.
5. Persistensi data melalui `FileHandler` (`menu.txt`, `meja.txt`, `pesanan_aktif.txt`, `transaksi.txt`).

---

## 2. Tabel Hasil Pengujian Black-Box (14 Skenario)

| ID Uji | Modul / Fitur | Kelas Uji | Lokasi / Direktori Kode Terkait | Data Masukan / Aksi | Hasil yang Diharapkan | Output Aktual Teramati | Status |
|---|---|---|---|---|---|---|---|
| **BB-01** | Inisialisasi Sistem | Positif | `src/com/pesanyuk/manager/MenuManager.java`, `src/com/pesanyuk/manager/MejaManager.java`, `src/com/pesanyuk/gui/MainFrame.java` | Panggil `inisialisasiMenuDefault()` dan `inisialisasiMejaDefault()` | 10 menu awal dan 7 meja awal terdaftar | `Menu=10, Meja=7` | **PASS** |
| **BB-02** | Auto-ID Menu | Positif | `src/com/pesanyuk/manager/MenuManager.java`, `src/com/pesanyuk/gui/MenuFormDialog.java` | Panggil `generateNextId(true)` (Makanan) dan `generateNextId(false)` (Minuman) | Menghasilkan ID berurutan `M006` dan `D006` | `Makanan=M006, Minuman=D006` | **PASS** |
| **BB-03** | Tambah Menu + Gambar | Positif | `src/com/pesanyuk/model/MenuItem.java`, `src/com/pesanyuk/gui/MenuFormDialog.java`, `assets/menu/` | Tambah `M006` ("Sate Madura", `30000`, `"Sedang"`, gambar `"assets/menu/M006.jpg"`) | Menu tersimpan dengan path gambar | `ID=M006, Gambar=assets/menu/M006.jpg` | **PASS** |
| **BB-04** | Validasi ID Duplikat | Negatif | `src/com/pesanyuk/manager/MenuManager.java`, `src/com/pesanyuk/exception/InputTidakValidException.java` | Tambah menu baru dengan ID yang sudah ada (`M006`) | Sistem menolak dan melempar `InputTidakValidException` | `InputTidakValidException tertangkap` | **PASS** |
| **BB-05** | Validasi Harga Negatif | Negatif (Boundary) | `src/com/pesanyuk/model/MenuItem.java`, `src/com/pesanyuk/exception/InputTidakValidException.java` | Buat menu `M099` dengan harga `-5000` | Sistem menolak harga `< 0` dengan `InputTidakValidException` | `InputTidakValidException tertangkap` | **PASS** |
| **BB-06** | Edit & Hapus Menu | Positif & Negatif | `src/com/pesanyuk/manager/MenuManager.java`, `src/com/pesanyuk/gui/AdminMenuViewPanel.java`, `src/com/pesanyuk/exception/MenuNotFoundException.java` | Edit harga `M006` -> `32000`, lalu hapus `M006`, kemudian panggil `cariById("M006")` | Harga berubah jadi `32000`, setelah dihapus melempar `MenuNotFoundException` | `Edit harga=32000, Hapus & MenuNotFoundException tertangkap` | **PASS** |
| **BB-07** | Pencarian Menu | Positif | `src/com/pesanyuk/manager/MenuManager.java`, `src/com/pesanyuk/gui/KasirViewPanel.java`, `src/com/pesanyuk/gui/AdminMenuViewPanel.java` | Panggil `menuMgr.cari("Nasi")` | Mengembalikan menu yang cocok dengan kata kunci | `Ditemukan=1 (Nasi Goreng Spesial)` | **PASS** |
| **BB-08** | Alokasi Meja *Best-Fit* | Positif | `src/com/pesanyuk/manager/MejaManager.java`, `src/com/pesanyuk/model/Meja.java`, `src/com/pesanyuk/gui/KasirViewPanel.java` | Alokasi meja untuk `3` tamu | Memilih meja kosong kapasitas terkecil yang cukup (`Meja #3`, kap. `4`), `terisi=true` | `Meja=#3, Kap=4, Terisi=true` | **PASS** |
| **BB-09** | Meja Tidak Mencukupi | Negatif (Boundary) | `src/com/pesanyuk/manager/MejaManager.java`, `src/com/pesanyuk/exception/TidakAdaMejaException.java` | Alokasi meja untuk `20` tamu (melebihi kapasitas maks `8`) | Sistem menolak dengan `TidakAdaMejaException` | `TidakAdaMejaException tertangkap` | **PASS** |
| **BB-10** | Buat Pesanan Aktif & PPN | Positif | `src/com/pesanyuk/model/Order.java`, `src/com/pesanyuk/model/OrderItem.java`, `src/com/pesanyuk/manager/OrderManager.java`, `src/com/pesanyuk/gui/KasirViewPanel.java` | Order a/n `"Andi"`, `2x` Nasi Goreng (`22000`, `"Ekstra Pedas"`) + `1x` Es Teh (`5000`, `"L"` +3000) | Subtotal `52000`, PPN 10% `5200`, Total `57200`, meja tetap terisi | `Sub=52000, PPN=5200, Tot=57200, Meja#3 terisi=true` | **PASS** |
| **BB-11** | Pembayaran Tunai Kurang | Negatif | `src/com/pesanyuk/model/PembayaranTunai.java`, `src/com/pesanyuk/manager/OrderManager.java`, `src/com/pesanyuk/exception/UangKurangException.java`, `src/com/pesanyuk/gui/PaymentDialog.java` | Bayar tagihan `57200` dengan uang tunai `50000` | Menolak dengan `UangKurangException` (kurang `7200`), meja tetap terisi | `UangKurangException (kurang=7200), meja tetap terisi` | **PASS** |
| **BB-12** | Pembayaran Tunai Valid | Positif | `src/com/pesanyuk/model/Pembayaran.java`, `src/com/pesanyuk/model/PembayaranTunai.java`, `src/com/pesanyuk/model/Transaksi.java`, `src/com/pesanyuk/gui/PembayaranViewPanel.java`, `src/com/pesanyuk/gui/ReceiptDialog.java` | Bayar tagihan `57200` dengan uang tunai `100000` | Kembalian `42800`, transaksi tercatat, pesanan aktif kosong, `Meja #3` kosong | `ID=TRX-20261202-001, Kembalian=42800, Meja#3 terisi=false` | **PASS** |
| **BB-13** | Pembatalan Pesanan Aktif | Positif | `src/com/pesanyuk/manager/OrderManager.java`, `src/com/pesanyuk/manager/MejaManager.java`, `src/com/pesanyuk/gui/PembayaranViewPanel.java` | Buat pesanan aktif di `Meja #1`, lalu panggil `batalkanOrder()` | Pesanan dihapus dari antrean aktif dan `Meja #1` kembali kosong | `Meja#1 terisi=false, PesananAktif=0` | **PASS** |
| **BB-14** | Persistensi File Handling | Positif | `src/com/pesanyuk/util/FileHandler.java`, `data/menu.txt`, `data/meja.txt`, `data/pesanan_aktif.txt`, `data/transaksi.txt` | Simpan `menu`, `meja`, `transaksi`, dan `pesanan_aktif` (a/n `"Rina"`, `"Pedas"`), lalu muat ulang | Seluruh data termuat kembali utuh termasuk nama pemesan dan level pedas | `Reload Menu=10, Meja=7, Trx=1, Aktif=1 (Rina, Pedas)` | **PASS** |

---

## 3. Pengujian Implementasi Konsep OOP (Sesuai Materi PBO)

Selain pengujian fungsionalitas antarmuka dan alur bisnis, dilakukan pula pengujian khusus untuk memverifikasi implementasi **6 pilar materi PBO** melalui `OOPBlackBoxTest`:

| ID Uji | Materi PBO yang Diuji | Lokasi / Direktori Kode Terkait | Skenario / Aksi Pengujian | Hasil yang Diharapkan | Output Aktual Teramati | Status |
|---|---|---|---|---|---|---|
| **OOP-01** | **Implementasi Class dan Object** | `src/com/pesanyuk/model/` (`Meja.java`, `Makanan.java`, `Minuman.java`, `Order.java`) | Instansiasi objek `Meja(1, 4)`, `Makanan("M001", ...)`, `Minuman("D001", ...)`, dan `Order("ORD-001", "Budi", 2, meja)` | Seluruh objek berhasil dibuat dengan constructor berparameter tanpa error | `Instansiasi Meja, Makanan, Minuman, Order berhasil` | **PASS** |
| **OOP-02** | **Implementasi Encapsulation** | `src/com/pesanyuk/model/MenuItem.java`, `src/com/pesanyuk/model/OrderItem.java` | Periksa modifier seluruh field di `MenuItem`, uji `makanan.setHarga(-1000)` (negatif) lalu `makanan.setHarga(25000)` | Semua field bertipe `private`; setter menolak harga negatif dan menerima harga valid | `Semua field MenuItem private; setHarga(-1000) ditolak; setHarga(25000) sukses` | **PASS** |
| **OOP-03** | **Implementasi Inheritance** | `src/com/pesanyuk/model/MenuItem.java`, `Makanan.java`, `Minuman.java` | Uji relasi `makanan instanceof MenuItem`, `minuman instanceof MenuItem`, serta akses method turunan (`getNama()`, `getId()`, `getHarga()`) dan atribut khusus (`getUkuran()`) | Subclass `Makanan` dan `Minuman` mewarisi seluruh atribut & method induk `MenuItem` | `Makanan & Minuman mewarisi MenuItem (akses getNama, getId, getHarga)` | **PASS** |
| **OOP-04** | **Implementasi Polymorphism** | `src/com/pesanyuk/model/Makanan.java`, `Minuman.java`, `PembayaranTunai.java`, `PembayaranQRIS.java`, `src/com/pesanyuk/manager/OrderManager.java` | Panggil `hitungHarga(2)` melalui referensi induk `MenuItem` (`Makanan` `25000` vs `Minuman` `5000` ukuran `L` +3000), serta panggil `bayar(66000)` melalui interface `Pembayaran` (`PembayaranTunai` & `PembayaranQRIS`) | `Makanan` menghasilkan `50000`, `Minuman(L)` menghasilkan `16000`; kedua metode pembayaran mengembalikan `true` | `hitungHarga(2): Makanan=50000, Minuman(L)=16000; Pembayaran Tunai & QRIS sukses` | **PASS** |
| **OOP-05** | **Implementasi Abstraction** | `src/com/pesanyuk/model/MenuItem.java`, `src/com/pesanyuk/model/Pembayaran.java` | Verifikasi deklarasi `MenuItem` sebagai `abstract class` dan `Pembayaran` sebagai `interface` | `MenuItem` bersifat abstrak (`Modifier.isAbstract`) dan `Pembayaran` bersifat interface (`isInterface()`) | `MenuItem=abstract class, Pembayaran=interface` | **PASS** |
| **OOP-06** | **Exception Handling & Collection** | `src/com/pesanyuk/exception/` (`InputTidakValidException.java`, `MenuNotFoundException.java`, `TidakAdaMejaException.java`, `UangKurangException.java`), `src/com/pesanyuk/manager/` (`MenuManager.java`, `MejaManager.java`, `OrderManager.java`) | Picu seluruh 4 Custom Exception (`InputTidakValidException`, `MenuNotFoundException`, `TidakAdaMejaException`, `UangKurangException`) dan uji proteksi `Collections.unmodifiableList` pada `menuMgr.getDaftarMenu().clear()` | Keempat exception tertangkap tepat; modifikasi langsung list dari luar ditolak dengan `UnsupportedOperationException` | `4 Custom Exception tertangkap; List unmodifiable terlindungi` | **PASS** |

---

## 4. Ringkasan Eksekusi

```text
RINGKASAN FUNGSIONAL : 14/14 SKENARIO BLACK-BOX TESTING LULUS (100%)
RINGKASAN MATERI OOP :  6/6  SKENARIO KONSEP OOP LULUS (100%)
TOTAL KESELURUHAN    : 20/20 SKENARIO LULUS (100%)
```

- **Total Skenario Diuji:** 20 skenario (14 skenario fungsional + 6 skenario implementasi konsep OOP)
- **Lulus (*PASS*):** 20 (100%)
- **Gagal (*FAIL*):** 0 (0%)

---

## 5. Kesimpulan Pengujian Black-Box

Seluruh fungsi utama dan implementasi materi PBO pada aplikasi **PesanYuk POS** telah berjalan sesuai spesifikasi kebutuhan. Penanganan kasus negatif (duplikasi ID, harga negatif, menu tidak ditemukan, kapasitas meja penuh, dan pembayaran tunai kurang) berhasil ditangani dengan *Custom Exception* yang tepat, seluruh prinsip OOP (*Class/Object*, *Encapsulation*, *Inheritance*, *Polymorphism*, *Abstraction*, *Exception Handling & Collection*) terbukti terimplementasi aktif, serta seluruh data transaksi dan pesanan aktif tersimpan persisten melalui `FileHandler`.
