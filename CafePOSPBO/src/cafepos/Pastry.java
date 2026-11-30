package cafepos;

import java.util.List;

/** INHERITANCE dari MenuItem: harga tetap, tapi bisa perlu dihangatkan. */
public class Pastry extends MenuItem {
    private static final long serialVersionUID = 1L;

    private boolean perluDihangatkan;

    public Pastry(String nama, long hargaDasar, int stok, boolean perluDihangatkan) {
        super(nama, hargaDasar, stok);
        this.perluDihangatkan = perluDihangatkan;
    }

    @Override
    public String getJenis() {
        return "Pastry";
    }

    public boolean isPerluDihangatkan() {
        return perluDihangatkan;
    }

    public void setPerluDihangatkan(boolean perluDihangatkan) {
        this.perluDihangatkan = perluDihangatkan;
    }

    @Override
    public boolean[] opsiBiner() {
        return new boolean[]{perluDihangatkan, false};
    }

    @Override
    public void ubahOpsi(boolean opsi1, boolean opsi2) {
        this.perluDihangatkan = opsi1;
    }

    @Override
    public List<String> daftarOpsi() {
        return perluDihangatkan ? List.of("Dihangatkan") : List.of();
    }

    @Override
    public long hitungHarga() {
        return getHargaDasar();
    }

    @Override
    public String detailHarga() {
        return "Harga dasar " + FormatRupiah.format(getHargaDasar())
                + (perluDihangatkan ? " (dihangatkan)" : "");
    }
}
