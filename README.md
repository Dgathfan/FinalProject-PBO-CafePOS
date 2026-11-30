# ☕ CafePOS — Aplikasi Kasir Kafe (Java Swing)

Final Project **Pemrograman Berorientasi Objek (PBO)** — aplikasi Point of Sale untuk kafe berbasis
**Java GUI (Swing)**, dibuat dengan JDK saja tanpa library eksternal.

Kasir melayani pesanan lewat kartu menu, keranjang, dan pembayaran (Tunai / QRIS / Debit). Manager dapat
mengelola menu dan melihat laporan penjualan per tanggal. Stok, menu, dan riwayat transaksi tersimpan di file.

| Masuk                                   |                     Layar utama                     |                    Pembayaran                     |
| --------------------------------------- | :-------------------------------------------------: | :-----------------------------------------------: |
| ![Masuk](docs/screenshots/01-login.png) | ![Layar utama](docs/screenshots/02-layar-utama.png) | ![Pembayaran](docs/screenshots/03-pembayaran.png) |

## Fitur

**Kasir**
- Kartu menu per kategori (Coffee, Non-Coffee, Pastry) dengan badge opsi dan status stok (menipis / habis).
- Cari menu (`Ctrl+F`), keranjang dengan tombol `+`, `−`, Hapus Item, dan Batalkan Order.
- Pembayaran Tunai (kembalian dihitung langsung), QRIS, dan Debit (simulasi), lalu struk yang bisa disalin.
- Stok otomatis terpotong; stok di keranjang dikembalikan jika order dibatalkan atau sesi diakhiri.

**Manager** (semua fitur Kasir, ditambah)
- **Kelola Menu**: tambah, **edit** (nama, harga, stok, opsi), tambah stok, dan hapus menu.
- **Laporan Penjualan**: jumlah transaksi, omzet, menu terlaris, omzet per metode pembayaran, dan rekap
  **per tanggal** dengan **filter rentang tanggal** (Hari ini, 7 hari terakhir, Bulan ini, atau isi manual).

|                  Struk                  |          Laporan + filter tanggal           |                     Kelola menu                     |
| :-------------------------------------: | :-----------------------------------------: | :-------------------------------------------------: |
| ![Struk](docs/screenshots/04-struk.png) | ![Laporan](docs/screenshots/05-laporan.png) | ![Kelola menu](docs/screenshots/06-kelola-menu.png) |

## Penerapan Konsep PBO

| Konsep | Penerapan di kode |
|---|---|
| **Abstract class** | `MenuItem` (induk semua menu), `User` (induk pengguna), `DialogDasar` (induk semua dialog) |
| **Inheritance** | `Coffee`, `NonCoffee`, `Pastry` → `MenuItem`; `Kasir`, `Manager` → `User`; semua dialog → `DialogDasar` |
| **Polymorphism** | `hitungHarga()`, `detailHarga()`, `daftarOpsi()`, `opsiBiner()` pada menu; `bisaKelolaMenu()` pada user; `prosesBayar()` pada metode pembayaran |
| **Interface** | `Payable` (diimplementasi `Cash`, `QRIS`, `Debit`) dan `PanelCart.Aksi` (callback keranjang) |
| **Encapsulation** | Harga dan stok `private` dengan validasi di setter; password hanya disimpan sebagai hash (PBKDF2 + salt di `PasswordUtil`) |
| **Composition** | `Order` memiliki daftar `OrderItem`; `OrderItem` memegang `MenuItem` |
| **Collection** | `ArrayList`, `Map`, dan `TreeMap` pada `Order`, `MenuKatalog`, `RingkasanPenjualan` |
| **Exception** | `StokHabisException`, `SaldoKurangException`, serta validasi input dengan `IllegalArgumentException` |
| **File I/O** | Menu & stok → `menu_data.csv`; riwayat transaksi → `log_penjualan_harian.txt` (dibaca kembali untuk laporan) |
| **Enum & record** | `TombolTema.Gaya` (enum); `RingkasanPenjualan.BarisMenu` / `BarisHari` (record) |

## Cara Menjalankan

**Prasyarat:** Java 17 atau lebih baru ([unduh JDK gratis](https://adoptium.net)). Diuji dengan JDK 21.

**Windows — cara termudah:** unduh/clone repositori ini, buka folder `CafePOSPBO`, lalu double-click **`CafePOS.bat`**.
(Jika JDK terpasang, kode dikompilasi lalu dijalankan; jika hanya Java/JRE, memakai `CafePOS.jar`.)

**Atau jalankan file jar:**
```bash
cd CafePOSPBO
java -jar CafePOS.jar
```

**Atau kompilasi sendiri (Windows / macOS / Linux):**
```bash
cd CafePOSPBO
mkdir out
javac -encoding UTF-8 -d out src/cafepos/*.java
java -cp out cafepos.PosApp
```

### Akun demo
| Peran | Username | Password |
|---|---|---|
| Kasir | `kasir` | `kasir123` |
| Manager | `manager` | `manager123` |

### Pintasan keyboard
`Ctrl+F` cari menu · `F9` bayar · `Delete` hapus item terpilih · `Esc` tutup dialog · `Enter` konfirmasi dialog

## Pengujian

Jalankan `test.bat` (Windows), atau:
```bash
cd CafePOSPBO
mkdir -p out out_test
javac -encoding UTF-8 -d out src/cafepos/*.java
javac -encoding UTF-8 -cp out -d out_test test/cafepos/SmokeTest.java
java -cp out:out_test cafepos.SmokeTest      # Windows: gunakan ; bukan :
```
Berisi **144 pengecekan** logika (harga, stok, pembayaran, penyimpanan menu, parsing laporan, filter tanggal,
edit menu, login) tanpa framework tambahan. Tes memakai folder sementara sehingga tidak menyentuh data asli.

## Struktur Proyek

```
FinalProject-PBO-CafePOS/
├── README.md
├── docs/screenshots/            # tangkapan layar aplikasi
└── CafePOSPBO/
    ├── CafePOS.jar              # file aplikasi siap jalan
    ├── CafePOS.bat              # jalankan sekali klik (Windows)
    ├── compile.bat · run.bat · test.bat
    ├── CHANGELOG.md             # catatan perubahan per tahap
    ├── src/cafepos/             # source code (≈ 40 class)
    └── test/cafepos/            # SmokeTest.java
```

Pembagian tanggung jawab kode: model (`MenuItem` dan turunannya, `Order`, `OrderItem`), pembayaran (`Payable`,
`Cash`, `QRIS`, `Debit`), data & laporan (`MenuKatalog`, `RingkasanPenjualan`), keamanan (`User`, `PasswordUtil`,
`AuthService`), dan antarmuka (`PosApp`, `HeaderBar`, `PanelMenu`, `PanelCart`, `KartuMenu`, dialog-dialog, `Tema`).

## Keterbatasan & Pengembangan Lanjutan

- QRIS dan Debit masih **simulasi** (belum terhubung payment gateway).
- Penyimpanan berbasis **file**; untuk banyak kasir sekaligus perlu database (mis. SQLite/JDBC).
- Akun demo masih ada di source code; pengembangan lanjut: manajemen user dan penyimpanan akun di database.
- Belum ada diskon, pajak, refund/void, dan cetak ulang struk.

## 👥 Anggota Kelompok

| Nama                     | NIM        |
| ------------------------ | ---------- |
| _Habibi Ramadan_         | _L0125045_ |
| _Muhammad Naufal Albany_ | _L0125053_ |
| _Daffa Gathfan Chaidar_  | _L0125077_ |

---
*Final Project PBO — Semester Ganjil 2026/2027.*
