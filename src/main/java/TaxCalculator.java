public final class TaxCalculator {
    private static final double TAX_RATE = 0.10;

    public static double calculateTax(double taxableAmount) {
        return taxableAmount * TAX_RATE;
    }
}
