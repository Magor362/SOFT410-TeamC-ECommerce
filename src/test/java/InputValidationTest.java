import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

/** Task 1 - C2 input validation (corrective: invalid input now throws). */
class InputValidationTest {

    private final Item book = new Item("B1", "Book", 10.0, 1.0, "BOOKS");

    // --- invalid input is rejected ---

    @Test
    @DisplayName("TC8: quantity -3 is rejected")
    void negativeQuantityRejected() {
        var e = assertThrows(IllegalArgumentException.class, () -> new OrderItem(book, -3));
        assertEquals("Quantity must be positive: -3", e.getMessage());
    }

    @Test
    void zeroQuantityRejected() {
        assertThrows(IllegalArgumentException.class, () -> new OrderItem(book, 0));
    }

    @Test
    void nullItemRejected() {
        assertThrows(IllegalArgumentException.class, () -> new OrderItem(null, 1));
    }

    @Test
    void negativePriceRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Item("X", "X", -1.0, 1.0, "BOOKS"));
    }

    @Test
    void negativeWeightRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Item("X", "X", 1.0, -0.5, "BOOKS"));
    }

    @ParameterizedTest(name = "TC8: zone {0} is rejected")
    @ValueSource(ints = {0, -1, 4})
    void invalidZoneRejected(int zone) {
        var e = assertThrows(IllegalArgumentException.class, () -> new Order("O1", TestData.customer("GOLD"), zone));
        assertEquals("Shipping zone must be 1, 2 or 3: " + zone, e.getMessage());
    }

    @Test
    @DisplayName("TC7: null tier throws IllegalArgumentException, not NullPointerException")
    void nullTierRejected() {
        Order order = TestData.order(1, null, TestData.line("BOOKS", 1.0, 1));
        assertThrows(IllegalArgumentException.class, () -> new DiscountManager().applyTierDiscount(order));
    }

    @ParameterizedTest(name = "unknown tier \"{0}\" is rejected")
    @ValueSource(strings = {"DIAMOND", "gold"})
    void unknownTierRejected(String tier) {
        Order order = TestData.order(1, tier, TestData.line("BOOKS", 1.0, 1));
        assertThrows(IllegalArgumentException.class, () -> new DiscountManager().applyTierDiscount(order));
    }

    // --- valid input still works exactly as before ---

    @Test
    void quantityOneAccepted() {
        assertDoesNotThrow(() -> new OrderItem(book, 1));
    }

    @Test
    void zeroPriceAndWeightAccepted() {
        assertDoesNotThrow(() -> new Item("F", "Free", 0.0, 0.0, "BOOKS"));
    }

    @ParameterizedTest(name = "zone {0} is accepted")
    @ValueSource(ints = {1, 2, 3})
    void validZonesAccepted(int zone) {
        assertDoesNotThrow(() -> new Order("O1", TestData.customer("GOLD"), zone));
    }

    @Test
    @DisplayName("TC5: sample GOLD invoice total is still $961.28")
    void sampleInvoiceUnchanged() {
        assertEquals(961.28, new DiscountManager().calculateInvoiceTotalWithTax(TestData.sampleGoldOrder()), 0.005);
    }
}
