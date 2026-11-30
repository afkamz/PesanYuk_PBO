package com.pesanyuk.gui;

import com.pesanyuk.model.MenuItem;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;

/**
 * Palet warna, tipografi, dan konstanta desain PesanYuk
 * yang disesuaikan persis dengan Mockup Figma terbaru di folder Gambar/.
 */
public final class UITheme {

    // --- Warna Utama & Aksen Brand ---
    public static final Color PRIMARY_ORANGE = new Color(0xEA, 0xA3, 0x44); // #EAA344 (Gold/Oranye Hangat khas Mockup)
    public static final Color PRIMARY_HOVER  = new Color(0xD8, 0x93, 0x36);
    public static final Color PRIMARY_LIGHT  = new Color(0xFF, 0xF7, 0xED); // Cream sangat muda

    // --- Dark Sidebar & Dark Banner Header ---
    public static final Color SIDEBAR_BG     = new Color(0x26, 0x2D, 0x35); // #262D35 (Dark slate/charcoal)
    public static final Color SIDEBAR_HOVER  = new Color(0x32, 0x3A, 0x44);
    public static final Color BANNER_BG      = new Color(0x1F, 0x24, 0x2B); // #1F242B (Banner gelap atas)
    public static final Color DARK_BUTTON_BG = new Color(0x26, 0x2D, 0x35); // Tombol gelap seperti "+ Tambah Menu"

    // --- Backgrounds Konten ---
    public static final Color BG_MAIN        = new Color(0xEB, 0xEE, 0xF1); // #EBEEF1 (Abu-abu lembut modern)
    public static final Color CARD_BG        = Color.WHITE;
    public static final Color BORDER_COLOR   = new Color(0xEE, 0xF0, 0xF2);
    public static final Color BORDER_DARK    = new Color(0xDC, 0xE0, 0xE5);

    // --- Tipografi Colors ---
    public static final Color TEXT_DARK      = new Color(0x1E, 0x25, 0x2E);
    public static final Color TEXT_MUTED     = new Color(0x6E, 0x77, 0x87);
    public static final Color TEXT_LIGHT     = new Color(0x9E, 0xA7, 0xB5);
    public static final Color TEXT_SIDEBAR   = new Color(0xD1, 0xD7, 0xDE); // Teks menu sidebar

    // --- Badges Kategori ---
    public static final Color BADGE_MAKANAN_BG = new Color(0xFE, 0xEB, 0xDF); // Peach lembut
    public static final Color BADGE_MAKANAN_FG = new Color(0xEA, 0x58, 0x0C); // Oranye teks

    public static final Color BADGE_MINUMAN_BG = new Color(0xDF, 0xF0, 0xFD); // Biru muda pastel
    public static final Color BADGE_MINUMAN_FG = new Color(0x02, 0x84, 0xC7); // Biru teks

    // --- Status Tersedia / Meja (Hijau Muda) ---
    public static final Color STATUS_SUCCESS_BG = new Color(0xD8, 0xF6, 0xE4);
    public static final Color STATUS_SUCCESS_FG = new Color(0x15, 0x98, 0x48);

    // --- Action & Error ---
    public static final Color DANGER_BG  = new Color(0xFE, 0xF0, 0xF0);
    public static final Color DANGER_FG  = new Color(0xEF, 0x44, 0x44);
    public static final Color EDIT_BG    = new Color(0xF0, 0xFD, 0xF4);
    public static final Color EDIT_FG    = new Color(0x16, 0xA3, 0x4A); // Hijau untuk edit sesuai mockup admin

    // --- Fonts ---
    public static final Font FONT_BANNER     = new Font("Segoe UI", Font.BOLD, 26);
    public static final Font FONT_TITLE      = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_SUBTITLE   = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SECTION    = new Font("Segoe UI", Font.BOLD, 15);
    public static final Font FONT_BOLD       = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_REGULAR    = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL      = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_PRICE_BIG  = new Font("Segoe UI", Font.BOLD, 22);

    public static String formatRupiah(double amount) {
        return String.format("Rp. %,d", Math.round(amount)).replace(',', '.');
    }

    private static final Map<String, BufferedImage> IMAGE_CACHE = new HashMap<>();

    public static void clearImageCache(String path) {
        if (path != null) {
            IMAGE_CACHE.remove(path);
        }
    }

    /**
     * Memuat gambar menu dari path yang tersimpan atau fallback ke assets/menu/<ID>.(png|jpg|jpeg).
     */
    public static BufferedImage loadMenuImage(MenuItem item) {
        if (item == null) return null;

        String path = item.getGambarPath();
        if (path == null || path.isEmpty()) {
            String[] exts = {".png", ".jpg", ".jpeg"};
            for (String ext : exts) {
                File f = new File("assets/menu/" + item.getId() + ext);
                if (f.exists()) {
                    path = f.getPath();
                    break;
                }
            }
        }

        if (path == null || path.isEmpty()) {
            return null;
        }

        File file = new File(path);
        if (!file.exists()) {
            return null;
        }

        if (IMAGE_CACHE.containsKey(path)) {
            return IMAGE_CACHE.get(path);
        }

        try {
            BufferedImage img = ImageIO.read(file);
            if (img != null) {
                IMAGE_CACHE.put(path, img);
            }
            return img;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Menggambar thumbnail kartu menu: foto asli jika tersedia (center-crop rounded),
     * atau ilustrasi gradien piring/gelas jika belum ada gambar.
     */
    public static void paintMenuThumbnail(Graphics2D g2, int w, int h, MenuItem item, boolean isMakanan) {
        BufferedImage img = loadMenuImage(item);
        if (img != null) {
            Shape oldClip = g2.getClip();
            g2.setClip(new RoundRectangle2D.Float(0, 0, w, h, 12, 12));

            // Center-crop scaling (aspect-fill) agar gambar tidak gepeng
            double scale = Math.max((double) w / img.getWidth(), (double) h / img.getHeight());
            int drawW = (int) Math.round(img.getWidth() * scale);
            int drawH = (int) Math.round(img.getHeight() * scale);
            int drawX = (w - drawW) / 2;
            int drawY = (h - drawH) / 2;

            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2.drawImage(img, drawX, drawY, drawW, drawH, null);
            g2.setClip(oldClip);
            return;
        }

        // Fallback: ilustrasi gradien piring / gelas
        Color c1 = isMakanan ? new Color(0xFD, 0xBA, 0x74) : new Color(0xBA, 0xE6, 0xFD);
        Color c2 = isMakanan ? new Color(0xFB, 0x92, 0x3C) : new Color(0x7D, 0xD3, 0xFC);
        GradientPaint gp = new GradientPaint(0, 0, c1, w, h, c2);
        g2.setPaint(gp);
        g2.fillRoundRect(0, 0, w, h, 12, 12);

        g2.setColor(new Color(255, 255, 255, 180));
        if (isMakanan) {
            g2.fillOval(w / 2 - 28, h / 2 - 28, 56, 56);
            g2.setColor(new Color(0xEA, 0x58, 0x0C, 190));
            g2.fillOval(w / 2 - 20, h / 2 - 20, 40, 40);
        } else {
            g2.fillRoundRect(w / 2 - 14, h / 2 - 24, 28, 48, 8, 8);
            g2.setColor(new Color(0x02, 0x84, 0xC7, 190));
            g2.fillRoundRect(w / 2 - 11, h / 2 - 12, 22, 34, 4, 4);
        }
    }

    private UITheme() {}
}
