package cafepos;

import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.event.KeyEvent;

/**
 * ABSTRACT CLASS induk semua dialog aplikasi (INHERITANCE + TEMPLATE).
 * Menyediakan kerangka seragam: header cokelat (judul + subjudul), badan, baris status
 * inline untuk pesan galat/info, deretan tombol aksi, serta Esc = tutup.
 */
@SuppressWarnings({"serial", "this-escape"})
public abstract class DialogDasar extends JDialog {
    private static final long serialVersionUID = 1L;

    private final JLabel lblStatus = new JLabel(" ");
    private final JPanel panelAksi = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));

    /**
     * @param owner     jendela induk (boleh null)
     * @param judul     judul pada title bar dan header
     * @param subjudul  keterangan kecil di bawah judul (boleh kosong)
     */
    protected DialogDasar(Frame owner, String judul, String subjudul) {
        super(owner, judul, true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel akar = new JPanel(new BorderLayout());
        akar.setBackground(Tema.LATAR);
        setContentPane(akar);

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(Tema.COKLAT_TUA);
        header.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 20, 14, 20));
        header.add(Tema.label(judul, Tema.FONT_SUBJUDUL, Tema.KRIM_TEKS));
        if (subjudul != null && !subjudul.isBlank()) {
            header.add(javax.swing.Box.createVerticalStrut(2));
            header.add(Tema.label(subjudul, Tema.FONT_KECIL, Tema.KRIM_REDUP));
        }
        akar.add(header, BorderLayout.NORTH);

        panelAksi.setOpaque(false);
        lblStatus.setFont(Tema.FONT_NORMAL);
        JPanel kaki = new JPanel(new BorderLayout(0, 10));
        kaki.setOpaque(false);
        kaki.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 20, 16, 20));
        kaki.add(lblStatus, BorderLayout.NORTH);
        kaki.add(panelAksi, BorderLayout.SOUTH);
        akar.add(kaki, BorderLayout.SOUTH);

        getRootPane().registerKeyboardAction(e -> aksiTutup(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    /**
     * Memasang badan dialog dan tombol aksi (urutan kiri → kanan), lalu mengatur ukuran
     * dan posisi dialog. Panggil sekali di akhir konstruktor subclass.
     */
    protected void susun(JComponent badan, JComponent... tombol) {
        JPanel pembungkus = new JPanel(new BorderLayout());
        pembungkus.setOpaque(false);
        pembungkus.setBorder(javax.swing.BorderFactory.createEmptyBorder(16, 20, 8, 20));
        pembungkus.add(badan, BorderLayout.CENTER);
        getContentPane().add(pembungkus, BorderLayout.CENTER);
        for (JComponent t : tombol) {
            panelAksi.add(t);
        }
        pack();
        setLocationRelativeTo(getOwner());
    }

    /** Aksi saat Esc ditekan; default menutup dialog. */
    protected void aksiTutup() {
        dispose();
    }

    /** Menampilkan pesan galat merah pada baris status inline. */
    protected void tampilkanGalat(String pesan) {
        lblStatus.setForeground(Tema.BAHAYA);
        lblStatus.setText(pesan);
    }

    /** Menampilkan pesan sukses hijau pada baris status inline. */
    protected void tampilkanInfo(String pesan) {
        lblStatus.setForeground(Tema.HIJAU);
        lblStatus.setText(pesan);
    }

    /** Mengosongkan baris status. */
    protected void bersihkanStatus() {
        lblStatus.setText(" ");
    }
}
