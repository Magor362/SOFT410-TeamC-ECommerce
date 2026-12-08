import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;

/** Kieron's tasks: C1 (confirmation total) and P2 (notification channels as Strategy). */
class NotificationServiceTest {

    private final ByteArrayOutputStream buffer = new ByteArrayOutputStream();
    private final NotificationService service =
            new NotificationService(new DiscountManager(), new PrintStream(buffer, true));

    private String output() {
        return buffer.toString().replace("\r\n", "\n");
    }

    // ---------- C1: confirmation total must equal the invoice total ----------

    @Test
    @DisplayName("C1: EMAIL total equals the invoice total ($961.28), not raw subtotal * 1.10")
    void emailTotalMatchesInvoice() {
        Order order = TestData.sampleGoldOrder();
        service.sendOrderConfirmation(order, "EMAIL");

        String invoice = String.format(Locale.US, "%.2f",
                new DiscountManager().calculateInvoiceTotalWithTax(order));
        assertEquals("961.28", invoice);
        assertTrue(output().contains("Total Amount (incl. tax 10%): $961.28\n"));
        assertFalse(output().contains("1068"), "old buggy total must be gone");
    }

    @Test
    @DisplayName("C1: SMS total equals the invoice total")
    void smsTotalMatchesInvoice() {
        service.sendOrderConfirmation(TestData.sampleGoldOrder(), "SMS");
        assertTrue(output().endsWith("Order ORD-1001 confirmed. Total: $961.28\n"));
    }

    @Test
    @DisplayName("C1: total is always printed with exactly two decimals")
    void totalRoundedToCents() {
        // REGULAR, $10.00 -> no discount, +10% tax = 11.00 (would print 11.000000000000002 unrounded)
        Order order = TestData.order(1, CustomerTier.REGULAR, TestData.line("BOOKS", 1.0, 1));
        service.sendOrderConfirmation(order, "SMS");
        assertTrue(output().endsWith("Total: $11.00\n"), output());
    }

    @Test
    @DisplayName("C1: tier discount is applied (PLATINUM 20% off, then 10% tax)")
    void tierDiscountApplied() {
        Order order = TestData.order(1, CustomerTier.PLATINUM, TestData.line("BOOKS", 1.0, 10)); // $100
        service.sendOrderConfirmation(order, "SMS");
        assertTrue(output().endsWith("Total: $88.00\n"), output()); // 100 * 0.8 * 1.1
    }

    @Test
    @DisplayName("C1: bulk discount (more than 5 lines) is applied")
    void bulkDiscountApplied() {
        Order order = TestData.order(1, CustomerTier.REGULAR,
                TestData.line("BOOKS", 1.0, 1), TestData.line("BOOKS", 1.0, 1), TestData.line("BOOKS", 1.0, 1),
                TestData.line("BOOKS", 1.0, 1), TestData.line("BOOKS", 1.0, 1), TestData.line("BOOKS", 1.0, 5));
        // 10 x $10 = $100, REGULAR 0% + bulk 3% = $97.00, + tax = $106.70
        service.sendOrderConfirmation(order, "EMAIL");
        assertTrue(output().contains("$106.70\n"), output());
    }

    @Test
    @DisplayName("C1: empty order confirms a $0.00 total")
    void emptyOrderTotalIsZero() {
        service.sendOrderConfirmation(TestData.order(1, CustomerTier.GOLD), "SMS");
        assertTrue(output().endsWith("Total: $0.00\n"));
    }

    // ---------- P2: each channel is its own strategy ----------

    @Test
    void emailChannelFullMessage() {
        service.sendOrderConfirmation(TestData.sampleGoldOrder(), "EMAIL");
        assertEquals("Connecting to SMTP Server...\n"
                + "Sending EMAIL to jane@example.com\n"
                + "Dear Jane Doe, your order ORD-1001 is confirmed.\n"
                + "Total Amount (incl. tax 10%): $961.28\n", output());
    }

