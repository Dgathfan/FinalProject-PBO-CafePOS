package cafepos;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;

/**
 * Jendela utama POS (Java Swing murni) sekaligus pengendali alur: menghubungkan
 * HeaderBar, PanelMenu, dan PanelCart dengan backend (MenuItem, Order, Payable).
 * Tampilan dipecah ke komponen terpisah; class ini hanya memegang logika sesi.
 */
@SuppressWarnings({"serial", "this-escape"})
public class PosApp extends JFrame {
    private static final long serialVersionUID = 1L;

    private final transient MenuKatalog katalog;
    private final transient User user;
    private transient Order order = new Order();

    private final HeaderBar header;
    private final PanelMenu panelMenu;
    private final PanelCart panelCart;
    private final JLabel lblInfo = Tema.label("Siap melayani pelanggan.", Tema.FONT_NORMAL, Tema.TEKS_REDUP);

    /**
     * @param user    pengguna yang login (menentukan tombol yang tersedia)
     * @param katalog katalog menu bersama (dipertahankan antar sesi login)
     */
    public PosApp(User user, MenuKatalog katalog) {
        super("COFFEECHOP — POS Kasir [" + user.getRole() + "]");
        this.user = user;
        this.katalog = katalog;

        header = new HeaderBar(user, this::kelolaMenu, this::lihatLaporan, this::logout);
        panelMenu = new PanelMenu(katalog, this::tambahKeCart);
        panelCart = new PanelCart(new AksiCart());

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, panelMenu, panelCart);
        split.setResizeWeight(0.68);
        split.setContinuousLayout(true);
        split.setBorder(null);
        split.setDividerSize(8);
        panelMenu.setMinimumSize(new Dimension(430, 300));
        panelCart.setMinimumSize(new Dimension(350, 300));

        JPanel isi = new JPanel(new BorderLayout());
        isi.setBackground(Tema.LATAR);
        isi.setBorder(Tema.bantalan(14));
        isi.add(split, BorderLayout.CENTER);

