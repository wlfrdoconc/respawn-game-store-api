# Order Entity Design

## Relationships

```mermaid
erDiagram
    User ||--o{ Order : places
    Order ||--|{ OrderLineItem : contains
    Product ||--o{ OrderLineItem : references
```

- A user can place multiple orders.
- An order contains multiple order line items.
- A product can appear in multiple orders.
- Each order line item stores its quantity, sales price, and discount.

## Design Decisions

- JPA entities map to the existing MySQL tables.
- BigDecimal is used for monetary values.
- Shipping addresses are copied from the user profile at checkout.
- LocalDateTime stores the date and time of purchase.
- Sales prices are captured at checkout to preserve historical pricing.
- Order line items are populated by the order service.
- Shipping costs default to zero until shipping calculation is implemented.

## Verification

- Maven compilation: BUILD SUCCESS.
- Repository integration testing is tracked separately in Issue #32.