package cafepos;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Tes logika tanpa GUI dan tanpa framework: setiap pengecekan dicatat PASS/FAIL,
 * program keluar dengan kode 1 jika ada yang gagal.
 * Semua file (menu & log) ditulis ke folder sementara, BUKAN ke file asli aplikasi.
 */
public class SmokeTest {
    private static int lulus;
    private static final List<String> gagal = new ArrayList<>();

    public static void main(String[] args) throws Exception {
        Path tmp = Files.createTempDirectory("cafepos-test");
        try {
            tesFormatRupiah();
            tesHargaPolimorfik();
            tesKeranjangDanStok();
            tesPembayaran();
            tesStruk(tmp);
            tesPersistensiMenu(tmp);
            tesLogin();
            tesOpsiMenu();
            tesPencarian();
            tesRingkasanPenjualan(tmp);
            tesFilterTanggal();
            tesEditMenu(tmp);
            tesWaktuBayar(tmp);
        } finally {
            try (var s = Files.walk(tmp)) {
                s.sorted(java.util.Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
            }
        }
        System.out.println("\nLulus: " + lulus + "   Gagal: " + gagal.size());
        gagal.forEach(g -> System.out.println("  GAGAL -> " + g));
        System.exit(gagal.isEmpty() ? 0 : 1);
    }

    private static void tesWaktuBayar(Path tmp) throws Exception {
        Path log = tmp.resolve("log-waktu.txt");
        MenuKatalog k = new MenuKatalog(tmp.resolve("menu-waktu-tidak-ada.csv"));
        Order o = new Order(log);
        o.tambahItem(k.getDaftarMenu().get(0), 1);
        PaymentResult hasil = new Cash(50_000, "kasir").prosesBayar(o.hitungTotalOrder());
        cek("sebelum bayar: waktu struk = waktu order dibuat", o.getWaktuStruk().equals(o.getWaktu()));
        Thread.sleep(20);
        o.catatWaktuBayar();
        cek("setelah bayar: waktu struk dicatat ulang", o.getWaktuStruk().isAfter(o.getWaktu()));
        String fmt = java.time.format.DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm").format(o.getWaktuStruk());
        cek("struk memakai waktu bayar", o.cetakStruk(hasil).contains("Waktu : " + fmt));
        cek("struk konsisten saat dicetak dua kali", o.cetakStruk(hasil).equals(o.cetakStruk(hasil)));
    }

    // ---------- helper ----------
    private static void cek(String nama, boolean kondisi) {
        if (kondisi) {
            lulus++;
            System.out.println("PASS  " + nama);
        } else {
            gagal.add(nama);
            System.out.println("FAIL  " + nama);
        }
    }

    private static void cekLempar(String nama, Class<? extends Throwable> tipe, Runnable aksi) {
        try {
            aksi.run();
            cek(nama + " (tidak melempar)", false);
        } catch (Throwable t) {
            cek(nama, tipe.isInstance(t));
        }
    }

    // ---------- tes ----------
    private static void tesFormatRupiah() {
        cek("format 15000", FormatRupiah.format(15_000).equals("Rp 15.000"));
        cek("format 1250000", FormatRupiah.format(1_250_000).equals("Rp 1.250.000"));
        cek("parse '50000'", FormatRupiah.parse("50000") == 50_000);
        cek("parse '50.000'", FormatRupiah.parse("50.000") == 50_000);
        cek("parse 'Rp 1.250.000'", FormatRupiah.parse("Rp 1.250.000") == 1_250_000);
        cekLempar("parse 'NaN' ditolak", NumberFormatException.class, () -> FormatRupiah.parse("NaN"));
        cekLempar("parse '1.5' ditolak", NumberFormatException.class, () -> FormatRupiah.parse("1.5"));
        cekLempar("parse '-100' ditolak", NumberFormatException.class, () -> FormatRupiah.parse("-100"));
        cekLempar("parse 'abc' ditolak", NumberFormatException.class, () -> FormatRupiah.parse("abc"));
        cekLempar("parse kosong ditolak", NumberFormatException.class, () -> FormatRupiah.parse(""));
    }

    private static void tesHargaPolimorfik() {
        MenuItem kopi = new Coffee("Kopi", 20_000, 5, true, true);
        MenuItem teh = new NonCoffee("Teh", 12_000, 5, true);
        MenuItem roti = new Pastry("Roti", 16_000, 5, true);
        cek("Coffee two-shot = dasar + 5.000", kopi.hitungHarga() == 25_000);
        cek("NonCoffee large = dasar + 3.000", teh.hitungHarga() == 15_000);
        cek("Pastry harga tetap", roti.hitungHarga() == 16_000);
        cekLempar("harga minus ditolak", IllegalArgumentException.class, () -> new Pastry("X", -1, 1, false));
        cekLempar("stok minus ditolak", IllegalArgumentException.class, () -> new Pastry("X", 1, -1, false));
        cekLempar("nama kosong ditolak", IllegalArgumentException.class, () -> new Pastry(" ", 1, 1, false));
        cekLempar("nama ber-';' ditolak", IllegalArgumentException.class, () -> new Pastry("A;B", 1, 1, false));
    }

    private static void tesKeranjangDanStok() {
        MenuKatalog k = new MenuKatalog(Path.of("tidak-ada-file.csv"));
        MenuItem americano = k.getDaftarMenu().get(0);
        MenuItem croissant = k.getByJenis("Pastry").get(0);
        int stokAwal = americano.getStok();

        Order o = new Order();
        o.tambahItem(americano, 2);
        o.tambahItem(croissant, 1);
        cek("stok berkurang saat masuk cart", americano.getStok() == stokAwal - 2);
        cek("total = 2x15.000 + 16.000", o.hitungTotalOrder() == 46_000);
        cek("total qty = 3", o.hitungTotalQty() == 3);

        o.kurangiItem(americano);
        cek("tombol '-' mengembalikan 1 stok", americano.getStok() == stokAwal - 1);
        o.hapusItem(americano);
        cek("hapus item mengembalikan stok", americano.getStok() == stokAwal);

        int sisa = croissant.getStok();
        cekLempar("stok habis -> StokHabisException", StokHabisException.class,
                () -> o.tambahItem(croissant, 999));
        cek("stok tak berubah saat gagal", croissant.getStok() == sisa);

        o.tambahItem(americano, 3);
        o.batalkan();
        cek("batalkan: cart kosong", o.kosong());
        cek("batalkan: stok Americano pulih", americano.getStok() == stokAwal);
        cek("batalkan: stok Croissant pulih", croissant.getStok() == sisa + 1);
    }

    private static void tesPembayaran() {
        PaymentResult r = new Cash(100_000, "kasir").prosesBayar(46_000);
        cek("kembalian tunai = 54.000", r.getKembalian() == 54_000);
        cekLempar("uang kurang -> SaldoKurangException", SaldoKurangException.class,
                () -> new Cash(1_000, "kasir").prosesBayar(46_000));
        cekLempar("uang minus ditolak", IllegalArgumentException.class, () -> new Cash(-1, "kasir"));

        PaymentResult q = new QRIS("kasir").prosesBayar(46_000);
        cek("QRIS punya kode referensi", q.getKodeReferensi().startsWith("QRIS-"));

        PaymentResult d = new Debit("4111 1111 1111 1234", "kasir").prosesBayar(46_000);
        cek("kartu debit tersamar", d.getMetode().endsWith("1234") && !d.getMetode().contains("4111"));
        cekLempar("kartu 'abc' ditolak", IllegalArgumentException.class, () -> new Debit("abc", "k"));
        cekLempar("kartu terlalu pendek ditolak", IllegalArgumentException.class, () -> new Debit("1234", "k"));
    }

    private static void tesStruk(Path tmp) throws Exception {
        Path log = tmp.resolve("log.txt");
        MenuKatalog k = new MenuKatalog(tmp.resolve("tidak-ada.csv"));
        Order o = new Order(log);
        o.tambahItem(k.getDaftarMenu().get(1), 1);
        PaymentResult r = new Cash(50_000, "kasir").prosesBayar(o.hitungTotalOrder());
        o.simpanKeLog(r);
        o.simpanKeLog(r);
        String isi = Files.readString(log, StandardCharsets.UTF_8);
        cek("log berisi id order", isi.contains(o.getIdOrder()));
        cek("log di-append (2 struk)", isi.split("COFFEECHOP CAFE", -1).length - 1 == 2);
        cek("log tanpa karakter \\r (akhir baris konsisten)", !isi.contains("\r"));
        cek("manager bisa membaca laporan", new Manager("m", "p", log).lihatLaporan().contains(o.getIdOrder()));
        cek("laporan kosong jika file tak ada",
                new Manager("m", "p", tmp.resolve("x.txt")).lihatLaporan().startsWith("Belum ada"));
    }

    private static void tesPersistensiMenu(Path tmp) throws Exception {
        Path file = tmp.resolve("menu.csv");
        MenuKatalog a = new MenuKatalog(file);
        cek("tanpa file -> data awal terisi", a.getDaftarMenu().size() == 8);

        a.tambahMenu(new Coffee("Espresso", 14_000, 7, true, false));
        a.cariById(a.getDaftarMenu().get(0).getId()).get().kurangiStok(5);
        a.hapusMenu(a.getDaftarMenu().get(7).getId()); // Cinnamon Roll
        a.simpan();
        cek("file menu dibuat", Files.exists(file));

        MenuKatalog b = new MenuKatalog(file);
        cek("jumlah menu sama setelah dimuat ulang", b.getDaftarMenu().size() == a.getDaftarMenu().size());
        cek("stok tersimpan (Americano 20-5=15)", b.getDaftarMenu().get(0).getStok() == 15);
        MenuItem es = b.getDaftarMenu().get(b.getDaftarMenu().size() - 1);
        cek("menu baru tersimpan lengkap",
                es.getNama().equals("Espresso") && es.hitungHarga() == 19_000 && es instanceof Coffee);
        cek("menu terhapus tidak muncul lagi",
                b.getDaftarMenu().stream().noneMatch(m -> m.getNama().equals("Cinnamon Roll")));
        cek("tidak ada pesan peringatan muat", b.getPesanMuat() == null);

        cekLempar("menu kembar ditolak", IllegalArgumentException.class,
                () -> b.tambahMenu(new Coffee("espresso", 1_000, 1, false, false)));

        Files.writeString(file, "# header\nCoffee;Ok;10000;5;false;true\nrusak-total\nPastry;Bad;abc;1;;\n",
                StandardCharsets.UTF_8);
        MenuKatalog c = new MenuKatalog(file);
        cek("baris rusak dilewati, baris valid tetap masuk", c.getDaftarMenu().size() == 1);
        cek("ada pesan peringatan untuk baris rusak", c.getPesanMuat() != null);
    }

    private static void tesLogin() {
        User kasir = AuthService.login("kasir", "kasir123");
        User manager = AuthService.login("manager", "manager123");
        cek("login kasir", kasir instanceof Kasir && !kasir.bisaKelolaMenu());
        cek("login manager", manager instanceof Manager && manager.bisaKelolaMenu());
        cek("password salah ditolak", AuthService.login("kasir", "salah") == null);
        cek("user tak dikenal ditolak", AuthService.login("hacker", "x") == null);
        cek("null ditolak", AuthService.login(null, null) == null);
    }

    private static void tesOpsiMenu() {
        cek("opsi Coffee cold + two-shot", new Coffee("A", 1, 1, true, true).daftarOpsi().equals(List.of("Cold", "Two-shot")));
        cek("opsi Coffee panas", new Coffee("A", 1, 1, false, false).daftarOpsi().equals(List.of("Hot")));
        cek("opsi NonCoffee large", new NonCoffee("A", 1, 1, true).daftarOpsi().equals(List.of("Large")));
        cek("opsi NonCoffee regular", new NonCoffee("A", 1, 1, false).daftarOpsi().equals(List.of("Regular")));
        cek("opsi Pastry dihangatkan", new Pastry("A", 1, 1, true).daftarOpsi().equals(List.of("Dihangatkan")));
        cek("opsi Pastry biasa kosong", new Pastry("A", 1, 1, false).daftarOpsi().isEmpty());
    }

    private static void tesPencarian() {
        MenuKatalog k = new MenuKatalog(Path.of("tidak-ada-file.csv"));
        cek("cari kosong -> semua menu kategori", k.cari("Coffee", "").size() == 4);
        cek("cari null -> semua menu kategori", k.cari("Coffee", null).size() == 4);
        cek("cari 'ameri' tak peduli huruf besar", k.cari("Coffee", "AMERI").size() == 2);
        cek("cari 'two' -> Two-shot Americano",
                k.cari("Coffee", "two").size() == 1 && k.cari("Coffee", "two").get(0).getNama().startsWith("Two-shot"));
        cek("cari dibatasi per kategori", k.cari("Pastry", "latte").isEmpty());
        cek("cari tanpa hasil", k.cari("Coffee", "xyz").isEmpty());
        cek("cari mengabaikan spasi tepi", k.cari("Pastry", "  croissant ").size() == 1);
    }

    private static Order catat(Path log, MenuKatalog k, Payable bayar, Object... menuDanQty) throws Exception {
        Order o = new Order(log);
        for (int i = 0; i < menuDanQty.length; i += 2) {
            o.tambahItem((MenuItem) menuDanQty[i], (Integer) menuDanQty[i + 1]);
        }
        o.simpanKeLog(bayar.prosesBayar(o.hitungTotalOrder()));
        return o;
    }

    private static void tesRingkasanPenjualan(Path tmp) throws Exception {
        Path log = tmp.resolve("laporan.txt");
        MenuKatalog k = new MenuKatalog(tmp.resolve("tidak-ada2.csv"));
        MenuItem americano = k.getDaftarMenu().get(0);
        MenuItem twoShot = k.getDaftarMenu().get(1);
        MenuItem croissant = k.getByJenis("Pastry").get(0);

        // struk asli dari Order.cetakStruk -> parser harus cocok dengan format yang sebenarnya
        catat(log, k, new Cash(50_000, "kasir"), americano, 2, croissant, 1);   // 46.000 tunai
        catat(log, k, new QRIS("kasir"), twoShot, 1);                           // 25.000 QRIS
        catat(log, k, new Debit("4111111111111234", "kasir"), americano, 1);    // 15.000 debit

        String teks = Files.readString(log, StandardCharsets.UTF_8);
        RingkasanPenjualan r = RingkasanPenjualan.dariTeks(teks);
        cek("ringkasan: 3 transaksi", r.getJumlahTransaksi() == 3);
        cek("ringkasan: omzet 86.000", r.getTotalOmzet() == 86_000);
        cek("ringkasan: 5 porsi terjual", r.getTotalItem() == 5);
        cek("ringkasan: rata-rata dibulatkan 28.667", r.getRataRata() == 28_667);
        cek("ringkasan: menu terlaris = Americano 3 porsi",
                r.menuTerlaris(5).get(0).nama().equals("Americano") && r.menuTerlaris(5).get(0).qty() == 3
                        && r.menuTerlaris(5).get(0).omzet() == 45_000);
        cek("ringkasan: seri diurutkan nama (Croissant sebelum Two-shot)",
                r.menuTerlaris(5).get(1).nama().equals("Croissant")
                        && r.menuTerlaris(5).get(2).nama().equals("Two-shot Americano"));
        cek("ringkasan: batas n menu terlaris", r.menuTerlaris(2).size() == 2 && r.menuTerlaris(0).isEmpty());
        cek("ringkasan: omzet per metode",
                r.getOmzetPerMetode().get("Tunai") == 46_000 && r.getOmzetPerMetode().get("QRIS") == 25_000
                        && r.getOmzetPerMetode().get("Debit") == 15_000);

        RingkasanPenjualan crlf = RingkasanPenjualan.dariTeks(teks.replace("\n", "\r\n"));
        cek("ringkasan: akhir baris CRLF sama hasilnya",
                crlf.getJumlahTransaksi() == 3 && crlf.getTotalOmzet() == 86_000);

        // format log lama: sebagian baris berakhir \r (file asli pengguna)
        String logLama = "================================\n          COFFEECHOP CAFE\n"
                + "================================\nOrder : ORD-1795398759598\nWaktu : 23-11-2026 08:52\n"
                + "Kasir : kasir\n--------------------------------\n"
                + "1 x Americano            Rp 15.000\r\n     Harga dasar Rp 15.000 (Cold)\n"
                + "1 x Two-shot Americano   Rp 25.000\r\n     Harga dasar Rp 20.000, two-shot +Rp 5.000 (Cold)\n"
                + "--------------------------------\nTOTAL (2 item) : Rp 40.000\r\nMetode         : QRIS\n"
                + "Dibayar        : Rp 40.000\nKembalian      : Rp 0\nRef            : QRIS-1795398828740\n";
        RingkasanPenjualan lama = RingkasanPenjualan.dariTeks(logLama);
        cek("log lama (\\r campur): 1 transaksi Rp 40.000",
                lama.getJumlahTransaksi() == 1 && lama.getTotalOmzet() == 40_000 && lama.getTotalItem() == 2);
        cek("log lama: omzet QRIS 40.000", lama.getOmzetPerMetode().get("QRIS") == 40_000);

        // blok rusak dilewati, blok valid tetap dihitung
        String rusak = "Order : X\n1 x Roti   Rp ...\nTOTAL (1 item) : Rp ...\n"
                + "Order : Y\n2 x Kopi   Rp 30.000\n"                       // tanpa TOTAL (terpotong)
                + "Order : Z\n1 x Teh   Rp 12.000\nTOTAL (1 item) : Rp 12.000\nMetode         : Tunai / Cash\n";
        RingkasanPenjualan rr = RingkasanPenjualan.dariTeks(rusak);
        cek("log rusak: hanya blok valid dihitung", rr.getJumlahTransaksi() == 1 && rr.getTotalOmzet() == 12_000);
        cek("log rusak: item blok terpotong tidak ikut", rr.menuTerlaris(5).size() == 1);
        cek("log rusak: metode Tunai dinormalisasi", rr.getOmzetPerMetode().get("Tunai") == 12_000);

        cek("teks kosong -> ringkasan kosong", RingkasanPenjualan.dariTeks("  ").kosong());
        cek("teks null -> ringkasan kosong", RingkasanPenjualan.dariTeks(null).kosong());
        cek("manager.ringkasan() dari file", new Manager("m", "p", log).ringkasan().getJumlahTransaksi() == 3);
        cek("manager.ringkasan() file tak ada -> kosong",
                new Manager("m", "p", tmp.resolve("tidak-ada.txt")).ringkasan().kosong());
    }

    /** Membuat satu blok struk dengan format yang sama seperti Order.cetakStruk. */
    private static String blok(String idOrder, String waktu, String nama, int qty, long harga, String metode) {
        long total = qty * harga;
        return "================================\n          COFFEECHOP CAFE\n================================\n"
                + "Order : " + idOrder + "\n"
                + (waktu == null ? "" : "Waktu : " + waktu + "\n")
                + "Kasir : kasir\n--------------------------------\n"
                + String.format("%d x %-20s %s\n", qty, nama, FormatRupiah.format(total))
                + "     Harga dasar " + FormatRupiah.format(harga) + "\n"
                + "--------------------------------\n"
                + String.format("TOTAL (%d item) : %s\n", qty, FormatRupiah.format(total))
                + "Metode         : " + metode + "\n"
                + "Dibayar        : " + FormatRupiah.format(total) + "\nKembalian      : Rp 0\n"
                + "================================\n     Terima kasih, sampai jumpa!\n\n";
    }

    private static void tesFilterTanggal() {
        // 20-11: Americano 2x15.000 tunai | 20-11: Latte 1x18.000 QRIS | 22-11: Americano 1x15.000 debit
        // 25-11: Croissant 3x16.000 tunai | tanpa tanggal: Teh 1x12.000 tunai
        String log = blok("A", "20-11-2026 08:10", "Americano", 2, 15_000, "Tunai / Cash")
                + blok("B", "20-11-2026 17:45", "Latte", 1, 18_000, "QRIS")
                + blok("C", "22-11-2026 09:00", "Americano", 1, 15_000, "Debit **** **** **** 1234")
                + blok("D", "25-11-2026 12:30", "Croissant", 3, 16_000, "Tunai / Cash")
                + blok("E", null, "Teh Tarik", 1, 12_000, "Tunai / Cash");
        LocalDate d20 = LocalDate.of(2026, 11, 20);
        LocalDate d22 = LocalDate.of(2026, 11, 22);
        LocalDate d25 = LocalDate.of(2026, 11, 25);

        RingkasanPenjualan semua = RingkasanPenjualan.dariTeks(log);
        cek("filter: tanpa batas menghitung semua (5 transaksi)", semua.getJumlahTransaksi() == 5);
        cek("filter: tanpa batas omzet 30+18+15+48+12 = 123.000", semua.getTotalOmzet() == 123_000);

        RingkasanPenjualan satuHari = RingkasanPenjualan.dariTeks(log, d20, d20);
        cek("filter: satu hari (20-11) = 2 transaksi", satuHari.getJumlahTransaksi() == 2);
        cek("filter: satu hari omzet 48.000", satuHari.getTotalOmzet() == 48_000);
        cek("filter: menu terlaris hanya dari rentang (Americano 2)",
                satuHari.menuTerlaris(5).get(0).nama().equals("Americano") && satuHari.menuTerlaris(5).get(0).qty() == 2
                        && satuHari.menuTerlaris(5).size() == 2);
        cek("filter: omzet per metode hanya dari rentang",
                satuHari.getOmzetPerMetode().get("Tunai") == 30_000 && satuHari.getOmzetPerMetode().get("QRIS") == 18_000
                        && !satuHari.getOmzetPerMetode().containsKey("Debit"));

        RingkasanPenjualan tengah = RingkasanPenjualan.dariTeks(log, d20, d22);
        cek("filter: batas awal & akhir inklusif (20..22 = 3 transaksi)", tengah.getJumlahTransaksi() == 3);
        cek("filter: hanya batas awal (>= 22-11) = 2 transaksi", RingkasanPenjualan.dariTeks(log, d22, null).getJumlahTransaksi() == 2);
        cek("filter: hanya batas akhir (<= 20-11) = 2 transaksi", RingkasanPenjualan.dariTeks(log, null, d20).getJumlahTransaksi() == 2);
        cek("filter: rentang tanpa transaksi -> kosong",
                RingkasanPenjualan.dariTeks(log, LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31)).kosong());
        cek("filter: transaksi tanpa tanggal dikeluarkan saat filter aktif",
                RingkasanPenjualan.dariTeks(log, d20, d25).getJumlahTransaksi() == 4);
        cek("filter: batas terbalik tidak menghasilkan transaksi", RingkasanPenjualan.dariTeks(log, d25, d20).kosong());

        List<RingkasanPenjualan.BarisHari> hari = semua.perHari();
        cek("per hari: 3 tanggal terurut dari terlama", hari.size() == 3 && hari.get(0).tanggal().equals(d20)
                && hari.get(2).tanggal().equals(d25));
        cek("per hari: 20-11 = 2 transaksi Rp 48.000", hari.get(0).transaksi() == 2 && hari.get(0).omzet() == 48_000);
        cek("per hari: transaksi tanpa tanggal tidak masuk rekap harian",
                hari.stream().mapToLong(RingkasanPenjualan.BarisHari::omzet).sum() == 111_000);

        RingkasanPenjualan tanggalRusak = RingkasanPenjualan.dariTeks(
                blok("X", "99-99-2026 10:00", "Kopi", 1, 10_000, "Tunai"), d20, d25);
        cek("filter: tanggal tidak valid (99-99-2026) dikeluarkan", tanggalRusak.kosong());
        cek("tanpa filter: tanggal tidak valid tetap dihitung",
                RingkasanPenjualan.dariTeks(blok("X", "99-99-2026 10:00", "Kopi", 1, 10_000, "Tunai")).getJumlahTransaksi() == 1);

        cek("parseTanggal dd-MM-yyyy", RingkasanPenjualan.parseTanggal("23-11-2026").equals(LocalDate.of(2026, 11, 23)));
        cek("parseTanggal tanpa nol di depan", RingkasanPenjualan.parseTanggal("3-1-2026").equals(LocalDate.of(2026, 1, 3)));
        cek("parseTanggal menerima garis miring", RingkasanPenjualan.parseTanggal("23/11/2026").equals(LocalDate.of(2026, 11, 23)));
        cek("parseTanggal kosong/null = tanpa batas",
                RingkasanPenjualan.parseTanggal("  ") == null && RingkasanPenjualan.parseTanggal(null) == null);
        cekLempar("parseTanggal 31-02-2026 ditolak", DateTimeParseException.class, () -> RingkasanPenjualan.parseTanggal("31-02-2026"));
        cekLempar("parseTanggal 'kemarin' ditolak", DateTimeParseException.class, () -> RingkasanPenjualan.parseTanggal("kemarin"));
        cekLempar("parseTanggal format yyyy-MM-dd ditolak", DateTimeParseException.class, () -> RingkasanPenjualan.parseTanggal("2026-11-23"));
        cek("formatTanggal dd-MM-yyyy", RingkasanPenjualan.formatTanggal(LocalDate.of(2026, 1, 5)).equals("05-01-2026"));

        // log lama pengguna (23-11-2026, sebagian baris berakhir \r) tetap terbaca & terfilter
        String logLama = "================================\n          COFFEECHOP CAFE\n"
                + "================================\nOrder : ORD-1\nWaktu : 23-11-2026 08:52\n"
                + "Kasir : kasir\n--------------------------------\n"
                + "1 x Americano            Rp 15.000\r\n--------------------------------\n"
                + "TOTAL (1 item) : Rp 15.000\r\nMetode         : QRIS\n";
        LocalDate d23 = LocalDate.of(2026, 11, 23);
        cek("log lama: masuk filter 23-11", RingkasanPenjualan.dariTeks(logLama, d23, d23).getJumlahTransaksi() == 1);
        cek("log lama: keluar dari filter 24-11", RingkasanPenjualan.dariTeks(logLama, d23.plusDays(1), null).kosong());

        // struk asli dari Order.cetakStruk memuat tanggal hari ini -> terfilter "hari ini"
        // (diuji lewat file temp di tesRingkasanPenjualan; di sini cukup memastikan format Waktu)
        String strukAsli = new Order(Path.of("x.txt")).cetakStruk(new PaymentResult("Tunai / Cash", 0, 0, 0, "-", "kasir"));
        cek("struk asli memuat baris 'Waktu : dd-MM-yyyy HH:mm'", strukAsli.matches("(?s).*\\nWaktu : \\d{2}-\\d{2}-\\d{4} \\d{2}:\\d{2}\\n.*"));
    }

