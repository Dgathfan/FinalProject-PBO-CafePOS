package cafepos;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;

/**
 * Dialog laporan penjualan untuk Manager: ringkasan angka, rekap per tanggal, dan log mentah,
 * dengan filter rentang tanggal (preset cepat atau input manual dd-MM-yyyy).
 */
@SuppressWarnings({"serial", "this-escape"})
public class DialogLaporan extends DialogDasar {
    private static final long serialVersionUID = 1L;
    private static final String PESAN_FORMAT =
            "Format tanggal salah. Gunakan dd-MM-yyyy, contoh 23-11-2026.";

    private final String logMentah;
    private final JTextField txtDari = new JTextField(9);
    private final JTextField txtSampai = new JTextField(9);
    private final JLabel lblKeterangan = Tema.label(" ", Tema.FONT_KECIL, Tema.TEKS_REDUP);
    private final JPanel panelRingkasan = new JPanel(new BorderLayout());
    private final JPanel panelHari = new JPanel(new BorderLayout());

    /**
     * @param logMentah isi log_penjualan_harian.txt apa adanya (kosong jika belum ada transaksi)
     */
    public DialogLaporan(Frame owner, String logMentah) {
        super(owner, "Laporan Penjualan", "Dihitung dari log_penjualan_harian.txt");
        this.logMentah = logMentah == null ? "" : logMentah;

        panelRingkasan.setOpaque(false);
        panelHari.setOpaque(false);

        BilahTab tab = new BilahTab();
        tab.tambah("Ringkasan", panelRingkasan);
        tab.tambah("Per tanggal", panelHari);
        tab.tambah("Log mentah (semua)", bangunLog(this.logMentah));
        tab.setPreferredSize(new Dimension(760, 330));

        JPanel badan = new JPanel(new BorderLayout(0, 12));
        badan.setOpaque(false);
        badan.add(bangunFilter(), BorderLayout.NORTH);
        badan.add(tab, BorderLayout.CENTER);

        TombolTema btnTutup = new TombolTema("Tutup", TombolTema.Gaya.UTAMA);
        btnTutup.addActionListener(e -> dispose());
        getRootPane().setDefaultButton(btnTutup);
        susun(badan, btnTutup);
        terapkan();
    }

    // ---------- filter ----------
    private JPanel bangunFilter() {
        JPanel kartu = new JPanel(new BorderLayout(0, 8));
        kartu.setBackground(Tema.PERMUKAAN);
        kartu.setBorder(Tema.borderKartu(10));

        JPanel preset = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        preset.setOpaque(false);
        preset.add(Tema.label("Rentang cepat", Tema.FONT_TEBAL, Tema.TEKS));
        preset.add(tombolPreset("Semua", null, null));
        LocalDate hariIni = LocalDate.now();
        preset.add(tombolPreset("Hari ini", hariIni, hariIni));
        preset.add(tombolPreset("7 hari terakhir", hariIni.minusDays(6), hariIni));
        preset.add(tombolPreset("Bulan ini", hariIni.withDayOfMonth(1), hariIni));

        JPanel manual = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        manual.setOpaque(false);
        manual.add(Tema.label("Dari", Tema.FONT_TEBAL, Tema.TEKS));
        manual.add(txtDari);
        manual.add(Tema.label("Sampai", Tema.FONT_TEBAL, Tema.TEKS));
        manual.add(txtSampai);
        TombolTema btnTerapkan = new TombolTema("Terapkan", TombolTema.Gaya.UTAMA);
        btnTerapkan.addActionListener(e -> terapkan());
        txtDari.addActionListener(e -> terapkan());
        txtSampai.addActionListener(e -> terapkan());
        manual.add(btnTerapkan);
        manual.add(Tema.label("format dd-MM-yyyy, kosong = tanpa batas", Tema.FONT_KECIL, Tema.TEKS_REDUP));

        JPanel atas = new JPanel(new GridLayout(2, 1, 0, 8));
        atas.setOpaque(false);
        atas.add(preset);
        atas.add(manual);
        kartu.add(atas, BorderLayout.CENTER);
        kartu.add(lblKeterangan, BorderLayout.SOUTH);
        return kartu;
    }

