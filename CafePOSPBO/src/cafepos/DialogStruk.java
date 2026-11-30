package cafepos;

import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.Dimension;
import java.awt.Frame;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;

/** Dialog struk pembayaran: teks monospaced rapi dengan tombol Salin dan Tutup. */
@SuppressWarnings({"serial", "this-escape"})
public class DialogStruk extends DialogDasar {
    private static final long serialVersionUID = 1L;

    /** @param struk teks struk hasil {@link Order#cetakStruk(PaymentResult)} */
    public DialogStruk(Frame owner, String struk) {
        super(owner, "Pembayaran Berhasil", "Struk transaksi — sudah tercatat di log penjualan");

        JTextArea area = new JTextArea(struk);
        area.setEditable(false);
        area.setFont(Tema.FONT_MONO);
        area.setForeground(Tema.TEKS);
        area.setBackground(Tema.PERMUKAAN);
        area.setBorder(Tema.bantalan(14));
        area.setCaretPosition(0);
        JScrollPane gulir = new JScrollPane(area);
        gulir.setBorder(javax.swing.BorderFactory.createLineBorder(Tema.GARIS));
        gulir.setPreferredSize(new Dimension(420, 400));

        TombolTema btnSalin = new TombolTema("Salin", TombolTema.Gaya.SEKUNDER);
        TombolTema btnTutup = new TombolTema("Tutup", TombolTema.Gaya.UTAMA);
        btnSalin.addActionListener(e -> {
            try {
                Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(struk), null);
                tampilkanInfo("Struk disalin ke clipboard.");
            } catch (IllegalStateException | SecurityException ex) {
                tampilkanGalat("Clipboard tidak tersedia: " + ex.getMessage());
            }
        });
        btnTutup.addActionListener(e -> dispose());
        getRootPane().setDefaultButton(btnTutup);

        susun(gulir, btnSalin, btnTutup);
    }
}
