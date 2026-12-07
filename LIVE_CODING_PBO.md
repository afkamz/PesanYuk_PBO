# Live Coding PBO — PesanYuk POS (15 Soal Edit Kode Java)

Mata kuliah: Pemrograman Berorientasi Objek
Proyek: **PesanYuk POS System** (`src/com/pesanyuk/`)
Mode: Dosen memberi instruksi, mahasiswa mengedit kode langsung, lalu compile & demo.

**Cara menjalankan:**
```bash
javac -d out $(find src -name "*.java")
java -cp out com.pesanyuk.Main --cli
```

---

## Soal 1 — Ubah tarif pajak restoran

**Instruksi dosen:** Pajak restoran naik dari 10% menjadi 11%. Ubah kode agar semua perhitungan pajak otomatis memakai 11%.

**File:** `src/com/pesanyuk/model/Order.java`

**Jawaban:**
```java
// Sebelumnya (baris ~16)
public static final double TARIF_PAJAK = 0.10; // 10% Pajak Restoran (PB1)

// Sesudah
public static final double TARIF_PAJAK = 0.11; // 11% Pajak Restoran (PB1)
```
**Penjelasan:** Seluruh method `hitungPajak()` memakai konstanta `TARIF_PAJAK`, cukup ubah satu nilai. Tidak perlu ubah `hitungTotal()`.

---

## Soal 2 — Tambah validasi minimum qty di `OrderItem`

**Instruksi dosen:** Pesanan minimum 1 item. Cegah `OrderItem` dibuat dengan qty kurang dari 1. Jika qty < 1, lempar `InputTidakValidException` dengan pesan `"Jumlah pesanan minimal 1 item."`

**File:** `src/com/pesanyuk/model/OrderItem.java`

**Jawaban:** Ubah konstruktor:
```java
public OrderItem(MenuItem item, int qty) throws InputTidakValidException {
    if (item == null) {
        throw new InputTidakValidException("Menu item tidak boleh null.");
    }
    if (qty < 1) {
        throw new InputTidakValidException("Jumlah pesanan minimal 1 item.");
    }
    this.item = item;
    this.qty = qty;
}
```
**Penjelasan:** Kondisi `qty <= 0` dan `qty < 1` sebenarnya sama untuk integer, tapi pesan error dibuat lebih spesifik sesuai permintaan.

---

## Soal 3 — Ubah batas maksimal minuman jadi ukuran "XL"

**Instruksi dosen:** Restoran sekarang menjual ukuran `XL` dengan tambahan harga Rp 6.000. Modifikasi class `Minuman` agar mendukung `XL`.

**File:** `src/com/pesanyuk/model/Minuman.java`

**Jawaban:**
```java
// 1. Di setUkuran(), tambahkan XL ke daftar ukuran valid
String u = ukuran.trim().toUpperCase();
if (u.equals("S") || u.equals("M") || u.equals("L") || u.equals("XL")) {
    this.ukuran = u;
} else {
    this.ukuran = "M";
}

// 2. Di getTambahanUkuran(), tambahkan case XL
switch (ukuran) {
    case "XL":
        return 6000.0;
    case "L":
        return 3000.0;
    case "S":
    case "M":
    default:
        return 0.0;
}
```
**Penjelasan:** `hitungHarga()` otomatis benar karena sudah memanggil `getTambahanUkuran()`.

---

## Soal 4 — Ubah alokasi meja dari Best-Fit menjadi First-Fit

**Instruksi dosen:** Ganti algoritma alokasi meja: pilih **meja kosong pertama** yang kapasitasnya cukup, bukan yang paling pas.

**File:** `src/com/pesanyuk/manager/MejaManager.java` — method `alokasiMeja`

**Jawaban:**
```java
public Meja alokasiMeja(int jumlahTamu) throws TidakAdaMejaException {
    if (jumlahTamu <= 0) {
        throw new IllegalArgumentException("Jumlah tamu minimal 1 orang.");
    }

    // First-Fit: meja kosong pertama yang kapasitasnya mencukupi
    for (Meja m : daftarMeja) {
        if (!m.isTerisi() && m.getKapasitas() >= jumlahTamu) {
            m.setTerisi(true);
            return m;
        }
    }

    throw new TidakAdaMejaException(
            String.format("Maaf, tidak tersedia meja kosong untuk %d orang. Semua meja yang sesuai sedang penuh.",
                    jumlahTamu));
}
```
**Penjelasan:** Hapus variabel `kapasitasTerkecil` dan `mejaTerpilih`. Return segera pada meja pertama yang cocok.

