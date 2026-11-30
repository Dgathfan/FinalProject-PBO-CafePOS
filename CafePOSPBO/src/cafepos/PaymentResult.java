package cafepos;

/** Hasil pembayaran yang dikembalikan tiap implementasi Payable. */
public class PaymentResult {
    private final String metode;
    private final long total;
    private final long dibayar;
    private final long kembalian;
    private final String kodeReferensi;
    private final String namaKasir;

    public PaymentResult(String metode, long total, long dibayar,
                         long kembalian, String kodeReferensi, String namaKasir) {
        this.metode = metode;
        this.total = total;
        this.dibayar = dibayar;
        this.kembalian = kembalian;
        this.kodeReferensi = kodeReferensi;
        this.namaKasir = namaKasir;
    }

    public String getMetode() {
        return metode;
    }

    public long getTotal() {
        return total;
    }

    public long getDibayar() {
        return dibayar;
    }

    public long getKembalian() {
        return kembalian;
    }

    public String getKodeReferensi() {
        return kodeReferensi;
    }

    public String getNamaKasir() {
        return namaKasir;
    }
}
