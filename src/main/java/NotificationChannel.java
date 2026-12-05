import java.io.PrintStream;

/**
 * Strategy for one way of sending an order confirmation (P2).
 * A new channel is a new class that implements this interface;
 * NotificationService does not change (Open/Closed Principle).
 */
public interface NotificationChannel {

    /** Channel key used by callers, e.g. "EMAIL". Matched case-insensitively. */
    String getName();

    /**
     * Sends the confirmation.
     *
     * @param order          the confirmed order
     * @param formattedTotal invoice total incl. tax, already formatted, e.g. "961.28"
     * @param out            where the message is written
     */
    void send(Order order, String formattedTotal, PrintStream out);
}
