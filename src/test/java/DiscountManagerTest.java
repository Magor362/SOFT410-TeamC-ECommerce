import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DiscountManagerTest {
    private final DiscountManager discountManager = new DiscountManager();

    @Test
    void appliesEachTierStrategy() {
        assertEquals(1176.0, discountedSubtotal(CustomerTier.REGULAR, 1200.0), 0.0001);
        assertEquals(1116.0, discountedSubtotal(CustomerTier.SILVER, 1200.0), 0.0001);
        assertEquals(1020.0, discountedSubtotal(CustomerTier.GOLD, 1200.0), 0.0001);
        assertEquals(960.0, discountedSubtotal(CustomerTier.PLATINUM, 1200.0), 0.0001);
    }

    @Test
    void preservesThresholdAndAppliesBulkDiscount() {
        assertEquals(475.0, discountedSubtotal(CustomerTier.SILVER, 500.0), 0.0001);
        assertEquals(570.0, discountedSubtotal(CustomerTier.REGULAR, 600.0, 6), 0.0001);
    }

    private double discountedSubtotal(CustomerTier tier, double subtotal) {
        return discountedSubtotal(tier, subtotal, 1);
    }

    private double discountedSubtotal(CustomerTier tier, double subtotal, int itemCount) {
        Customer customer = new Customer(
                "C1", "Test", "t@example.com", "555", "1 St", "Erie", "PA",
                "16501", "USA", tier);
        Order order = new Order("O1", customer, 1);
        double itemPrice = subtotal / itemCount;
        for (int i = 0; i < itemCount; i++) {
            order.addItem(new OrderItem(
                    new Item("I" + i, "Item", itemPrice, 1.0, "BOOKS"), 1));
        }
        return discountManager.applyTierDiscount(order);
    }
}