---

## Soal 5 — Buat class baru: `PembayaranDebit`

**Instruksi dosen:** Tambah metode pembayaran baru bernama `PembayaranDebit` yang mengimplementasikan interface `Pembayaran` dengan nomor kartu `**** **** **** 1234`.

**File baru:** `src/com/pesanyuk/model/PembayaranDebit.java`

**Jawaban:**
```java
package com.pesanyuk.model;

import com.pesanyuk.exception.UangKurangException;

public class PembayaranDebit implements Pembayaran {
    private String nomorKartu;
    private boolean terkonfirmasi;
    private double jumlahDibayar;

    public PembayaranDebit() {
        this.nomorKartu = "**** **** **** 1234";
        this.terkonfirmasi = false;
        this.jumlahDibayar = 0.0;
    }

    @Override
    public boolean bayar(double total) throws UangKurangException {
        this.jumlahDibayar = total;
        this.terkonfirmasi = true;
        return true;
    }

    @Override
    public String getNamaMetode() {
        return "Debit";
    }

    @Override
    public String getDetailPembayaran() {
        return String.format("Metode: Debit | Kartu: %s | Status: %s",
                nomorKartu, terkonfirmasi ? "LUNAS" : "PENDING");
    }
}
```
**Penjelasan:** Cukup implement 3 method interface. Setelah itu bisa dipakai: `orderManager.prosesBayar(order, new PembayaranDebit())`.

---

## Soal 6 — Tambah menu diskon di `Makanan`

**Instruksi dosen:** Tambahkan diskon persen untuk makanan. Field `diskonPersen` default 0. Jika > 0, harga akhir dikurangi diskon.

**File:** `src/com/pesanyuk/model/Makanan.java`

**Jawaban:**
```java
private String tingkatPedas;
private double diskonPersen = 0.0; // default 0%

public void setDiskonPersen(double diskonPersen) {
    if (diskonPersen >= 0 && diskonPersen <= 100) {
        this.diskonPersen = diskonPersen;
    }
}

public double getDiskonPersen() {
    return diskonPersen;
}

@Override
public double hitungHarga(int qty) {
    double hargaNormal = getHarga() * qty;
    return hargaNormal - (hargaNormal * diskonPersen / 100.0);
}
```
**Penjelasan:** `hitungHarga()` tetap method yang sama (polymorphism aman). `toString()` boleh ditambah info diskon.

---

## Soal 7 — Ubah format struk: tampilkan nama pemesan

**Instruksi dosen:** Cetak nama pemesan pada struk transaksi tepat di bawah nomor meja.

**File:** `src/com/pesanyuk/model/Transaksi.java` — method `generateStruk()`

**Jawaban:** Tambah satu baris setelah baris `No. Meja`:
```java
sb.append(String.format("No. Meja      : #%d (%d Tamu)\n",
        order.getMeja().getNomor(), order.getJumlahTamu()));
// Tambahan:
sb.append(String.format("Nama Pemesan  : %s\n", order.getNamaPemesan()));
```
**Penjelasan:** Field `namaPemesan` sudah ada di `Order` dengan getter `getNamaPemesan()`.

---

## Soal 8 — Tambah pesan error pada `MenuManager` untuk ID ganda

**Instruksi dosen:** Saat admin menambah menu dengan ID yang sudah ada, tampilkan pesan: `"ID menu duplikat: [id]. Gunakan ID lain."`

**File:** `src/com/pesanyuk/manager/MenuManager.java` — method `tambah`

**Jawaban:**
```java
public void tambah(MenuItem item) throws InputTidakValidException {
    if (item == null) {
        throw new InputTidakValidException("Item menu tidak boleh null.");
    }
    for (MenuItem m : daftarMenu) {
        if (m.getId().equalsIgnoreCase(item.getId())) {
            throw new InputTidakValidException(
                    "ID menu duplikat: " + item.getId() + ". Gunakan ID lain.");
        }
    }
    daftarMenu.add(item);
}
```
**Penjelasan:** Cukup ubah string pesan. Pola pengecekan duplikasi sudah ada.

