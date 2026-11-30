package cafepos;

/** IMPLEMENTASI Payable: QRIS dummy dengan kode referensi (simulasi, tanpa gateway asli). */
public class QRIS implements Payable {
    private final String namaKasir;

    public QRIS(String namaKasir) {
        this.namaKasir = namaKasir;
    }

    @Override
    public PaymentResult prosesBayar(long total) {
        String ref = "QRIS-" + System.currentTimeMillis();
        return new PaymentResult("QRIS", total, total, 0, ref, namaKasir);
    }
}
