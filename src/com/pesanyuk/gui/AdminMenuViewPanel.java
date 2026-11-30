package com.pesanyuk.gui;

import com.pesanyuk.exception.MenuNotFoundException;
import com.pesanyuk.manager.MenuManager;
import com.pesanyuk.model.Makanan;
import com.pesanyuk.model.MenuItem;
import com.pesanyuk.util.FileHandler;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * Tampilan Kelola Menu Admin berbentuk Grid Kartu (seperti Kasir)
 * dengan tetap mempertahankan seluruh fitur admin:
 * - Pencarian by ID, Nama, atau Kategori + Filter Kategori (Semua, Makanan, Minuman)
 * - Tombol "+ Tambah menu"
 * - Kartu menu berisi ID badge, thumbnail kategori, nama, harga, badge kategori,
 *   serta tombol aksi Edit (pensil hijau) dan Hapus (sampah merah).
 */
public class AdminMenuViewPanel extends JPanel {

    private MenuManager menuManager;
    private SearchField txtSearch;
    private JPanel menuGridContainer;
    private String selectedCategory = "Semua";

    private JButton btnFilterSemua;
    private JButton btnFilterMakanan;
    private JButton btnFilterMinuman;

    public AdminMenuViewPanel(MenuManager menuManager) {
        this.menuManager = menuManager;

        setLayout(new BorderLayout());
        setBackground(UITheme.BG_MAIN);

        initComponents();
        refreshTable();
    }

    private void initComponents() {
        // --- 1. BANNER GELAP ATAS "ADMIN" ---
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

        JLabel lblBannerTitle = new JLabel("ADMIN");
        lblBannerTitle.setFont(UITheme.FONT_BANNER);
        lblBannerTitle.setForeground(Color.WHITE);
        bannerPanel.add(lblBannerTitle);

        add(bannerPanel, BorderLayout.NORTH);

        // --- 2. KONTEN UTAMA ---
        JPanel mainContent = new JPanel(new BorderLayout(0, 16));
        mainContent.setOpaque(false);
        mainContent.setBorder(new EmptyBorder(16, 24, 20, 24));

        // Header: Judul "Kelola Menu" + Tombol Gelap "+ Tambah menu"
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setOpaque(false);

        JLabel lblTitle = new JLabel("Kelola Menu");
        lblTitle.setFont(UITheme.FONT_TITLE);
        lblTitle.setForeground(UITheme.TEXT_DARK);

        JLabel lblSubtitle = new JLabel("Kelola daftar makanan dan minuman restoran");
        lblSubtitle.setFont(UITheme.FONT_SUBTITLE);
        lblSubtitle.setForeground(UITheme.TEXT_MUTED);

        titlePanel.add(lblTitle);
        titlePanel.add(Box.createRigidArea(new Dimension(0, 4)));
        titlePanel.add(lblSubtitle);

        // Tombol Tambah Menu Gelap (#262D35)
        JButton btnTambahMenu = new JButton("+ Tambah menu") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UITheme.DARK_BUTTON_BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btnTambahMenu.setFont(UITheme.FONT_BOLD);
        btnTambahMenu.setForeground(Color.WHITE);
        btnTambahMenu.setMargin(new Insets(0, 12, 0, 12));
        btnTambahMenu.setContentAreaFilled(false);
        btnTambahMenu.setBorderPainted(false);
        btnTambahMenu.setFocusPainted(false);
        btnTambahMenu.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnTambahMenu.setPreferredSize(new Dimension(150, 40));
        btnTambahMenu.addActionListener(e -> bukaDialogForm(null));

        headerPanel.add(titlePanel, BorderLayout.WEST);
        headerPanel.add(btnTambahMenu, BorderLayout.EAST);

        mainContent.add(headerPanel, BorderLayout.NORTH);

        // --- 3. MAIN CARD GRID MENU ---
        RoundedPanel cardPanel = new RoundedPanel(20, Color.WHITE, UITheme.BORDER_COLOR, 1);
        cardPanel.setLayout(new BorderLayout(0, 16));
        cardPanel.setBorder(new EmptyBorder(18, 20, 18, 20));

        // Top Filter Bar: Search + Tabs Kategori
        cardPanel.add(buildFilterBar(), BorderLayout.NORTH);

        // Grid Menu Container (4 Kolom)
        menuGridContainer = new JPanel(new GridLayout(0, 4, 16, 16));
        menuGridContainer.setBackground(Color.WHITE);

        JPanel gridWrapper = new JPanel(new BorderLayout());
        gridWrapper.setBackground(Color.WHITE);
        gridWrapper.add(menuGridContainer, BorderLayout.NORTH);

        JScrollPane scrollPane = new JScrollPane(gridWrapper);
        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        cardPanel.add(scrollPane, BorderLayout.CENTER);

        mainContent.add(cardPanel, BorderLayout.CENTER);

        add(mainContent, BorderLayout.CENTER);
    }