    private static void tesEditMenu(Path tmp) throws Exception {
        MenuKatalog k = new MenuKatalog(tmp.resolve("tidak-ada-edit.csv"));
        MenuItem americano = k.getDaftarMenu().get(0);
        String id = americano.getId();

        k.ubahMenu(id, "  Americano Spesial ", 17_500, 33, true, false);
        cek("edit: nama diganti (spasi tepi dibuang)", americano.getNama().equals("Americano Spesial"));
        cek("edit: harga dasar diganti", americano.getHargaDasar() == 17_500);
        cek("edit: stok diganti ke nilai absolut", americano.getStok() == 33);
        cek("edit: opsi Coffee (two-shot, panas) diterapkan", americano.opsiBiner()[0] && !americano.opsiBiner()[1]);
        cek("edit: harga jual mengikuti opsi two-shot (+5.000)", americano.hitungHarga() == 22_500);
        cek("edit: badge opsi ikut berubah", americano.daftarOpsi().equals(List.of("Hot", "Two-shot")));
        cek("edit: ID tidak berubah", americano.getId().equals(id));

        // atomik: nilai tidak valid -> semua kembali seperti semula
        String namaSebelum = americano.getNama();
        cekLempar("edit: harga minus ditolak", IllegalArgumentException.class,
                () -> k.ubahMenu(id, "Nama Baru", -1, 5, false, true));
        cek("edit atomik: nama kembali (tidak setengah berubah)", americano.getNama().equals(namaSebelum));
        cek("edit atomik: harga/stok/opsi tetap",
                americano.getHargaDasar() == 17_500 && americano.getStok() == 33 && americano.opsiBiner()[0]);
        cekLempar("edit: stok melebihi batas ditolak", IllegalArgumentException.class,
                () -> k.ubahMenu(id, "Nama Lain", 1_000, MenuItem.STOK_MAKS + 1, false, false));
        cek("edit atomik: harga tidak ikut berubah setelah stok gagal", americano.getNama().equals(namaSebelum) && americano.getHargaDasar() == 17_500);
        cekLempar("edit: nama kosong ditolak", IllegalArgumentException.class, () -> k.ubahMenu(id, "   ", 1_000, 1, false, false));
        cekLempar("edit: nama memuat ';' ditolak", IllegalArgumentException.class, () -> k.ubahMenu(id, "A;B", 1_000, 1, false, false));

        // nama kembar
        MenuItem latte = k.getDaftarMenu().get(2);
        cekLempar("edit: nama sama dengan menu lain di kategori yang sama ditolak", IllegalArgumentException.class,
                () -> k.ubahMenu(latte.getId(), "americano spesial", 18_000, 14, false, true));
        cek("edit: menu lain tidak berubah saat ditolak", latte.getNama().equals("Latte"));
        k.ubahMenu(id, "AMERICANO SPESIAL", 17_500, 33, true, false);
        cek("edit: mengganti huruf besar/kecil nama sendiri diperbolehkan", americano.getNama().equals("AMERICANO SPESIAL"));
        MenuItem croissant = k.getByJenis("Pastry").get(0);
        k.ubahMenu(croissant.getId(), "Latte", 16_000, 18, false, false);
        cek("edit: nama sama di kategori berbeda diperbolehkan", croissant.getNama().equals("Latte"));

        cekLempar("edit: ID tidak ada ditolak", IllegalArgumentException.class,
                () -> k.ubahMenu("MN-999", "X", 1, 1, false, false));

        // opsi per jenis
        MenuItem teh = k.getByJenis("Non-Coffee").get(1);
        k.ubahMenu(teh.getId(), teh.getNama(), 12_000, 25, true, true);
        cek("edit NonCoffee: large diterapkan (opsi kedua diabaikan)", teh.opsiBiner()[0] && !teh.opsiBiner()[1] && teh.hitungHarga() == 15_000);
        MenuItem cinnamon = k.getByJenis("Pastry").get(1);
        k.ubahMenu(cinnamon.getId(), cinnamon.getNama(), 20_000, 9, false, true);
        cek("edit Pastry: dihangatkan dimatikan", !cinnamon.opsiBiner()[0] && cinnamon.daftarOpsi().isEmpty());

        // default opsi pada MenuItem lain
        cek("opsiBiner Coffee = (twoShot, cold)", new Coffee("C", 1, 1, true, false).opsiBiner()[0]
                && !new Coffee("C", 1, 1, true, false).opsiBiner()[1]);

        // persistensi hasil edit lewat CSV
        Path file = tmp.resolve("menu-edit.csv");
        MenuKatalog a = new MenuKatalog(file);
        MenuItem target = a.getDaftarMenu().get(1);   // Two-shot Americano (dua opsi aktif)
        a.ubahMenu(target.getId(), "Doppio", 21_000, 7, false, false);
        MenuItem pastry = a.getByJenis("Pastry").get(1);
        a.ubahMenu(pastry.getId(), "Cinnamon Roll XL", 22_000, 4, false, false);
        a.simpan();
        MenuKatalog b = new MenuKatalog(file);
        MenuItem doppio = b.getDaftarMenu().get(1);
        cek("edit tersimpan: nama/harga/stok", doppio.getNama().equals("Doppio") && doppio.getHargaDasar() == 21_000 && doppio.getStok() == 7);
        cek("edit tersimpan: opsi Coffee (non two-shot, panas)", !doppio.opsiBiner()[0] && !doppio.opsiBiner()[1]);
        MenuItem xl = b.getByJenis("Pastry").get(1);
        cek("edit tersimpan: opsi Pastry dimatikan", xl.getNama().equals("Cinnamon Roll XL") && xl.daftarOpsi().isEmpty());
        cek("data awal: Cinnamon Roll tetap berstatus dihangatkan (tidak ikut berubah)",
                new MenuKatalog(tmp.resolve("tidak-ada-lagi.csv")).getByJenis("Pastry").get(1).opsiBiner()[0]);
        cek("file CSV lama ('Pastry;..;true;') tetap terbaca", bacaCsvLama(tmp));
    }

    /** CSV versi lama menulis kolom opsi kedua kosong; harus tetap bisa dimuat. */
    private static boolean bacaCsvLama(Path tmp) throws Exception {
        Path f = tmp.resolve("lama.csv");
        Files.writeString(f, "# jenis;nama;harga;stok;opsi1;opsi2\nCoffee;Kopi;10000;5;true;false\nPastry;Roti;8000;3;true;\n"
                + "Non-Coffee;Teh;6000;2;false;\n", StandardCharsets.UTF_8);
        MenuKatalog m = new MenuKatalog(f);
        return m.getDaftarMenu().size() == 3 && m.getPesanMuat() == null
                && m.getByJenis("Pastry").get(0).opsiBiner()[0] && m.getDaftarMenu().get(0).opsiBiner()[0];
    }
}
