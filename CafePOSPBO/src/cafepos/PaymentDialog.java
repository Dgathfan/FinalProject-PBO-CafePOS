package cafepos;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/** Dialog pilihan metode pembayaran: implementasi nyata dari interface Payable. */
@SuppressWarnings({"serial", "this-escape"})
public class PaymentDialog extends DialogDasar {
    private static final long serialVersionUID = 1L;
    private static final String PESAN_NOMINAL =
            "Nominal uang tidak valid. Isi angka bulat, contoh: 50000 atau 50.000.";

    private final long total;
    private final String namaKasir;

    private final JRadioButton rbTunai = new JRadioButton("Tunai / Cash", true);
    private final JRadioButton rbQris = new JRadioButton("QRIS");
    private final JRadioButton rbDebit = new JRadioButton("Debit");

    private final JTextField txtUang = new JTextField(14);
    private final JTextField txtKartu = new JTextField(18);
    private final JLabel lblKembalian = Tema.label(" ", Tema.FONT_TEBAL, Tema.TEKS_REDUP);

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel panelInput = new JPanel(cardLayout);

    private boolean disetujui;

    /**
     * @param total     total tagihan dalam Rupiah
     * @param namaKasir nama kasir yang tercatat di struk
     */
    public PaymentDialog(Frame owner, long total, String namaKasir) {
        super(owner, "Pembayaran", "Pilih metode lalu konfirmasi");
        this.total = total;
        this.namaKasir = namaKasir;
        txtUang.setText(String.valueOf(total));

        JPanel badan = new JPanel(new BorderLayout(0, 14));
        badan.setOpaque(false);

        // total tagihan
        JPanel panelTotal = new JPanel(new BorderLayout());
        panelTotal.setBackground(Tema.PERMUKAAN);
        panelTotal.setBorder(Tema.borderKartu(12));
        panelTotal.add(Tema.label("Total pembayaran", Tema.FONT_KECIL, Tema.TEKS_REDUP), BorderLayout.NORTH);
        panelTotal.add(Tema.label(FormatRupiah.format(total), Tema.FONT_TOTAL, Tema.COKLAT), BorderLayout.CENTER);
        badan.add(panelTotal, BorderLayout.NORTH);

        // pilihan metode
        ButtonGroup grup = new ButtonGroup();
        JPanel metode = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        metode.setOpaque(false);
        for (JRadioButton rb : new JRadioButton[]{rbTunai, rbQris, rbDebit}) {
            rb.setOpaque(false);
            rb.setFont(Tema.FONT_TEBAL);
            grup.add(rb);
            metode.add(rb);
        }

        panelInput.setOpaque(false);
        panelInput.add(panelTunai(), "Tunai");
        panelInput.add(panelQris(), "QRIS");
        panelInput.add(panelDebit(), "Debit");
        rbTunai.addActionListener(e -> pilihMetode("Tunai"));
        rbQris.addActionListener(e -> pilihMetode("QRIS"));
        rbDebit.addActionListener(e -> pilihMetode("Debit"));

        JPanel tengah = new JPanel(new BorderLayout(0, 10));
        tengah.setOpaque(false);
        tengah.add(metode, BorderLayout.NORTH);
        tengah.add(panelInput, BorderLayout.CENTER);
        badan.add(tengah, BorderLayout.CENTER);

        txtUang.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                perbaruiKembalian();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                perbaruiKembalian();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                perbaruiKembalian();
            }
        });
        perbaruiKembalian();

        TombolTema btnBatal = new TombolTema("Batal", TombolTema.Gaya.SEKUNDER);
        TombolTema btnBayar = new TombolTema("Bayar Sekarang", TombolTema.Gaya.UTAMA);
        btnBatal.addActionListener(e -> dispose());
        btnBayar.addActionListener(e -> konfirmasi());
        getRootPane().setDefaultButton(btnBayar);

        susun(badan, btnBatal, btnBayar);
        setResizable(false);
    }

    private JPanel panelTunai() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 0, 4, 10);
        g.anchor = GridBagConstraints.WEST;

        g.gridx = 0;
        g.gridy = 0;
        panel.add(Tema.label("Uang diterima", Tema.FONT_TEBAL, Tema.TEKS), g);
        g.gridx = 1;
        panel.add(txtUang, g);

        JPanel cepat = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        cepat.setOpaque(false);
        cepat.add(tombolCepat("Uang pas", total));
        cepat.add(tombolCepat("50.000", 50_000));
        cepat.add(tombolCepat("100.000", 100_000));
        g.gridx = 1;
        g.gridy = 1;
        panel.add(cepat, g);

        g.gridx = 1;
        g.gridy = 2;
        panel.add(lblKembalian, g);
        return panel;
    }

    private TombolTema tombolCepat(String teks, long nominal) {
        TombolTema tombol = new TombolTema(teks, TombolTema.Gaya.SEKUNDER);
        tombol.setFont(Tema.FONT_KECIL_TEBAL);
        tombol.addActionListener(e -> {
            txtUang.setText(String.valueOf(nominal));
            bersihkanStatus();
        });
        return tombol;
    }

    private JPanel panelQris() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Tema.PERMUKAAN);
        panel.setBorder(Tema.borderKartu(14));
        panel.add(Tema.label("<html>Menunggu pembayaran QRIS…<br>"
                + "<small>(simulasi — dianggap sukses saat konfirmasi)</small></html>",
                Tema.FONT_NORMAL, Tema.TEKS), BorderLayout.CENTER);
        return panel;
    }

    private JPanel panelDebit() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 0, 4, 10);
        g.anchor = GridBagConstraints.WEST;
        g.gridx = 0;
        g.gridy = 0;
        panel.add(Tema.label("No. kartu", Tema.FONT_TEBAL, Tema.TEKS), g);
        g.gridx = 1;
        panel.add(txtKartu, g);
        g.gridx = 1;
        g.gridy = 1;
        panel.add(Tema.label("12–19 digit angka (simulasi)", Tema.FONT_KECIL, Tema.TEKS_REDUP), g);
        return panel;
    }

    private void pilihMetode(String nama) {
        cardLayout.show(panelInput, nama);
        bersihkanStatus();
    }

    /** Menampilkan kembalian/kekurangan secara langsung saat nominal diketik. */
    private void perbaruiKembalian() {
        try {
            long uang = FormatRupiah.parse(txtUang.getText());
            if (uang >= total) {
                lblKembalian.setForeground(Tema.HIJAU);
                lblKembalian.setText("Kembalian: " + FormatRupiah.format(uang - total));
            } else {
                lblKembalian.setForeground(Tema.BAHAYA);
                lblKembalian.setText("Kurang: " + FormatRupiah.format(total - uang));
            }
        } catch (NumberFormatException ex) {
            lblKembalian.setForeground(Tema.TEKS_REDUP);
            lblKembalian.setText(" ");
        }
    }

    private void konfirmasi() {
        try {
            if (rbTunai.isSelected()) {
                long uang = FormatRupiah.parse(txtUang.getText());
                if (uang < total) {
                    tampilkanGalat("Uang kurang " + FormatRupiah.format(total - uang) + ".");
                    return;
                }
            }
            getMetodePembayaran(); // validasi input metode lebih awal (mis. nomor kartu)
            disetujui = true;
            dispose();
        } catch (NumberFormatException ex) {
            tampilkanGalat(PESAN_NOMINAL);
        } catch (IllegalArgumentException ex) {
            tampilkanGalat(ex.getMessage());
        }
    }

    /** Factory kecil: mengembalikan objek yang mengimplementasikan Payable. */
    public Payable getMetodePembayaran() {
        if (rbTunai.isSelected()) {
            return new Cash(FormatRupiah.parse(txtUang.getText()), namaKasir);
        }
        if (rbQris.isSelected()) {
            return new QRIS(namaKasir);
        }
        return new Debit(txtKartu.getText(), namaKasir);
    }

    /** @return true jika pengguna menekan "Bayar Sekarang" dengan input valid */
    public boolean isDisetujui() {
        return disetujui;
    }
}
