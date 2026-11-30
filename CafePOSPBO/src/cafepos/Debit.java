package cafepos;

/** IMPLEMENTASI Payable: kartu debit dummy (simulasi) dengan nomor kartu tersamar. */
public class Debit implements Payable {
    private final String nomorKartu;
    private final String namaKasir;

    /**
     * @param nomorKartu 12–19 digit angka (spasi dan "-" diabaikan)
     * @throws IllegalArgumentException jika nomor kartu tidak valid
     */
    public Debit(String nomorKartu, String namaKasir) {
        if (nomorKartu == null || nomorKartu.isBlank()) {
            throw new IllegalArgumentException("Nomor kartu tidak boleh kosong.");
        }
        String digit = nomorKartu.replace(" ", "").replace("-", "");
        if (!digit.matches("\\d{12,19}")) {
            throw new IllegalArgumentException("Nomor kartu harus 12–19 digit angka.");
        }
        this.nomorKartu = digit;
        this.namaKasir = namaKasir;
    }

    private String kartuTersamar() {
        return "**** **** **** " + nomorKartu.substring(nomorKartu.length() - 4);
    }

    @Override
    public PaymentResult prosesBayar(long total) {
        String ref = "DB-" + System.currentTimeMillis();
        return new PaymentResult("Debit " + kartuTersamar(), total, total, 0, ref, namaKasir);
    }
}
