package cafepos;

import java.util.List;

/** INHERITANCE dari MenuItem: ukuran large dikenakan biaya tambahan. */
public class NonCoffee extends MenuItem {
    private static final long serialVersionUID = 1L;

    private static final long BIAYA_LARGE = 3_000;

    private boolean large;

    public NonCoffee(String nama, long hargaDasar, int stok, boolean large) {
        super(nama, hargaDasar, stok);
        this.large = large;
    }

    @Override
    public String getJenis() {
        return "Non-Coffee";
    }

    public boolean isLarge() {
        return large;
    }

    public void setLarge(boolean large) {
        this.large = large;
    }

    @Override
    public boolean[] opsiBiner() {
        return new boolean[]{large, false};
    }

    @Override
    public void ubahOpsi(boolean opsi1, boolean opsi2) {
        this.large = opsi1;
    }

    @Override
    public List<String> daftarOpsi() {
        return large ? List.of("Large") : List.of("Regular");
    }

    @Override
    public long hitungHarga() {
        return getHargaDasar() + (large ? BIAYA_LARGE : 0);
    }

    @Override
    public String detailHarga() {
        return "Harga dasar " + FormatRupiah.format(getHargaDasar())
                + (large ? ", large +" + FormatRupiah.format(BIAYA_LARGE) : "");
    }
}
