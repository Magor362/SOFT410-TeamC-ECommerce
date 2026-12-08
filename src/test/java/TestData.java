/** Shared sample data for the tests (same order as slide 7 / Main.java in the team repo). */
final class TestData {
    private TestData() { }

    static Customer customer(CustomerTier tier) {
        return new Customer("C001", "Jane Doe", "jane@example.com", "555-0100",
                "123 Main St", "Erie", "PA", "16501", "USA", tier);
    }

    /** GOLD customer, 3 items, $970.99 subtotal, 4.5 kg, one FRAGILE line, zone 1. */
    static Order sampleGoldOrder() {
        Order o = new Order("ORD-1001", customer(CustomerTier.GOLD), 1);
        o.addItem(new OrderItem(new Item("I-1", "Laptop", 899.99, 2.0, "ELECTRONICS"), 1));
        o.addItem(new OrderItem(new Item("I-2", "Novel", 15.50, 0.5, "BOOKS"), 2));
        o.addItem(new OrderItem(new Item("I-3", "Vase", 40.00, 1.5, "FRAGILE"), 1));
        return o;
    }

    static OrderItem line(String category, double weightKg, int quantity) {
        return new OrderItem(new Item("X", "X", 10.0, weightKg, category), quantity);
    }

    static Order order(int zone, CustomerTier tier, OrderItem... items) {
        Order o = new Order("O1", customer(tier), zone);
        for (OrderItem i : items) o.addItem(i);
        return o;
    }
}
