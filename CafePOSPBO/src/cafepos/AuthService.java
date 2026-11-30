package cafepos;

import java.util.HashMap;
import java.util.Map;

/**
 * AUTHENTICATION sederhana: mengenali instance User yang login.
 * Akun demo dibuat saat program start; password-nya langsung di-hash di class User.
 * (Pengembangan lanjut: simpan akun di file/database, bukan di source code.)
 */
public final class AuthService {
    private static final Map<String, User> USERS = new HashMap<>();

    static {
        USERS.put("kasir", new Kasir("kasir", "kasir123"));
        USERS.put("manager", new Manager("manager", "manager123"));
    }

    private AuthService() {
    }

    /** @return objek User (Kasir/Manager) jika kredensial cocok, selain itu null */
    public static User login(String username, String password) {
        User user = USERS.get(username == null ? "" : username.trim());
        if (user != null && user.cocokkanPassword(password)) {
            return user;
        }
        return null;
    }
}
