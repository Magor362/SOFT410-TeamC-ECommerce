import java.io.PrintStream;

/** SMS channel: short message with the invoice total. */
public class SmsNotification implements NotificationChannel {

    @Override
    public String getName() { return "SMS"; }

    @Override
    public void send(Order order, String formattedTotal, PrintStream out) {
        out.println("Connecting to SMS Gateway...");
        out.println("Sending SMS to " + order.getCustomer().getPhone());
        out.println("Order " + order.getOrderId() + " confirmed. Total: $" + formattedTotal);
    }
}
