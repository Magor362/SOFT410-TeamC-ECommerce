import java.io.PrintStream;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Sends order confirmations through a registered {@link NotificationChannel}.
 *
 * <p>C1 (corrective): the total now comes from
 * {@link DiscountManager#calculateInvoiceTotalWithTax(Order)}, so the message
 * matches the invoice (tier and bulk discounts applied) and is rounded to cents.
 * Before, it used {@code calculateRawSubtotal() * 1.10}, which skipped the
 * discount and printed values like $1068.0890000000002.
 *
 * <p>P2 (perfective): the if/else chain on the channel string (Switch Statements
 * smell) is replaced by the Strategy pattern - one class per channel, looked up
 * in a map.
 */
public class NotificationService {

    private final DiscountManager discountManager;
    private final PrintStream out;
    private final Map<String, NotificationChannel> channels = new LinkedHashMap<>();

    /** Default set-up: EMAIL, SMS and PUSH, writing to System.out. */
    public NotificationService() {
        this(new DiscountManager(), System.out);
    }

    public NotificationService(DiscountManager discountManager, PrintStream out) {
        if (discountManager == null || out == null) {
            throw new IllegalArgumentException("discountManager and out must not be null");
        }
        this.discountManager = discountManager;
        this.out = out;
        registerChannel(new EmailNotification());
        registerChannel(new SmsNotification());
        registerChannel(new PushNotification());
    }

    /** Adds a channel, or replaces the one with the same name. */
    public void registerChannel(NotificationChannel channel) {
        if (channel == null || channel.getName() == null) {
            throw new IllegalArgumentException("Channel and its name must not be null");
        }
        channels.put(key(channel.getName()), channel);
    }

    public boolean supportsChannel(String channel) {
        return channel != null && channels.containsKey(key(channel));
    }

    public void sendOrderConfirmation(Order order, String channel) {
        if (order == null) {
            throw new IllegalArgumentException("Order must not be null");
        }
        if (!supportsChannel(channel)) {
            throw new IllegalArgumentException("Unsupported notification channel: " + channel);
        }
        channels.get(key(channel)).send(order, formattedInvoiceTotal(order), out);
    }

    /** Invoice total incl. tax, rounded to cents, e.g. "961.28". */
    String formattedInvoiceTotal(Order order) {
        return String.format(Locale.US, "%.2f", discountManager.calculateInvoiceTotalWithTax(order));
    }

    private static String key(String channel) {
        return channel.toUpperCase(Locale.ROOT);
    }
}
