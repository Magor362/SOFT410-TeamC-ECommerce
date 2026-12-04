public class Customer {
    private final String customerId;
    private final String name;
    private final String email;
    private final String phone;
    private final Address address;
    private final CustomerTier tier;

    public Customer(String customerId, String name, String email, String phone,
                    Address address, CustomerTier tier) {
        if (tier == null) {
            throw new IllegalArgumentException("Customer tier must not be null");
        }
        this.customerId = customerId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.tier = tier;
    }

    /** Original 10-argument constructor, kept so existing callers still compile. */
    public Customer(String customerId, String name, String email, String phone,
                    String addressLine1, String city, String state, String zipCode,
                    String country, CustomerTier tier) {
        this(customerId, name, email, phone,
                new Address(addressLine1, city, state, zipCode, country), tier);
    }

    public String getCustomerId() { return customerId; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public Address getAddress() { return address; }
    public CustomerTier getTier() { return tier; }
}
