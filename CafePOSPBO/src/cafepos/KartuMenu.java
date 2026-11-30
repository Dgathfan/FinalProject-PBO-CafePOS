package cafepos;

import javax.swing.JButton;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * Kartu menu yang bisa diklik: nama, harga, badge opsi, dan status stok.
 * Stok menipis diberi warna peringatan; stok 0 dinonaktifkan dan tampil "Habis".
 * Badge diambil dari {@link MenuItem#daftarOpsi()} (polimorfik), jadi kartu tidak perlu
 * mengetahui jenis menu secara spesifik.
 */
@SuppressWarnings({"serial", "this-escape"})
public class KartuMenu extends JButton {
    private static final long serialVersionUID = 1L;
    /** Lebar minimum & tinggi kartu (dipakai {@link PanelKisi}). */
    public static final int LEBAR_MIN = 190;
    public static final int TINGGI = 120;

    private final transient MenuItem menu;
    private boolean hover;

    /** Membuat kartu untuk satu menu; kartu nonaktif jika stok habis. */
    public KartuMenu(MenuItem menu) {
        this.menu = menu;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setEnabled(menu.getStok() > 0);
        setCursor(Cursor.getPredefinedCursor(menu.getStok() > 0 ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
        setToolTipText(menu.getNama() + " — " + menu.detailHarga());
        getAccessibleContext().setAccessibleName(menu.getNama());
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hover = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover = false;
                repaint();
            }
        });
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(LEBAR_MIN, TINGGI);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        int stok = menu.getStok();
        boolean aktif = isEnabled();
        int r = Tema.RADIUS;

        Color latar = !aktif ? new Color(0xEEE8E0)
                : getModel().isPressed() ? Tema.SELEKSI
                : hover ? new Color(0xFFF8EC) : Tema.PERMUKAAN;
        g2.setColor(latar);
        g2.fillRoundRect(0, 0, w - 1, h - 1, r, r);

        // strip warna jenis di sisi kiri (dipotong mengikuti sudut membulat)
        Color warnaJenis = aktif ? Tema.warnaJenis(menu.getJenis()) : Tema.NONAKTIF;
        g2.setClip(new RoundRectangle2D.Float(0, 0, w - 1, h - 1, r, r));
        g2.setColor(warnaJenis);
        g2.fillRect(0, 0, 6, h);
        g2.setClip(null);

        boolean sorot = hover && aktif;
        g2.setColor(sorot ? Tema.AKSEN : Tema.GARIS);
        g2.setStroke(new BasicStroke(sorot ? 2f : 1f));
        g2.drawRoundRect(1, 1, w - 3, h - 3, r, r);

        int padX = 18;
        int lebarTeks = w - padX - 12;

        // nama (maksimal 2 baris)
        g2.setFont(Tema.FONT_NAMA_MENU);
        g2.setColor(aktif ? Tema.TEKS : Tema.NONAKTIF);
        FontMetrics fmNama = g2.getFontMetrics();
        int y = 12 + fmNama.getAscent();
        for (String baris : bungkus(menu.getNama(), fmNama, lebarTeks, 2)) {
            g2.drawString(baris, padX, y);
            y += fmNama.getHeight();
        }

        // harga
        g2.setFont(Tema.FONT_HARGA);
        g2.setColor(aktif ? Tema.AKSEN : Tema.NONAKTIF);
        FontMetrics fmHarga = g2.getFontMetrics();
        int yHarga = 12 + 2 * fmNama.getHeight() + 2 + fmHarga.getAscent();
        g2.drawString(FormatRupiah.format(menu.hitungHarga()), padX, yHarga);

        // stok (kanan bawah)
        String teksStok;
        Color warnaStok;
        if (stok == 0) {
            teksStok = "Habis";
            warnaStok = Tema.BAHAYA;
        } else if (stok <= Tema.STOK_MENIPIS) {
            teksStok = "Sisa " + stok;
            warnaStok = Tema.PERINGATAN;
        } else {
            teksStok = "Stok " + stok;
            warnaStok = Tema.TEKS_REDUP;
        }
        g2.setFont(Tema.FONT_KECIL_TEBAL);
        FontMetrics fmKecil = g2.getFontMetrics();
        int lebarStok = fmKecil.stringWidth(teksStok);
        int yBawah = h - 14;
        g2.setColor(warnaStok);
        g2.drawString(teksStok, w - 12 - lebarStok, yBawah);

        // badge opsi (kiri bawah), berhenti jika tidak muat
        int x = padX;
        int tinggiBadge = 18;
        int batasKanan = w - 12 - lebarStok - 8;
        for (String opsi : menu.daftarOpsi()) {
            int lebarBadge = fmKecil.stringWidth(opsi) + 14;
            if (x + lebarBadge > batasKanan) {
                break;
            }
            Color dasar = aktif ? warnaJenis : Tema.NONAKTIF;
            g2.setColor(new Color(dasar.getRed(), dasar.getGreen(), dasar.getBlue(), 32));
            g2.fillRoundRect(x, yBawah - 13, lebarBadge, tinggiBadge, 10, 10);
            g2.setColor(dasar);
            g2.drawString(opsi, x + 7, yBawah);
            x += lebarBadge + 6;
        }
        g2.dispose();
    }

    /** Memecah teks menjadi maksimal {@code maksBaris} baris yang muat dalam {@code lebar} piksel. */
    static List<String> bungkus(String teks, FontMetrics fm, int lebar, int maksBaris) {
        List<String> baris = new ArrayList<>();
        StringBuilder kini = new StringBuilder();
        for (String kata : teks.split(" ")) {
            String coba = kini.length() == 0 ? kata : kini + " " + kata;
            if (fm.stringWidth(coba) <= lebar || kini.length() == 0) {
                kini = new StringBuilder(coba);
            } else {
                baris.add(kini.toString());
                kini = new StringBuilder(kata);
            }
        }
        if (kini.length() > 0) {
            baris.add(kini.toString());
        }
        List<String> hasil = new ArrayList<>(baris.subList(0, Math.min(maksBaris, baris.size())));
        boolean terpotong = baris.size() > maksBaris;
        for (int i = 0; i < hasil.size(); i++) {
            String b = hasil.get(i);
            boolean perluTitik = terpotong && i == hasil.size() - 1;
            if (perluTitik) {
                b = b + "...";
            }
            while (fm.stringWidth(b) > lebar && b.length() > 4) {
                b = b.substring(0, b.length() - 4) + "...";
            }
            hasil.set(i, b);
        }
        return hasil;
    }
}