        JPanel kaki = new JPanel(new BorderLayout());
        kaki.setBackground(Tema.PERMUKAAN);
        kaki.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Tema.GARIS),
                BorderFactory.createEmptyBorder(6, 14, 6, 14)));
        kaki.add(lblInfo, BorderLayout.WEST);
        kaki.add(Tema.label("Log transaksi: " + Order.LOG_DEFAULT + "   |   Pintasan: Ctrl+F cari, F9 bayar",
                Tema.FONT_KECIL, Tema.TEKS_REDUP), BorderLayout.EAST);

        JPanel akar = new JPanel(new BorderLayout());
        akar.setBackground(Tema.LATAR);
        akar.add(header, BorderLayout.NORTH);
        akar.add(isi, BorderLayout.CENTER);
        akar.add(kaki, BorderLayout.SOUTH);
        setContentPane(akar);

        pasangPintasan();
        panelCart.tampilkan(order);

        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (akhiriSesi()) {
                    System.exit(0);
                }
            }
        });

        // ukuran menyesuaikan layar (aman untuk 1366x768)
        Rectangle layar = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setMinimumSize(new Dimension(Math.min(960, layar.width), Math.min(600, layar.height)));
        setSize(Math.min(1200, layar.width - 40), Math.min(720, layar.height - 40));
        setLocationRelativeTo(null);
    }

    /** Callback tombol-tombol keranjang → logika pengendali di PosApp. */
    private final class AksiCart implements PanelCart.Aksi {
        @Override
        public void tambah(MenuItem menu) {
            tambahKeCart(menu);
        }

        @Override
        public void kurang(MenuItem menu) {
            order.kurangiItem(menu);
            segarkan();
        }

        @Override
        public void hapus(MenuItem menu) {
            order.hapusItem(menu);
            segarkan();
        }

        @Override
        public void batalkan() {
            batalkanOrder();
        }

        @Override
        public void bayar() {
            prosesBayar();
        }
    }

    private void pasangPintasan() {
        JComponent akar = getRootPane();
        akar.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_F, java.awt.event.InputEvent.CTRL_DOWN_MASK), "cari");
        akar.getActionMap().put("cari", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                panelMenu.fokusKePencarian();
            }
        });
        akar.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_F9, 0), "bayar");
        akar.getActionMap().put("bayar", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                prosesBayar();
            }
        });
    }

    /** Menyegarkan keranjang dan kartu menu (stok) setelah order berubah. */
    private void segarkan() {
        panelCart.tampilkan(order);
        panelMenu.muatUlang();
    }

    private void tambahKeCart(MenuItem menu) {
        try {
            order.tambahItem(menu, 1);
            lblInfo.setText("Ditambahkan: " + menu.getNama());
            segarkan();
        } catch (StokHabisException ex) {
            lblInfo.setText(ex.getMessage());
            Pesan.peringatan(this, "Stok Habis", ex.getMessage());
        }
    }

    private void batalkanOrder() {
        if (order.kosong()) {
            return;
        }
        if (Pesan.konfirmasi(this, "Batalkan Order", "Kosongkan keranjang dan kembalikan semua stok?")) {
            order.batalkan();
            segarkan();
            lblInfo.setText("Order dibatalkan, stok dikembalikan.");
        }
    }

    private void prosesBayar() {
        if (order.kosong()) {
            Pesan.info(this, "Order masih kosong.");
            return;
        }

        PaymentDialog dialog = new PaymentDialog(this, order.hitungTotalOrder(), user.getUsername());
        dialog.setVisible(true);
        if (!dialog.isDisetujui()) {
            return;
        }

        Payable metode = dialog.getMetodePembayaran();
        try {
            PaymentResult hasil = metode.prosesBayar(order.hitungTotalOrder());
            order.catatWaktuBayar();   // waktu di struk/log = saat bayar, bukan saat order dibuat
            String struk = order.cetakStruk(hasil);

            String galatLog = null;
            try {
                order.simpanKeLog(hasil);
            } catch (IOException ex) {
                galatLog = ex.getMessage();
            }

            new DialogStruk(this, struk).setVisible(true);

            simpanKatalog(); // stok terbaru langsung tersimpan setelah transaksi sah
            order = new Order();
            segarkan();
            if (galatLog == null) {
                lblInfo.setText("Transaksi selesai. Siap melayani pelanggan berikutnya.");
            } else {
                // Transaksi sah, tetapi tidak tercatat di laporan: harus terlihat jelas oleh kasir.
                lblInfo.setText("Peringatan: struk gagal disimpan ke " + Order.LOG_DEFAULT);
                Pesan.peringatan(this, "Struk Tidak Tersimpan",
                        "Pembayaran berhasil, tetapi struk gagal ditulis ke " + Order.LOG_DEFAULT + ":\n"
                                + galatLog + "\n\nTransaksi ini tidak akan muncul di laporan penjualan. "
                                + "Catat manual atau salin dari struk.");
            }
        } catch (SaldoKurangException ex) {
            Pesan.galat(this, "Pembayaran Ditolak", ex.getMessage());
        }
    }

    private void kelolaMenu() {
        // Stok item di keranjang sudah terpotong di memori; mengedit/menghapus menu saat itu
        // membuat stok dan keranjang tidak sinkron. Selesaikan dulu pesanan yang berjalan.
        if (!order.kosong()) {
            Pesan.info(this, "Selesaikan (bayar) atau batalkan pesanan di keranjang dulu sebelum mengelola menu.");
            return;
        }
        new MenuKatalogDialog(this, katalog, this::setelahMenuBerubah).setVisible(true);
    }

    private void lihatLaporan() {
        if (!(user instanceof Manager manager)) {
            return;
        }
        try {
            new DialogLaporan(this, manager.bacaLogMentah()).setVisible(true);
        } catch (IOException ex) {
            Pesan.galat(this, "Laporan", "Laporan gagal dibaca: " + ex.getMessage());
        }
    }

    private void logout() {
        if (akhiriSesi()) {
            tampilkanLogin(katalog);
        }
    }

    /**
     * Dipanggil saat logout / tutup aplikasi. Jika masih ada pesanan belum dibayar,
     * minta konfirmasi lalu kembalikan stoknya, kemudian simpan menu ke file.
     *
     * @return true jika sesi benar-benar diakhiri (jendela ditutup)
     */
    private boolean akhiriSesi() {
        if (!order.kosong()) {
            if (!Pesan.konfirmasi(this, "Pesanan Belum Dibayar",
                    "Masih ada pesanan yang belum dibayar. Batalkan pesanan ini?")) {
                return false;
            }
            order.batalkan();
        }
        simpanKatalog();
        header.hentikan();
        dispose();
        return true;
    }

    private void setelahMenuBerubah() {
        simpanKatalog();
        panelMenu.muatUlang();
    }

    private void simpanKatalog() {
        try {
            katalog.simpan();
        } catch (IOException ex) {
            Pesan.peringatan(this, "Peringatan",
                    "Data menu gagal disimpan ke " + katalog.getFile() + ":\n" + ex.getMessage());
        }
    }

    /** Titik masuk aplikasi. */
    public static void main(String[] args) {
        // Satu katalog dipakai bersama selama aplikasi hidup, jadi logout/login
        // tidak mengembalikan menu & stok ke data awal.
        MenuKatalog katalog = new MenuKatalog();
        tampilkanLogin(katalog);
    }

    private static void tampilkanLogin(MenuKatalog katalog) {
        SwingUtilities.invokeLater(() -> {
            Tema.terapkan();
            if (katalog.getPesanMuat() != null) {
                Pesan.peringatan(null, "Peringatan Data Menu", katalog.getPesanMuat());
            }
            LoginDialog login = new LoginDialog(null);
            login.setVisible(true);
            User user = login.getHasil();
            if (user != null) {
                new PosApp(user, katalog).setVisible(true);
            }
        });
    }
}
