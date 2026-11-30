package cafepos;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Insets;
import java.util.List;
import java.util.function.Consumer;

/** Panel kiri: kolom pencarian + tab kategori berisi kartu menu. */
@SuppressWarnings({"serial", "this-escape"})
public class PanelMenu extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final String[] JENIS = {"Coffee", "Non-Coffee", "Pastry"};

    private final transient MenuKatalog katalog;
    private final transient Consumer<MenuItem> onPilih;
    private final BilahTab tab = new BilahTab();
    private final JTextField txtCari = new JTextField() {
        private static final long serialVersionUID = 1L;

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getText().isEmpty() && !isFocusOwner()) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setColor(Tema.NONAKTIF);
                g2.setFont(Tema.FONT_NORMAL);
                Insets in = getInsets();
                g2.drawString("Cari nama menu…  (Ctrl+F)", in.left + 2,
                        (getHeight() + g2.getFontMetrics().getAscent() - g2.getFontMetrics().getDescent()) / 2);
                g2.dispose();
            }
        }
    };

    /**
     * @param katalog sumber data menu
     * @param onPilih dipanggil saat kartu menu diklik (menambah ke keranjang)
     */
    public PanelMenu(MenuKatalog katalog, Consumer<MenuItem> onPilih) {
        super(new BorderLayout(0, 10));
        this.katalog = katalog;
        this.onPilih = onPilih;
        setOpaque(false);

        TombolTema btnBersih = new TombolTema("Bersihkan", TombolTema.Gaya.SEKUNDER);
        btnBersih.addActionListener(e -> {
            txtCari.setText("");
            txtCari.requestFocusInWindow();
        });
        JPanel bilahCari = new JPanel(new BorderLayout(10, 0));
        bilahCari.setOpaque(false);
        bilahCari.add(Tema.label("Cari menu", Tema.FONT_TEBAL, Tema.TEKS), BorderLayout.WEST);
        bilahCari.add(txtCari, BorderLayout.CENTER);
        bilahCari.add(btnBersih, BorderLayout.EAST);
        add(bilahCari, BorderLayout.NORTH);

        add(tab, BorderLayout.CENTER);

        txtCari.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                muatUlang();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                muatUlang();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                muatUlang();
            }
        });
        muatUlang();
    }

    /** Membangun ulang semua kartu supaya stok yang tampil selalu terkini (tab & kata cari dipertahankan). */
    public void muatUlang() {
        int terpilih = tab.getTerpilih();
        String kata = txtCari.getText();
        boolean mencari = !kata.isBlank();
        tab.hapusSemua();

        for (String jenis : JENIS) {
            List<MenuItem> hasil = katalog.cari(jenis, kata);
            JComponent isi;
            if (hasil.isEmpty()) {
                String pesan = mencari ? "Tidak ada menu \"" + kata.trim() + "\" di kategori ini."
                        : "Belum ada menu di kategori ini.";
                JLabel kosong = Tema.label(pesan, Tema.FONT_NORMAL, Tema.TEKS_REDUP);
                kosong.setHorizontalAlignment(SwingConstants.CENTER);
                isi = kosong;
            } else {
                PanelKisi kisi = new PanelKisi();
                for (MenuItem menu : hasil) {
                    KartuMenu kartu = new KartuMenu(menu);
                    kartu.addActionListener(e -> onPilih.accept(menu));
                    kisi.add(kartu);
                }
                // PanelKisi harus langsung menjadi view JScrollPane (Scrollable) agar lebarnya
                // mengikuti viewport; membungkusnya dengan panel biasa memutus perilaku itu.
                isi = kisi;
            }
            JScrollPane gulir = new JScrollPane(isi);
            gulir.setBorder(BorderFactory.createEmptyBorder());
            gulir.getViewport().setBackground(Tema.LATAR);
            gulir.getVerticalScrollBar().setUnitIncrement(24);
            tab.tambah(mencari ? jenis + " (" + hasil.size() + ")" : jenis, gulir);
        }

        if (terpilih >= 0) {
            tab.setTerpilih(terpilih);
        }
    }

    /** Memindahkan fokus keyboard ke kolom pencarian. */
    public void fokusKePencarian() {
        txtCari.requestFocusInWindow();
        txtCari.selectAll();
    }
}
