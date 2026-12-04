public class DiscountManager {

    public double applyTierDiscount(Order order) {
        double subtotal = order.calculateRawSubtotal();
        double discountRate = order.getCustomerTier().discountRateFor(subtotal);

        if (order.getItems().size() > 5) {
            discountRate += 0.03; // Bulk item discount rate
        }

        return subtotal * (1.0 - discountRate);
    }

    public double calculateInvoiceTotalWithTax(Order order) {
        double discountedSubtotal = applyTierDiscount(order);
        return discountedSubtotal + TaxCalculator.calculateTax(discountedSubtotal);
    }
}