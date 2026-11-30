package cafepos;

import javax.swing.BorderFactory;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Optional;

/**
 * Back office sederhana untuk Manager: tambah menu, edit menu (nama, harga, stok, opsi),
 * tambah stok, dan hapus menu. Form yang sama dipakai untuk tambah dan edit.
 */
@SuppressWarnings({"serial", "this-escape"})
public class MenuKatalogDialog extends DialogDasar {
    private static final long serialVersionUID = 1L;
    private static final String JUDUL_TAMBAH = " Menu baru ";

    private final transient MenuKatalog katalog;
    private final transient Runnable onChange;
    private final DefaultTableModel model;
    private final JTable tabel;

    private final JComboBox<String> cmbJenis = new JComboBox<>(
            new String[]{"Coffee", "Non-Coffee", "Pastry"});
    private final JTextField txtNama = new JTextField(16);
    private final JTextField txtHarga = new JTextField("15000", 10);
    private final JTextField txtStok = new JTextField("10", 6);
    private final JCheckBox chkTwoShot = new JCheckBox("Two-shot (+Rp 5.000)");
    private final JCheckBox chkCold = new JCheckBox("Cold");
    private final JCheckBox chkLarge = new JCheckBox("Large (+Rp 3.000)");
    private final JCheckBox chkHangat = new JCheckBox("Perlu dihangatkan");

