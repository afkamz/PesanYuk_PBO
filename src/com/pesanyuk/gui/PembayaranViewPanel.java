package com.pesanyuk.gui;

import com.pesanyuk.manager.MejaManager;
import com.pesanyuk.manager.OrderManager;
import com.pesanyuk.model.Order;
import com.pesanyuk.model.OrderItem;
import com.pesanyuk.model.Pembayaran;
import com.pesanyuk.model.Transaksi;
import com.pesanyuk.util.FileHandler;

import java.awt.*;
import java.io.IOException;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * Halaman Pembayaran (Kasir) yang menampilkan daftar pesanan aktif (belum dibayar).
 * Selama pesanan belum dibayar, meja tetap terpakai.
 * Setelah pembayaran selesai, meja otomatis dikosongkan dan transaksi dicatat ke riwayat.
 */
public class PembayaranViewPanel extends JPanel {

    private OrderManager orderManager;
    private MejaManager mejaManager;

    private SearchField txtSearch;
    private JLabel lblActiveCount;
    private JPanel ordersListContainer;

    public PembayaranViewPanel(OrderManager orderManager, MejaManager mejaManager) {
        this.orderManager = orderManager;
        this.mejaManager = mejaManager;

        setLayout(new BorderLayout());
        setBackground(UITheme.BG_MAIN);

        initComponents();
        refreshOrders();
    }

    private void initComponents() {
        // --- 1. BANNER GELAP ATAS "PEMBAYARAN" ---
        JPanel bannerPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UITheme.BANNER_BG);
                g2.fillRect(0, 0, getWidth(), getHeight());

