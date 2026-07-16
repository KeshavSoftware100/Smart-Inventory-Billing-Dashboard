package application;

public class Product {
    private int id;
    private String name;
    private double price;
    private int stock;
    private int lowStockThreshold;
    private String category;

    public Product(int id, String name, double price, int stock, int lowStockThreshold, String category) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.stock = stock;
        this.lowStockThreshold = lowStockThreshold;
        this.category = category;
    }

    // Crucial getters matching the TableView factories
    public int getId() { return id; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public int getStock() { return stock; }
    public int getLowStockThreshold() { return lowStockThreshold; }
    public String getCategory() { return category; }

    public String getStatus() {
        return (this.stock <= this.lowStockThreshold) ? "LOW STOCK" : "In Stock";
    }
}