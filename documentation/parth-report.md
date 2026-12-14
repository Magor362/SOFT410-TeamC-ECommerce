# C2 – Input validation (corrective)
## Reason
- the domain classes accepted any value: quantity 0 or -3, negative price/weight, shipping zone 7, null item, null tier
- invalid data failed late or silently (null tier -> NullPointerException in the switch, unknown tier -> 0% discount, bad zone -> wrong shipping cost)
- Code smell: missing guard clauses / Primitive Obsession (raw ints and strings with no rules)

## Execution
- OrderItem rejects a null item and quantity <= 0
- Item rejects a negative price or weight (0 is still allowed)
- Order rejects shipping zones outside 1-3
- DiscountManager rejected a null or unknown tier; after P1 this check now lives in Customer (null tier) and CustomerTier.from() (unknown tier)
- every check throws IllegalArgumentException with a message that names the bad value (fail fast at the constructor)

# Customer encapsulation + Address (perfective)
## Reason
- Customer had 12 public mutable fields; ShippingService, NotificationService and Order read them directly
- Code smells: Data Class, Inappropriate Intimacy, Long Parameter List (10-argument constructor), Data Clumps (5 address fields always used together), Feature Envy (ShippingService formatted the address)

## Execution
- Customer fields are now private final with getters (no setters)
- new Address record (Introduce Parameter Object / Extract Class): line1, city, state, zipCode, country
- address formatting moved into Address.formatForLabel() (Move Method)
- new constructor takes an Address; the old 10-argument constructor is kept as an overload, so Main and existing callers still compile
- ShippingService, NotificationService and Order use the getters instead of fields

# Dead code + isFragile() (perfective)
## Reason
- Customer.loyaltyPoints and memberSince were set but never read
- Order.getCustomerName(), getCustomerEmail() and calculateTax() were never called
- ShippingService checked orderItem.getItem().getCategory().equalsIgnoreCase("FRAGILE")
- Code smells: Dead Code, Message Chains

## Execution
- removed the 5 unused members (and the unused java.time.LocalDate import)
- added Item.isFragile() (case-insensitive, null category = not fragile) and OrderItem.isFragile() (Hide Delegate)
- ShippingService now calls orderItem.isFragile()

# Impact analysis
- changed: Customer, Item, OrderItem, Order, DiscountManager, ShippingService, NotificationService
- new: Address
- not affected: Main (still uses the 10-argument constructor)
- no visible output change: shipping label, EMAIL/SMS/PUSH layout, invoice $961.28 and shipping $10.00 are identical before and after
- only behaviour change: invalid input now throws IllegalArgumentException instead of being accepted
- note: Order.calculateTax() was added back later by the tax-centralisation commit; it is unused and taxes the raw subtotal (same formula as C1), so it should be removed again or fixed

# Tests for validation, Customer and shipping
- new TestData helper: builds the sample GOLD customer/order so every test uses the same fixture
- new InputValidationTest: 17 test runs (TC7, TC8, zero/negative quantity, null item, negative price/weight, invalid and valid zones, unknown tier, boundary values accepted)
- new ShippingServiceTest: 14 test runs (zone/weight pricing, sample cost $10.00, fragile fee per line, case-insensitive fragile, null category, OrderItem delegates to Item)
- new CustomerEncapsulationTest: 10 tests (characterization tests: label character-for-character, EMAIL/SMS/PUSH output, getters, old vs new constructor, Address equality and formatting, no public fields)
- tests were updated by the team after P1 (CustomerTier) and C1 ($961.28)
- result: ./gradlew test -> BUILD SUCCESSFUL, 73/73 tests passing on main
