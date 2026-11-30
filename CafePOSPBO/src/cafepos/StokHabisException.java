package cafepos;

/** CUSTOM EXCEPTION: dilempar saat stok menu tidak mencukupi. */
public class StokHabisException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public StokHabisException(String message) {
        super(message);
    }
}