---

## Soal 9 — Buat method baru `hitungDiskonTotal()` di `Order`

**Instruksi dosen:** Tambah method untuk menghitung total diskon seluruh item makanan dalam order (asumsi: diskon per item sudah di-set lewat `Makanan.setDiskonPersen`).

**File:** `src/com/pesanyuk/model/Order.java`

**Jawaban:**
```java
public double hitungDiskonTotal() {
    double diskon = 0;
    for (OrderItem oi : daftarItem) {
        MenuItem item = oi.getItem();
        if (item instanceof Makanan) {
            double hargaNormal = item.getHarga() * oi.getQty();
            double hargaDiskon = item.hitungHarga(oi.getQty()); // sudah termasuk diskon
            diskon += (hargaNormal - hargaDiskon);
        }
    }
    return diskon;
}
```
**Penjelasan:** Pola `instanceof Makanan` dipakai juga di `Transaksi.generateStruk()` dan `Main.tampilkanTabelMenu()`.

---

## Soal 10 — Ubah default ukuran minuman dari "M" menjadi "S"

**Instruksi dosen:** Jika admin mengosongkan input ukuran, otomatis menjadi `S` (bukan `M`).

**File:** `src/com/pesanyuk/model/Minuman.java` — method `setUkuran`

**Jawaban:**
```java
public void setUkuran(String ukuran) {
    if (ukuran == null || ukuran.trim().isEmpty()) {
        this.ukuran = "S"; // default ke Small
    } else {
        String u = ukuran.trim().toUpperCase();
        if (u.equals("S") || u.equals("M") || u.equals("L") || u.equals("XL")) {
            this.ukuran = u;
        } else {
            this.ukuran = "S"; // default ke Small jika tidak dikenal
        }
    }
}
```
**Penjelasan:** Ubah 2 tempat: `else` kosong dan `else` nilai tidak dikenal.

---

## Soal 11 — Tambah method `totalItem()` di `Order`

**Instruksi dosen:** Buat method yang mengembalikan **total jumlah qty** seluruh item (misal 2 nasi + 3 es teh = 5).

**File:** `src/com/pesanyuk/model/Order.java`

**Jawaban:**
```java
public int totalItem() {
    int total = 0;
    for (OrderItem oi : daftarItem) {
        total += oi.getQty();
    }
    return total;
}
```
**Penjelasan:** Beda dengan `daftarItem.size()` (jumlah jenis menu). Ini jumlah total qty.

---

## Soal 12 — Tambah menu opsi pembayaran QRIS baru di `Main`

**Instruksi dosen:** Pada menu pembayaran di `Main`, tambahkan opsi `[3] Debit` yang memakai class `PembayaranDebit` dari Soal 5.

**File:** `src/com/pesanyuk/Main.java` — method `alurBuatPesananInteraktif`, bagian Langkah 4

**Jawaban:**
```java
// Tambah di menu tampil:
System.out.println(" [3] Debit Card");

// Tambah cabang else-if setelah metode.equals("2"):
} else if (metode.equals("3")) {
    pembayaran = new PembayaranDebit();
    System.out.println("\n[DEBIT] Silakan gesek kartu pada mesin EDC...");
    System.out.print("Tekan ENTER setelah transaksi berhasil...");
    scanner.nextLine();
}
```
**Penjelasan:** Pola sama seperti opsi QRIS — buat objek implementasi `Pembayaran`, lalu serahkan ke `orderManager.prosesBayar()`.

---

## Soal 13 — Ubah exception `UangKurangException` jadi RuntimeException

**Instruksi dosen:** Sederhanakan: ubah `UangKurangException` agar menjadi unchecked exception (`RuntimeException`), lalu hapus `throws` di method yang tidak perlu.

**File:** `src/com/pesanyuk/exception/UangKurangException.java`

