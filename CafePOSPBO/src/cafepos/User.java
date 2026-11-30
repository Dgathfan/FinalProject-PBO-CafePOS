package cafepos;

/**
 * ABSTRACT CLASS untuk pengguna sistem (INHERITANCE: Kasir & Manager).
 * ENCAPSULATION: password tidak pernah disimpan atau diambil sebagai teks biasa,
 * hanya salt + hash; pengecekan lewat cocokkanPassword().
 */
public abstract class User {
    private final String username;
    private final String role;
    private final byte[] salt;
    private final byte[] hashPassword;

    protected User(String username, String password, String role) {
        this.username = username;
        this.role = role;
        this.salt = PasswordUtil.buatSalt();
        this.hashPassword = PasswordUtil.hash(password, salt);
    }

    public String getUsername() {
        return username;
    }

    public String getRole() {
        return role;
    }

    /** Membandingkan password yang diketik dengan hash tersimpan (waktu konstan). */
    public boolean cocokkanPassword(String input) {
        return input != null && PasswordUtil.cocok(input, salt, hashPassword);
    }

    /** POLYMORPHISM: hak akses ditentukan tiap child class. @return true jika boleh mengelola menu & laporan */
    public abstract boolean bisaKelolaMenu();
}
