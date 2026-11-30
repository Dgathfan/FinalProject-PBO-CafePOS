# CHANGELOG — CafePOSPBO

Catatan perubahan per tahap. Bagian ini bisa dipakai langsung untuk "Fitur utama"
dan "Challenge & Opportunity" di makalah/PPT.

## Tahap 1 — Tampilan GUI
- **Tema terpusat** (`Tema.java`): palet kopi (cokelat tua, krem, aksen oranye/hijau), font,
  ukuran, dan Look and Feel Nimbus. Tidak ada warna/font yang di-hardcode di komponen lain.
- **Kartu menu** (`KartuMenu`): nama, harga, badge opsi (Cold/Hot/Two-shot/Large/Dihangatkan),
  strip warna per kategori, efek hover. Stok <= 3 berwarna kuning ("Sisa N"); stok 0 redup,
  nonaktif, dan tertulis "Habis".
- **Grid responsif** (`PanelKisi`): jumlah kolom menyesuaikan lebar jendela; tidak ada scroll
  horizontal (diuji di 1366x768 dan 1000x640).
- **Tombol bergaya** (`TombolTema`) digambar sendiri sehingga sama di semua OS; BAYAR menonjol,
  tombol lain lebih tenang, Batalkan Order berwarna merah.
- **Tabel cart**: baris bergantian warna, header cokelat, Qty rata tengah, Subtotal rata kanan,
  tampilan "Keranjang masih kosong" saat belum ada pesanan.
- **Dialog seragam** lewat `DialogDasar` (header, padding, Esc = tutup, Enter = tombol utama).
  Pesan galat/sukses tampil **inline** di dalam dialog, bukan popup berulang.
- **Pembayaran**: kembalian/kekurangan terhitung langsung saat mengetik, tombol cepat
  (Uang pas, 50.000, 100.000), uang kurang ditolak di dalam dialog.
- **Struk**: dialog monospaced dengan tombol Salin dan Tutup.
- **Pintasan**: Ctrl+F (cari), F9 (bayar), Delete (hapus item terpilih), Esc/Enter di dialog.
- Ukuran jendela menyesuaikan layar; ukuran minimum dijaga.

## Tahap 2 — Kualitas kode
- `PosApp` (sebelumnya satu class besar) dipecah: `HeaderBar`, `PanelMenu`, `PanelCart`,
  `DialogStruk`, `DialogLaporan`; `PosApp` kini hanya pengendali alur.
- `PanelCart.Aksi` (interface callback) memisahkan tampilan dari logika.
- `DialogDasar` (abstract class) menghilangkan duplikasi kerangka dialog;
  `Pesan` menyatukan semua pemanggilan JOptionPane; `Tema` menyatukan pembuatan label/tabel.
- `MenuItem.daftarOpsi()` (polymorphism): badge kartu tidak perlu `instanceof` di GUI.
- Setter `MenuItem` dijadikan `final` (aturan validasi tidak boleh di-override).
- Javadoc Bahasa Indonesia pada seluruh method publik non-trivial.
- `javac -Xlint:all` bersih tanpa warning (serialVersionUID dan sebagainya dirapikan).
- Tidak ada `catch` kosong; kegagalan Look and Feel dicatat lewat `Logger`.
- Semua komponen Swing dibuat di Event Dispatch Thread.
- Aplikasi tetap memakai JDK saja (tanpa library eksternal).

## Tahap 3 — Fitur baru
- **Cari menu**: kolom cari di atas kategori, tidak membedakan huruf besar/kecil,
  jumlah hasil tampil di judul tab (mis. "Coffee (2)").
- **Batalkan Order**: mengosongkan keranjang dan mengembalikan seluruh stok
  (dengan konfirmasi), memakai `Order.batalkan()`.
- **Laporan penjualan Manager** (`RingkasanPenjualan` + `DialogLaporan`): jumlah transaksi,
  total omzet, porsi terjual, rata-rata per transaksi, 5 menu terlaris, omzet per metode;
  tab kedua menampilkan log mentah. Parser tahan terhadap akhir baris campuran
  (\n dan \r\n, seperti pada log lama) dan melewati blok yang rusak/terpotong.

## Versi 4 — Filter laporan per tanggal & edit menu
### Filter laporan per tanggal
- `RingkasanPenjualan.dariTeks(teks, dari, sampai)`: filter rentang tanggal inklusif; batas `null` = tanpa batas.
  Tanggal dibaca dari baris `Waktu : dd-MM-yyyy HH:mm` yang **sudah ada** di setiap struk, jadi format log
  tidak berubah dan log lama tetap terbaca.
