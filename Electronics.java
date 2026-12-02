
public class Electronics extends Product {

    public Electronics(int id, String name, double price, int stock) {
        super(id, name, price, stock);
    }

    @Override
    public String getCategory() {
        return "Electronics";
    }
}
