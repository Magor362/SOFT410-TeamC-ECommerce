# C1 – Confirmation total (corrective)
## Reason
- EMAIL/SMS confirmation showed $1068.0890000000002, but the invoice for the same order is $961.28
- NotificationService calculated its own total (raw subtotal * 1.10): it skipped the tier and bulk discounts and did not round
- Code smell: Duplicate Code (pricing rules copied into NotificationService)

## Execution
- NotificationService now gets the total from DiscountManager.calculateInvoiceTotalWithTax()
- total formatted to 2 decimals -> EMAIL and SMS now show $961.28, same as the invoice
- "10%" in the email text now comes from TaxCalculator.getTaxRatePercent() instead of being hard-coded

# P2 – Notification channels (perfective)
## Reason
- sendOrderConfirmation() was an if/else chain on the channel string ("EMAIL", "SMS", "PUSH")
- Code smell: Switch Statements
- Design violation: Open/Closed Principle (every new channel meant editing the same method)
- NotificationService both sent messages and calculated prices (Single Responsibility)

## Execution
- applied the Strategy pattern (Replace Conditional with Polymorphism)
- new interface NotificationChannel
- new classes EmailNotification, SmsNotification, PushNotification (one per channel)
- NotificationService keeps the channels in a map and picks one by name (still case-insensitive)
- registerChannel() lets a new channel be added without changing NotificationService
- DiscountManager and the output stream are passed into the constructor (testable); the no-argument constructor still works, so Main did not change
- null or unknown channel now throws IllegalArgumentException (null used to throw NullPointerException)

# Impact analysis
- changed: NotificationService, TaxCalculator (added getTaxRatePercent), Main (comment only)
- new: NotificationChannel, EmailNotification, SmsNotification, PushNotification
- not affected: Customer, Address, Item, OrderItem, Order, DiscountManager, CustomerTier, ShippingService
- only visible output change: the corrected total in EMAIL/SMS ($1068.09 -> $961.28); PUSH and the shipping label are unchanged

# Tests for notifications
- new NotificationServiceTest: 26 test runs (20 methods, 2 parameterized)
  - C1: EMAIL/SMS total equals the invoice, rounding to cents, tier discount, bulk discount, empty order ($0.00)
  - P2: exact output per channel, case-insensitive names, unknown/null channel rejected, null order rejected, registering a new channel, replacing a channel, default constructor uses System.out
- updated CustomerEncapsulationTest: expected EMAIL/SMS total changed to $961.28
- adapted TestData to use CustomerTier (was still String after P1, so the tests did not compile)
- result: ./gradlew test -> BUILD SUCCESSFUL, 73/73 tests passing

# T8 – Jenkins pipeline
## Reason
- build, run the tests and generate reports in a single pipeline

## Execution
- added Jenkinsfile: Checkout -> Build -> Test -> Coverage -> Package
- publishes JUnit test results, JaCoCo coverage, and both HTML reports (test report + coverage report)
- archives the jar and reports; works on Mac/Linux and Windows agents
- setup steps added to README.md
- added .gitignore (.gradle, build, .idea) and made gradlew executable
