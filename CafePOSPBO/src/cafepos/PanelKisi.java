package cafepos;

import javax.swing.JPanel;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.Rectangle;

/**
 * Panel grid kartu yang responsif: jumlah kolom menyesuaikan lebar jendela,
 * lebar kartu melebar merata untuk mengisi baris. Dipakai di dalam JScrollPane
 * (melacak lebar viewport sehingga tidak pernah muncul scroll horizontal).
 */
@SuppressWarnings({"serial", "this-escape"})
public class PanelKisi extends JPanel implements Scrollable {
    private static final long serialVersionUID = 1L;
    private static final int JARAK = 10;

    /** Membuat panel kisi kosong; tambahkan kartu dengan add(). */
    public PanelKisi() {
        super(null);
        setOpaque(false);
        setBorder(Tema.bantalan(12));
        setLayout(new LayoutKisi());
    }

    private static int hitungKolom(int lebarTersedia) {
        return Math.max(1, (lebarTersedia + JARAK) / (KartuMenu.LEBAR_MIN + JARAK));
    }

    /** Menyusun komponen menjadi baris-baris kartu dengan lebar sama. */
    private static final class LayoutKisi implements LayoutManager {
        @Override
        public void addLayoutComponent(String nama, Component komponen) {
            // tidak ada batasan per komponen
        }

        @Override
        public void removeLayoutComponent(Component komponen) {
            // tidak ada state per komponen
        }

        @Override
        public Dimension preferredLayoutSize(Container induk) {
            Insets in = induk.getInsets();
            int lebar = induk.getWidth() > 0 ? induk.getWidth() : 3 * (KartuMenu.LEBAR_MIN + JARAK);
            int kolom = hitungKolom(lebar - in.left - in.right);
            int n = induk.getComponentCount();
            int baris = (n + kolom - 1) / kolom;
            int tinggi = baris == 0 ? 0 : baris * KartuMenu.TINGGI + (baris - 1) * JARAK;
            return new Dimension(lebar, tinggi + in.top + in.bottom);
        }

        @Override
        public Dimension minimumLayoutSize(Container induk) {
            Insets in = induk.getInsets();
            return new Dimension(KartuMenu.LEBAR_MIN + in.left + in.right, KartuMenu.TINGGI + in.top + in.bottom);
        }

        @Override
        public void layoutContainer(Container induk) {
            Insets in = induk.getInsets();
            int tersedia = induk.getWidth() - in.left - in.right;
            int kolom = hitungKolom(tersedia);
            int lebarKartu = (tersedia - JARAK * (kolom - 1)) / kolom;
            for (int i = 0; i < induk.getComponentCount(); i++) {
                int bar = i / kolom;
                int kol = i % kolom;
                induk.getComponent(i).setBounds(
                        in.left + kol * (lebarKartu + JARAK),
                        in.top + bar * (KartuMenu.TINGGI + JARAK),
                        lebarKartu, KartuMenu.TINGGI);
            }
        }
    }

    // ---------- Scrollable: ikuti lebar viewport ----------
    @Override
    public Dimension getPreferredScrollableViewportSize() {
        return getPreferredSize();
    }

    @Override
    public int getScrollableUnitIncrement(Rectangle area, int orientasi, int arah) {
        return 24;
    }

    @Override
    public int getScrollableBlockIncrement(Rectangle area, int orientasi, int arah) {
        return orientasi == SwingConstants.VERTICAL ? area.height - 24 : area.width - 24;
    }

    @Override
    public boolean getScrollableTracksViewportWidth() {
        return true;
    }

    @Override
    public boolean getScrollableTracksViewportHeight() {
        return false;
    }
}
