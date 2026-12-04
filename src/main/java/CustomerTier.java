public enum CustomerTier {
    REGULAR {
        @Override
        public double discountRateFor(double subtotal) {
            return subtotal > 500 ? 0.02 : 0.0;
        }
    },
    SILVER {
        @Override
        public double discountRateFor(double subtotal) {
            return 0.05 + (subtotal > 500 ? 0.02 : 0.0);
        }
    },
    GOLD {
        @Override
        public double discountRateFor(double subtotal) {
            return 0.10 + (subtotal > 1000 ? 0.05 : 0.0);
        }
    },
    PLATINUM {
        @Override
        public double discountRateFor(double subtotal) {
            return 0.20;
        }
    };

    public abstract double discountRateFor(double subtotal);

    public static CustomerTier from(String value) {
        if (value != null) {
            for (CustomerTier tier : values()) {
                if (tier.name().equals(value)) {
                    return tier;
                }
            }
        }
        throw new IllegalArgumentException("Unknown customer tier: " + value);
    }
}
