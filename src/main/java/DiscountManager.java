public class DiscountManager {

    /** Changed Part */

    private enum Tier {
        REGULAR {
            @Override
            double discountRate(double subtotal) {
                return subtotal > 500 ? 0.02 : 0.0;
            }
        },
        SILVER {
            @Override
            double discountRate(double subtotal) {
                return 0.05 + (subtotal > 500 ? 0.02 : 0.0);
            }
        },
        GOLD {
            @Override
            double discountRate(double subtotal) {
                return 0.10 + (subtotal > 1000 ? 0.05 : 0.0);
            }
        },
        PLATINUM {
            @Override
            double discountRate(double subtotal) {
                return 0.20;
            }
        },
        UNKNOWN {
            @Override
            double discountRate(double subtotal) {
                return 0.0;
            }
        };

        abstract double discountRate(double subtotal);

        static Tier from(String value) {
            for (Tier tier : values()) {
                if (tier.name().equals(value)) {
                    return tier;
                }
            }
            return UNKNOWN;
        }
    }

    /** End of Changed Part */

    public double applyTierDiscount(Order order) {
        double subtotal = order.calculateRawSubtotal();
        double discountRate = Tier.from(order.getCustomerTier()).discountRate(subtotal);

        if (order.getItems().size() > 5) {
            discountRate += 0.03; // Bulk item discount rate
        }

        return subtotal * (1.0 - discountRate);
    }

    public double calculateInvoiceTotalWithTax(Order order) {
        double discountedSubtotal = applyTierDiscount(order);
        double taxAmount = discountedSubtotal * 0.10;
        return discountedSubtotal + taxAmount;
    }
}