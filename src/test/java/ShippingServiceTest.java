import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

/** Shipping cost (unchanged behaviour) + Task 3 isFragile(). */
class ShippingServiceTest {

    private final ShippingService shipping = new ShippingService();

    @ParameterizedTest(name = "TC4: zone {0}, {1} kg -> ${2}")
    @CsvSource({
            "1, 5.0,  5.00",
            "1, 5.01, 12.00",
            "2, 5.0,  10.00",
            "2, 5.01, 25.00",
            "3, 1.0,  51.50"
    })
    void zoneAndWeightPricing(int zone, double weightKg, double expected) {
        Order order = TestData.order(zone, CustomerTier.REGULAR, TestData.line("BOOKS", weightKg, 1));
        assertEquals(expected, shipping.calculateShippingCost(order), 0.005);
    }

    @Test
    @DisplayName("Sample GOLD order ships for $10.00")
    void sampleOrderCost() {
        assertEquals(10.00, shipping.calculateShippingCost(TestData.sampleGoldOrder()), 0.005);
    }

    @Test
    void fragileLineAddsFiveDollars() {
        Order order = TestData.order(1, CustomerTier.REGULAR, TestData.line("FRAGILE", 1.5, 1));
        assertEquals(10.00, shipping.calculateShippingCost(order), 0.005);
    }

    @Test
    void lowercaseFragileStillCounts() {
        Order order = TestData.order(1, CustomerTier.REGULAR, TestData.line("fragile", 1.5, 1));
        assertEquals(10.00, shipping.calculateShippingCost(order), 0.005);
    }

    @Test
    void twoFragileLinesAddTenDollars() {
        Order order = TestData.order(2, CustomerTier.REGULAR,
                TestData.line("FRAGILE", 1.5, 1), TestData.line("FRAGILE", 1.5, 1));
        assertEquals(20.00, shipping.calculateShippingCost(order), 0.005);
    }

    @Test
    @DisplayName("Fragile fee is per LINE, not per unit (current rule, to confirm with team)")
    void fragileFeePerLine() {
        Order order = TestData.order(1, CustomerTier.REGULAR, TestData.line("FRAGILE", 1.5, 3));
        assertEquals(10.00, shipping.calculateShippingCost(order), 0.005);
    }

    // --- isFragile() (Hide Delegate, replaces getItem().getCategory() chain) ---

    @Test
    void itemIsFragileIgnoresCase() {
        assertTrue(new Item("V", "Vase", 1, 1, "FRAGILE").isFragile());
        assertTrue(new Item("V", "Vase", 1, 1, "fragile").isFragile());
    }

    @Test
    void nonFragileItem() {
        assertFalse(new Item("B", "Book", 1, 1, "BOOKS").isFragile());
    }

    @Test
    @DisplayName("Null category is not fragile (no NullPointerException)")
    void nullCategoryNotFragile() {
        assertFalse(new Item("N", "None", 1, 1, null).isFragile());
    }

    @Test
    void orderItemAsksItsItem() {
        assertTrue(TestData.line("FRAGILE", 1.0, 2).isFragile());
        assertFalse(TestData.line("BOOKS", 1.0, 2).isFragile());
    }
}
