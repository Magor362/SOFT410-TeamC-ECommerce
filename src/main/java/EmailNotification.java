import java.io.PrintStream;

/** EMAIL channel: shows the invoice total including tax. */
public class EmailNotification implements NotificationChannel {

    @Override
    public String getName() { return "EMAIL"; }

    @Override
    public void send(Order order, String formattedTotal, PrintStream out) {
        Customer c = order.getCustomer();
        out.println("Connecting to SMTP Server...");
        out.println("Sending EMAIL to " + c.getEmail());
        out.println("Dear " + c.getName() + ", your order " + order.getOrderId() + " is confirmed.");
        out.println("Total Amount (incl. tax " + TaxCalculator.getTaxRatePercent() + "%): $" + formattedTotal);
    }
}
