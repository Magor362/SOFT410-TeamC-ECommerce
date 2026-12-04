public class Item {
    private String itemCode;
    private String name;
    private double price;
    private double weightKg;
    private String category; // "ELECTRONICS", "BOOKS", "CLOTHING", "FRAGILE"

    public Item(String itemCode, String name, double price, double weightKg, String category) {
        if (price < 0) {
            throw new IllegalArgumentException("Price must not be negative: " + price);
        }
        if (weightKg < 0) {
            throw new IllegalArgumentException("Weight must not be negative: " + weightKg);
        }
        this.itemCode = itemCode;
        this.name = name;
        this.price = price;
        this.weightKg = weightKg;
        this.category = category;
    }

    public String getItemCode() { return itemCode; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public double getWeightKg() { return weightKg; }
    public String getCategory() { return category; }

    public boolean isFragile() {
        return "FRAGILE".equalsIgnoreCase(category);
    }
}
