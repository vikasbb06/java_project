
public class Grocery extends Product {

    public Grocery(int id, String name, double price, int stock) {
        super(id, name, price, stock);
    }

    @Override
    public String getCategory() {
        return "Grocery";
    }
}

