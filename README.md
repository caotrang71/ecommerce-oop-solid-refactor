ASSIGNMENT 01 - SOLID REFACTORING
=================================

Context: refactor a legacy e-commerce `OrderService` "God Class" into a small, testable, and extendable design that follows SOLID and Clean Architecture principles.


1. Legacy Problems (What Was Wrong)
-----------------------------------

From the description, the original `OrderService` did all of the following itself:

- validation of input and business rules
- pricing and discount calculation
- payment processing (credit card, etc.)
- stock / inventory management
- notifications (email, SMS)
- logging and analytics
- used `Object[]` instead of proper domain types

This leads to several concrete problems:

- **Single Responsibility Violation**  
  - One class knows about HTTP or UI level validation, domain validation, pricing rules, inventory rules, payment gateways, notification formats, and logging.  
  - A change in any of these reasons (new discount rule, new payment provider, new notification format) forces us to touch the same class.

- **Open / Closed Violation (Discounts, Payments, Notifications)**  
  - Discount logic is implemented with `if` / `else` based on category or conditions.  
  - Adding a new discount (for example, "Black Friday 20% off everything") means editing the `OrderService` itself.  
  - Payment logic for each method is hard-coded in the same method; a new payment method like "Crypto" again requires changing `OrderService`.  
  - The same is true for new notification channels or providers.

- **Interface Segregation Violation**  
  - Because everything is in one class, every caller depends on methods that it does not actually need.  
  - Tests and other services are forced to depend on a huge service instead of small focused interfaces.

- **Dependency Inversion Violation**  
  - High-level business logic depends directly on low-level implementations (e.g., concrete payment gateway SDKs, concrete email provider, logging framework).  
  - It is almost impossible to swap a payment provider, email provider, or notification channel without editing the business logic code.

- **Poor Domain Modeling (`Object[]`)**  
  - Using `Object[]` loses type safety and meaning.  
  - The same index might mean "quantity" in one context and "discount" in another.  
  - Errors become runtime only, instead of compile-time, and the code becomes very hard to read and maintain.


2. Refactoring Goals
--------------------

- **Isolate responsibilities** so that each class or component has exactly one reason to change.  
- **Make the system open for extension, closed for modification** by depending on abstractions (interfaces) and using the Strategy pattern where appropriate.  
- **Depend on abstractions, not concretions**, so that infrastructure details (e.g., which payment provider we use) can be swapped without touching the core order logic.  
- **Introduce small domain types** (`Order`, `OrderItem`, `Product`, `Customer`, etc.) instead of using `Object[]`.  
- **Follow a Clean Architecture style**: entities (domain), use cases (application services), and infrastructure (adapters).


3. New High-Level Design
------------------------

The refactored design separates concerns into several packages and interfaces:

- **Domain layer (pure business model)**  
  - `Product`, `Order`, `OrderItem`, `Customer`, `Money`, `PaymentMethod` enum.  
  - No knowledge about databases, email providers, or frameworks.

- **Application (use case) layer**  
  - `CreateOrderService` (or `OrderApplicationService`): orchestrates the order creation flow.  
  - It coordinates the following abstractions:
    - `OrderValidator`
    - `PricingService` (uses `DiscountPolicy`)
    - `PaymentProcessor`
    - `StockService`
    - `NotificationService`
    - `OrderRepository`
  - The use case receives an input DTO, performs the order process, and returns an output DTO or domain object.

- **Interfaces (ports) and implementations (adapters)**  
  - Ports (in application layer):
    - `DiscountPolicy` (strategy for discounts)
    - `PaymentProcessor` (strategy for a payment method: Credit Card, Paypal, Crypto, etc.)
    - `NotificationChannel` / `NotificationService`
    - `StockService`
    - `OrderRepository`, `ProductRepository`
  - Adapters (in infrastructure layer):
    - `DefaultDiscountPolicy`, `BlackFridayDiscountPolicy`, etc.  
    - `CreditCardPaymentProcessor`, `PaypalPaymentProcessor`, `CryptoPaymentProcessor`, etc.  
    - `EmailNotificationService`, `SmsNotificationService`, `CompositeNotificationService` (to send multiple notifications).  
    - `InMemoryOrderRepository` or database-backed implementation.

The `CreateOrderService` only talks to these interfaces, not to concrete SDKs or frameworks.


4. How This Addresses Each Problem (SOLID)
------------------------------------------

- **Single Responsibility Principle (SRP)**  
  - Each component now has one clear responsibility:
    - `OrderValidator` -> validation rules only.  
    - `PricingService` / `DiscountPolicy` -> pricing and discount calculation only.  
    - `PaymentProcessor` implementations -> interaction with external payment systems only.  
    - `StockService` -> stock reservation and deduction only.  
    - `NotificationService` / `NotificationChannel` -> sending messages only.  
    - `OrderRepository` -> persisting and loading orders only.  
  - `CreateOrderService` is now an orchestrator that coordinates these components; it no longer does the real work of each sub-concern.