- Transaksi yang tanggalnya tidak terbaca (mis. `99-99-2026`) ikut dikeluarkan saat filter aktif,
  tetapi tetap dihitung bila tidak ada filter.
- Item, omzet per metode, dan menu terlaris semuanya mengikuti filter yang sama.
- `RingkasanPenjualan.perHari()`: rekap transaksi dan omzet per tanggal (urut dari terlama).
- `parseTanggal`: menerima `dd-MM-yyyy`, `dd/MM/yyyy`, dan tanpa nol di depan; menolak tanggal yang tidak ada
  (`31-02-2026`) dan format lain.
- Dialog laporan: tombol rentang cepat (Semua, Hari ini, 7 hari terakhir, Bulan ini), isian manual Dari/Sampai,
  keterangan "Menampilkan N transaksi — rentang", galat inline untuk format salah atau tanggal terbalik,
  tab baru "Per tanggal". Tabel Menu terlaris dan Omzet per metode kini berdampingan agar tidak perlu scroll.

### Edit menu
- `MenuKatalog.ubahMenu(...)`: mengubah nama, harga, stok, dan opsi. **Atomik**: bila satu nilai tidak valid,
  seluruh perubahan dibatalkan (menu kembali seperti semula). Nama tidak boleh sama dengan menu lain di kategori
  yang sama (huruf besar/kecil diabaikan); mengganti huruf besar/kecil nama sendiri diperbolehkan.
- `MenuItem.opsiBiner()` dan `ubahOpsi()` (polymorphism): tiap jenis menu tahu dan menerapkan opsinya sendiri.
  Penyimpanan CSV memakainya sehingga tidak ada lagi `instanceof`.
- Dialog Kelola Menu: tombol Edit Menu atau klik dua kali baris memuat menu ke form yang sama dengan tambah menu.
  Kategori dikunci, tombol berubah menjadi Simpan Perubahan, ada Batal Edit, dan galat tampil inline.
- File CSV lama (kolom opsi kedua kosong) tetap terbaca.

## Pengujian
- `test.bat`: **144 pengecekan** logika (54 awal + 31 Tahap 3 + 55 Versi 4 + 4 Versi 5) tanpa framework.
- Alur GUI diuji otomatis di layar virtual 1366x768 (55 pengecekan: klik kartu, +/-, cari,
  F9, galat inline, struk, batalkan order, laporan + filter tanggal, tambah/edit/hapus menu, logout) — skrip uji GUI
  tidak disertakan karena menulis ke file data dan butuh layar.

## Sengaja TIDAK diubah
- **Struk dan format log**: tidak diubah karena laporan membaca log lama pengguna.
- **Edit tidak mengubah kategori menu**: mengganti kategori berarti objek berbeda (Coffee/NonCoffee/Pastry);
  cukup hapus dan buat ulang.
- **Edit harga saat menu ada di keranjang**: subtotal mengikuti harga terbaru karena dihitung langsung dari menu.
- **Harga, stok, validasi, hak akses**: perilaku bisnis tetap sama.
- **Penyimpanan berbasis file** (CSV + TXT): database di luar ruang lingkup tugas;
  dicatat sebagai peluang pengembangan.
- **Akun demo di `AuthService`**: dipertahankan untuk kebutuhan demo; password sudah di-hash.
- **QRIS/Debit tetap simulasi**: tanpa payment gateway.
- **Tidak memakai FlatLaf / ikon gambar**: aturan "JDK saja"; logo dan tab digambar dengan Graphics2D.

## Versi 5 — Satu klik & perbaikan bug
- `CafePOS.bat`: compile (jika ada JDK) lalu menjalankan aplikasi tanpa jendela konsol; bila JDK tidak ada
  memakai `CafePOS.jar`. `CafePOS.jar` dibuat dengan `--release 17`.
- **Bug waktu struk**: `Order.waktu` terisi saat objek dibuat, bukan saat dibayar. Kini `Order.catatWaktuBayar()`
  dipanggil saat pembayaran dan struk/log memakai `getWaktuStruk()`.
- **Bug log gagal tersimpan**: pesan peringatan tertimpa label "Transaksi selesai" sehingga kegagalan menulis log
  tidak terlihat; kini muncul dialog peringatan.
- **Kelola Menu vs keranjang**: dibuka hanya saat keranjang kosong.
- Label kolom "Harga" di Kelola Menu menjadi "Harga Jual".
- Tes baru `tesWaktuBayar` (4 pengecekan).
