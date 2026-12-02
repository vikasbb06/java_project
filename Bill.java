
import java.util.ArrayList;

class CartItem {

    private Product product;
    private int quantity;

    public CartItem(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getAmount() {
        return product.getPrice() * quantity;
    }
}

public class Bill {

    private ArrayList<CartItem> items;
    private double total;
    private double discount;
    private double finalAmount;

    public Bill(ArrayList<CartItem> items) {

        this.items = items;
        total = 0;

        for (CartItem item : items) {
            total += item.getAmount();
        }

        if (total >= 5000) {
            discount = total * 0.10;
        } else {
            discount = 0;
        }

        finalAmount = total - discount;
    }

    public ArrayList<CartItem> getItems() {
        return items;
    }

    public double getTotal() {
        return total;
    }

    public double getDiscount() {
        return discount;
    }

    public double getFinalAmount() {
        return finalAmount;
    }
}

