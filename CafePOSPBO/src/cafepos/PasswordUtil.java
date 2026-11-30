package cafepos;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;

/** Hash password dengan PBKDF2 + salt acak (password asli tidak disimpan di objek User). */
public final class PasswordUtil {
    private static final int ITERASI = 65_536;
    private static final int PANJANG_BIT = 256;
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordUtil() {
    }

    /** Membuat salt acak 16 byte. */
    public static byte[] buatSalt() {
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        return salt;
    }

    /** Menghitung hash PBKDF2-HMAC-SHA256 dari password + salt. */
    public static byte[] hash(String password, byte[] salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, ITERASI, PANJANG_BIT);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("Algoritma hash tidak tersedia.", ex);
        }
    }

    /** Perbandingan waktu-konstan agar tidak bocor lewat selisih waktu. */
    public static boolean cocok(String password, byte[] salt, byte[] hashTersimpan) {
        return MessageDigest.isEqual(hash(password, salt), hashTersimpan);
    }
}
