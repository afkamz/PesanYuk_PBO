# Panduan Presentasi & Lokasi Kode Konsep OOP — PesanYuk POS

Dokumen ini memetakan lokasi implementasi setiap konsep Pemrograman Berorientasi Objek (PBO) di proyek **PesanYuk POS** beserta cuplikan kode, nomor baris, dan penjelasannya untuk kebutuhan tanya-jawab dengan dosen.

---

## 1. Implementasi Class dan Object

### Pengertian Singkat
- **Class**: cetak biru (blueprint) yang mendefinisikan atribut (field) dan perilaku (method).
- **Object**: instansiasi nyata dari class yang dibuat menggunakan keyword `new`.

### Lokasi Class (Blueprint)
Seluruh blueprint model berada di package `com.pesanyuk.model` dan manager di `com.pesanyuk.manager`:
- `src/com/pesanyuk/model/Meja.java` (baris 9–66)
- `src/com/pesanyuk/model/Makanan.java` (baris 9–55)
- `src/com/pesanyuk/model/Minuman.java` (baris 10–77)
- `src/com/pesanyuk/model/Order.java` (baris 15–154)
- `src/com/pesanyuk/model/OrderItem.java` (baris 9–64)
- `src/com/pesanyuk/model/Transaksi.java` (baris 10–119)

### Lokasi Pembuatan Object (Instansiasi)

**1. `src/com/pesanyuk/Main.java` (baris 93–96)** — inisialisasi objek manager saat aplikasi mulai:
```java
mejaManager = new MejaManager();
menuManager = new MenuManager();
orderManager = new OrderManager(mejaManager);
```

**2. `src/com/pesanyuk/manager/MejaManager.java` (baris 102–108)** — pembuatan object `Meja`:
```java
tambahMeja(new Meja(1, 2));
tambahMeja(new Meja(2, 2));
tambahMeja(new Meja(3, 4));
// ...
```

**3. `src/com/pesanyuk/manager/MenuManager.java` (baris 122–132)** — pembuatan object `Makanan` dan `Minuman`:
```java
tambah(new Makanan("M001", "Nasi Goreng Spesial", 22000, "Sedang"));
tambah(new Minuman("D001", "Es Teh Manis", 5000, "M"));
```

**4. `src/com/pesanyuk/manager/OrderManager.java` (baris 73 & 127–133)** — pembuatan object `Order` dan `Transaksi`:
```java
return new Order(idOrder, jumlahTamu, meja);
// ...
Transaksi transaksi = new Transaksi(
        idTransaksi,
        order,
        total,
        pembayaran.getNamaMetode(),
        pembayaran.getDetailPembayaran()
);
```

### Fungsi
Memisahkan entitas dunia nyata (meja, menu makanan/minuman, pesanan, transaksi) menjadi modul mandiri yang punya state dan perilaku masing-masing.

---

## 2. Implementasi Encapsulation

### Pengertian Singkat
Menyembunyikan data internal (`private` field) dan hanya mengizinkan akses/perubahan melalui method publik (`getter`/`setter`) yang disertai validasi agar data tidak rusak.

### Lokasi & Kode

**1. `src/com/pesanyuk/model/MenuItem.java` (baris 10–69)**
```java
private String id;
private String nama;
private double harga;
private String gambarPath = "";

public String getNama() {
    return nama;
}

public void setHarga(double harga) throws InputTidakValidException {
    if (harga < 0) {
        throw new InputTidakValidException("Harga menu tidak boleh negatif.");
    }
    this.harga = harga;
}
```
**Fungsi:** Mencegah harga diubah langsung dari luar class menjadi nilai negatif.

