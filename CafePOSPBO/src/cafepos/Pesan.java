package cafepos;

import javax.swing.JOptionPane;
import java.awt.Component;

/** Helper dialog pesan standar supaya judul, ikon, dan tombol konsisten di seluruh aplikasi. */
public final class Pesan {
    private Pesan() {
    }

    /** Pesan informasi biasa. */
    public static void info(Component induk, String pesan) {
        JOptionPane.showMessageDialog(induk, pesan, "Info", JOptionPane.INFORMATION_MESSAGE);
    }

    /** Pesan peringatan (mis. stok habis, data gagal disimpan). */
    public static void peringatan(Component induk, String judul, String pesan) {
        JOptionPane.showMessageDialog(induk, pesan, judul, JOptionPane.WARNING_MESSAGE);
    }

    /** Pesan kesalahan. */
    public static void galat(Component induk, String judul, String pesan) {
        JOptionPane.showMessageDialog(induk, pesan, judul, JOptionPane.ERROR_MESSAGE);
    }

    /** Pertanyaan Ya/Tidak. @return true jika pengguna memilih "Ya" */
    public static boolean konfirmasi(Component induk, String judul, String pesan) {
        Object[] pilihan = {"Ya", "Tidak"};
        int hasil = JOptionPane.showOptionDialog(induk, pesan, judul,
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE, null, pilihan, pilihan[1]);
        return hasil == JOptionPane.YES_OPTION;
    }

    /** Meminta satu baris teks; null jika dibatalkan. */
    public static String input(Component induk, String judul, String pesan, String awal) {
        Object hasil = JOptionPane.showInputDialog(induk, pesan, judul,
                JOptionPane.QUESTION_MESSAGE, null, null, awal);
        return hasil == null ? null : hasil.toString();
    }
}
