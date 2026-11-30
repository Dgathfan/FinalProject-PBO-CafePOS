package cafepos;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Class keranjang/transaksi.
 * Menampung ArrayList<OrderItem>, menghitung total secara polimorfik,
 * mencetak struk, dan menyimpan log penjualan (FILE I/O).
 */
public class Order {
    public static final Path LOG_DEFAULT = Path.of("log_penjualan_harian.txt");

    private final String idOrder;
    private final LocalDateTime waktu;
    private LocalDateTime waktuBayar;   // diisi saat pembayaran; dipakai di struk dan log
    private final Path logFile;
    private final List<OrderItem> keranjang = new ArrayList<>();

    /** Membuat order baru yang mencatat struk ke {@link #LOG_DEFAULT}. */
    public Order() {
        this(LOG_DEFAULT);
    }

    /** Membuat order baru dengan file log tertentu (dipakai pengujian). */
    public Order(Path logFile) {
        this.idOrder = "ORD-" + System.currentTimeMillis();
        this.waktu = LocalDateTime.now();
        this.logFile = logFile;
    }

    public String getIdOrder() {
        return idOrder;
    }

    /** Waktu order mulai dibuat. Waktu yang tercetak di struk adalah waktu bayar, lihat {@link #getWaktuStruk()}. */
    public LocalDateTime getWaktu() {
        return waktu;
    }

    /**
     * Mencatat saat pembayaran terjadi. Struk dan log memakai waktu ini (bukan waktu order dibuat),
     * supaya laporan per tanggal benar walaupun order dibuka lebih awal (mis. aplikasi dibiarkan menyala semalaman).
     */
    public void catatWaktuBayar() {
        this.waktuBayar = LocalDateTime.now();
    }

    /** Waktu yang dicetak di struk: waktu bayar bila sudah dicatat, selain itu waktu order dibuat. */
    public LocalDateTime getWaktuStruk() {
        return waktuBayar != null ? waktuBayar : waktu;
    }

    /** Isi keranjang (hanya-baca; ubah lewat tambahItem/kurangiItem/hapusItem). */
    public List<OrderItem> getKeranjang() {
        return Collections.unmodifiableList(keranjang);
    }

    private Optional<OrderItem> cari(MenuItem item) {
        return keranjang.stream()
                .filter(oi -> oi.getItem().getId().equals(item.getId()))
                .findFirst();
    }

    /**
     * Menambah menu ke keranjang. Stok dipotong lewat method encapsulated.
     *
     * @throws StokHabisException jika stok tidak cukup; keranjang dan stok tidak berubah
     */
    public void tambahItem(MenuItem item, int qty) {
        item.kurangiStok(qty); // bisa melempar StokHabisException (stok tidak berubah jika gagal)

        Optional<OrderItem> sudahAda = cari(item);
        if (sudahAda.isPresent()) {
            sudahAda.get().tambahQty(qty);
        } else {
            keranjang.add(new OrderItem(item, qty));
        }
    }

    /** Tombol "-" di cart: kembalikan 1 stok dan kurangi qty. */
    public void kurangiItem(MenuItem item) {
        Optional<OrderItem> ditemukan = cari(item);
        if (ditemukan.isEmpty()) {
            return;
        }
        OrderItem oi = ditemukan.get();
        oi.kurangiQty();
        item.tambahStok(1);
        if (oi.getQty() == 0) {
            keranjang.remove(oi);
        }
    }

    /** Menghapus seluruh baris dari cart dan mengembalikan stoknya. */
    public void hapusItem(MenuItem item) {
        Optional<OrderItem> ditemukan = cari(item);
        if (ditemukan.isPresent()) {
            item.tambahStok(ditemukan.get().getQty());
            keranjang.remove(ditemukan.get());
        }
    }

    /** Membatalkan seluruh order: semua stok di keranjang dikembalikan. */
    public void batalkan() {
        for (OrderItem oi : keranjang) {
            oi.getItem().tambahStok(oi.getQty());
        }
        keranjang.clear();
    }

    /** Total order = jumlah subtotal seluruh baris keranjang. */
    public long hitungTotalOrder() {
        long total = 0;
        for (OrderItem oi : keranjang) {
            total += oi.hitungSubtotal();
        }
        return total;
    }

    /** Jumlah seluruh porsi di keranjang. */
    public int hitungTotalQty() {
        return keranjang.stream().mapToInt(OrderItem::getQty).sum();
    }

    /** @return true jika keranjang tidak berisi apa pun */
    public boolean kosong() {
        return keranjang.isEmpty();
    }

    /** Membuat teks struk (format ini juga dibaca oleh {@link RingkasanPenjualan}). */
    public String cetakStruk(PaymentResult pembayaran) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
        StringBuilder sb = new StringBuilder();
        sb.append("================================\n");
        sb.append("          COFFEECHOP CAFE\n");
        sb.append("================================\n");
        sb.append("Order : ").append(idOrder).append('\n');
        sb.append("Waktu : ").append(getWaktuStruk().format(formatter)).append('\n');
        sb.append("Kasir : ").append(pembayaran.getNamaKasir()).append('\n');
        sb.append("--------------------------------\n");
        for (OrderItem oi : keranjang) {
            // "\n" eksplisit (bukan %n) supaya akhir baris konsisten di semua OS
            sb.append(String.format("%d x %-20s %s\n",
                    oi.getQty(), oi.getItem().getNama(),
                    FormatRupiah.format(oi.hitungSubtotal())));
            sb.append("     ").append(oi.getItem().detailHarga()).append('\n');
        }
        sb.append("--------------------------------\n");
        sb.append(String.format("TOTAL (%d item) : %s\n",
                hitungTotalQty(), FormatRupiah.format(hitungTotalOrder())));
        sb.append("Metode         : ").append(pembayaran.getMetode()).append('\n');
        sb.append("Dibayar        : ").append(FormatRupiah.format(pembayaran.getDibayar())).append('\n');
        sb.append("Kembalian      : ").append(FormatRupiah.format(pembayaran.getKembalian())).append('\n');
        if (!"-".equals(pembayaran.getKodeReferensi())) {
            sb.append("Ref            : ").append(pembayaran.getKodeReferensi()).append('\n');
        }
        sb.append("================================\n");
        sb.append("     Terima kasih, sampai jumpa!\n");
        return sb.toString();
    }

    /**
     * FILE I/O: append struk transaksi ke log harian (UTF-8).
     *
     * @throws IOException jika file log tidak bisa ditulis
     */
    public void simpanKeLog(PaymentResult pembayaran) throws IOException {
        Files.writeString(
                logFile,
                cetakStruk(pembayaran) + "\n",
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND);
    }
}
