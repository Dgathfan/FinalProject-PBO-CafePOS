package cafepos;

/** Child User: hanya bisa melayani transaksi. */
public class Kasir extends User {
    public Kasir(String username, String password) {
        super(username, password, "Kasir");
    }

    @Override
    public boolean bisaKelolaMenu() {
        return false;
    }
}