    private JPanel buildFilterBar() {
        JPanel panel = new JPanel(new BorderLayout(14, 0));
        panel.setOpaque(false);

        // Search Input Field
        txtSearch = new SearchField("Cari id atau menu...");
        txtSearch.setPreferredSize(new Dimension(300, 38));
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { refreshTable(); }
            public void removeUpdate(DocumentEvent e) { refreshTable(); }
            public void changedUpdate(DocumentEvent e) { refreshTable(); }
        });

        // Category Pill Tabs (Semua | Makanan | Minuman)
        RoundedPanel tabsContainer = new RoundedPanel(12, new Color(0xF3, 0xF4, 0xF6));
        tabsContainer.setLayout(new FlowLayout(FlowLayout.CENTER, 4, 4));

        btnFilterSemua = createFilterTab("Semua");
        btnFilterMakanan = createFilterTab("Makanan");
        btnFilterMinuman = createFilterTab("Minuman");

        updateFilterTabStyles();

        tabsContainer.add(btnFilterSemua);
        tabsContainer.add(btnFilterMakanan);
        tabsContainer.add(btnFilterMinuman);

        panel.add(txtSearch, BorderLayout.WEST);
        panel.add(tabsContainer, BorderLayout.EAST);

        return panel;
    }

    private JButton createFilterTab(String category) {
        JButton btn = new JButton(category) {
            @Override
            protected void paintComponent(Graphics g) {
                boolean active = selectedCategory.equals(category);
                if (active) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(Color.WHITE);
                    g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                    g2.setColor(UITheme.PRIMARY_ORANGE);
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                    g2.dispose();
                }
                super.paintComponent(g);
            }
        };
        btn.setFont(UITheme.FONT_BOLD);
        btn.setMargin(new Insets(6, 16, 6, 16));
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> {
            selectedCategory = category;
            updateFilterTabStyles();
            refreshTable();
        });
        return btn;
    }

    private void updateFilterTabStyles() {
        JButton[] btns = {btnFilterSemua, btnFilterMakanan, btnFilterMinuman};
        String[] cats = {"Semua", "Makanan", "Minuman"};
        for (int i = 0; i < btns.length; i++) {
            boolean active = selectedCategory.equals(cats[i]);
            btns[i].setForeground(active ? UITheme.PRIMARY_ORANGE : UITheme.TEXT_MUTED);
            btns[i].repaint();
        }
    }

    public void refreshTable() {
        menuGridContainer.removeAll();
        String keyword = txtSearch.getText().trim().toLowerCase();

        List<MenuItem> list = menuManager.getDaftarMenu();

        for (MenuItem item : list) {
            if (!selectedCategory.equals("Semua") && !item.getKategori().equalsIgnoreCase(selectedCategory)) {
                continue;
            }
            if (!keyword.isEmpty()) {
                boolean match = item.getNama().toLowerCase().contains(keyword)
                        || item.getId().toLowerCase().contains(keyword)
                        || item.getKategori().toLowerCase().contains(keyword);
                if (!match) continue;
            }

            menuGridContainer.add(buildMenuCard(item));
        }

        menuGridContainer.revalidate();
        menuGridContainer.repaint();
    }

    /**
     * Membangun Kartu Menu Admin berbentuk Grid (gaya Kasir + fitur Edit & Hapus + ID)
     */
    private JPanel buildMenuCard(MenuItem item) {
        boolean isMakanan = item instanceof Makanan;

        RoundedPanel card = new RoundedPanel(14, Color.WHITE, UITheme.BORDER_COLOR, 1);
        card.setLayout(new BorderLayout(0, 8));
        card.setBorder(new EmptyBorder(10, 10, 10, 10));
        card.setPreferredSize(new Dimension(180, 205));

        // 1. Thumbnail Makanan / Minuman + Badge ID di pojok kiri atas
        JPanel thumbnailPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                Color c1 = isMakanan ? new Color(0xFD, 0xBA, 0x74) : new Color(0xBA, 0xE6, 0xFD);
                Color c2 = isMakanan ? new Color(0xFB, 0x92, 0x3C) : new Color(0x7D, 0xD3, 0xFC);
                GradientPaint gp = new GradientPaint(0, 0, c1, getWidth(), getHeight(), c2);
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);

                // Siluet piring / gelas
                g2.setColor(new Color(255, 255, 255, 180));
                if (isMakanan) {
                    g2.fillOval(getWidth() / 2 - 28, getHeight() / 2 - 28, 56, 56);
                    g2.setColor(new Color(0xEA, 0x58, 0x0C, 190));
                    g2.fillOval(getWidth() / 2 - 20, getHeight() / 2 - 20, 40, 40);
                } else {
                    g2.fillRoundRect(getWidth() / 2 - 14, getHeight() / 2 - 24, 28, 48, 8, 8);
                    g2.setColor(new Color(0x02, 0x84, 0xC7, 190));
                    g2.fillRoundRect(getWidth() / 2 - 11, getHeight() / 2 - 12, 22, 34, 4, 4);
                }

                g2.dispose();
            }
        };
        thumbnailPanel.setPreferredSize(new Dimension(0, 95));
        thumbnailPanel.setOpaque(false);

        BadgeLabel idBadge = new BadgeLabel(item.getId(), new Color(255, 255, 255, 230), UITheme.TEXT_DARK);
        thumbnailPanel.add(idBadge);

        // 2. Info Menu (Nama & Harga)
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setOpaque(false);

        JLabel lblNama = new JLabel(item.getNama());
        lblNama.setFont(UITheme.FONT_BOLD);
        lblNama.setForeground(UITheme.TEXT_DARK);

        JLabel lblHarga = new JLabel(UITheme.formatRupiah(item.getHarga()));
        lblHarga.setFont(UITheme.FONT_BOLD);
        lblHarga.setForeground(UITheme.PRIMARY_ORANGE);

        infoPanel.add(lblNama);
        infoPanel.add(Box.createRigidArea(new Dimension(0, 3)));
        infoPanel.add(lblHarga);

        // 3. Bottom Bar: Badge Kategori di Kiri & Aksi Edit / Hapus di Kanan
        JPanel bottomBar = new JPanel(new BorderLayout());
        bottomBar.setOpaque(false);

        BadgeLabel catBadge = new BadgeLabel(
                item.getKategori(),
                isMakanan ? UITheme.BADGE_MAKANAN_BG : UITheme.BADGE_MINUMAN_BG,
                isMakanan ? UITheme.BADGE_MAKANAN_FG : UITheme.BADGE_MINUMAN_FG
        );

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionPanel.setOpaque(false);

        JLabel btnEdit = new JLabel(VectorIcons.getEditIcon(16, UITheme.EDIT_FG));
        btnEdit.setToolTipText("Edit menu");
        btnEdit.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnEdit.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                bukaDialogForm(item);
            }
        });

        JLabel btnDelete = new JLabel(VectorIcons.getTrashIcon(16, UITheme.DANGER_FG));
        btnDelete.setToolTipText("Hapus menu");
        btnDelete.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnDelete.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                konfirmasiHapus(item);
            }
        });

        actionPanel.add(btnEdit);
        actionPanel.add(btnDelete);

        bottomBar.add(catBadge, BorderLayout.WEST);
        bottomBar.add(actionPanel, BorderLayout.EAST);

        card.add(thumbnailPanel, BorderLayout.NORTH);
        card.add(infoPanel, BorderLayout.CENTER);
        card.add(bottomBar, BorderLayout.SOUTH);

        return card;
    }

    private void bukaDialogForm(MenuItem itemToEdit) {
        Window parent = SwingUtilities.getWindowAncestor(this);
        MenuFormDialog dialog = new MenuFormDialog(parent, itemToEdit, menuManager, new MenuFormDialog.FormCallback() {
            @Override
            public void onSaved() {
                try {
                    FileHandler.simpanMenu(menuManager.getDaftarMenu());
                } catch (IOException ex) {
                    System.err.println("Gagal menyimpan menu ke file: " + ex.getMessage());
                }
                refreshTable();
            }
        });
        dialog.setVisible(true);
    }

    private void konfirmasiHapus(MenuItem item) {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Apakah Anda yakin ingin menghapus menu '" + item.getNama() + "' (" + item.getId() + ")?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                menuManager.hapus(item.getId());
                FileHandler.simpanMenu(menuManager.getDaftarMenu());
                refreshTable();
                JOptionPane.showMessageDialog(this, "Menu berhasil dihapus!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            } catch (MenuNotFoundException | IOException ex) {
                JOptionPane.showMessageDialog(this, "Gagal menghapus menu: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
