import java.io.PrintStream;

/** PUSH channel: status update only, no amount (same as the original behaviour). */
public class PushNotification implements NotificationChannel {

    @Override
    public String getName() { return "PUSH"; }

    @Override
    public void send(Order order, String formattedTotal, PrintStream out) {
        out.println("Connecting to Push Notification Service...");
        out.println("Sending Push to Customer ID: " + order.getCustomer().getCustomerId());
        out.println("Order " + order.getOrderId() + " update!");
    }
}
