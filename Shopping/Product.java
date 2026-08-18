package Shopping;

public class Product {
    public String name;
    public String category;
    public int price;
    public int id;

    public Product left, right;
    public int height;

    public Product(int id, String category, String name, int price) {
        this.id = id;
        this.category = category;
        this.name = name;
        this.price = price;
        this.height = 1;
    }

    public void displayProduct() {
        System.out.printf("%-7d %-20s %-20s Rs. %-10d\n", id, category, name, price);
    }

    // --- GETTERS ---
    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getPrice() {
        return price;
    }

    public String getCategory() {
        return category;
    }
}