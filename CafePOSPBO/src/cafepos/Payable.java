package cafepos;

/** INTERFACE untuk semua metode pembayaran. */
public interface Payable {
    /**
     * Memproses pembayaran.
     *
     * @param total total tagihan dalam Rupiah
     * @return hasil pembayaran (dibayar, kembalian, kode referensi)
     * @throws SaldoKurangException jika dana tidak mencukupi
     */
    PaymentResult prosesBayar(long total);
}
