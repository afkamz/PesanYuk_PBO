package com.pesanyuk.util;

import com.pesanyuk.exception.InputTidakValidException;
import com.pesanyuk.exception.MenuNotFoundException;
import com.pesanyuk.manager.MejaManager;
import com.pesanyuk.manager.MenuManager;
import com.pesanyuk.model.*;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Utility class untuk membaca dan menyimpan data Menu, Meja, dan Transaksi ke file teks (.txt).
 * Menerapkan format sesuai spesifikasi perancangan sistem Bab 3.5.
 */
public class FileHandler {
    private static final String DATA_DIR = "data";
    private static final String MENU_FILE = DATA_DIR + "/menu.txt";
    private static final String MEJA_FILE = DATA_DIR + "/meja.txt";
    private static final String TRANSAKSI_FILE = DATA_DIR + "/transaksi.txt";
    private static final String PESANAN_AKTIF_FILE = DATA_DIR + "/pesanan_aktif.txt";
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    static {
        try {
            Files.createDirectories(Paths.get(DATA_DIR));
        } catch (IOException e) {
            System.err.println("Gagal membuat direktori data: " + e.getMessage());
        }
    }

    // ==================== KELOLA MENU ====================

    public static void simpanMenu(List<MenuItem> daftarMenu) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(MENU_FILE))) {
            for (MenuItem item : daftarMenu) {
                // Format: id;kategori;nama;harga;atribut(pedas/ukuran);gambarPath
                String gambar = (item.getGambarPath() != null) ? item.getGambarPath().replace(";", "") : "";
                String baris = String.format("%s;%s;%s;%.0f;%s;%s",
                        item.getId(),
                        item.getKategori(),
                        item.getNama(),
                        item.getHarga(),
                        item.getAtributKhusus(),
                        gambar
                );
                writer.write(baris);
                writer.newLine();
            }
        }
    }

    public static ArrayList<MenuItem> muatMenu() throws IOException {
        ArrayList<MenuItem> list = new ArrayList<>();
        File file = new File(MENU_FILE);
        if (!file.exists()) {
            return list;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(";", -1);
                if (parts.length >= 5) {
                    String id = parts[0];
                    String kategori = parts[1];
                    String nama = parts[2];
                    double harga = Double.parseDouble(parts[3]);
                    String atribut = parts[4];
                    String gambarPath = (parts.length >= 6) ? parts[5].trim() : "";

                    try {
                        MenuItem item = null;
                        if ("Makanan".equalsIgnoreCase(kategori)) {
                            item = new Makanan(id, nama, harga, atribut);
                        } else if ("Minuman".equalsIgnoreCase(kategori)) {
                            item = new Minuman(id, nama, harga, atribut);
                        }
                        if (item != null) {
                            item.setGambarPath(gambarPath);
                            list.add(item);
                        }
                    } catch (InputTidakValidException e) {
                        System.err.println("Lewati menu tidak valid: " + e.getMessage());
                    }
                }
            }
        }
        return list;
    }

    // ==================== KELOLA MEJA ====================

    public static void simpanMeja(List<Meja> daftarMeja) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(MEJA_FILE))) {
            for (Meja meja : daftarMeja) {
                // Format: nomor;kapasitas;terisi
                String baris = String.format("%d;%d;%b",
                        meja.getNomor(),
                        meja.getKapasitas(),
                        meja.isTerisi()
                );
                writer.write(baris);
                writer.newLine();
            }
        }
    }

    public static ArrayList<Meja> muatMeja() throws IOException {
        ArrayList<Meja> list = new ArrayList<>();
        File file = new File(MEJA_FILE);
        if (!file.exists()) {
            return list;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(";");
                if (parts.length >= 3) {
                    try {
                        int nomor = Integer.parseInt(parts[0]);
                        int kapasitas = Integer.parseInt(parts[1]);
                        boolean terisi = Boolean.parseBoolean(parts[2]);
                        list.add(new Meja(nomor, kapasitas, terisi));
                    } catch (InputTidakValidException | NumberFormatException e) {
                        System.err.println("Lewati meja tidak valid: " + e.getMessage());
                    }
                }
            }
        }
        return list;
    }

    // ==================== KELOLA TRANSAKSI ====================

    public static void simpanTransaksi(List<Transaksi> daftarTransaksi) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(TRANSAKSI_FILE))) {
            for (Transaksi t : daftarTransaksi) {
                // Format ringkas baris transaksi:
                // idTransaksi;waktu;nomorMeja;jumlahTamu;total;metode;detailPembayaran;namaPemesan
                String namaPemesan = (t.getOrder() != null && t.getOrder().getNamaPemesan() != null)
                        ? t.getOrder().getNamaPemesan().replace(";", ",")
                        : "Tamu";
                String baris = String.format("%s;%s;%d;%d;%.0f;%s;%s;%s",
                        t.getIdTransaksi(),
                        t.getWaktuFormat(),
                        t.getOrder().getMeja().getNomor(),
                        t.getOrder().getJumlahTamu(),
                        t.getTotal(),
                        t.getMetode(),
                        t.getDetailPembayaran().replace(";", ","),
                        namaPemesan
                );
                writer.write(baris);
                writer.newLine();
            }
        }
    }

    public static ArrayList<Transaksi> muatTransaksi(MejaManager mejaManager) throws IOException {
        ArrayList<Transaksi> list = new ArrayList<>();
        File file = new File(TRANSAKSI_FILE);
        if (!file.exists()) {
            return list;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(";");
                if (parts.length >= 7) {
                    try {
                        String idTransaksi = parts[0].trim();
                        LocalDateTime waktu = LocalDateTime.parse(parts[1].trim(), DATE_TIME_FORMATTER);
                        int nomorMeja = Integer.parseInt(parts[2].trim());
                        int jumlahTamu = Integer.parseInt(parts[3].trim());
                        double total = Double.parseDouble(parts[4].trim());
                        String metode = parts[5].trim();
                        String detailPembayaran = parts[6].trim();
                        String namaPemesan = (parts.length >= 8) ? parts[7].trim() : "Tamu";

                        Meja meja = (mejaManager != null) ? mejaManager.cariMeja(nomorMeja) : null;
                        if (meja == null) {
                            meja = new Meja(nomorMeja, Math.max(2, jumlahTamu));
                        }
                        Order dummyOrder = new Order("HIST-" + idTransaksi, namaPemesan, jumlahTamu, meja);
                        list.add(new Transaksi(idTransaksi, dummyOrder, total, metode, waktu, detailPembayaran));
                    } catch (Exception e) {
                        System.err.println("Lewati transaksi tidak valid: " + e.getMessage());
                    }
                }
            }
        }
        return list;
    }

    // ==================== KELOLA PESANAN AKTIF (BELUM BAYAR) ====================

    public static void simpanPesananAktif(List<Order> daftarPesanan) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(PESANAN_AKTIF_FILE))) {
            for (Order order : daftarPesanan) {
                StringBuilder itemsStr = new StringBuilder();
                List<OrderItem> items = order.getDaftarItem();
                for (int i = 0; i < items.size(); i++) {
                    OrderItem oi = items.get(i);
                    if (i > 0) itemsStr.append(",");
                    itemsStr.append(oi.getItem().getId())
                            .append(":")
                            .append(oi.getQty())
                            .append(":")
                            .append(oi.getItem().getAtributKhusus().replace(",", " ").replace(":", " "));
                }

                // Format: idOrder;namaPemesan;jumlahTamu;nomorMeja;waktuPesan;item1:qty1,item2:qty2
                String baris = String.format("%s;%s;%d;%d;%s;%s",
                        order.getIdOrder(),
                        order.getNamaPemesan().replace(";", ","),
                        order.getJumlahTamu(),
                        order.getMeja().getNomor(),
                        order.getWaktuPesan().format(DATE_TIME_FORMATTER),
                        itemsStr.toString()
                );
                writer.write(baris);
                writer.newLine();
            }
        }
    }

    public static ArrayList<Order> muatPesananAktif(MejaManager mejaManager, MenuManager menuManager) throws IOException {
        ArrayList<Order> list = new ArrayList<>();
        File file = new File(PESANAN_AKTIF_FILE);
        if (!file.exists()) {
            return list;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(";");
                if (parts.length >= 6) {
                    try {
                        String idOrder = parts[0].trim();
                        String namaPemesan = parts[1].trim();
                        int jumlahTamu = Integer.parseInt(parts[2].trim());
                        int nomorMeja = Integer.parseInt(parts[3].trim());
                        LocalDateTime waktuPesan = LocalDateTime.parse(parts[4].trim(), DATE_TIME_FORMATTER);

                        Meja meja = mejaManager.cariMeja(nomorMeja);
                        if (meja == null) {
                            meja = new Meja(nomorMeja, Math.max(2, jumlahTamu), true);
                        } else {
                            meja.setTerisi(true);
                        }

                        Order order = new Order(idOrder, namaPemesan, jumlahTamu, meja);
                        order.setWaktuPesan(waktuPesan);

                        String[] itemEntries = parts[5].split(",");
                        for (String entry : itemEntries) {
                            String[] kv = entry.split(":");
                            if (kv.length >= 2) {
                                try {
                                    MenuItem masterItem = menuManager.cariById(kv[0].trim());
                                    int qty = Integer.parseInt(kv[1].trim());
                                    MenuItem orderMenu = masterItem;
                                    if (kv.length >= 3) {
                                        String atribut = kv[2].trim();
                                        if (masterItem instanceof Makanan) {
                                            orderMenu = new Makanan(masterItem.getId(), masterItem.getNama(), masterItem.getHarga(), atribut);
                                        } else if (masterItem instanceof Minuman) {
                                            orderMenu = new Minuman(masterItem.getId(), masterItem.getNama(), masterItem.getHarga(), atribut);
                                        }
                                    }
                                    order.tambahItem(orderMenu, qty);
                                } catch (MenuNotFoundException ignored) {
                                    // Lewati item jika sudah dihapus admin
                                }
                            }
                        }

                        if (!order.getDaftarItem().isEmpty()) {
                            list.add(order);
                        }
                    } catch (Exception e) {
                        System.err.println("Lewati pesanan aktif tidak valid: " + e.getMessage());
                    }
                }
            }
        }
        return list;
    }
}