- **Open / Closed Principle (OCP)**  
  - Discounts: we can add a new class, for example `BlackFridayDiscountPolicy`, that implements `DiscountPolicy`. The only change required is to wire that implementation into the system (e.g., via configuration or the composition root), not to modify `CreateOrderService`.  
  - Payments: to support a new payment method like Crypto, we create `CryptoPaymentProcessor` implementing `PaymentProcessor`. Again, the orchestration code is unchanged.  
  - Notifications: adding a new notification channel (e.g., push notification) means creating a new implementation of `NotificationChannel` and registering it with a composite notification service.

- **Liskov Substitution Principle (LSP)**  
  - All discount strategies implement a common `DiscountPolicy` interface and can be used interchangeably by `PricingService`.  
  - All payment processors implement `PaymentProcessor` and can be substituted without breaking the `CreateOrderService` contract.  
  - This keeps polymorphic behavior valid and predictable.

- **Interface Segregation Principle (ISP)**  
  - Clients depend only on the interfaces they need:
    - `CreateOrderService` depends on small, focused port interfaces.  
    - Other parts of the system can depend on `PaymentProcessor` without knowing anything about validation or notifications.  
  - We no longer expose a huge `OrderService` API that mixes unrelated methods.

- **Dependency Inversion Principle (DIP)**  
  - High-level policies (order creation flow) depend on abstractions:
    - `DiscountPolicy`, `PaymentProcessor`, `NotificationService`, `OrderRepository`, etc.  
  - Low-level implementation details (e.g., specific email or payment provider) implement these abstractions and are wired in from the outside (e.g., by a composition root, dependency injection framework, or manual wiring in a `main` class).  
  - This makes it trivial to switch providers for email, payment, or persistence without touching the core business logic.


5. Data Modeling: From Object[] to Domain Types
----------------------------------------------

- Instead of passing `Object[]` around, we introduce explicit domain models:
  - `Order` with `List<OrderItem>`, `Customer`, `totalPrice`, `status`, and `paymentMethod`.  
  - `OrderItem` with `ProductId`, `quantity`, `unitPrice`, `discountedPrice`.  
  - `Product` with `id`, `name`, `category`, `basePrice`, and `availableStock`.  
  - `Customer` with `id`, `name`, `email`, `phone`.  
  - Dedicated request/response DTOs for the `CreateOrder` use case.
- This gives us:
  - compile-time type safety  
  - self-documenting code  
  - easier testing and refactoring


6. Summary of the Refactor
--------------------------

- The old `OrderService` "God Class" is conceptually split into:
  - Domain entities (`Order`, `OrderItem`, `Product`, `Customer`, etc.).  
  - Use case service (`CreateOrderService`) that coordinates the flow.  
  - Independent services / strategies for validation, pricing and discounts, payments, stock, notifications, and persistence.
- The new design:
  - follows **SOLID** principles  
  - is easier to extend (new discounts, new payment methods, new notification channels)  
  - is easier to test (each service can be tested in isolation with mocks for its dependencies)  
  - is aligned with **Clean Architecture** by keeping domain and use cases independent from infrastructure details.


7. Implementations
------------------

### Payment Processors (OCP-compliant)

Individual payment processors, each handling a single payment method:

- `CreditCardPaymentProcessor` - handles credit card payments  
- `PaypalPaymentProcessor` - handles PayPal payments  
- `CryptoPaymentProcessor` - handles cryptocurrency payments  
- `CompositePaymentProcessor` - registry pattern that delegates to the appropriate processor

To add a new payment method (e.g., Apple Pay):
1. Create `ApplePayPaymentProcessor implements PaymentProcessor`
2. Register it: `compositeProcessor.registerProcessor(PaymentMethod.APPLE_PAY, new ApplePayPaymentProcessor())`
3. No changes to `CreateOrderService` needed!

### Notification Services (OCP-compliant)

Multiple notification channels that can work together:

- `EmailNotificationService` - sends email notifications  
- `SmsNotificationService` - sends SMS notifications  
- `ConsoleNotificationService` - logs to console (for debugging)  
- `CompositeNotificationService` - sends to multiple channels, handles failures gracefully

To add a new notification channel (e.g., Push):
1. Create `PushNotificationService implements NotificationService`
2. Register it: `compositeNotification.addNotificationService(new PushNotificationService())`
3. No changes to `CreateOrderService` needed!


8. Unit Tests
-------------

Comprehensive test suite covering all layers:

### Domain Layer Tests
- `MoneyTest` - tests Money value object operations (add, subtract, multiply, equality)
- `ProductTest` - tests Product entity validation and creation
- `OrderTest` - tests Order entity state transitions and immutability

### Infrastructure Layer Tests
- `CategoryDiscountPolicyTest` - tests category-based discount calculations
- `BlackFridayDiscountPolicyTest` - tests global percentage discounts
- `CompositePaymentProcessorTest` - tests payment processor delegation
- `CompositeNotificationServiceTest` - tests multi-channel notifications and error handling

### Application Layer Tests
- `CreateOrderServiceTest` - tests the main use case with mocked dependencies

**Running Tests:**
```bash
cd assignment01
mvn test
```

All 45 tests pass, demonstrating:
- Each component is independently testable
- Dependencies can be easily mocked
- Business logic is isolated from infrastructure

