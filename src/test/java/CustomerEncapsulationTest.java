import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.*;

/** Task 2 - Customer encapsulation + Address (refactoring: output must not change). */
class CustomerEncapsulationTest {

    // --- characterization: exact output recorded from the ORIGINAL code ---

    @Test
    @DisplayName("Shipping label is character-for-character unchanged")
    void shippingLabelUnchanged() {
        assertEquals("=== SHIPPING LABEL ===\n"
                        + "ORDER ID: ORD-1001\n"
                        + "RECIPIENT: Jane Doe\n"
                        + "ADDRESS: 123 Main St\n"
                        + "LOCATION: Erie, PA 16501\n"
                        + "COUNTRY: USA\n"
                        + "PHONE: 555-0100\n",
                new ShippingService().generateShippingLabel(TestData.sampleGoldOrder()));
    }

    @Test
    @DisplayName("EMAIL confirmation output unchanged (still shows bug C1 - Kieron's fix)")
    void emailOutputUnchanged() {
        assertEquals("Connecting to SMTP Server...\n"
                        + "Sending EMAIL to jane@example.com\n"
                        + "Dear Jane Doe, your order ORD-1001 is confirmed.\n"
                        + "Total Amount (incl. tax 10%): $1068.0890000000002\n",
                captureConfirmation("EMAIL"));
    }

    @Test
    void smsOutputUnchanged() {
        assertEquals("Connecting to SMS Gateway...\n"
                        + "Sending SMS to 555-0100\n"
                        + "Order ORD-1001 confirmed. Total: $1068.0890000000002\n",
                captureConfirmation("SMS"));
    }

    @Test
    void pushOutputUnchanged() {
        assertEquals("Connecting to Push Notification Service...\n"
                        + "Sending Push to Customer ID: C001\n"
                        + "Order ORD-1001 update!\n",
                captureConfirmation("PUSH"));
    }

    // --- new design ---

    @Test
    void customerGettersReturnConstructorValues() {
        Customer c = TestData.customer(CustomerTier.GOLD);
        assertAll(
                () -> assertEquals("C001", c.getCustomerId()),
                () -> assertEquals("Jane Doe", c.getName()),
                () -> assertEquals("jane@example.com", c.getEmail()),
                () -> assertEquals("555-0100", c.getPhone()),
                () -> assertEquals(CustomerTier.GOLD, c.getTier()));
    }

    @Test
    @DisplayName("Old 10-argument constructor builds the Address")
    void oldConstructorBuildsAddress() {
        assertEquals(new Address("123 Main St", "Erie", "PA", "16501", "USA"),
                TestData.customer(CustomerTier.GOLD).getAddress());
    }

    @Test
    @DisplayName("Address is a value object: equal by value")
    void addressEqualByValue() {
        Address a = new Address("123 Main St", "Erie", "PA", "16501", "USA");
        Address b = new Address("123 Main St", "Erie", "PA", "16501", "USA");
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void addressFormatsItsLabelLines() {
        assertEquals("ADDRESS: 123 Main St\nLOCATION: Erie, PA 16501\nCOUNTRY: USA\n",
                new Address("123 Main St", "Erie", "PA", "16501", "USA").formatForLabel());
    }

    @Test
    @DisplayName("New Address constructor gives the same label as the old constructor")
    void newConstructorSameLabel() {
        Customer viaAddress = new Customer("C001", "Jane Doe", "jane@example.com", "555-0100",
                new Address("123 Main St", "Erie", "PA", "16501", "USA"), CustomerTier.GOLD);
        Order a = new Order("ORD-1001", viaAddress, 1);
        Order b = new Order("ORD-1001", TestData.customer(CustomerTier.GOLD), 1);
        ShippingService shipping = new ShippingService();
        assertEquals(shipping.generateShippingLabel(b), shipping.generateShippingLabel(a));
    }

    @Test
    @DisplayName("Customer has no public fields")
    void noPublicFields() {
        assertEquals(0, Customer.class.getFields().length);
    }

    // --- helper ---
    private static String captureConfirmation(String channel) {
        PrintStream original = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buffer, true));
        try {
            new NotificationService().sendOrderConfirmation(TestData.sampleGoldOrder(), channel);
        } finally {
            System.setOut(original);
        }
        return buffer.toString().replace("\r\n", "\n");
    }
}