    @Test
    void pushChannelHasNoAmount() {
        service.sendOrderConfirmation(TestData.sampleGoldOrder(), "PUSH");
        assertEquals("Connecting to Push Notification Service...\n"
                + "Sending Push to Customer ID: C001\n"
                + "Order ORD-1001 update!\n", output());
    }

    @ParameterizedTest
    @ValueSource(strings = {"email", "Email", "EMAIL", "sms", "Push"})
    @DisplayName("P2: channel names are case-insensitive (same as original equalsIgnoreCase)")
    void channelNamesCaseInsensitive(String channel) {
        assertTrue(service.supportsChannel(channel));
        assertDoesNotThrow(() -> service.sendOrderConfirmation(TestData.sampleGoldOrder(), channel));
    }

    @ParameterizedTest
    @ValueSource(strings = {"FAX", "", "MAIL"})
    void unknownChannelRejected(String channel) {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> service.sendOrderConfirmation(TestData.sampleGoldOrder(), channel));
        assertEquals("Unsupported notification channel: " + channel, e.getMessage());
        assertEquals("", output(), "nothing is sent for an unknown channel");
    }

    @Test
    @DisplayName("Null channel is rejected with IllegalArgumentException (was NullPointerException)")
    void nullChannelRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> service.sendOrderConfirmation(TestData.sampleGoldOrder(), null));
    }

    @Test
    void nullOrderRejected() {
        assertThrows(IllegalArgumentException.class, () -> service.sendOrderConfirmation(null, "EMAIL"));
    }

    @Test
    void constructorRejectsNulls() {
        assertThrows(IllegalArgumentException.class, () -> new NotificationService(null, System.out));
        assertThrows(IllegalArgumentException.class, () -> new NotificationService(new DiscountManager(), null));
    }

    @Test
    @DisplayName("P2 Open/Closed: a new channel is added without changing NotificationService")
    void newChannelCanBeRegistered() {
        service.registerChannel(new NotificationChannel() {
            @Override public String getName() { return "Slack"; }
            @Override public void send(Order order, String total, PrintStream out) {
                out.println("Slack: " + order.getOrderId() + " $" + total);
            }
        });
        assertTrue(service.supportsChannel("SLACK"));
        service.sendOrderConfirmation(TestData.sampleGoldOrder(), "slack");
        assertEquals("Slack: ORD-1001 $961.28\n", output());
    }

    @Test
    void registeringSameNameReplacesChannel() {
        service.registerChannel(new NotificationChannel() {
            @Override public String getName() { return "sms"; }
            @Override public void send(Order order, String total, PrintStream out) { out.println("new SMS"); }
        });
        service.sendOrderConfirmation(TestData.sampleGoldOrder(), "SMS");
        assertEquals("new SMS\n", output());
    }

    @Test
    void registerRejectsNullChannelOrName() {
        assertThrows(IllegalArgumentException.class, () -> service.registerChannel(null));
        assertThrows(IllegalArgumentException.class, () -> service.registerChannel(new NotificationChannel() {
            @Override public String getName() { return null; }
            @Override public void send(Order o, String t, PrintStream out) { }
        }));
    }

    @Test
    void supportsChannelFalseForNull() {
        assertFalse(service.supportsChannel(null));
    }

    @Test
    @DisplayName("Each strategy reports its own channel name")
    void strategyNames() {
        assertAll(
                () -> assertEquals("EMAIL", new EmailNotification().getName()),
                () -> assertEquals("SMS", new SmsNotification().getName()),
                () -> assertEquals("PUSH", new PushNotification().getName()));
    }

    @Test
    @DisplayName("Default constructor writes to System.out")
    void defaultConstructorUsesSystemOut() {
        PrintStream original = System.out;
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        System.setOut(new PrintStream(captured, true));
        try {
            new NotificationService().sendOrderConfirmation(TestData.sampleGoldOrder(), "SMS");
        } finally {
            System.setOut(original);
        }
        assertTrue(captured.toString().contains("$961.28"));
    }

    @Test
    void taxRatePercentForMessages() {
        assertEquals(10, TaxCalculator.getTaxRatePercent());
    }
}
