package cafepos;

import java.util.ArrayList;
import java.util.List;

/** INHERITANCE dari MenuItem: kopi bisa two-shot (+Rp 5.000) dan cold. */
public class Coffee extends MenuItem {
    private static final long serialVersionUID = 1L;

    private static final long BIAYA_TWO_SHOT = 5_000;

    private boolean twoShot;
    private boolean cold;

    public Coffee(String nama, long hargaDasar, int stok, boolean twoShot, boolean cold) {
        super(nama, hargaDasar, stok);
        this.twoShot = twoShot;
        this.cold = cold;
    }

    @Override
    public String getJenis() {
        return "Coffee";
    }

    public boolean isTwoShot() {
        return twoShot;
    }

    public void setTwoShot(boolean twoShot) {
        this.twoShot = twoShot;
    }

    public boolean isCold() {
        return cold;
    }

    public void setCold(boolean cold) {
        this.cold = cold;
    }

    @Override
    public boolean[] opsiBiner() {
        return new boolean[]{twoShot, cold};
    }

    @Override
    public void ubahOpsi(boolean opsi1, boolean opsi2) {
        this.twoShot = opsi1;
        this.cold = opsi2;
    }

    @Override
    public List<String> daftarOpsi() {
        List<String> opsi = new ArrayList<>();
        opsi.add(cold ? "Cold" : "Hot");
        if (twoShot) {
            opsi.add("Two-shot");
        }
        return opsi;
    }

    @Override
    public long hitungHarga() {
        return getHargaDasar() + (twoShot ? BIAYA_TWO_SHOT : 0);
    }

    @Override
    public String detailHarga() {
        StringBuilder detail = new StringBuilder();
        detail.append("Harga dasar ").append(FormatRupiah.format(getHargaDasar()));
        if (twoShot) {
            detail.append(", two-shot +").append(FormatRupiah.format(BIAYA_TWO_SHOT));
        }
        if (cold) {
            detail.append(" (Cold)");
        }
        return detail.toString();
    }
}
