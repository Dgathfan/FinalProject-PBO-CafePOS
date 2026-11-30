FINAL PROJECT PBO - SISTEM KASIR CAFE (COFFEECHOP STYLE)
========================================================

CARA JALANKAN (SEKALI KLIK)
- Double-click CafePOS.bat -> otomatis compile lalu aplikasi langsung terbuka.
  * Jika JDK (javac) terpasang: kode dikompilasi ulang setiap dibuka (beberapa detik).
  * Jika hanya Java/JRE 17+ yang terpasang: memakai CafePOS.jar yang sudah jadi.
- Alternatif: double-click CafePOS.jar (butuh Java 17+ terpasang).
- Data (menu_data.csv, log_penjualan_harian.txt) dibuat di folder yang sama dengan file tersebut.
- Cara lama tetap bisa: compile.bat lalu run.bat.
Syarat: Java 17+ (diuji dengan JDK 21). Unduh gratis di https://adoptium.net

CARA MENJALANKAN TES (tanpa GUI)
- Double-click test.bat  -> 144 pengecekan otomatis, hasil PASS/FAIL.
- Tes memakai folder sementara, tidak mengubah menu_data.csv / log asli.

AKUN DEMO
- Kasir   : kasir / kasir123
- Manager : manager / manager123

FILE DATA (dibuat otomatis saat dipakai)
- menu_data.csv              menu + stok, tersimpan permanen (diperbarui setelah
                             transaksi dan setiap Manager mengubah menu)
- log_penjualan_harian.txt   struk semua transaksi (append)
Hapus menu_data.csv jika ingin mengembalikan menu ke data awal.

ALUR UTAMA (POV KASIR)
Login -> Area Menu (tab Coffee / Non-Coffee / Pastry)
      -> klik kartu menu -> Order Cart (+/-/hapus item)
      -> tombol BAYAR -> pilih Tunai / QRIS / Debit
      -> struk tampil + tersimpan di log_penjualan_harian.txt

STRUKTUR source
cafepos/
  MenuItem.java            abstract class parent menu (encapsulation)
  Coffee.java              child: two-shot +Rp5.000, cold
  NonCoffee.java           child: large +Rp3.000
  Pastry.java              child: harga tetap, bisa dihangatkan
  OrderItem.java           composition: MenuItem + qty
  Order.java               keranjang, total polimorfik, struk, File I/O
  Payable.java             interface pembayaran
  Cash.java                implementasi: tunai + kembalian
  QRIS.java                implementasi: QRIS dummy + ref
  Debit.java               implementasi: kartu debit dummy
  StokHabisException.java  custom exception
  SaldoKurangException.java custom exception
  User.java                abstract class user
  Kasir.java               child user (front office)
  Manager.java             child user (back office + laporan)
  AuthService.java         autentikasi sederhana
  MenuKatalog.java         Collection menu + simpan/muat CSV + seed data
  LoginDialog.java         GUI login
  PaymentDialog.java       GUI pembayaran
  MenuKatalogDialog.java   GUI kelola menu (Manager)
  PosApp.java              jendela utama + pengendali alur (sesi, bayar, simpan)
  Tema.java                warna, font, ukuran & Look and Feel (satu sumber desain)
  TombolTema.java          tombol bergaya (UTAMA/SEKUNDER/BAHAYA/HEADER)
  KartuMenu.java           kartu menu: harga, badge opsi, status stok
  PanelKisi.java           grid kartu responsif (kolom menyesuaikan lebar)
  BilahTab.java            tab bentuk pil pengganti JTabbedPane
  HeaderBar.java           header: logo, user, jam, tombol navigasi
  PanelMenu.java           pencarian + kategori + kartu menu
  PanelCart.java           keranjang, total, Bayar, Batalkan Order
  DialogDasar.java         ABSTRACT: kerangka seragam semua dialog
  DialogStruk.java         struk monospaced + tombol Salin
  DialogLaporan.java       laporan penjualan Manager
  RingkasanPenjualan.java  parser log -> omzet, menu terlaris, per metode
  Pesan.java               helper dialog pesan/konfirmasi
  PasswordUtil.java        hash password (PBKDF2 + salt acak)
test/cafepos/SmokeTest.java  tes logika otomatis (assert, tanpa framework)

PEMETAAN MATERI PBO
- Encapsulation : hargaDasar & stok private, diubah via kurangiStok()/tambahStok();
                  password User hanya disimpan sebagai salt + hash
