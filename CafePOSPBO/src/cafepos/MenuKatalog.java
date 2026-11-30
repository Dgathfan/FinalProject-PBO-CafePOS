package cafepos;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Menyimpan seluruh menu kafe (Collection).
 * Data dimuat dari file CSV saat dibuat dan bisa disimpan kembali dengan simpan(),
 * sehingga menu & stok tidak hilang saat aplikasi ditutup (FILE I/O).
 * Jika file belum ada, dipakai data awal contoh.
 */
public class MenuKatalog {
    public static final Path FILE_DEFAULT = Path.of("menu_data.csv");

    private final List<MenuItem> daftarMenu = new ArrayList<>();
    private final Path file;
    private String pesanMuat;

    /** Memuat katalog dari {@link #FILE_DEFAULT}; jika belum ada, memakai data awal. */
    public MenuKatalog() {
        this(FILE_DEFAULT);
    }

    /** Memuat katalog dari file CSV tertentu; jika belum ada, memakai data awal. */
    public MenuKatalog(Path file) {
        this.file = file;
        if (Files.exists(file)) {
            try {
                muat();
            } catch (IOException ex) {
                daftarMenu.clear();
                isiDataAwal();
                pesanMuat = "Gagal membaca " + file + " (" + ex.getMessage()
                        + "). Memakai data awal.";
            }
        } else {
            isiDataAwal();
        }
    }

    private void isiDataAwal() {
        daftarMenu.add(new Coffee("Americano", 15_000, 20, false, true));
        daftarMenu.add(new Coffee("Two-shot Americano", 20_000, 12, true, true));
        daftarMenu.add(new Coffee("Latte", 18_000, 15, false, true));
        daftarMenu.add(new Coffee("Cold Brew", 22_000, 10, false, true));
        daftarMenu.add(new NonCoffee("Matcha Latte", 19_000, 14, false));
        daftarMenu.add(new NonCoffee("Teh Tarik", 12_000, 25, false));
        daftarMenu.add(new Pastry("Croissant", 16_000, 18, false));
        daftarMenu.add(new Pastry("Cinnamon Roll", 20_000, 9, true));
    }

    /** Peringatan jika file menu gagal/rusak saat dimuat; null jika aman. */
    public String getPesanMuat() {
        return pesanMuat;
    }

    public Path getFile() {
        return file;
    }

    /** Seluruh menu (hanya-baca; tambah/hapus lewat tambahMenu/hapusMenu). */
    public List<MenuItem> getDaftarMenu() {
        return Collections.unmodifiableList(daftarMenu);
    }

    /** Menu pada satu kategori ("Coffee", "Non-Coffee", atau "Pastry"). */
    public List<MenuItem> getByJenis(String jenis) {
        return daftarMenu.stream()
                .filter(m -> m.getJenis().equals(jenis))
                .toList();
    }

    /**
     * Pencarian untuk kolom cari di GUI: menu satu kategori yang namanya memuat kata kunci
     * (tanpa membedakan huruf besar/kecil). Kata kunci kosong berarti semua menu kategori itu.
     */
    public List<MenuItem> cari(String jenis, String kataKunci) {
        String kata = kataKunci == null ? "" : kataKunci.trim().toLowerCase();
        return getByJenis(jenis).stream()
                .filter(m -> kata.isEmpty() || m.getNama().toLowerCase().contains(kata))
                .toList();
    }

    /** Mencari menu berdasarkan ID unik (mis. "MN-003"). */
    public Optional<MenuItem> cariById(String id) {
        return daftarMenu.stream().filter(m -> m.getId().equals(id)).findFirst();
    }

    /**
     * Menambah menu baru.
     *
     * @throws IllegalArgumentException jika null atau sudah ada menu bernama sama di kategori itu
     */
    public void tambahMenu(MenuItem menu) {
        if (menu == null) {
            throw new IllegalArgumentException("Menu tidak boleh null.");
        }
        boolean kembar = daftarMenu.stream()
                .anyMatch(m -> m.getNama().equalsIgnoreCase(menu.getNama())
                        && m.getJenis().equals(menu.getJenis()));
        if (kembar) {
            throw new IllegalArgumentException(
                    "Menu \"" + menu.getNama() + "\" sudah ada di kategori " + menu.getJenis() + ".");
        }
        daftarMenu.add(menu);
    }