    private TombolTema tombolPreset(String teks, LocalDate dari, LocalDate sampai) {
        TombolTema tombol = new TombolTema(teks, TombolTema.Gaya.SEKUNDER);
        tombol.setFont(Tema.FONT_KECIL_TEBAL);
        tombol.addActionListener(e -> {
            txtDari.setText(dari == null ? "" : RingkasanPenjualan.formatTanggal(dari));
            txtSampai.setText(sampai == null ? "" : RingkasanPenjualan.formatTanggal(sampai));
            terapkan();
        });
        return tombol;
    }

    /** Membaca kedua kolom tanggal, menghitung ulang ringkasan, lalu menyegarkan tampilan. */
    private void terapkan() {
        LocalDate dari;
        LocalDate sampai;
        try {
            dari = RingkasanPenjualan.parseTanggal(txtDari.getText());
            sampai = RingkasanPenjualan.parseTanggal(txtSampai.getText());
        } catch (DateTimeParseException ex) {
            tampilkanGalat(PESAN_FORMAT);
            return;
        }
        if (dari != null && sampai != null && dari.isAfter(sampai)) {
            tampilkanGalat("Tanggal awal tidak boleh setelah tanggal akhir.");
            return;
        }
        bersihkanStatus();

        boolean adaFilter = dari != null || sampai != null;
        RingkasanPenjualan r = RingkasanPenjualan.dariTeks(logMentah, dari, sampai);
        lblKeterangan.setText("Menampilkan " + r.getJumlahTransaksi() + " transaksi — " + namaRentang(dari, sampai));
        ganti(panelRingkasan, bangunRingkasan(r, adaFilter));
        ganti(panelHari, bangunPerHari(r, adaFilter));
    }

    private static String namaRentang(LocalDate dari, LocalDate sampai) {
        if (dari == null && sampai == null) {
            return "semua tanggal";
        }
        if (dari == null) {
            return "sampai " + RingkasanPenjualan.formatTanggal(sampai);
        }
        if (sampai == null) {
            return "sejak " + RingkasanPenjualan.formatTanggal(dari);
        }
        if (dari.equals(sampai)) {
            return RingkasanPenjualan.formatTanggal(dari);
        }
        return RingkasanPenjualan.formatTanggal(dari) + " s/d " + RingkasanPenjualan.formatTanggal(sampai);
    }

    private static void ganti(JPanel wadah, Component isi) {
        wadah.removeAll();
        wadah.add(isi, BorderLayout.CENTER);
        wadah.revalidate();
        wadah.repaint();
    }

    // ---------- isi tab ----------
    private JLabel pesanKosong(boolean adaFilter) {
        JLabel kosong = Tema.label(adaFilter ? "Tidak ada transaksi pada rentang tanggal ini."
                        : "Belum ada transaksi yang tercatat.",
                new Font(Font.SANS_SERIF, Font.BOLD, 15), Tema.TEKS_REDUP);
        kosong.setHorizontalAlignment(SwingConstants.CENTER);
        return kosong;
    }

    private JPanel bangunRingkasan(RingkasanPenjualan r, boolean adaFilter) {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(Tema.LATAR);
        panel.setBorder(Tema.bantalan(12));

        if (r.kosong()) {
            panel.add(pesanKosong(adaFilter), BorderLayout.CENTER);
            return panel;
        }

        JPanel statistik = new JPanel(new GridLayout(1, 4, 10, 0));
        statistik.setOpaque(false);
        statistik.add(kartuAngka("Transaksi", String.valueOf(r.getJumlahTransaksi())));
        statistik.add(kartuAngka("Total omzet", FormatRupiah.format(r.getTotalOmzet())));
        statistik.add(kartuAngka("Porsi terjual", String.valueOf(r.getTotalItem())));
        statistik.add(kartuAngka("Rata-rata/transaksi", FormatRupiah.format(r.getRataRata())));
        panel.add(statistik, BorderLayout.NORTH);

        // dua tabel berdampingan agar masing-masing mendapat tinggi penuh (tidak perlu scroll mini)
        JPanel terlaris = bungkusTabel("Menu terlaris", tabelTerlaris(r.menuTerlaris(5)));
        JPanel metode = bungkusTabel("Omzet per metode", tabelMetode(r.getOmzetPerMetode()));
        metode.setPreferredSize(new Dimension(250, 10));
        JPanel tabel = new JPanel(new BorderLayout(12, 0));
        tabel.setOpaque(false);
        tabel.add(terlaris, BorderLayout.CENTER);
        tabel.add(metode, BorderLayout.EAST);
        panel.add(tabel, BorderLayout.CENTER);
        return panel;
    }

