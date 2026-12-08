public final class TaxCalculator {
    private static final double TAX_RATE = 0.10;

    private TaxCalculator() { }

    public static double calculateTax(double taxableAmount) {
        return taxableAmount * TAX_RATE;
    }

    /** Tax rate as a whole percentage (10) for messages, so the 10% is not hard-coded elsewhere. */
    public static long getTaxRatePercent() {
        return Math.round(TAX_RATE * 100);
    }
}
