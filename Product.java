
public abstract class Product {

    private int id;
    private String name;
    private double price;
    private int stock;

    public Product(int id, String name, double price, int stock) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.stock = stock;
    }

    // Getter methods
    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public int getStock() {
        return stock;
    }

    // Stock management
    public void addStock(int quantity) {
        stock += quantity;
    }

    public void updateStock(int quantity) {
        stock = quantity;
    }

    public void reduceStock(int quantity) {
        stock -= quantity;
    }

    // Abstract method
    public abstract String getCategory();
}
