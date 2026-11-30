package cafepos;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Ringkasan laporan penjualan yang dihitung dari teks log struk
 * (format hasil {@link Order#cetakStruk(PaymentResult)}), dengan filter rentang tanggal opsional.
 * Parser tahan terhadap akhir baris campuran (\n dan \r\n) dan melewati blok yang rusak.
 */
public class RingkasanPenjualan {
    /** Satu baris peringkat menu: total porsi terjual dan omzetnya. */
    public record BarisMenu(String nama, int qty, long omzet) {
    }

    /** Rekap satu hari: jumlah transaksi dan omzetnya. */
    public record BarisHari(LocalDate tanggal, int transaksi, long omzet) {
    }

    private static final Pattern POLA_ITEM = Pattern.compile("^(\\d+) x (.+?)\\s+Rp (\\d[\\d.]*)\\s*$");
    private static final Pattern POLA_TOTAL = Pattern.compile("^TOTAL \\((\\d+) item\\)\\s*:\\s*Rp ([\\d.]+)\\s*$");
    private static final Pattern POLA_WAKTU = Pattern.compile("^Waktu\\s*:\\s*(\\d{1,2}-\\d{1,2}-\\d{4})\\b.*$");
    private static final DateTimeFormatter FORMAT_BACA =
            DateTimeFormatter.ofPattern("d-M-uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter FORMAT_TAMPIL = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private int jumlahTransaksi;
    private long totalOmzet;
    private int totalItem;
    private final Map<String, int[]> perMenu = new LinkedHashMap<>();     // [qty]
    private final Map<String, Long> omzetMenu = new LinkedHashMap<>();
    private final Map<String, Long> omzetPerMetode = new LinkedHashMap<>();
    private final TreeMap<LocalDate, long[]> perTanggal = new TreeMap<>(); // [transaksi, omzet]

    private RingkasanPenjualan() {
    }

    /** Keadaan pembacaan blok struk yang sedang berjalan. */
    private static final class Keadaan {
        final List<Object[]> tertunda = new ArrayList<>(); // {nama, qty, subtotal} blok berjalan
        long totalTerakhir = -1;
        LocalDate tanggal;

        void mulaiBlokBaru() {
            tertunda.clear();
            totalTerakhir = -1;
            tanggal = null;
        }

        void buangBlok() {
            tertunda.clear();
            totalTerakhir = -1;
        }
    }

    /** Membaca log dari file (semua tanggal); jika file belum ada, hasilnya ringkasan kosong. */
    public static RingkasanPenjualan dariFile(Path file) throws IOException {
        return dariFile(file, null, null);
    }

    /** Membaca log dari file dengan filter tanggal (batas null = tanpa batas). */
    public static RingkasanPenjualan dariFile(Path file, LocalDate dari, LocalDate sampai) throws IOException {
        if (!Files.exists(file)) {
            return new RingkasanPenjualan();
        }
        return dariTeks(Files.readString(file, StandardCharsets.UTF_8), dari, sampai);
    }

    /** Menghitung ringkasan dari teks log mentah (semua tanggal). */
    public static RingkasanPenjualan dariTeks(String teks) {
        return dariTeks(teks, null, null);
    }

    /**
     * Menghitung ringkasan dari teks log mentah hanya untuk transaksi pada rentang tanggal tertentu.
     * Kedua batas bersifat inklusif; null berarti tanpa batas. Jika ada filter aktif, transaksi
     * yang tanggalnya tidak terbaca ikut dikeluarkan.
     *
     * @param dari   tanggal awal (inklusif) atau null
     * @param sampai tanggal akhir (inklusif) atau null
     */
    public static RingkasanPenjualan dariTeks(String teks, LocalDate dari, LocalDate sampai) {
        RingkasanPenjualan r = new RingkasanPenjualan();
        if (teks == null || teks.isBlank()) {
            return r;
        }
        Keadaan k = new Keadaan();
        for (String baris : teks.replace("\r\n", "\n").replace('\r', '\n').split("\n", -1)) {
            try {
                prosesBaris(r, baris, k, dari, sampai);
            } catch (NumberFormatException ex) {
                // nominal rusak (mis. "Rp ..."): buang blok yang sedang dibaca, lanjut ke blok berikutnya
                k.buangBlok();
            }
        }
        return r;
    }

    /** Memproses satu baris log dan memperbarui keadaan pembacaan. */
    private static void prosesBaris(RingkasanPenjualan r, String baris, Keadaan k,
                                    LocalDate dari, LocalDate sampai) {
        if (baris.startsWith("Order :")) {
            k.mulaiBlokBaru();      // blok baru dimulai; sisa blok rusak dibuang
            return;
        }
        Matcher waktu = POLA_WAKTU.matcher(baris);
        if (waktu.matches()) {
            try {
                k.tanggal = parseTanggal(waktu.group(1));
            } catch (DateTimeParseException ex) {
                k.tanggal = null;   // tanggal tidak terbaca (mis. 99-99-2026)
            }
            return;
        }
        Matcher item = POLA_ITEM.matcher(baris);
        if (item.matches()) {
            k.tertunda.add(new Object[]{item.group(2).trim(),
                    Integer.parseInt(item.group(1)), angka(item.group(3))});
            return;
        }
        Matcher total = POLA_TOTAL.matcher(baris);
        if (total.matches()) {
            long nilaiTotal = angka(total.group(2));
            if (!lolosFilter(k.tanggal, dari, sampai)) {
                k.buangBlok();      // di luar rentang: item dan baris Metode ikut diabaikan
                return;
            }
            r.jumlahTransaksi++;
            r.totalOmzet += nilaiTotal;
            if (k.tanggal != null) {
                long[] hari = r.perTanggal.computeIfAbsent(k.tanggal, d -> new long[2]);
                hari[0]++;
                hari[1] += nilaiTotal;
            }
            for (Object[] t : k.tertunda) {
                String nama = (String) t[0];
                int qty = (Integer) t[1];
                r.perMenu.computeIfAbsent(nama, x -> new int[1])[0] += qty;
                r.omzetMenu.merge(nama, (Long) t[2], Long::sum);
                r.totalItem += qty;
            }
            k.tertunda.clear();
            k.totalTerakhir = nilaiTotal;
            return;
        }
        if (baris.startsWith("Metode") && k.totalTerakhir >= 0) {
            int titik = baris.indexOf(':');
            if (titik >= 0) {
                r.omzetPerMetode.merge(normalisasiMetode(baris.substring(titik + 1).trim()),
                        k.totalTerakhir, Long::sum);
            }
            k.totalTerakhir = -1;
        }
    }

    private static boolean lolosFilter(LocalDate tanggal, LocalDate dari, LocalDate sampai) {
        if (dari == null && sampai == null) {
            return true;
        }
        if (tanggal == null) {
            return false;
        }
        return (dari == null || !tanggal.isBefore(dari)) && (sampai == null || !tanggal.isAfter(sampai));
    }

    /**
     * Membaca tanggal dari input pengguna dengan format dd-MM-yyyy ("/" juga diterima,
     * nol di depan boleh dihilangkan). Teks kosong berarti "tanpa batas" dan menghasilkan null.
     *
     * @throws DateTimeParseException jika format salah atau tanggal tidak ada (mis. 31-02-2026)
     */
    public static LocalDate parseTanggal(String teks) {
        if (teks == null || teks.isBlank()) {
            return null;
        }
        return LocalDate.parse(teks.trim().replace('/', '-'), FORMAT_BACA);
    }

    /** Memformat tanggal untuk tampilan, mis. 05-11-2026. */
    public static String formatTanggal(LocalDate tanggal) {
        return tanggal.format(FORMAT_TAMPIL);
    }

    private static long angka(String teksAngka) {
        return Long.parseLong(teksAngka.replace(".", ""));
    }

    private static String normalisasiMetode(String metode) {
        if (metode.startsWith("Debit")) {
            return "Debit";
        }
        if (metode.startsWith("Tunai")) {
            return "Tunai";
        }
        return metode.isEmpty() ? "Lainnya" : metode;
    }

    /** Jumlah transaksi yang tercatat lengkap (dan lolos filter). */
    public int getJumlahTransaksi() {
        return jumlahTransaksi;
    }

    /** Total omzet (jumlah seluruh TOTAL transaksi) dalam Rupiah. */
    public long getTotalOmzet() {
        return totalOmzet;
    }

    /** Total porsi yang terjual dari semua transaksi. */
    public int getTotalItem() {
        return totalItem;
    }

    /** Rata-rata nilai per transaksi (0 jika belum ada transaksi). */
    public long getRataRata() {
        return jumlahTransaksi == 0 ? 0 : Math.round((double) totalOmzet / jumlahTransaksi);
    }

    /** @return true jika belum ada transaksi yang terbaca */
    public boolean kosong() {
        return jumlahTransaksi == 0;
    }

    /** Menu terlaris berdasarkan porsi terjual (seri diurutkan nama), maksimal {@code n} baris. */
    public List<BarisMenu> menuTerlaris(int n) {
        return perMenu.entrySet().stream()
                .map(e -> new BarisMenu(e.getKey(), e.getValue()[0], omzetMenu.getOrDefault(e.getKey(), 0L)))
                .sorted(Comparator.comparingInt(BarisMenu::qty).reversed()
                        .thenComparing(BarisMenu::nama))
                .limit(Math.max(0, n))
                .toList();
    }

    /** Omzet per metode pembayaran (Tunai, QRIS, Debit), urutan kemunculan di log. */
    public Map<String, Long> getOmzetPerMetode() {
        return Collections.unmodifiableMap(omzetPerMetode);
    }

    /** Rekap per tanggal, urut dari yang terlama; transaksi tanpa tanggal terbaca tidak ikut. */
    public List<BarisHari> perHari() {
        return perTanggal.entrySet().stream()
                .map(e -> new BarisHari(e.getKey(), (int) e.getValue()[0], e.getValue()[1]))
                .toList();
    }
}