    private final javax.swing.JLabel lblStok = Tema.label("Stok awal", Tema.FONT_TEBAL, Tema.TEKS);
    private final TitledBorder borderForm = BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(Tema.GARIS), JUDUL_TAMBAH);
    private final TombolTema btnSimpan = new TombolTema("Tambah Menu", TombolTema.Gaya.UTAMA);
    private final TombolTema btnBatalEdit = new TombolTema("Batal Edit", TombolTema.Gaya.SEKUNDER);
    private final JPanel formPanel = new JPanel(new GridBagLayout());

    /** ID menu yang sedang diedit; null berarti form berada dalam mode "tambah". */
    private String idDiedit;

    /**
     * @param katalog  katalog menu yang dikelola
     * @param onChange dipanggil setiap data menu berubah (simpan file + segarkan tampilan)
     */
    public MenuKatalogDialog(Frame owner, MenuKatalog katalog, Runnable onChange) {
        super(owner, "Kelola Menu — Back Office",
                "Tambah menu, edit (klik dua kali baris), tambah stok, atau hapus");
        this.katalog = katalog;
        this.onChange = onChange;

        model = new DefaultTableModel(new String[]{"ID", "Jenis", "Nama", "Harga Jual", "Stok"}, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabel = new JTable(model);
        Tema.gayaTabel(tabel, new int[]{3}, new int[]{4});
        int[] lebarKolom = {70, 100, 250, 110, 60};
        for (int i = 0; i < lebarKolom.length; i++) {
            tabel.getColumnModel().getColumn(i).setPreferredWidth(lebarKolom[i]);
        }
        tabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    mulaiEdit();
                }
            }
        });
        refreshTabel();
        JScrollPane gulir = new JScrollPane(tabel);
        gulir.setBorder(BorderFactory.createLineBorder(Tema.GARIS));
        gulir.getViewport().setBackground(Tema.PERMUKAAN);
        gulir.setPreferredSize(new Dimension(680, 220));

        JPanel badan = new JPanel(new BorderLayout(0, 14));
        badan.setOpaque(false);
        badan.add(gulir, BorderLayout.CENTER);
        badan.add(bangunForm(), BorderLayout.SOUTH);

        TombolTema btnTutup = new TombolTema("Tutup", TombolTema.Gaya.SEKUNDER);
        TombolTema btnEdit = new TombolTema("Edit Menu", TombolTema.Gaya.SEKUNDER);
        TombolTema btnStok = new TombolTema("Tambah Stok", TombolTema.Gaya.SEKUNDER);
        TombolTema btnHapus = new TombolTema("Hapus Menu", TombolTema.Gaya.BAHAYA);
        btnSimpan.addActionListener(e -> simpan());
        btnBatalEdit.addActionListener(e -> {
            keluarEdit();
            bersihkanStatus();
        });
        btnEdit.addActionListener(e -> mulaiEdit());
        btnStok.addActionListener(e -> tambahStok());
        btnHapus.addActionListener(e -> hapusMenu());
        btnTutup.addActionListener(e -> dispose());
        btnEdit.setToolTipText("Muat menu yang dipilih ke form untuk diubah (atau klik dua kali barisnya)");
        btnStok.setToolTipText("Tambah stok untuk menu yang dipilih di tabel");
        btnHapus.setToolTipText("Hapus menu yang dipilih di tabel");

        // Ukur dialog dengan kondisi terlebar (mode edit: "Batal Edit" tampil + teks "Simpan Perubahan")
        // supaya tombol tidak terpotong saat form berpindah ke mode edit, lalu kembalikan ke mode tambah.
        btnSimpan.setText("Simpan Perubahan");
        btnBatalEdit.setVisible(true);
        susun(badan, btnTutup, btnBatalEdit, btnEdit, btnStok, btnHapus, btnSimpan);
        btnSimpan.setText("Tambah Menu");
        btnBatalEdit.setVisible(false);
    }

    private JPanel bangunForm() {
        formPanel.setBackground(Tema.PERMUKAAN);
        formPanel.setBorder(BorderFactory.createCompoundBorder(borderForm, Tema.bantalan(8)));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 4, 4, 8);
        g.anchor = GridBagConstraints.WEST;

        baris(g, 0, Tema.label("Jenis", Tema.FONT_TEBAL, Tema.TEKS), cmbJenis,
                Tema.label("Nama", Tema.FONT_TEBAL, Tema.TEKS), txtNama);
        baris(g, 1, Tema.label("Harga dasar", Tema.FONT_TEBAL, Tema.TEKS), txtHarga, lblStok, txtStok);

        JPanel opsi = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        opsi.setOpaque(false);
        for (JCheckBox c : new JCheckBox[]{chkTwoShot, chkCold, chkLarge, chkHangat}) {
            c.setOpaque(false);
            opsi.add(c);
        }
        g.gridx = 0;
        g.gridy = 2;
        g.gridwidth = 4;
        formPanel.add(opsi, g);
        perbaruiOpsi();
        cmbJenis.addActionListener(e -> perbaruiOpsi());
        return formPanel;
    }

    private void baris(GridBagConstraints g, int y, JComponent label1, JComponent field1,
                       JComponent label2, JComponent field2) {
        g.gridwidth = 1;
        g.gridy = y;
        g.gridx = 0;
        formPanel.add(label1, g);
        g.gridx = 1;
        formPanel.add(field1, g);
        g.gridx = 2;
        formPanel.add(label2, g);
        g.gridx = 3;
        formPanel.add(field2, g);
    }

    private void perbaruiOpsi() {
        String jenis = (String) cmbJenis.getSelectedItem();
        chkTwoShot.setEnabled("Coffee".equals(jenis));
        chkCold.setEnabled("Coffee".equals(jenis));
        chkLarge.setEnabled("Non-Coffee".equals(jenis));
        chkHangat.setEnabled("Pastry".equals(jenis));
    }

    private void refreshTabel() {
        model.setRowCount(0);
        for (MenuItem menu : katalog.getDaftarMenu()) {
            model.addRow(new Object[]{
                    menu.getId(), menu.getJenis(), menu.getNama(),
                    FormatRupiah.format(menu.hitungHarga()), menu.getStok()
            });
        }
    }

    // ---------- mode tambah / edit ----------
    /** Memuat menu terpilih ke form dan mengubah form ke mode edit (kategori dikunci). */
    private void mulaiEdit() {
        String id = idTerpilih();
        if (id == null) {
            return;
        }
        Optional<MenuItem> ditemukan = katalog.cariById(id);
        if (ditemukan.isEmpty()) {
            tampilkanGalat("Menu tidak ditemukan.");
            return;
        }
        MenuItem menu = ditemukan.get();
        idDiedit = id;
        cmbJenis.setSelectedItem(menu.getJenis());
        cmbJenis.setEnabled(false);
        txtNama.setText(menu.getNama());
        txtHarga.setText(String.valueOf(menu.getHargaDasar()));
        txtStok.setText(String.valueOf(menu.getStok()));
        boolean[] opsi = menu.opsiBiner();
        String jenis = menu.getJenis();
        chkTwoShot.setSelected("Coffee".equals(jenis) && opsi[0]);
        chkCold.setSelected("Coffee".equals(jenis) && opsi[1]);
        chkLarge.setSelected("Non-Coffee".equals(jenis) && opsi[0]);
        chkHangat.setSelected("Pastry".equals(jenis) && opsi[0]);
        perbaruiOpsi();

        borderForm.setTitle(" Edit menu " + id + " ");
        lblStok.setText("Stok");
        btnSimpan.setText("Simpan Perubahan");
        btnBatalEdit.setVisible(true);
        formPanel.repaint();
        bersihkanStatus();
        txtNama.requestFocusInWindow();
        txtNama.selectAll();
    }

    /** Mengembalikan form ke mode "tambah menu baru" dengan isian bawaan. */
    private void keluarEdit() {
        idDiedit = null;
        cmbJenis.setEnabled(true);
        txtNama.setText("");
        txtHarga.setText("15000");
        txtStok.setText("10");
        for (JCheckBox c : new JCheckBox[]{chkTwoShot, chkCold, chkLarge, chkHangat}) {
            c.setSelected(false);
        }
        perbaruiOpsi();
        borderForm.setTitle(JUDUL_TAMBAH);
        lblStok.setText("Stok awal");
        btnSimpan.setText("Tambah Menu");
        btnBatalEdit.setVisible(false);
        formPanel.repaint();
    }

    private void simpan() {
        if (idDiedit == null) {
            tambahMenu();
        } else {
            simpanEdit();
        }
    }

    private void tambahMenu() {
        try {
            String jenis = (String) cmbJenis.getSelectedItem();
            String nama = txtNama.getText();
            long harga = FormatRupiah.parse(txtHarga.getText());
            int stok = Integer.parseInt(txtStok.getText().trim());

            MenuItem menuBaru = switch (jenis) {
                case "Coffee" -> new Coffee(nama, harga, stok, chkTwoShot.isSelected(), chkCold.isSelected());
                case "Non-Coffee" -> new NonCoffee(nama, harga, stok, chkLarge.isSelected());
                case "Pastry" -> new Pastry(nama, harga, stok, chkHangat.isSelected());
                default -> throw new IllegalArgumentException("Jenis tidak dikenal.");
            };

            katalog.tambahMenu(menuBaru);
            refreshTabel();
            onChange.run();
            tampilkanInfo("Menu \"" + menuBaru.getNama() + "\" berhasil ditambahkan.");
            txtNama.setText("");
            txtNama.requestFocusInWindow();
        } catch (NumberFormatException ex) {
            tampilkanGalat("Harga dan stok harus berupa angka bulat (contoh harga: 15000 atau 15.000).");
        } catch (IllegalArgumentException ex) {
            tampilkanGalat("Input tidak valid: " + ex.getMessage());
        }
    }

    private void simpanEdit() {
        try {
            String jenis = (String) cmbJenis.getSelectedItem();
            long harga = FormatRupiah.parse(txtHarga.getText());
            int stok = Integer.parseInt(txtStok.getText().trim());
            boolean opsi1 = switch (jenis) {
                case "Coffee" -> chkTwoShot.isSelected();
                case "Non-Coffee" -> chkLarge.isSelected();
                default -> chkHangat.isSelected();
            };
            boolean opsi2 = "Coffee".equals(jenis) && chkCold.isSelected();

            katalog.ubahMenu(idDiedit, txtNama.getText(), harga, stok, opsi1, opsi2);
            String nama = txtNama.getText().trim();
            refreshTabel();
            onChange.run();
            keluarEdit();
            tampilkanInfo("Perubahan menu \"" + nama + "\" disimpan.");
        } catch (NumberFormatException ex) {
            tampilkanGalat("Harga dan stok harus berupa angka bulat (contoh harga: 15000 atau 15.000).");
        } catch (IllegalArgumentException ex) {
            tampilkanGalat("Input tidak valid: " + ex.getMessage());
        }
    }

    // ---------- aksi tabel ----------
    private String idTerpilih() {
        int baris = tabel.getSelectedRow();
        if (baris < 0) {
            tampilkanGalat("Pilih dulu menu di tabel.");
            return null;
        }
        return (String) model.getValueAt(baris, 0);
    }

    private void tambahStok() {
        String id = idTerpilih();
        if (id == null) {
            return;
        }
        String input = Pesan.input(this, "Tambah Stok", "Tambah stok berapa?", "10");
        if (input == null) {
            return;
        }
        try {
            int jumlah = Integer.parseInt(input.trim());
            katalog.cariById(id).ifPresent(m -> m.tambahStok(jumlah));
            refreshTabel();
            onChange.run();
            tampilkanInfo("Stok berhasil ditambah " + jumlah + ".");
            if (id.equals(idDiedit)) {      // form edit sedang memuat menu ini: segarkan kolom stok
                katalog.cariById(id).ifPresent(m -> txtStok.setText(String.valueOf(m.getStok())));
            }
        } catch (NumberFormatException ex) {
            tampilkanGalat("Jumlah harus berupa angka bulat.");
        } catch (IllegalArgumentException ex) {
            tampilkanGalat(ex.getMessage());
        }
    }

    private void hapusMenu() {
        String id = idTerpilih();
        if (id == null) {
            return;
        }
        String nama = (String) model.getValueAt(tabel.getSelectedRow(), 2);
        if (!Pesan.konfirmasi(this, "Konfirmasi", "Hapus menu \"" + nama + "\"?")) {
            return;
        }
        katalog.hapusMenu(id);
        if (id.equals(idDiedit)) {
            keluarEdit();       // menu yang sedang diedit sudah tidak ada
        }
        refreshTabel();
        onChange.run();
        tampilkanInfo("Menu \"" + nama + "\" dihapus.");
    }
}
