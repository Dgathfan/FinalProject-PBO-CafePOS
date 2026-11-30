package cafepos;

/** CUSTOM EXCEPTION: dilempar saat uang pembayaran kurang. */
public class SaldoKurangException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public SaldoKurangException(String message) {
        super(message);
    }
}
