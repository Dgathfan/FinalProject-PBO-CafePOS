package cafepos;

import java.io.Serializable;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * ABSTRACT CLASS parent semua menu.
 * ENCAPSULATION: data sensitif (hargaDasar, stok) private dan hanya bisa
 * diubah lewat method yang sudah divalidasi.
 * Harga memakai long (Rupiah bulat) supaya tidak ada galat pembulatan double.
 */
public abstract class MenuItem implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final AtomicInteger COUNTER = new AtomicInteger(1);

    public static final long HARGA_MAKS = 10_000_000L;
    public static final int STOK_MAKS = 100_000;
    public static final int NAMA_MAKS = 40;

    private final String id;
    private String nama;
    private long hargaDasar;
    private int stok;

    /**
     * @param nama       nama menu (1–40 karakter, tanpa ';' dan baris baru)
     * @param hargaDasar harga dasar dalam Rupiah (0 sampai {@link #HARGA_MAKS})
     * @param stok       stok awal (0 sampai {@link #STOK_MAKS})
     * @throws IllegalArgumentException jika ada nilai yang tidak valid
     */
    protected MenuItem(String nama, long hargaDasar, int stok) {
        setNama(nama);
        setHargaDasar(hargaDasar);
        setStok(stok);
        this.id = String.format("MN-%03d", COUNTER.getAndIncrement());
    }

    public String getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    /** Mengganti nama menu setelah divalidasi (final: aturan validasi tidak boleh di-override). */
    public final void setNama(String nama) {
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama menu tidak boleh kosong.");
        }
        String bersih = nama.trim();
        if (bersih.length() > NAMA_MAKS) {
            throw new IllegalArgumentException("Nama menu maksimal " + NAMA_MAKS + " karakter.");
        }
        if (bersih.contains(";") || bersih.contains("\n") || bersih.contains("\r")) {
            throw new IllegalArgumentException("Nama menu tidak boleh memuat ';' atau baris baru.");
        }
        this.nama = bersih;
    }

    public long getHargaDasar() {
        return hargaDasar;
    }

    /** Mengganti harga dasar; menolak nilai minus atau melebihi {@link #HARGA_MAKS}. */
    public final void setHargaDasar(long hargaDasar) {
        if (hargaDasar < 0) {
            throw new IllegalArgumentException("Harga tidak boleh minus.");
        }
        if (hargaDasar > HARGA_MAKS) {
            throw new IllegalArgumentException("Harga maksimal " + FormatRupiah.format(HARGA_MAKS) + ".");
        }
        this.hargaDasar = hargaDasar;
    }

    public int getStok() {
        return stok;
    }

    /** Mengatur stok langsung; menolak nilai minus atau melebihi {@link #STOK_MAKS}. */
    public final void setStok(int stok) {
        if (stok < 0) {
            throw new IllegalArgumentException("Stok tidak boleh minus.");
        }
        if (stok > STOK_MAKS) {
            throw new IllegalArgumentException("Stok maksimal " + STOK_MAKS + ".");
        }
        this.stok = stok;
    }

    /**
     * Memotong stok (Kasir TIDAK bisa mengubah stok langsung; harus lewat method ini).
     *
     * @throws StokHabisException jika stok kurang; stok tidak berubah saat gagal
     */
    public void kurangiStok(int qty) {
        if (qty <= 0) {
            throw new IllegalArgumentException("Quantity harus lebih dari 0.");
        }
        if (stok < qty) {
            throw new StokHabisException("Maaf, stok " + nama + " sisa " + stok + ".");
        }
        this.stok -= qty;
    }

    /** Menambah stok (restock atau pengembalian dari keranjang). */
    public void tambahStok(int qty) {
        if (qty <= 0) {
            throw new IllegalArgumentException("Quantity harus lebih dari 0.");
        }
        if ((long) stok + qty > STOK_MAKS) {
            throw new IllegalArgumentException("Stok melebihi batas " + STOK_MAKS + ".");
        }
        this.stok += qty;
    }

    /** POLYMORPHISM: tiap jenis menu punya aturan harga sendiri (harga jual per porsi). */
    public abstract long hitungHarga();

    /** Rincian tambahan harga, dipakai di struk. */
    public abstract String detailHarga();

    /** Nama kategori menu, dipakai untuk tab, filter, dan penyimpanan CSV. */
    public String getJenis() {
        return getClass().getSimpleName();
    }

    /**
     * POLYMORPHISM: nilai dua opsi ya/tidak milik menu ini, dengan urutan yang sama untuk
     * penyimpanan CSV dan form edit (Coffee: two-shot, cold; NonCoffee: large; Pastry: dihangatkan).
     * Default: tidak punya opsi (false, false).
     */
    public boolean[] opsiBiner() {
        return new boolean[]{false, false};
    }

    /**
     * POLYMORPHISM: menerapkan opsi dari form edit (urutan sama dengan {@link #opsiBiner()}).
     * Default: menu tanpa opsi, tidak melakukan apa-apa.
     */
    public void ubahOpsi(boolean opsi1, boolean opsi2) {
        // default: menu tanpa opsi yang bisa diubah
    }

    /**
     * POLYMORPHISM: label opsi singkat untuk badge di kartu menu (mis. "Cold", "Large").
     * Default kosong; tiap jenis menu menimpa sesuai atributnya sendiri.
     */
    public List<String> daftarOpsi() {
        return List.of();
    }

    @Override
    public String toString() {
        return nama + " — " + FormatRupiah.format(hitungHarga());
    }
}