**Jawaban:**
```java
public class UangKurangException extends RuntimeException { // sebelumnya: Exception
    private final double kekurangan;

    public UangKurangException(String message, double kekurangan) {
        super(message);
        this.kekurangan = kekurangan;
    }

    public UangKurangException(String message) {
        this(message, 0.0);
    }

    public double getKekurangan() {
        return kekurangan;
    }
}
```
**Penjelasan:**
- `catch (UangKurangException e)` di `Main` & `OrderManager` tetap berfungsi.
- Deklarasi `throws UangKurangException` boleh ditinggalkan (boleh tetap ada, tidak error).
- `Pembayaran.bayar()`, `PembayaranTunai.bayar()`, `OrderManager.prosesBayar()` tetap kompil.

---

## Soal 14 — Tambah fitur hapus item dari `Main` (menu hapus item)

**Instruksi dosen:** Di alur pemesanan, setelah pelanggan pilih menu, tawarkan hapus item dari keranjang dengan menambah method baru `hapusItem` dipanggil dari `Main`.

**File:** `src/com/pesanyuk/model/Order.java` (sudah ada) + `src/com/pesanyuk/Main.java`

**Jawaban:**

`Order.hapusItem()` **sudah ada**:
```java
public boolean hapusItem(String menuId) {
    if (menuId == null) return false;
    return daftarItem.removeIf(orderItem ->
            orderItem.getItem().getId().equalsIgnoreCase(menuId.trim()));
}
```

Tambahkan di `Main`, setelah blok pilihan menu (sebelum `Ingin menambah menu lain?`):
```java
System.out.print("Hapus item dari keranjang? (ID menu / 'tidak'): ");
String hapusId = scanner.nextLine().trim();
if (!hapusId.equalsIgnoreCase("tidak") && !hapusId.isEmpty()) {
    if (order.hapusItem(hapusId)) {
        System.out.println("[V] Item " + hapusId + " dihapus.");
    } else {
        System.out.println("[!] Item tidak ditemukan di keranjang.");
    }
}
```
**Penjelasan:** `hapusItem` mengembalikan `boolean` — false berarti ID tidak cocok.

---

## Soal 15 — Ubah `MejaManager` jadi `Comparable<Meja>` (sorting)

**Instruksi dosen:** Buat daftar meja terurut berdasarkan nomor saat ditampilkan. Implementasikan `Comparable<Meja>` di class `Meja`.

**File:** `src/com/pesanyuk/model/Meja.java`

**Jawaban:**
```java
public class Meja implements Comparable<Meja> {
    // ... field & method existing ...

    @Override
    public int compareTo(Meja other) {
        return Integer.compare(this.nomor, other.nomor);
    }
}
```

Lalu di `MejaManager.inisialisasiMejaDefault()` atau `getDaftarMeja()`, tambahkan sorting:
```java
public List<Meja> getDaftarMeja() {
    List<Meja> sorted = new ArrayList<>(daftarMeja);
    Collections.sort(sorted); // memakai compareTo()
    return Collections.unmodifiableList(sorted);
}
```
**Penjelasan:** `Collections.sort()` otomatis memakai `compareTo()`. Alternatif: `Comparator.comparingInt(Meja::getNomor)`.

---

## Soal 16 — Ubah default nama pemesan di Order

**Instruksi dosen:** Saat admin tidak mengisi nama pemesan, tampilkan `"Pelanggan"` bukan `"Tamu"`.

**File:** `src/com/pesanyuk/model/Order.java` — konstruktor dan setter

**Jawaban:**
```java
// Di konstruktor Order(String idOrder, String namaPemesan, int jumlahTamu, Meja meja)
this.namaPemesan = (namaPemesan == null || namaPemesan.trim().isEmpty()) ? "Pelanggan" : namaPemesan.trim();

// Di setter setNamaPemesan
public void setNamaPemesan(String namaPemesan) {
    this.namaPemesan = (namaPemesan == null || namaPemesan.trim().isEmpty()) ? "Pelanggan" : namaPemesan.trim();
}
```
**Penjelasan:** Cukup ganti string default dari `"Tamu"` ke `"Pelanggan"` di 2 tempat.

---

## Soal 17 — Tambah validasi harga nol di MenuItem

**Instruksi dosen:** Harga menu tidak boleh nol (0) atau negatif. Ubah validasi agar `harga <= 0` dianggap invalid.

**File:** `src/com/pesanyuk/model/MenuItem.java` — konstruktor dan `setHarga`

