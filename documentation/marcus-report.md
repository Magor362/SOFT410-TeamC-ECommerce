# P1 
## Reason
- better extendability
- ensure a typo in the Tier can be flagged by the IDE -> Maintainability

## Execution
- changed switch to use enums instead of strings
- moved logic into enum
- extract enum

# Tax centralization
## Reason
- To have an easily findable and modifiable way for the taxes
- to be able to apply them in future uses without doubling the businesss logic

## Execution
- extract class TaxCalculator

# Tests for Tiers and Taxes
- adaption of existing tests to use CustomerTier instead of strings
- new tests for TaxCalculator