
import java.util.ArrayList;
import java.util.Map;

public class Mall {

    private ArrayList<Product> products;

    public Mall() {

        products = new ArrayList<>();

        // Initialize Grocery Products
        products.add(new Grocery(1, "Rice", 60, 50));
        products.add(new Grocery(2, "Sugar", 45, 40));
        products.add(new Grocery(3, "Oil", 150, 30));

        // Initialize Electronics
        products.add(new Electronics(4, "Headphones", 1200, 15));
        products.add(new Electronics(5, "Keyboard", 800, 20));
    }

    // Return all products
    public ArrayList<Product> getProducts() {
        return products;
    }

    // Search Product
    public Product findProduct(int id) {

        for (Product p : products) {
            if (p.getId() == id) {
                return p;
            }
        }

        return null;
    }

    // Add a new product
    public void addProduct(int id, String name, double price, int stock, String category) {

        if (id <= 0 || name == null || name.trim().isEmpty()
                || price <= 0 || stock < 0) {
            throw new IllegalArgumentException("Please enter valid product details!");
        }

        if (findProduct(id) != null) {
            throw new IllegalArgumentException("Product ID already exists!");
        }

        if (category == null) {
            throw new IllegalArgumentException("Please select a product category!");
        }

        String selectedCategory = category.trim();

        if (selectedCategory.equalsIgnoreCase("Grocery")) {
            products.add(new Grocery(id, name.trim(), price, stock));
        } else if (selectedCategory.equalsIgnoreCase("Electronics")) {
            products.add(new Electronics(id, name.trim(), price, stock));
        } else {
            throw new IllegalArgumentException("Invalid product category!");
        }
    }

    // Import Stock
    public void importStock(int id, int quantity) {

        Product p = findProduct(id);

        if (p == null || quantity <= 0) {
            throw new IllegalArgumentException(
                "Invalid product or quantity!"
            );
        }

        p.addStock(quantity);
    }

    // Update Stock
    public void updateStock(int id, int quantity) {

        Product p = findProduct(id);

        if (p == null || quantity < 0) {
            throw new IllegalArgumentException(
                "Invalid product or stock quantity!"
            );
        }

        p.updateStock(quantity);
    }

    // Generate Bill
    public Bill generateBill(Map<Integer, Integer> quantities) {

        ArrayList<CartItem> cart = new ArrayList<>();

        // First validate all products and quantities
        for (Map.Entry<Integer, Integer> entry : quantities.entrySet()) {

            Product p = findProduct(entry.getKey());
            int quantity = entry.getValue();

            if (p == null || quantity < 0) {
                throw new IllegalArgumentException(
                    "Invalid product or quantity!"
                );
            }

            if (quantity > p.getStock()) {
                throw new IllegalArgumentException(
                    "Insufficient stock for " + p.getName()
                );
            }

            if (quantity > 0) {
                cart.add(new CartItem(p, quantity));
            }
        }

        // Reduce stock after successful validation
        for (CartItem item : cart) {
            item.getProduct().reduceStock(item.getQuantity());
        }

        return new Bill(cart);
    }
}