**Jawaban:**
```java
// Di konstruktor
if (harga <= 0) {
    throw new InputTidakValidException("Harga menu harus lebih dari 0.");
}

// Di setHarga
public void setHarga(double harga) throws InputTidakValidException {
    if (harga <= 0) {
        throw new InputTidakValidException("Harga menu harus lebih dari 0.");
    }
    this.harga = harga;
}
```
**Penjelasan:** Ubah `harga < 0` menjadi `harga <= 0` serta perbaiki pesan error.

---

## Soal 18 — Tambah batas maksimal kapasitas meja

**Instruksi dosen:** Kapasitas meja maksimum 20 orang. Jika melebihi, lempar `InputTidakValidException`.

**File:** `src/com/pesanyuk/model/Meja.java` — konstruktor dan `setKapasitas`

**Jawaban:**
```java
// Di konstruktor Meja(int nomor, int kapasitas)
if (kapasitas <= 0) {
    throw new InputTidakValidException("Kapasitas meja harus minimal 1 orang.");
}
if (kapasitas > 20) {
    throw new InputTidakValidException("Kapasitas meja maksimal 20 orang.");
}
this.kapasitas = kapasitas;

// Di setKapasitas
public void setKapasitas(int kapasitas) throws InputTidakValidException {
    if (kapasitas <= 0) {
        throw new InputTidakValidException("Kapasitas meja harus minimal 1 orang.");
    }
    if (kapasitas > 20) {
        throw new InputTidakValidException("Kapasitas meja maksimal 20 orang.");
    }
    this.kapasitas = kapasitas;
}
```
**Penjelasan:** Tambah cek batas atas setelah cek batas bawah.

---

## Soal 19 — Buat method cari menu berdasarkan rentang harga

**Instruksi dosen:** Tambah method `cariByRentangHarga(double min, double max)` di `MenuManager` yang mengembalikan daftar menu dengan harga antara min dan max (inklusif).

**File:** `src/com/pesanyuk/manager/MenuManager.java`

**Jawaban:**
```java
public ArrayList<MenuItem> cariByRentangHarga(double min, double max) {
    ArrayList<MenuItem> hasil = new ArrayList<>();
    for (MenuItem item : daftarMenu) {
        if (item.getHarga() >= min && item.getHarga() <= max) {
            hasil.add(item);
        }
    }
    return hasil;
}
```
**Penjelasan:** Iterasi `daftarMenu`, filter dengan `>= min && <= max`, kumpulkan ke list baru.

---

## Soal 20 — Ubah validasi ukuran minuman agar XL wajib valid

**Instruksi dosen:** Jika input ukuran bukan S/M/L/XL, jangan default ke M. Lempar `InputTidakValidException` dengan pesan `"Ukuran minuman tidak valid: [input]"`.

**File:** `src/com/pesanyuk/model/Minuman.java` — `setUkuran`

**Jawaban:**
```java
public void setUkuran(String ukuran) throws InputTidakValidException {
    if (ukuran == null || ukuran.trim().isEmpty()) {
        throw new InputTidakValidException("Ukuran minuman tidak boleh kosong.");
    }
    String u = ukuran.trim().toUpperCase();
    if (u.equals("S") || u.equals("M") || u.equals("L") || u.equals("XL")) {
        this.ukuran = u;
    } else {
        throw new InputTidakValidException("Ukuran minuman tidak valid: " + ukuran.trim());
    }
}
```
**Penjelasan:** Hapus fallback default ke M. Input tidak dikenal sekarang menghasilkan exception. Konstruktor `Minuman(...)` memanggil `setUkuran`, jadi otomatis tervalidasi.

---

## Rubrik Penilaian Live Coding

| Kriteria | Bobot |
|---|---|
| Kode kompil tanpa error | 30% |
| Logika sesuai instruksi | 30% |
| Pemahaman konsep OOP (inheritance/polymorphism/encapsulation/exception) | 25% |
| Kode rapi & penjelasan singkat | 15% |

**Konsep OOP yang tercakup:** Abstraction (`MenuItem`, `Pembayaran`), Inheritance (`Makanan`/`Minuman` extends `MenuItem`), Polymorphism (`hitungHarga`, `bayar`), Encapsulation (getter/setter + validasi), Exception Handling (`InputTidakValidException`, `UangKurangException`), Interface Implementation (`PembayaranTunai`, `PembayaranQRIS`).