**2. `src/com/pesanyuk/model/Meja.java` (baris 10–59)**
```java
private int nomor;
private int kapasitas;
private boolean terisi;

public void setKapasitas(int kapasitas) throws InputTidakValidException {
    if (kapasitas <= 0) {
        throw new InputTidakValidException("Kapasitas meja harus minimal 1 orang.");
    }
    this.kapasitas = kapasitas;
}

public boolean isTerisi() {
    return terisi;
}

public void setTerisi(boolean terisi) {
    this.terisi = terisi;
}
```
**Fungsi:** Menjaga agar nomor & kapasitas meja selalu positif dan status `terisi` terkontrol.

**3. `src/com/pesanyuk/model/Order.java` (baris 88–90)** — Encapsulation pada Collection:
```java
private ArrayList<OrderItem> daftarItem;

public List<OrderItem> getDaftarItem() {
    return Collections.unmodifiableList(daftarItem);
}
```
**Fungsi:** Melindungi `daftarItem` agar class luar tidak bisa memodifikasi list secara langsung (`add`/`remove` langsung); perubahan wajib lewat `tambahItem()` dan `hapusItem()`.

---

## 3. Implementasi Inheritance

### Pengertian Singkat
Pewarisan sifat (atribut dan method) dari class induk (superclass) ke class anak (subclass) menggunakan keyword `extends`, sehingga kode umum tidak perlu ditulis ulang.

### Lokasi & Kode

**Superclass:** `src/com/pesanyuk/model/MenuItem.java` (baris 9)
```java
public abstract class MenuItem {
    private String id;
    private String nama;
    private double harga;
    // getter, setter, constructor...
}
```

**Subclass 1:** `src/com/pesanyuk/model/Makanan.java` (baris 9–19)
```java
public class Makanan extends MenuItem {
    private String tingkatPedas;

    public Makanan(String id, String nama, double harga, String tingkatPedas) throws InputTidakValidException {
        super(id, nama, harga); // memanggil constructor MenuItem
        // ...
    }
}
```

**Subclass 2:** `src/com/pesanyuk/model/Minuman.java` (baris 10–16)
```java
public class Minuman extends MenuItem {
    private String ukuran; // "S", "M", "L"

    public Minuman(String id, String nama, double harga, String ukuran) throws InputTidakValidException {
        super(id, nama, harga); // memanggil constructor MenuItem
        setUkuran(ukuran);
    }
}
```

**Exception Inheritance:** `src/com/pesanyuk/exception/*.java`
Semua custom exception mewarisi `Exception`, contoh `InputTidakValidException.java` (baris 7):
```java
public class InputTidakValidException extends Exception {
    public InputTidakValidException(String message) {
        super(message);
    }
}
```

### Fungsi
`Makanan` dan `Minuman` otomatis mewarisi `id`, `nama`, `harga`, `gambarPath`, beserta validasinya dari `MenuItem`, lalu menambahkan atribut khusus masing-masing (`tingkatPedas` dan `ukuran`).

---

## 4. Implementasi Polymorphism

### Pengertian Singkat
Satu interface atau method yang sama dapat berperilaku berbeda tergantung objek aktual yang dipanggil saat runtime (Method Overriding & Dynamic Dispatch).

### Lokasi & Kode

#### A. Polymorphism pada `MenuItem` (`hitungHarga`, `getKategori`, `getAtributKhusus`)

**1. `src/com/pesanyuk/model/Makanan.java` (baris 35–48):**
```java
@Override
public double hitungHarga(int qty) {
    return getHarga() * qty;
}

@Override
public String getKategori() {
    return "Makanan";
}
```

**2. `src/com/pesanyuk/model/Minuman.java` (baris 57–65):**
```java
@Override
public double hitungHarga(int qty) {
    return (getHarga() + getTambahanUkuran()) * qty; // ukuran L tambah Rp 3.000
}

@Override
public String getKategori() {
    return "Minuman";
}
```

**3. Pemanggilan Polimorfik di `src/com/pesanyuk/model/OrderItem.java` (baris 56–58):**
```java
public double getSubtotal() {
    return item.hitungHarga(qty); // otomatis memanggil versi Makanan atau Minuman
}
```

