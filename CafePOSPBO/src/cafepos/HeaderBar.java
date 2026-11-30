package cafepos;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Bilah header aplikasi: logo, judul, info pengguna, jam, dan tombol navigasi.
 * Tombol Kelola Menu & Laporan hanya muncul jika {@link User#bisaKelolaMenu()} (polimorfik).
 */
@SuppressWarnings({"serial", "this-escape"})
public class HeaderBar extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FORMAT_JAM = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final JLabel lblJam = Tema.label(" ", Tema.FONT_TEBAL, Tema.KRIM_TEKS);
    private final transient Timer jam;

    /**
     * @param user       pengguna yang sedang login
     * @param onKelola   aksi tombol "Kelola Menu" (Manager)
     * @param onLaporan  aksi tombol "Laporan" (Manager)
     * @param onLogout   aksi tombol "Logout"
     */
    public HeaderBar(User user, Runnable onKelola, Runnable onLaporan, Runnable onLogout) {
        super(new BorderLayout(16, 0));
        setBackground(Tema.COKLAT_TUA);
        setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));

        JPanel judul = new JPanel();
        judul.setOpaque(false);
        judul.setLayout(new BoxLayout(judul, BoxLayout.Y_AXIS));
        judul.add(Tema.label("COFFEECHOP CAFE", Tema.FONT_JUDUL, Tema.KRIM_TEKS));
        judul.add(Tema.label("Sistem Point of Sale", Tema.FONT_KECIL, Tema.KRIM_REDUP));

        JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        kiri.setOpaque(false);
        kiri.add(new JLabel(new IkonCangkir()));
        kiri.add(judul);
        add(kiri, BorderLayout.WEST);

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        kanan.setOpaque(false);
        kanan.add(Tema.label("<html>Masuk sebagai <b>" + user.getUsername() + "</b> (" + user.getRole() + ")</html>",
                Tema.FONT_NORMAL, Tema.KRIM_TEKS));
        kanan.add(lblJam);
        if (user.bisaKelolaMenu()) {
            kanan.add(tombol("Kelola Menu", onKelola));
            kanan.add(tombol("Laporan", onLaporan));
        }
        kanan.add(tombol("Logout", onLogout));
        add(kanan, BorderLayout.EAST);

        jam = new Timer(1000, e -> perbaruiJam());
        perbaruiJam();
        jam.start();
    }

    private TombolTema tombol(String teks, Runnable aksi) {
        TombolTema t = new TombolTema(teks, TombolTema.Gaya.HEADER);
        t.addActionListener(e -> aksi.run());
        return t;
    }

    private void perbaruiJam() {
        lblJam.setText(LocalTime.now().format(FORMAT_JAM));
    }

    /** Menghentikan timer jam (panggil saat jendela ditutup / logout). */
    public void hentikan() {
        jam.stop();
    }

    /** Logo cangkir kopi yang digambar dengan Graphics2D (tanpa file gambar). */
    private static final class IkonCangkir implements Icon {
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Tema.KRIM_TEKS);
            g2.fillRoundRect(x + 2, y + 11, 22, 17, 8, 8);            // badan cangkir
            g2.setStroke(new BasicStroke(2.6f));
            g2.drawArc(x + 17, y + 14, 10, 11, -90, 180);               // gagang
            g2.fillRoundRect(x, y + 29, 28, 3, 3, 3);                   // piring
            g2.setColor(Tema.AKSEN);
            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (int i = 0; i < 3; i++) {                               // uap
                int ux = x + 8 + i * 6;
                g2.drawLine(ux, y + 8, ux + 2, y + 4);
                g2.drawLine(ux + 2, y + 4, ux, y);
            }
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return 30;
        }

        @Override
        public int getIconHeight() {
            return 34;
        }
    }
}
