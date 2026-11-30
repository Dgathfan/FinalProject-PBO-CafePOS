package cafepos;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Pusat desain aplikasi: palet warna kopi, font, ukuran, dan helper gaya.
 * Semua komponen GUI mengambil warna & font dari sini (tidak ada hardcode tersebar),
 * sehingga tampilan bisa diubah dari satu tempat.
 */
public final class Tema {
    private static final Logger LOG = Logger.getLogger(Tema.class.getName());
    private static boolean sudahDiterapkan;

    // ---------- Warna ----------
    public static final Color LATAR = new Color(0xF6EFE6);
    public static final Color PERMUKAAN = Color.WHITE;
    public static final Color BARIS_GANJIL = new Color(0xFBF7F1);
    public static final Color GARIS = new Color(0xE3D5C3);
    public static final Color SELEKSI = new Color(0xF0DCC3);

    public static final Color COKLAT_TUA = new Color(0x3E2A1E);
    public static final Color COKLAT = new Color(0x6F4E37);
    public static final Color COKLAT_HOVER = new Color(0x5A3E2C);
    public static final Color KRIM_TEKS = new Color(0xF3E6D4);
    public static final Color KRIM_REDUP = new Color(0xD9C7B0);

    public static final Color AKSEN = new Color(0xC8782F);
    public static final Color HIJAU = new Color(0x3F7D4E);
    public static final Color PERINGATAN = new Color(0xD98E04);
    public static final Color BAHAYA = new Color(0xB3402F);

    public static final Color TEKS = new Color(0x2B1D14);
    public static final Color TEKS_REDUP = new Color(0x7A6A5C);
    public static final Color NONAKTIF = new Color(0xB8AEA3);

    // ---------- Font ----------
    public static final Font FONT_NORMAL = new Font(Font.SANS_SERIF, Font.PLAIN, 13);
    public static final Font FONT_TEBAL = new Font(Font.SANS_SERIF, Font.BOLD, 13);
    public static final Font FONT_KECIL = new Font(Font.SANS_SERIF, Font.PLAIN, 11);
    public static final Font FONT_KECIL_TEBAL = new Font(Font.SANS_SERIF, Font.BOLD, 11);
    public static final Font FONT_SUBJUDUL = new Font(Font.SANS_SERIF, Font.BOLD, 16);
    public static final Font FONT_JUDUL = new Font(Font.SANS_SERIF, Font.BOLD, 20);
    public static final Font FONT_NAMA_MENU = new Font(Font.SANS_SERIF, Font.BOLD, 14);
    public static final Font FONT_HARGA = new Font(Font.SANS_SERIF, Font.BOLD, 15);
    public static final Font FONT_TOTAL = new Font(Font.SANS_SERIF, Font.BOLD, 22);
    public static final Font FONT_MONO = new Font(Font.MONOSPACED, Font.PLAIN, 13);

    // ---------- Ukuran & jarak ----------
    public static final int JARAK = 10;
    public static final int RADIUS = 14;
    /** Stok sampai angka ini dianggap menipis dan diberi warna peringatan. */
    public static final int STOK_MENIPIS = 3;

    private Tema() {
    }

    /** Warna khas tiap kategori menu (strip kartu dan badge). */
    public static Color warnaJenis(String jenis) {
        return switch (jenis) {
            case "Coffee" -> COKLAT;
            case "Non-Coffee" -> HIJAU;
            case "Pastry" -> AKSEN;
            default -> TEKS_REDUP;
        };
    }

    /** Border kosong sama rata di keempat sisi. */
    public static Border bantalan(int ukuran) {
        return BorderFactory.createEmptyBorder(ukuran, ukuran, ukuran, ukuran);
    }

    /** Border kartu: garis tipis berwarna krem + padding. */
    public static Border borderKartu(int padding) {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GARIS), bantalan(padding));
    }

    /** Membuat label dengan font dan warna dari tema. */
    public static JLabel label(String teks, Font font, Color warna) {
        JLabel label = new JLabel(teks);
        label.setFont(font);
        label.setForeground(warna);
        return label;
    }

    /**
     * Memasang Look and Feel (Nimbus, berwarna kopi) dan font dasar.
     * Jika Nimbus tidak ada, dipakai tampilan bawaan JDK. Aman dipanggil berulang kali.
     */
    public static synchronized void terapkan() {
        if (sudahDiterapkan) {
            return;
        }
        sudahDiterapkan = true;
        UIManager.put("nimbusBase", COKLAT);
        UIManager.put("nimbusBlueGrey", new Color(0xA39384));
        UIManager.put("control", LATAR);
        UIManager.put("nimbusLightBackground", PERMUKAAN);
        UIManager.put("nimbusSelectionBackground", COKLAT);
        UIManager.put("nimbusFocus", AKSEN);
        UIManager.put("text", TEKS);
        UIManager.put("defaultFont", FONT_NORMAL);
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    return;
                }
            }
        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException
                 | UnsupportedLookAndFeelException ex) {
            LOG.log(Level.WARNING, "Look and Feel Nimbus gagal dipasang, memakai bawaan JDK.", ex);
        }
    }

    /**
     * Merapikan tabel: tanpa garis grid, baris bergantian warna, header cokelat.
     *
     * @param kolomKanan  indeks kolom yang rata kanan (mis. nominal)
     * @param kolomTengah indeks kolom yang rata tengah (mis. qty)
     */
    public static void gayaTabel(JTable tabel, int[] kolomKanan, int[] kolomTengah) {
        tabel.setRowHeight(32);
        tabel.setShowGrid(false);
        tabel.setIntercellSpacing(new Dimension(0, 0));
        tabel.setFillsViewportHeight(true);
        tabel.setFont(FONT_NORMAL);
        tabel.setForeground(TEKS);
        tabel.setBackground(PERMUKAAN);
        tabel.setSelectionBackground(SELEKSI);
        tabel.setSelectionForeground(TEKS);

        JTableHeader header = tabel.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 32));
        header.setDefaultRenderer(new RendererTabel(true, kolomKanan, kolomTengah));
        tabel.setDefaultRenderer(Object.class, new RendererTabel(false, kolomKanan, kolomTengah));
    }

    /** Renderer sel tabel dan header bergaya tema. */
    private static final class RendererTabel extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;
        private final boolean header;
        private final int[] kanan;
        private final int[] tengah;

        RendererTabel(boolean header, int[] kanan, int[] tengah) {
            this.header = header;
            this.kanan = kanan;
            this.tengah = tengah;
        }

        @Override
        public Component getTableCellRendererComponent(JTable tabel, Object nilai, boolean terpilih,
                                                       boolean fokus, int baris, int kolom) {
            super.getTableCellRendererComponent(tabel, nilai, terpilih, false, baris, kolom);
            setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
            setHorizontalAlignment(berisi(kanan, kolom) ? SwingConstants.RIGHT
                    : berisi(tengah, kolom) ? SwingConstants.CENTER : SwingConstants.LEFT);
            if (header) {
                setBackground(COKLAT);
                setForeground(KRIM_TEKS);
                setFont(FONT_TEBAL);
            } else {
                setFont(FONT_NORMAL);
                setForeground(TEKS);
                setBackground(terpilih ? SELEKSI : (baris % 2 == 0 ? PERMUKAAN : BARIS_GANJIL));
            }
            return this;
        }

        private static boolean berisi(int[] daftar, int nilai) {
            for (int d : daftar) {
                if (d == nilai) {
                    return true;
                }
            }
            return false;
        }
    }
}
