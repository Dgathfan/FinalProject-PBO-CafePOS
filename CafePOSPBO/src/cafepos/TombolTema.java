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
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Tombol bergaya tema (digambar sendiri, jadi tampil sama di semua OS).
 * UTAMA = aksi penting, SEKUNDER = aksi biasa, BAHAYA = aksi merusak/membatalkan,
 * HEADER = tombol di atas latar cokelat tua.
 */
@SuppressWarnings({"serial", "this-escape"})
public class TombolTema extends JButton {
    private static final long serialVersionUID = 1L;

    /** Gaya visual tombol. */
    public enum Gaya { UTAMA, SEKUNDER, BAHAYA, HEADER }

    private final Gaya gaya;
    private boolean hover;

    /** Membuat tombol dengan teks dan gaya tertentu. */
    public TombolTema(String teks, Gaya gaya) {
        super(teks);
        this.gaya = gaya;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setFont(Tema.FONT_TEBAL);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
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
        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                repaint();
            }
        });
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        return new Dimension(fm.stringWidth(getText()) + 32, Math.max(fm.getHeight() + 14, 36));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        boolean aktif = isEnabled();
        boolean tekan = getModel().isPressed();
        Color latar;
        Color garis = null;
        Color teks;
        switch (gaya) {
            case UTAMA -> {
                latar = !aktif ? Tema.NONAKTIF : tekan ? Tema.COKLAT_TUA : hover ? Tema.COKLAT_HOVER : Tema.COKLAT;
                teks = Color.WHITE;
            }
            case BAHAYA -> {
                latar = tekan ? new Color(0xF6DAD5) : hover ? new Color(0xFBEAE7) : Tema.PERMUKAAN;
                garis = aktif ? Tema.BAHAYA : Tema.NONAKTIF;
                teks = aktif ? Tema.BAHAYA : Tema.NONAKTIF;
            }
            case HEADER -> {
                latar = new Color(255, 255, 255, tekan ? 70 : hover ? 45 : 20);
                garis = new Color(255, 255, 255, 90);
                teks = Tema.KRIM_TEKS;
            }
            default -> {
                latar = tekan ? Tema.SELEKSI : hover ? Tema.BARIS_GANJIL : Tema.PERMUKAAN;
                garis = aktif ? Tema.COKLAT : Tema.NONAKTIF;
                teks = aktif ? Tema.COKLAT : Tema.NONAKTIF;
            }
        }

        int w = getWidth();
        int h = getHeight();
        g2.setColor(latar);
        g2.fillRoundRect(0, 0, w - 1, h - 1, 12, 12);
        if (garis != null) {
            g2.setColor(garis);
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawRoundRect(0, 0, w - 1, h - 1, 12, 12);
        }
        if (isFocusOwner() && aktif) {
            g2.setColor(Tema.AKSEN);
            g2.setStroke(new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                    10f, new float[]{2f, 2f}, 0f));
            g2.drawRoundRect(3, 3, w - 7, h - 7, 8, 8);
        }

        g2.setFont(getFont());
        g2.setColor(teks);
        FontMetrics fm = g2.getFontMetrics();
        int x = (w - fm.stringWidth(getText())) / 2;
        int y = (h - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(getText(), x, y);
        g2.dispose();
    }
}
