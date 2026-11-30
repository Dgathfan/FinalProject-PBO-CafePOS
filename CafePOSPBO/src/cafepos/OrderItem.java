package cafepos;

import java.io.Serializable;

/** COMPOSITION: satu baris pesanan = MenuItem + quantity. */
public class OrderItem implements Serializable {
    private static final long serialVersionUID = 1L;

    private final MenuItem item;
    private int qty;

    public OrderItem(MenuItem item, int qty) {
        if (item == null) {
            throw new IllegalArgumentException("Item tidak boleh null.");
        }
        if (qty <= 0) {
            throw new IllegalArgumentException("Quantity harus lebih dari 0.");
        }
        this.item = item;
        this.qty = qty;
    }

    public MenuItem getItem() {
        return item;
    }

    public int getQty() {
        return qty;
    }

    /** Menambah quantity baris ini sebanyak {@code delta} (harus > 0). */
    public void tambahQty(int delta) {
        if (delta <= 0) {
            throw new IllegalArgumentException("Delta harus lebih dari 0.");
        }
        this.qty += delta;
    }

    /** Mengurangi quantity sebanyak 1 (tidak turun di bawah 0). */
    public void kurangiQty() {
        if (qty > 0) {
            this.qty--;
        }
    }

    /** Subtotal baris = harga satuan (polimorfik) × quantity. */
    public long hitungSubtotal() {
        // POLYMORPHISM: memanggil hitungHarga() sesuai objek aslinya
        return item.hitungHarga() * qty;
    }

    @Override
    public String toString() {
        return qty + "x " + item.getNama() + " = " + FormatRupiah.format(hitungSubtotal());
    }
}