    /**
     * Mengubah data menu yang sudah ada (kategori tidak bisa diganti). Bersifat atomik: jika
     * ada satu nilai yang tidak valid, seluruh perubahan dibatalkan dan menu kembali seperti semula.
     *
     * @param id       ID menu yang diubah
     * @param opsi1    opsi pertama (Coffee: two-shot, NonCoffee: large, Pastry: dihangatkan)
     * @param opsi2    opsi kedua (Coffee: cold); diabaikan jenis lain
     * @throws IllegalArgumentException jika menu tidak ditemukan, nilai tidak valid,
     *                                  atau nama sudah dipakai menu lain di kategori yang sama
     */
    public void ubahMenu(String id, String namaBaru, long hargaBaru, int stokBaru,
                         boolean opsi1, boolean opsi2) {
        MenuItem menu = cariById(id).orElseThrow(
                () -> new IllegalArgumentException("Menu dengan ID " + id + " tidak ditemukan."));
        String nama = namaBaru == null ? "" : namaBaru.trim();
        boolean kembar = daftarMenu.stream()
                .anyMatch(m -> m != menu && m.getJenis().equals(menu.getJenis())
                        && m.getNama().equalsIgnoreCase(nama));
        if (kembar) {
            throw new IllegalArgumentException(
                    "Menu \"" + nama + "\" sudah ada di kategori " + menu.getJenis() + ".");
        }

        String namaLama = menu.getNama();
        long hargaLama = menu.getHargaDasar();
        int stokLama = menu.getStok();
        boolean[] opsiLama = menu.opsiBiner();
        try {
            menu.setNama(nama);
            menu.setHargaDasar(hargaBaru);
            menu.setStok(stokBaru);
            menu.ubahOpsi(opsi1, opsi2);
        } catch (RuntimeException ex) {
            menu.setNama(namaLama);          // nilai lama pasti valid, rollback tidak akan gagal
            menu.setHargaDasar(hargaLama);
            menu.setStok(stokLama);
            menu.ubahOpsi(opsiLama[0], opsiLama[1]);
            throw ex;
        }
    }

    /** @return true jika ada menu dengan ID tersebut dan berhasil dihapus */
    public boolean hapusMenu(String id) {
        return daftarMenu.removeIf(m -> m.getId().equals(id));
    }

    // ---------- FILE I/O ----------

    /**
     * Menyimpan semua menu ke CSV (tulis ke file sementara dulu agar file lama tidak rusak).
     *
     * @throws IOException jika file tidak bisa ditulis
     */
    public void simpan() throws IOException {
        List<String> baris = new ArrayList<>();
        baris.add("# jenis;nama;harga;stok;opsi1;opsi2");
        for (MenuItem m : daftarMenu) {
            baris.add(keBaris(m));
        }
        Path induk = file.toAbsolutePath().getParent();
        Path sementara = Files.createTempFile(induk, "menu_data", ".tmp");
        try {
            Files.write(sementara, baris, StandardCharsets.UTF_8);
            Files.move(sementara, file, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(sementara);
        }
    }

    private void muat() throws IOException {
        int dilewati = 0;
        for (String baris : Files.readAllLines(file, StandardCharsets.UTF_8)) {
            if (baris.isBlank() || baris.startsWith("#")) {
                continue;
            }
            try {
                daftarMenu.add(dariBaris(baris));
            } catch (RuntimeException ex) {
                dilewati++;
            }
        }
        if (dilewati > 0) {
            pesanMuat = dilewati + " baris di " + file + " rusak dan dilewati.";
        }
    }

    private static String keBaris(MenuItem m) {
        boolean[] opsi = m.opsiBiner();   // polimorfik: tiap jenis menu tahu opsinya sendiri
        return String.join(";", m.getJenis(), m.getNama(),
                String.valueOf(m.getHargaDasar()), String.valueOf(m.getStok()),
                String.valueOf(opsi[0]), String.valueOf(opsi[1]));
    }

    private static MenuItem dariBaris(String baris) {
        String[] f = baris.split(";", -1);
        if (f.length < 6) {
            throw new IllegalArgumentException("Kolom kurang.");
        }
        String nama = f[1];
        long harga = Long.parseLong(f[2].trim());
        int stok = Integer.parseInt(f[3].trim());
        boolean o1 = Boolean.parseBoolean(f[4].trim());
        boolean o2 = Boolean.parseBoolean(f[5].trim());
        return switch (f[0].trim()) {
            case "Coffee" -> new Coffee(nama, harga, stok, o1, o2);
            case "Non-Coffee" -> new NonCoffee(nama, harga, stok, o1);
            case "Pastry" -> new Pastry(nama, harga, stok, o1);
            default -> throw new IllegalArgumentException("Jenis tidak dikenal.");
        };
    }
}
