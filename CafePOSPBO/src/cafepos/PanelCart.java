package cafepos;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import javax.swing.AbstractAction;

/** Panel kanan: keranjang pesanan, ringkasan total, serta tombol Bayar dan Batalkan Order. */
@SuppressWarnings({"serial", "this-escape"})
public class PanelCart extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final String KARTU_TABEL = "tabel";
    private static final String KARTU_KOSONG = "kosong";

    /** INTERFACE callback: aksi yang bisa dipicu dari panel keranjang (diimplementasi PosApp). */
    public interface Aksi {
        /** Menambah 1 porsi menu yang dipilih di keranjang. */
        void tambah(MenuItem menu);

        /** Mengurangi 1 porsi menu yang dipilih di keranjang. */
        void kurang(MenuItem menu);

        /** Menghapus seluruh baris menu dari keranjang. */
        void hapus(MenuItem menu);

        /** Membatalkan seluruh order. */
        void batalkan();

        /** Memulai pembayaran. */
        void bayar();
    }

    private final transient Aksi aksi;
    private final DefaultTableModel model;
    private final JTable tabel;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel isiTengah = new JPanel(cardLayout);
    private final JLabel lblJumlah = Tema.label("0 item", Tema.FONT_KECIL, Tema.TEKS_REDUP);
    private final JLabel lblQty = Tema.label("0", Tema.FONT_TEBAL, Tema.TEKS);
    private final JLabel lblTotal = Tema.label("Rp 0", Tema.FONT_TOTAL, Tema.COKLAT);
    private final TombolTema btnKurang = new TombolTema("−", TombolTema.Gaya.SEKUNDER);
    private final TombolTema btnTambah = new TombolTema("+", TombolTema.Gaya.SEKUNDER);
    private final TombolTema btnHapus = new TombolTema("Hapus Item", TombolTema.Gaya.SEKUNDER);
    private final TombolTema btnBayar = new TombolTema("BAYAR  (F9)", TombolTema.Gaya.UTAMA);
    private final TombolTema btnBatal = new TombolTema("Batalkan Order", TombolTema.Gaya.BAHAYA);
    private transient Order order;

    /** @param aksi penerima aksi tombol-tombol keranjang */
    public PanelCart(Aksi aksi) {
        super(new BorderLayout(0, 10));
        this.aksi = aksi;
        setBackground(Tema.PERMUKAAN);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.GARIS), Tema.bantalan(14)));

        // judul
        JPanel judul = new JPanel(new BorderLayout());
        judul.setOpaque(false);
        judul.add(Tema.label("ORDER CART", Tema.FONT_SUBJUDUL, Tema.COKLAT_TUA), BorderLayout.WEST);
        judul.add(lblJumlah, BorderLayout.EAST);
        add(judul, BorderLayout.NORTH);

        // tabel keranjang
        model = new DefaultTableModel(new String[]{"Item", "Qty", "Subtotal"}, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabel = new JTable(model);
        Tema.gayaTabel(tabel, new int[]{2}, new int[]{1});
        tabel.getColumnModel().getColumn(1).setMaxWidth(60);
        tabel.getColumnModel().getColumn(2).setPreferredWidth(110);
        pasangPintasanHapus();

        JScrollPane gulir = new JScrollPane(tabel);
        gulir.setBorder(BorderFactory.createLineBorder(Tema.GARIS));
        gulir.getViewport().setBackground(Tema.PERMUKAAN);

        JLabel kosong = Tema.label("<html><div style='text-align:center'>Keranjang masih kosong<br>"
                + "<small>Klik kartu menu di sebelah kiri<br>untuk menambah pesanan</small></div></html>",
                Tema.FONT_NORMAL, Tema.TEKS_REDUP);
        kosong.setHorizontalAlignment(SwingConstants.CENTER);
        JPanel panelKosong = new JPanel(new BorderLayout());
        panelKosong.setBackground(Tema.PERMUKAAN);
        panelKosong.setBorder(BorderFactory.createLineBorder(Tema.GARIS));
        panelKosong.add(kosong, BorderLayout.CENTER);

        isiTengah.setOpaque(false);
        isiTengah.add(gulir, KARTU_TABEL);
        isiTengah.add(panelKosong, KARTU_KOSONG);
        add(isiTengah, BorderLayout.CENTER);

        // bagian bawah
        JPanel qty = new JPanel(new GridLayout(1, 3, 8, 0));
        qty.setOpaque(false);
        qty.add(btnKurang);
        qty.add(btnTambah);
        qty.add(btnHapus);
        btnKurang.addActionListener(e -> terapkanKeTerpilih(aksi::kurang));
        btnTambah.addActionListener(e -> terapkanKeTerpilih(aksi::tambah));
        btnHapus.addActionListener(e -> terapkanKeTerpilih(aksi::hapus));

        JPanel ringkasan = new JPanel(new GridLayout(2, 1, 0, 4));
        ringkasan.setOpaque(false);
        ringkasan.add(barisRingkasan("Total porsi", lblQty));
        ringkasan.add(barisRingkasan("TOTAL", lblTotal));

        btnBayar.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 17));
        btnBayar.addActionListener(e -> aksi.bayar());
        btnBatal.addActionListener(e -> aksi.batalkan());
        JPanel tombolUtama = new JPanel(new GridLayout(2, 1, 0, 8));
        tombolUtama.setOpaque(false);
        tombolUtama.add(btnBayar);
        tombolUtama.add(btnBatal);

        JPanel bawah = new JPanel(new BorderLayout(0, 10));
        bawah.setOpaque(false);
        bawah.add(qty, BorderLayout.NORTH);
        bawah.add(ringkasan, BorderLayout.CENTER);
        bawah.add(tombolUtama, BorderLayout.SOUTH);
        add(bawah, BorderLayout.SOUTH);

        tampilkan(null);
    }

    private JPanel barisRingkasan(String label, JLabel nilai) {
        JPanel baris = new JPanel(new BorderLayout());
        baris.setOpaque(false);
        baris.add(Tema.label(label, Tema.FONT_NORMAL, Tema.TEKS_REDUP), BorderLayout.WEST);
        nilai.setHorizontalAlignment(SwingConstants.RIGHT);
        baris.add(nilai, BorderLayout.EAST);
        return baris;
    }

    private void pasangPintasanHapus() {
        tabel.getInputMap(JComponent.WHEN_FOCUSED)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0), "hapusItem");
        tabel.getActionMap().put("hapusItem", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                terapkanKeTerpilih(aksi::hapus);
            }
        });
    }

    /** Menjalankan aksi pada item terpilih; jika belum ada yang dipilih, beri tahu pengguna. */
    private void terapkanKeTerpilih(java.util.function.Consumer<MenuItem> tindakan) {
        int baris = tabel.getSelectedRow();
        if (order == null || baris < 0 || baris >= order.getKeranjang().size()) {
            Pesan.info(this, "Pilih dulu item di order cart.");
            return;
        }
        tindakan.accept(order.getKeranjang().get(baris).getItem());
    }

    /**
     * Menyegarkan tampilan sesuai isi order (baris yang dipilih dipertahankan jika masih ada).
     *
     * @param order order aktif; null dianggap keranjang kosong
     */
    public void tampilkan(Order order) {
        this.order = order;
        int terpilih = tabel.getSelectedRow();
        model.setRowCount(0);
        boolean kosong = order == null || order.kosong();
        if (!kosong) {
            for (OrderItem oi : order.getKeranjang()) {
                model.addRow(new Object[]{
                        oi.getItem().getNama(), oi.getQty(), FormatRupiah.format(oi.hitungSubtotal())});
            }
        }
        lblQty.setText(kosong ? "0" : String.valueOf(order.hitungTotalQty()));
        lblJumlah.setText(kosong ? "0 item" : order.getKeranjang().size() + " jenis menu");
        lblTotal.setText(kosong ? "Rp 0" : FormatRupiah.format(order.hitungTotalOrder()));
        cardLayout.show(isiTengah, kosong ? KARTU_KOSONG : KARTU_TABEL);
        for (TombolTema t : new TombolTema[]{btnKurang, btnTambah, btnHapus, btnBayar, btnBatal}) {
            t.setEnabled(!kosong);
        }
        if (!kosong && terpilih >= 0 && terpilih < model.getRowCount()) {
            tabel.setRowSelectionInterval(terpilih, terpilih);
        }
    }
}