#### B. Polymorphism pada `Pembayaran` (`bayar`, `getNamaMetode`, `getDetailPembayaran`)

**1. `src/com/pesanyuk/model/PembayaranTunai.java` (baris 44–56):**
```java
@Override
public boolean bayar(double total) throws UangKurangException {
    if (uangDiterima < total) {
        // lempar UangKurangException
    }
    this.kembalian = uangDiterima - total;
    return true;
}
```

**2. `src/com/pesanyuk/model/PembayaranQRIS.java` (baris 43–49):**
```java
@Override
public boolean bayar(double total) throws UangKurangException {
    this.jumlahDibayar = total;
    this.terkonfirmasi = true;
    return true;
}
```

**3. Pemanggilan Polimorfik di `src/com/pesanyuk/manager/OrderManager.java` (baris 101–117):**
```java
public Transaksi prosesBayar(Order order, Pembayaran pembayaran)
        throws UangKurangException, InputTidakValidException {
    // ...
    double total = order.hitungTotal();
    boolean sukses = pembayaran.bayar(total); // eksekusi sesuai instance (Tunai / QRIS)
```

### Fungsi
`OrderItem` dan `OrderManager` tidak perlu `if-else` cek tipe menu atau tipe pembayaran; cukup panggil `item.hitungHarga(qty)` atau `pembayaran.bayar(total)`.

---

## 5. Implementasi Abstraction

### Pengertian Singkat
Menyembunyikan detail implementasi dan hanya mendefinisikan kontrak/kerangka method yang wajib diimplementasikan oleh subclass atau class pelaksana. Proyek ini menggunakan **Abstract Class** dan **Interface**.

### Lokasi & Kode

#### A. Abstract Class: `src/com/pesanyuk/model/MenuItem.java` (baris 9 & 83–93)
```java
public abstract class MenuItem {
    // field & method konkret...

    public abstract double hitungHarga(int qty);
    public abstract String getKategori();
    public abstract String getAtributKhusus();
}
```
**Fungsi:** `MenuItem` tidak bisa diinstansiasi langsung (`new MenuItem(...)` dilarang). Subclass wajib mengisi implementasi 3 method abstrak tersebut.

#### B. Interface: `src/com/pesanyuk/model/Pembayaran.java` (baris 9–27)
```java
public interface Pembayaran {
    boolean bayar(double total) throws UangKurangException;
    String getNamaMetode();
    String getDetailPembayaran();
}
```
**Diimplementasikan oleh:**
- `src/com/pesanyuk/model/PembayaranTunai.java` (baris 10): `public class PembayaranTunai implements Pembayaran`
- `src/com/pesanyuk/model/PembayaranQRIS.java` (baris 10): `public class PembayaranQRIS implements Pembayaran`

**Fungsi:** Menjadi kontrak standar bagi seluruh metode pembayaran sehingga jika ada metode baru (misal Debit/E-Wallet), `OrderManager` tidak perlu diubah.

---

## 6. Implementasi Exception Handling dan Collection

### A. Exception Handling

#### Pengertian Singkat
Mekanisme menangani kondisi error/tidak normal secara terstruktur menggunakan `try-catch`, `throw`, `throws`, dan Custom Exception agar program tidak langsung crash.

#### Lokasi Custom Exception (`src/com/pesanyuk/exception/`)
1. `InputTidakValidException.java` — input kosong, angka negatif, atau duplikat ID.
2. `UangKurangException.java` — uang tunai kurang dari total tagihan (menyimpan field `kekurangan` di baris 8–21).
3. `TidakAdaMejaException.java` — tidak ada meja kosong yang kapasitasnya cukup.
4. `MenuNotFoundException.java` — ID menu tidak ditemukan saat pencarian/ubah/hapus.