                g2.setColor(new Color(0x28, 0x2E, 0x37));
                for (int i = 0; i < getWidth(); i += 90) {
                    g2.fillOval(i - 20, -30, 80, 80);
                }
                g2.dispose();
            }
        };
        bannerPanel.setLayout(new GridBagLayout());
        bannerPanel.setPreferredSize(new Dimension(0, 72));

        JLabel lblBannerTitle = new JLabel("PEMBAYARAN");
        lblBannerTitle.setFont(UITheme.FONT_BANNER);
        lblBannerTitle.setForeground(Color.WHITE);
        bannerPanel.add(lblBannerTitle);

        add(bannerPanel, BorderLayout.NORTH);

        // --- 2. KONTEN UTAMA ---
        JPanel mainContent = new JPanel(new BorderLayout(0, 16));
        mainContent.setOpaque(false);
        mainContent.setBorder(new EmptyBorder(16, 24, 20, 24));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setOpaque(false);

        JLabel lblTitle = new JLabel("Daftar Pesanan Aktif");
        lblTitle.setFont(UITheme.FONT_TITLE);
        lblTitle.setForeground(UITheme.TEXT_DARK);

        JLabel lblSubtitle = new JLabel("Pilih pesanan untuk diproses pembayarannya (meja dikosongkan setelah lunas)");
        lblSubtitle.setFont(UITheme.FONT_SUBTITLE);
        lblSubtitle.setForeground(UITheme.TEXT_MUTED);

        titlePanel.add(lblTitle);
        titlePanel.add(Box.createRigidArea(new Dimension(0, 4)));
        titlePanel.add(lblSubtitle);

        // Badge jumlah pesanan aktif di kanan
        RoundedPanel countPill = new RoundedPanel(12, new Color(0xFE, 0xF3, 0xC7), new Color(0xFD, 0xE6, 0x8A), 1);
        countPill.setLayout(new FlowLayout(FlowLayout.CENTER, 12, 8));
        lblActiveCount = new JLabel("0 Pesanan Menunggu");
        lblActiveCount.setFont(UITheme.FONT_BOLD);
        lblActiveCount.setForeground(new Color(0x92, 0x40, 0x0E));
        countPill.add(lblActiveCount);

        headerPanel.add(titlePanel, BorderLayout.WEST);
        headerPanel.add(countPill, BorderLayout.EAST);

        mainContent.add(headerPanel, BorderLayout.NORTH);

        // --- 3. CARD DAFTAR PESANAN ---
        RoundedPanel cardPanel = new RoundedPanel(20, Color.WHITE, UITheme.BORDER_COLOR, 1);
        cardPanel.setLayout(new BorderLayout(0, 16));
        cardPanel.setBorder(new EmptyBorder(18, 20, 18, 20));

        // Search Bar
        txtSearch = new SearchField("Cari ID order, nama pemesan, atau nomor meja...");
        txtSearch.setPreferredSize(new Dimension(360, 38));
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { refreshOrders(); }
            public void removeUpdate(DocumentEvent e) { refreshOrders(); }
            public void changedUpdate(DocumentEvent e) { refreshOrders(); }
        });

        JPanel searchRow = new JPanel(new BorderLayout());
        searchRow.setOpaque(false);
        searchRow.add(txtSearch, BorderLayout.WEST);
        cardPanel.add(searchRow, BorderLayout.NORTH);

        // List Container
        ordersListContainer = new JPanel();
        ordersListContainer.setLayout(new BoxLayout(ordersListContainer, BoxLayout.Y_AXIS));
        ordersListContainer.setBackground(Color.WHITE);

        JPanel listWrapper = new JPanel(new BorderLayout());
        listWrapper.setBackground(Color.WHITE);
        listWrapper.add(ordersListContainer, BorderLayout.NORTH);

        JScrollPane scrollPane = new JScrollPane(listWrapper);
        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        cardPanel.add(scrollPane, BorderLayout.CENTER);
        mainContent.add(cardPanel, BorderLayout.CENTER);

        add(mainContent, BorderLayout.CENTER);
    }

    public void refreshOrders() {
        ordersListContainer.removeAll();
        String keyword = txtSearch.getText().trim().toLowerCase();

        List<Order> activeOrders = orderManager.getDaftarPesananAktif();
        lblActiveCount.setText(activeOrders.size() + " Pesanan Menunggu");

        int shown = 0;
        for (Order order : activeOrders) {
            if (!keyword.isEmpty()) {
                String mejaStr = "meja " + order.getMeja().getNomor();
                boolean match = order.getIdOrder().toLowerCase().contains(keyword)
                        || order.getNamaPemesan().toLowerCase().contains(keyword)
                        || mejaStr.contains(keyword)
                        || String.valueOf(order.getMeja().getNomor()).equals(keyword);
                if (!match) continue;
            }

            ordersListContainer.add(buildOrderCard(order));
            ordersListContainer.add(Box.createRigidArea(new Dimension(0, 12)));
            shown++;
        }

        if (shown == 0) {
            JPanel emptyPanel = new JPanel(new GridBagLayout());
            emptyPanel.setBackground(Color.WHITE);
            emptyPanel.setBorder(new EmptyBorder(60, 20, 60, 20));

            JLabel lblEmpty = new JLabel(activeOrders.isEmpty()
                    ? "Belum ada pesanan aktif yang menunggu pembayaran."
                    : "Tidak ada pesanan yang cocok dengan pencarian.");
            lblEmpty.setFont(UITheme.FONT_REGULAR);
            lblEmpty.setForeground(UITheme.TEXT_MUTED);
            emptyPanel.add(lblEmpty);
            ordersListContainer.add(emptyPanel);
        }

        ordersListContainer.revalidate();
        ordersListContainer.repaint();
    }

    private JPanel buildOrderCard(Order order) {
        RoundedPanel card = new RoundedPanel(14, new Color(0xFC, 0xFC, 0xFD), UITheme.BORDER_COLOR, 1);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(new EmptyBorder(16, 18, 16, 18));
        card.setMaximumSize(new Dimension(Short.MAX_VALUE, 260));

        // 1. Top Row: ID Order + Atas Nama + Meja + Status Badge + Waktu
        JPanel topRow = new JPanel(new BorderLayout(10, 0));
        topRow.setOpaque(false);

        JPanel leftBadges = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        leftBadges.setOpaque(false);

        BadgeLabel idBadge = new BadgeLabel(order.getIdOrder(), new Color(0xFE, 0xEB, 0xDF), UITheme.PRIMARY_ORANGE);
        JLabel lblPemesan = new JLabel("A/n: " + order.getNamaPemesan());
        lblPemesan.setFont(UITheme.FONT_SECTION);
        lblPemesan.setForeground(UITheme.TEXT_DARK);

        BadgeLabel mejaBadge = new BadgeLabel(
                "Meja #" + order.getMeja().getNomor() + " (" + order.getJumlahTamu() + " Tamu)",
                UITheme.STATUS_SUCCESS_BG,
                UITheme.STATUS_SUCCESS_FG
        );

        BadgeLabel statusBadge = new BadgeLabel(
                "Belum Bayar - Meja Terpakai",
                new Color(0xFE, 0xF3, 0xC7),
                new Color(0xB4, 0x53, 0x09)
        );

        leftBadges.add(idBadge);
        leftBadges.add(lblPemesan);
        leftBadges.add(mejaBadge);
        leftBadges.add(statusBadge);

        JLabel lblWaktu = new JLabel(order.getWaktuPesanFormat());
        lblWaktu.setFont(UITheme.FONT_SMALL);
        lblWaktu.setForeground(UITheme.TEXT_MUTED);

        topRow.add(leftBadges, BorderLayout.WEST);
        topRow.add(lblWaktu, BorderLayout.EAST);

        // 2. Center: Ringkasan Item Pesanan
        JPanel itemsPanel = new JPanel();
        itemsPanel.setLayout(new BoxLayout(itemsPanel, BoxLayout.Y_AXIS));
        itemsPanel.setOpaque(false);
        itemsPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 1, 0, new Color(0xEE, 0xF0, 0xF2)),
                new EmptyBorder(8, 0, 8, 0)));

        for (OrderItem oi : order.getDaftarItem()) {
            JPanel itemRow = new JPanel(new BorderLayout());
            itemRow.setOpaque(false);

            JLabel lblItem = new JLabel(oi.getQty() + "x  " + oi.getItem().getNama()
                    + " (" + oi.getItem().getAtributKhusus() + ")");
            lblItem.setFont(UITheme.FONT_REGULAR);
            lblItem.setForeground(UITheme.TEXT_DARK);

            JLabel lblSub = new JLabel(UITheme.formatRupiah(oi.getSubtotal()));
            lblSub.setFont(UITheme.FONT_REGULAR);
            lblSub.setForeground(UITheme.TEXT_MUTED);

            itemRow.add(lblItem, BorderLayout.WEST);
            itemRow.add(lblSub, BorderLayout.EAST);
            itemsPanel.add(itemRow);
            itemsPanel.add(Box.createRigidArea(new Dimension(0, 3)));
        }

        // 3. Bottom Row: Total Tagihan + Tombol Batalkan & Bayar Sekarang
        JPanel bottomRow = new JPanel(new BorderLayout());
        bottomRow.setOpaque(false);

        JPanel totalInfo = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        totalInfo.setOpaque(false);

        JLabel lblSubInfo = new JLabel("Sub: " + UITheme.formatRupiah(order.hitungSubtotal())
                + "  |  PPN 10%: " + UITheme.formatRupiah(order.hitungPajak()) + "  |  Total:");
        lblSubInfo.setFont(UITheme.FONT_SMALL);
        lblSubInfo.setForeground(UITheme.TEXT_MUTED);

        JLabel lblTotal = new JLabel(UITheme.formatRupiah(order.hitungTotal()));
        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblTotal.setForeground(UITheme.PRIMARY_ORANGE);

        totalInfo.add(lblSubInfo);
        totalInfo.add(lblTotal);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);

        SecondaryButton btnBatal = new SecondaryButton("Batalkan", 10);
        btnBatal.setPreferredSize(new Dimension(105, 36));
        btnBatal.addActionListener(e -> batalkanOrder(order));

        PrimaryButton btnBayar = new PrimaryButton("Bayar Sekarang", 10);
        btnBayar.setPreferredSize(new Dimension(145, 36));
        btnBayar.addActionListener(e -> bukaDialogPembayaran(order));

        actions.add(btnBatal);
        actions.add(btnBayar);

        bottomRow.add(totalInfo, BorderLayout.WEST);
        bottomRow.add(actions, BorderLayout.EAST);

        card.add(topRow, BorderLayout.NORTH);
        card.add(itemsPanel, BorderLayout.CENTER);
        card.add(bottomRow, BorderLayout.SOUTH);

        return card;
    }

    private void bukaDialogPembayaran(Order order) {
        Window parentWindow = SwingUtilities.getWindowAncestor(this);
        PaymentDialog dialog = new PaymentDialog(parentWindow, order.hitungTotal(), order.getMeja(), new PaymentDialog.PaymentCallback() {
            @Override
            public void onPaymentSuccess(Pembayaran pembayaran) {
                prosesPelunasan(order, pembayaran);
            }
        });
        dialog.setVisible(true);
    }

    private void prosesPelunasan(Order order, Pembayaran pembayaran) {
        try {
            // Memproses bayar: mencatat ke riwayat, menghapus dari pesanan aktif, dan mengosongkan meja
            Transaksi trx = orderManager.prosesBayar(order, pembayaran);

            try {
                FileHandler.simpanTransaksi(orderManager.getRiwayatTransaksi());
                FileHandler.simpanMeja(mejaManager.getDaftarMeja());
                FileHandler.simpanPesananAktif(orderManager.getDaftarPesananAktif());
            } catch (IOException ex) {
                System.err.println("Gagal menyimpan data: " + ex.getMessage());
            }

            refreshOrders();

            Window parentWindow = SwingUtilities.getWindowAncestor(this);
            ReceiptDialog receiptDialog = new ReceiptDialog(parentWindow, trx);
            receiptDialog.setVisible(true);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal memproses pembayaran: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void batalkanOrder(Order order) {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Batalkan pesanan " + order.getIdOrder() + " atas nama '" + order.getNamaPemesan()
                        + "' dan kosongkan Meja #" + order.getMeja().getNomor() + "?",
                "Konfirmasi Pembatalan", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            orderManager.batalkanOrder(order);
            try {
                FileHandler.simpanMeja(mejaManager.getDaftarMeja());
                FileHandler.simpanPesananAktif(orderManager.getDaftarPesananAktif());
            } catch (IOException ex) {
                System.err.println("Gagal menyimpan data meja/pesanan: " + ex.getMessage());
            }
            refreshOrders();
        }
    }
}
