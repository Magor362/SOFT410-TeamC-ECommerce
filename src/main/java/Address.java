/**
 * Value object for a postal address (Extract Class from Customer's 5 address fields).
 * A record is immutable and compares by value.
 */
public record Address(String line1, String city, String state, String zipCode, String country) {

    /** The address part of a shipping label; moved here from ShippingService (Feature Envy). */
    public String formatForLabel() {
        return "ADDRESS: " + line1 + "\n"
                + "LOCATION: " + city + ", " + state + " " + zipCode + "\n"
                + "COUNTRY: " + country + "\n";
    }
}
