package cafepos;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Child User: bisa mengelola menu dan melihat laporan penjualan. */
public class Manager extends User {
    private final Path log;

    /** Manager dengan log penjualan default. */
    public Manager(String username, String password) {
        this(username, password, Order.LOG_DEFAULT);
    }

    /** Manager dengan file log tertentu (dipakai pengujian). */
    public Manager(String username, String password, Path log) {
        super(username, password, "Manager");
        this.log = log;
    }

    @Override
    public boolean bisaKelolaMenu() {
        return true;
    }

    /**
     * Isi mentah log penjualan; string kosong jika log belum ada.
     *
     * @throws IOException jika log ada tetapi tidak bisa dibaca
     */
    public String bacaLogMentah() throws IOException {
        if (!Files.exists(log)) {
            return "";
        }
        return Files.readString(log, StandardCharsets.UTF_8);
    }

    /** Isi mentah log penjualan, atau pesan jika belum ada transaksi / gagal dibaca. */
    public String lihatLaporan() {
        try {
            if (!Files.exists(log)) {
                return "Belum ada transaksi yang tercatat.";
            }
            String isi = Files.readString(log, StandardCharsets.UTF_8);
            if (isi.isBlank()) {
                return "Belum ada transaksi yang tercatat.";
            }
            return isi;
        } catch (IOException e) {
            return "Gagal membaca laporan: " + e.getMessage();
        }
    }

    /**
     * Ringkasan penjualan (jumlah transaksi, omzet, menu terlaris) dari log.
     *
     * @throws IOException jika log ada tetapi tidak bisa dibaca
     */
    public RingkasanPenjualan ringkasan() throws IOException {
        return RingkasanPenjualan.dariFile(log);
    }

    /**
     * Ringkasan penjualan untuk rentang tanggal tertentu (batas null = tanpa batas, inklusif).
     *
     * @throws IOException jika log ada tetapi tidak bisa dibaca
     */
    public RingkasanPenjualan ringkasan(java.time.LocalDate dari, java.time.LocalDate sampai) throws IOException {
        return RingkasanPenjualan.dariFile(log, dari, sampai);
    }
}
