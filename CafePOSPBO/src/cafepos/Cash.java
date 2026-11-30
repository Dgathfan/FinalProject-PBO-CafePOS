package cafepos;

/** IMPLEMENTASI Payable: tunai, hitung kembalian, tolak kalau uang kurang. */
public class Cash implements Payable {
    private final long uangDiterima;
    private final String namaKasir;

    /** @param uangDiterima uang tunai dari pelanggan (tidak boleh minus) */
    public Cash(long uangDiterima, String namaKasir) {
        if (uangDiterima < 0) {
            throw new IllegalArgumentException("Nominal uang tidak boleh minus.");
        }
        this.uangDiterima = uangDiterima;
        this.namaKasir = namaKasir;
    }

    @Override
    public PaymentResult prosesBayar(long total) {
        if (uangDiterima < total) {
            throw new SaldoKurangException(
                    "Uang kurang " + FormatRupiah.format(total - uangDiterima));
        }
        return new PaymentResult("Tunai / Cash", total, uangDiterima,
                uangDiterima - total, "-", namaKasir);
    }
}
