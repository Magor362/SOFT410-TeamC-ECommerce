import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TaxCalculatorTest {
    @Test
    void calculatesTenPercentTax() {
        assertEquals(10.0, TaxCalculator.calculateTax(100.0), 0.0001);
    }

    @Test
    void orderTaxUsesTheCentralCalculator() {
        Order order = TestData.order(1, CustomerTier.REGULAR,
                new OrderItem(new Item("I1", "Item", 100.0, 1.0, "BOOKS"), 1));
        assertEquals(10.0, order.calculateTax(), 0.0001);
    }

    @Test
    void invoiceTaxUsesTheDiscountedSubtotal() {
        Order order = TestData.order(1, CustomerTier.GOLD,
                new OrderItem(new Item("I1", "Item", 1200.0, 1.0, "BOOKS"), 1));
        assertEquals(1122.0, new DiscountManager().calculateInvoiceTotalWithTax(order), 0.0001);
    }
}
