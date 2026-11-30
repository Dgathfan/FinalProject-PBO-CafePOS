package cafepos;

import java.util.Locale;

/** Utility format & parsing mata uang Indonesia (nominal bulat dalam Rupiah). */
public final class FormatRupiah {
    private FormatRupiah() {
    }

    /** Mengubah angka menjadi teks Rupiah, mis. 15000 → "Rp 15.000". */
    public static String format(long nilai) {
        String angka = String.format(Locale.US, "%,d", Math.abs(nilai)).replace(',', '.');
        return (nilai < 0 ? "-Rp " : "Rp ") + angka;
    }

    /**
     * Membaca nominal dari input pengguna. Menerima "50000", "50.000", "Rp 50.000".
     * Menolak desimal, huruf, minus, NaN, dan pemisah ribuan yang salah ("1.5").
     *
     * @throws NumberFormatException jika format tidak valid
     */
    public static long parse(String teks) {
        if (teks == null) {
            throw new NumberFormatException("Nominal kosong.");
        }
        String bersih = teks.trim().replaceFirst("(?i)^rp\\.?", "").replace(" ", "");
        boolean polosan = bersih.matches("\\d{1,15}");
        boolean berTitik = bersih.matches("\\d{1,3}(\\.\\d{3}){1,4}");
        if (!polosan && !berTitik) {
            throw new NumberFormatException("Nominal tidak valid: " + teks);
        }
        return Long.parseLong(bersih.replace(".", ""));
    }
}