#### Contoh `throw` & `throws`
- `src/com/pesanyuk/manager/MejaManager.java` (baris 59–80):
```java
public Meja alokasiMeja(int jumlahTamu) throws TidakAdaMejaException {
    // ...
    if (mejaTerpilih == null) {
        throw new TidakAdaMejaException(
                String.format("Maaf, tidak tersedia meja kosong untuk %d orang...", jumlahTamu));
    }
    ...
}
```
- `src/com/pesanyuk/model/PembayaranTunai.java` (baris 45–53):
```java
if (uangDiterima < total) {
    double kurang = total - uangDiterima;
    throw new UangKurangException(..., kurang);
}
```

#### Contoh `try-catch`
- `src/com/pesanyuk/Main.java` (baris 152–170): menangani `NumberFormatException`, `TidakAdaMejaException`, dan `InputTidakValidException` saat input tamu.
- `src/com/pesanyuk/Main.java` (baris 256–272): menangani `UangKurangException` saat pembayaran tunai.
- `src/com/pesanyuk/Main.java` (baris 460–465): skenario demo menangkap `UangKurangException`.

---

### B. Collection Framework

#### Pengertian Singkat
Struktur data dinamis (`ArrayList`, `List`, `Collections`) untuk menyimpan dan mengelola kumpulan objek tanpa batas ukuran tetap seperti array biasa.

#### Lokasi & Kode

| File | Baris | Deklarasi Collection | Fungsi |
|---|---|---|---|
| `MenuManager.java` | 18 | `private ArrayList<MenuItem> daftarMenu;` | Menyimpan seluruh daftar menu restoran |
| `MejaManager.java` | 17 | `private ArrayList<Meja> daftarMeja;` | Menyimpan daftar meja & status terisi/kosong |
| `Order.java` | 23 | `private ArrayList<OrderItem> daftarItem;` | Keranjang item yang dipesan pada satu order |
| `OrderManager.java` | 22–23 | `private ArrayList<Transaksi> riwayatTransaksi;`<br>`private ArrayList<Order> pesananAktif;` | Menyimpan riwayat lunas & pesanan yang masih berjalan |

#### Operasi Collection yang Dipakai
- **Tambah (`add`):** `MenuManager.java:33`, `Order.java:113`
- **Hapus kondisional (`removeIf`):** `MenuManager.java:50`, `Order.java:121`:
  ```java
  return daftarItem.removeIf(orderItem -> orderItem.getItem().getId().equalsIgnoreCase(menuId.trim()));
  ```
- **Iterasi (`for-each`):** `MejaManager.java:67`, `Order.java:129`, `MenuManager.java:76`
- **Proteksi Read-Only (`Collections.unmodifiableList`):** `MenuManager.java:87`, `MejaManager.java:37`, `Order.java:89`, `OrderManager.java:55,146`

---

## Ringkasan Cepat untuk Tanya Jawab Dosen

| Konsep OOP | File Utama | Bukti Kode Kunci |
|---|---|---|
| **Class & Object** | `model/*.java`, `Main.java` | `new Meja(...)`, `new Makanan(...)`, `new Order(...)` |
| **Encapsulation** | `MenuItem.java`, `Meja.java`, `Order.java` | Field `private`, validasi di setter, `Collections.unmodifiableList` |
| **Inheritance** | `Makanan.java`, `Minuman.java` | `extends MenuItem`, pemanggilan `super(id, nama, harga)` |
| **Polymorphism** | `OrderItem.java`, `OrderManager.java` | `item.hitungHarga(qty)` dan `pembayaran.bayar(total)` |
| **Abstraction** | `MenuItem.java`, `Pembayaran.java` | `abstract class MenuItem`, `interface Pembayaran` |
| **Exception Handling** | `exception/*.java`, `Main.java` | 4 custom exception (`throw`, `throws`, `try-catch`) |
| **Collection** | `MenuManager.java`, `MejaManager.java`, `OrderManager.java`, `Order.java` | `ArrayList<...>`, `List<...>`, `removeIf`, `unmodifiableList` |