- Inheritance   : MenuItem -> Coffee/NonCoffee/Pastry; User -> Kasir/Manager
- Polymorphism  : hitungHarga(), cetak detail, bisaKelolaMenu(), prosesBayar()
- Abstract      : MenuItem, User
- Interface     : Payable (Cash/QRIS/Debit)
- Collection    : ArrayList menu & ArrayList<OrderItem>
- Exception     : StokHabisException, SaldoKurangException + try/catch di GUI
- File I/O      : append log penjualan harian .txt; simpan/muat menu (CSV)
- GUI Swing     : JFrame, JTabbedPane, JTable, JDialog, JOptionPane, Timer

RIWAYAT PERBAIKAN (versi ini)
Bug yang diperbaiki
- Logout/login ulang tidak lagi mengembalikan menu & stok ke data awal
  (satu MenuKatalog dipakai bersama + disimpan ke menu_data.csv).
- Input uang "NaN" tidak lagi lolos sebagai pembayaran cukup.
- Nomor kartu Debit divalidasi (12-19 digit angka).
- Stok di keranjang dikembalikan saat logout / tutup aplikasi
  (dengan konfirmasi jika ada pesanan belum dibayar).
Peningkatan
- Menu & stok tersimpan permanen (CSV, ditulis lewat file sementara agar aman).
- Nominal uang memakai long (Rupiah bulat), bukan double.
- Input uang menerima "50000", "50.000", "Rp 50.000"; menolak desimal/huruf.
- Password di-hash (PBKDF2 + salt); field login tidak lagi terisi otomatis.
- Manager: tombol Tambah Stok, konfirmasi hapus menu, tolak menu kembar,
  batas harga/stok/panjang nama.
- Log penjualan konsisten akhir barisnya (\n), ditulis UTF-8.
- Pilihan baris di cart tetap terpilih setelah tombol + / -.
- SmokeTest diganti tes dengan assertion, aman terhadap file asli.

KETERBATASAN (bahan Challenge & Opportunity)
- QRIS dan Debit hanya simulasi, belum terhubung payment gateway.
- Akun demo masih ada di source (AuthService); pengembangan lanjut: simpan
  akun di database dan sediakan manajemen user.
- Penyimpanan berbasis file; untuk banyak kasir sekaligus perlu database.
- Stok di keranjang baru dikurangi di memori; jika aplikasi crash (bukan
  ditutup normal), pengurangan itu tidak tersimpan.

VERSI 3 — TAMPILAN, KODE, FITUR (lihat CHANGELOG.md untuk rincian)
- Tampilan baru bertema kopi: kartu menu, tab pil, tabel cart, dialog seragam.
- PosApp dipecah menjadi komponen kecil (HeaderBar, PanelMenu, PanelCart, dst).
- Fitur baru: cari menu (Ctrl+F), Batalkan Order, laporan penjualan Manager,
  struk dengan tombol Salin, pintasan F9 (bayar) dan Delete (hapus item).

VERSI 4 — FILTER LAPORAN & EDIT MENU
- Laporan Manager bisa difilter per tanggal: tombol cepat (Semua, Hari ini,
  7 hari terakhir, Bulan ini) atau isi manual Dari/Sampai (dd-MM-yyyy).
  Ada tab "Per tanggal" untuk rekap omzet harian. Log lama tetap terbaca.
- Kelola Menu bisa mengedit menu: pilih baris lalu "Edit Menu" (atau klik dua kali
  barisnya). Nama, harga, stok, dan opsi (two-shot/cold/large/dihangatkan) bisa diubah;
  kategori dikunci. Perubahan tidak valid dibatalkan seluruhnya.

VERSI 5 — SATU KLIK & PERBAIKAN BUG
- CafePOS.bat (compile + run sekali klik) dan CafePOS.jar (dibuat dengan --release 17).
- Bug diperbaiki: waktu di struk/log kini waktu BAYAR (sebelumnya waktu order dibuat,
  sehingga laporan per tanggal bisa salah bila aplikasi dibiarkan menyala melewati tengah malam).
- Bug diperbaiki: jika struk gagal ditulis ke log, kasir kini mendapat dialog peringatan
  (sebelumnya pesan tertimpa dan transaksi hilang dari laporan tanpa disadari).
- Bug diperbaiki: Kelola Menu ditahan selama keranjang berisi pesanan (mencegah menu dihapus/stok
  diedit saat stok item di keranjang sudah terpotong).
- Kolom tabel Kelola Menu diberi nama "Harga Jual" (menampilkan harga setelah tambahan opsi,
  berbeda dengan "Harga dasar" di form).
