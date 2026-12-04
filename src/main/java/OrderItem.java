public class OrderItem {
    private Item item;
    private int quantity;

    public OrderItem(Item item, int quantity) {
        if (item == null) {
            throw new IllegalArgumentException("Item must not be null");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive: " + quantity);
        }
        this.item = item;
        this.quantity = quantity;
    }

    public Item getItem() { return item; }
    public int getQuantity() { return quantity; }

    public boolean isFragile() {
        return item.isFragile();
    }

    public double calculateLineTotal() {
        return item.getPrice() * quantity;
    }

    public double calculateLineWeight() {
        return item.getWeightKg() * quantity;
    }
}