    private JPanel bangunPerHari(RingkasanPenjualan r, boolean adaFilter) {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(Tema.LATAR);
        panel.setBorder(Tema.bantalan(12));
        List<RingkasanPenjualan.BarisHari> hari = r.perHari();
        if (hari.isEmpty()) {
            panel.add(pesanKosong(adaFilter), BorderLayout.CENTER);
            return panel;
        }
        DefaultTableModel model = modelBacaSaja("Tanggal", "Transaksi", "Omzet");
        for (RingkasanPenjualan.BarisHari h : hari) {
            model.addRow(new Object[]{RingkasanPenjualan.formatTanggal(h.tanggal()),
                    h.transaksi(), FormatRupiah.format(h.omzet())});
        }
        JTable tabel = new JTable(model);
        Tema.gayaTabel(tabel, new int[]{2}, new int[]{1});
        panel.add(bungkusTabel("Omzet per tanggal", tabel), BorderLayout.CENTER);
        return panel;
    }

    private JPanel kartuAngka(String judul, String nilai) {
        JPanel kartu = new JPanel(new BorderLayout(0, 4));
        kartu.setBackground(Tema.PERMUKAAN);
        kartu.setBorder(Tema.borderKartu(10));
        kartu.add(Tema.label(judul, Tema.FONT_KECIL, Tema.TEKS_REDUP), BorderLayout.NORTH);
        JLabel angka = Tema.label(nilai, Tema.FONT_HARGA, Tema.COKLAT);
        angka.setToolTipText(nilai);
        kartu.add(angka, BorderLayout.CENTER);
        return kartu;
    }

    private JTable tabelTerlaris(List<RingkasanPenjualan.BarisMenu> baris) {
        DefaultTableModel model = modelBacaSaja("#", "Menu", "Terjual", "Omzet");
        int no = 1;
        for (RingkasanPenjualan.BarisMenu b : baris) {
            model.addRow(new Object[]{no++, b.nama(), b.qty() + " porsi", FormatRupiah.format(b.omzet())});
        }
        JTable tabel = new JTable(model);
        Tema.gayaTabel(tabel, new int[]{3}, new int[]{0, 2});
        tabel.getColumnModel().getColumn(0).setMaxWidth(40);
        return tabel;
    }

    private JTable tabelMetode(Map<String, Long> omzet) {
        DefaultTableModel model = modelBacaSaja("Metode", "Omzet");
        omzet.forEach((metode, nilai) -> model.addRow(new Object[]{metode, FormatRupiah.format(nilai)}));
        JTable tabel = new JTable(model);
        Tema.gayaTabel(tabel, new int[]{1}, new int[]{});
        return tabel;
    }

    private static DefaultTableModel modelBacaSaja(String... kolom) {
        return new DefaultTableModel(kolom, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int baris, int kolomKe) {
                return false;
            }
        };
    }

    private JPanel bungkusTabel(String judul, JTable tabel) {
        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.setOpaque(false);
        panel.add(Tema.label(judul, Tema.FONT_TEBAL, Tema.TEKS), BorderLayout.NORTH);
        JScrollPane gulir = new JScrollPane(tabel);
        gulir.setBorder(BorderFactory.createLineBorder(Tema.GARIS));
        gulir.getViewport().setBackground(Tema.PERMUKAAN);
        panel.add(gulir, BorderLayout.CENTER);
        return panel;
    }

    private JScrollPane bangunLog(String log) {
        JTextArea area = new JTextArea(log.isBlank() ? "Belum ada transaksi yang tercatat." : log);
        area.setEditable(false);
        area.setFont(Tema.FONT_MONO);
        area.setBorder(Tema.bantalan(10));
        area.setCaretPosition(0);
        JScrollPane gulir = new JScrollPane(area);
        gulir.setBorder(BorderFactory.createEmptyBorder());
        return gulir;
    }
}
