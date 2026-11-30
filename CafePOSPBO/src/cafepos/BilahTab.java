package cafepos;

import javax.swing.ButtonGroup;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * Pengganti JTabbedPane bergaya tema: deretan tab berbentuk pil di atas, isi berganti di bawah.
 * Dipakai di panel menu (kategori) dan dialog laporan.
 */
@SuppressWarnings({"serial", "this-escape"})
public class BilahTab extends JPanel {
    private static final long serialVersionUID = 1L;

    private final JPanel barisChip = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
    private final CardLayout kartu = new CardLayout();
    private final JPanel isi = new JPanel(kartu);
    private final ButtonGroup grup = new ButtonGroup();
    private final List<ChipTab> chips = new ArrayList<>();

    /** Membuat bilah tab kosong. */
    public BilahTab() {
        super(new BorderLayout(0, 10));
        setOpaque(false);
        barisChip.setOpaque(false);
        isi.setOpaque(false);
        add(barisChip, BorderLayout.NORTH);
        add(isi, BorderLayout.CENTER);
    }

    /** Menambah satu tab; tab pertama otomatis terpilih. */
    public void tambah(String judul, JComponent komponen) {
        int indeks = chips.size();
        ChipTab chip = new ChipTab(judul);
        chip.addActionListener(e -> setTerpilih(indeks));
        chips.add(chip);
        grup.add(chip);
        barisChip.add(chip);
        isi.add(komponen, String.valueOf(indeks));
        if (indeks == 0) {
            setTerpilih(0);
        }
    }

    /** Menghapus semua tab beserta isinya. */
    public void hapusSemua() {
        for (ChipTab c : chips) {
            grup.remove(c);
        }
        chips.clear();
        barisChip.removeAll();
        isi.removeAll();
        revalidate();
        repaint();
    }

    /** Memilih tab berdasarkan indeks (diabaikan jika di luar rentang). */
    public void setTerpilih(int indeks) {
        if (indeks < 0 || indeks >= chips.size()) {
            return;
        }
        chips.get(indeks).setSelected(true);
        kartu.show(isi, String.valueOf(indeks));
    }

    /** @return indeks tab terpilih, atau -1 jika belum ada tab */
    public int getTerpilih() {
        for (int i = 0; i < chips.size(); i++) {
            if (chips.get(i).isSelected()) {
                return i;
            }
        }
        return -1;
    }

    /** @return jumlah tab */
    public int getJumlah() {
        return chips.size();
    }

    /** @return teks judul tab ke-{@code indeks} */
    public String getJudul(int indeks) {
        return chips.get(indeks).getText();
    }

    /** Tab berbentuk pil: terpilih = cokelat penuh, tidak terpilih = putih berbingkai. */
    private static final class ChipTab extends JToggleButton {
        private static final long serialVersionUID = 1L;
        private boolean hover;

        ChipTab(String teks) {
            super(teks);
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
        }

        @Override
        public Dimension getPreferredSize() {
            FontMetrics fm = getFontMetrics(getFont());
            return new Dimension(fm.stringWidth(getText()) + 30, 32);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            boolean terpilih = isSelected();
            Color latar = terpilih ? Tema.COKLAT : hover ? Tema.SELEKSI : Tema.PERMUKAAN;
            g2.setColor(latar);
            g2.fillRoundRect(0, 0, w - 1, h - 1, h, h);
            if (!terpilih) {
                g2.setColor(Tema.GARIS);
                g2.drawRoundRect(0, 0, w - 1, h - 1, h, h);
            }
            g2.setFont(getFont());
            g2.setColor(terpilih ? Color.WHITE : Tema.COKLAT);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(getText(), (w - fm.stringWidth(getText())) / 2,
                    (h - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }
}
