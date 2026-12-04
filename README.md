# PayNest Merchant Order Desk and Unified Checkout

## About

This Java application was built for the PayNest Merchant Order Desk (Capstone 1) and extended with unified checkout for Card, EFT, and Wallet payments (Capstone 3).

Capstone 4 adds payment provider routing, fallback, and transaction risk classification.

The application allows a merchant to do the following.

- Create customers, products, and orders.
- Add products to orders and calculate order totals.
- Display order summaries.
- Validate customer, product, order, and payment information.
- Check out an order using Card, EFT, or Wallet.

## Technologies

- Java 21
- Maven with Surefire 3.5.4
- JUnit 5
- VS Code

## Project Structure

```text
src
├── main/java/com/paynestsystem
│   ├── app
│   ├── config
│   ├── domain
│   ├── payment
│   ├── presentation
│   ├── providers
│   ├── risk
│   ├── routing
│   ├── rules
│   └── service
└── test/java/com/paynestsystem
    ├── domain
    ├── payment
    ├── risk
    └── routing
```

### Main Classes

- `Customer` stores customer information.
- `Product` stores product information and price.
- `OrderItem` associates a product with a quantity and calculates the line total.
- `Order` manages order items, calculates the order total, and handles checkout.
- `OrderService` creates orders.
- `OrderSummaryPrinter` formats the order summary.
- `PayNestApplication` runs the checkout demo.

### Payment Classes

- `PaymentMethod` defines `boolean processPayment(double amount)` and `String getPaymentType()`.
- `CardPayment` validates card details and simulates a card payment.
- `EftPayment` simulates an EFT payment.
- `WalletPayment` checks the available balance and deducts the charge when funds are sufficient.
- `PaymentProcessor` calls the selected payment method, prints the result, and returns whether the payment succeeded.

## Payment Design

`Order.checkout(PaymentMethod)` calculates the order total as a `BigDecimal`. It converts the total to a `double` because the payment interface requires one. Before calling `PaymentProcessor`, checkout checks that converting the `double` back with `BigDecimal.valueOf(amount)` gives the same numeric value as the original total.

The processor calls the selected implementation through the `PaymentMethod` interface. This keeps checkout logic in one place while each payment class handles its own rules. Adding a payment method, such as `BuyNowPayLaterPayment`, requires implementing the interface and selecting that implementation in the application.

## Payment Validation

- Checkout requires a payment method and a finite amount greater than zero.
- If converting the order total to `double` and back changes its numeric value, checkout throws an `IllegalArgumentException` before calling the payment method.
- Card payment requires exactly 16 digits after removing spaces, an expiry of the current month or later, and a three-digit CVV.
- The `WalletPayment` constructor accepts a starting balance of zero or more and throws an `IllegalArgumentException` for a `null` or negative starting balance.
- Wallet payment stores the balance as a `BigDecimal` and converts the charge using `BigDecimal.valueOf(amount)`. If the charge exceeds the balance, checkout returns `false` and the wallet retains its full balance. If funds are sufficient, the wallet deducts the charge.
- Payments are simulated. Use dummy card details for testing and demonstration.

## Capstone 4 - Smart Routing and Transaction Risk

Capstone 4 adds a routing demo that selects a simulated payment provider and classifies each transaction by risk. Transaction amounts and thresholds use `BigDecimal`.

### Routing Decisions

The bank support and availability settings are for the simulation.

| Provider   | Supported banks     | Preferred amount in the demo | Amount-rule priority |
| ---------- | ------------------- | ---------------------------- | -------------------: |
| RandRoute  | Capitec and Nedbank | Below R1,000.00              |                    1 |
| ClearRoute | Capitec             | R1,000.00 and above          |                    2 |

1. Check whether any registered provider supports the transaction’s bank. If none does, return no provider, name the unsupported bank in the reason, and set `fallbackUsed` to `false`.
2. Evaluate amount rules from the lowest priority number to the highest. Rules with equal priority retain their registration order. Select the provider from the first matching rule whose provider supports the bank and is available.
3. If amount rules match but none of their providers qualifies, check the configured backup for the first matching rule. RandRoute and ClearRoute are each other’s backups in the demo. The decision records why fallback was attempted and whether an eligible backup was found.

### Risk Levels

| Transaction amount            | Risk level |
| ----------------------------- | ---------- |
| Below R5,000.00               | `LOW`      |
| R5,000.00 to below R10,000.00 | `MEDIUM`   |
| R10,000.00 and above          | `HIGH`     |

The risk evaluator uses the transaction amount. The routing demo prints the risk level and routing decision for each sample transaction.

### Example Decision Traces

| Transaction                                        | Selected provider | Reason                                                                    | Applied rules                                          | Fallback used |
| -------------------------------------------------- | ----------------- | ------------------------------------------------------------------------- | ------------------------------------------------------ | ------------- |
| R1,000.00 from FNB                                 | None              | Unsupported bank: FNB                                                     | `BankSupportRule`                                      | `false`       |
| R1,000.00 from Capitec with ClearRoute unavailable | RandRoute         | Provider ClearRoute is unavailable. Using Provider RandRoute as fallback. | `BankSupportRule`, `AmountRoutingRule`, `FallbackRule` | `true`        |

## Run the Project

Run either demo from the project root.

### Checkout Demo

```powershell
mvn clean compile exec:java "-Dexec.mainClass=com.paynestsystem.app.PayNestApplication"
```

The demo prints the summary for Order 101, pays the R12,700.00 total from a wallet with a R13,000.00 starting balance, and prints `Order 101 completed.` after payment succeeds.

### Routing Demo

```powershell
mvn compile
java -cp target/classes com.paynestsystem.routing.RoutingDemo
```

The demo shows a low-amount Capitec payment, an FNB payment that neither simulated provider supports, fallback during a ClearRoute outage, and a high-risk Nedbank payment. For each scenario, the demo prints the risk level, selected provider, reason, applied rules, and fallback status.

## Run the Tests

```powershell
mvn test
```

The tests cover successful checkout with Card, EFT, and Wallet, verify that checkout passes the calculated total to the payment method, and check payment failures and invalid inputs. The wallet decline test confirms that a R500 wallet refuses a R600 order and retains its R500 balance. The precision boundary test verifies that checkout accepts R9,007,199,254,740,992 and rejects the total after adding R1, before calling the payment method.

Nine routing tests cover provider selection, unsupported banks, fallback, rule priority, equal-priority ties, and the R20,000.00 boundary between ClearRoute and the test-only SummitRoute provider. The fallback tests include a case where both providers are unavailable.

Four risk tests check the amounts one cent below and exactly at the R5,000.00 and R10,000.00 thresholds.

```text
Tests run: 50, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

## Student

Chuma Baba Gqodi
