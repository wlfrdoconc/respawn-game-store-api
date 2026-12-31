# UML Class Diagrams

These diagrams show the main classes in the Respawn Game Store API and how they work together. Constructors, simple getters and setters, and most security classes are left out to keep them readable.

[Back to the README](../README.md)

## Models

`User`, `Profile`, `Category`, `Product`, `CartItem`, `Order`, and `OrderLineItem` are saved in the database. `ShoppingCart` and `ShoppingCartItem` are built in memory from the saved `CartItem` rows.

```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    direction TB

    class User {
        -int id
        -String username
        -String password
        -String role
        +addRole(String role) void
    }
    class Profile {
        -int userId
        -String firstName
        -String lastName
        -String phone
        -String email
        -String address
        -String city
        -String state
        -String zip
    }
    class Category {
        -int categoryId
        -String name
        -String description
    }
    class Product {
        -int productId
        -String name
        -BigDecimal price
        -int categoryId
        -String description
        -String subCategory
        -int stock
        -boolean isFeatured
        -String imageUrl
    }
    class CartItem {
        -int cartItemId
        -int userId
        -int productId
        -int quantity
    }
    class ShoppingCart {
        -Map~Integer, ShoppingCartItem~ items
        +contains(int productId) boolean
        +add(ShoppingCartItem item) void
        +get(int productId) ShoppingCartItem
        +getTotal() BigDecimal
    }
    class ShoppingCartItem {
        -Product product
        -int quantity
        -BigDecimal discountPercent
        +getLineTotal() BigDecimal
    }
    class Order {
        -int orderId
        -int userId
        -LocalDateTime date
        -String address
        -String city
        -String state
        -String zip
        -BigDecimal shippingAmount
        -BigDecimal taxAmount
        -List~OrderLineItem~ lineItems
        +getSubtotal() BigDecimal
        +getTotal() BigDecimal
    }
    class OrderLineItem {
        -int orderLineItemId
        -int orderId
        -Product product
        -BigDecimal salesPrice
        -int quantity
        -BigDecimal discount
        +getLineTotal() BigDecimal
    }

    User "1" -- "0..1" Profile : userId
    User "1" -- "0..*" CartItem : userId
    User "1" -- "0..*" Order : userId
    Category "1" -- "0..*" Product : categoryId
    CartItem "0..*" -- "1" Product : productId
    ShoppingCart "1" *-- "0..*" ShoppingCartItem : items
    ShoppingCartItem "0..*" --> "1" Product : product
    Order "1" *-- "1..*" OrderLineItem : lineItems
    OrderLineItem "0..*" --> "1" Product : product
```

Lines labeled with an ID mean the class stores the other record's ID instead of the object itself.

## Checkout

Checkout uses the most classes. `OrdersController` receives the request, and `OrderService` asks the other services for what it needs.

```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    direction TB

    class OrdersController {
        -OrderService orderService
        +getOrders(Principal principal) List~Order~
        +previewOrder(Principal principal) Order
        +checkout(Principal principal) Order
    }
    class OrderService {
        +getOrders(String username) List~Order~
        +buildOrder(String username) Order
        +previewOrder(String username) Order
        +checkout(String username) Order
        -reduceStock(List~OrderLineItem~ lineItems) void
        -validateShippingDetails(Profile profile) void
    }
    class UserService {
        +getByUserName(String username) User
    }
    class ShoppingCartService {
        +getByUserId(int userId) ShoppingCart
        +clearCart(int userId) ShoppingCart
    }
    class ProfileService {
        +getByUserId(int userId) Profile
    }
    class ProductService {
        +reduceStock(int productId, int quantity) boolean
    }
    class SalesTaxService {
        +estimate(BigDecimal amount, String zip) BigDecimal
        +requireMatch(String zip, String state) void
    }
    class UsState {
        <<enumeration>>
        +getTaxPercent() BigDecimal
        +fromZip(String zip)$ UsState
    }
    class OrderRepository {
        <<interface>>
    }
    class OrderLineItemRepository {
        <<interface>>
    }

    OrdersController --> OrderService
    OrderService --> UserService
    OrderService --> ShoppingCartService
    OrderService --> ProfileService
    OrderService --> ProductService
    OrderService --> SalesTaxService
    OrderService --> OrderRepository
    OrderService --> OrderLineItemRepository
    ShoppingCartService --> ProductService
    SalesTaxService ..> UsState
```

This diagram shows only the service methods that checkout, the order preview, and order history use.

## Controllers, Services, and Repositories

Every arrow means "uses". Controllers call services, and services call repositories.

```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    direction LR

    AuthenticationController --> UserService
    AuthenticationController --> ProfileService
    AuthenticationController --> TokenProvider
    ProfileController --> UserService
    ProfileController --> ProfileService
    ShoppingCartController --> UserService
    ShoppingCartController --> ShoppingCartService
    CategoriesController --> CategoryService
    CategoriesController --> ProductService
    ProductsController --> ProductService

    UserService --> UserRepository
    ProfileService --> ProfileRepository
    ShoppingCartService --> ShoppingCartRepository
    CategoryService --> CategoryRepository
    CategoryService --> ProductRepository
    ProductService --> ProductRepository
```

`OrdersController` and the link from `ShoppingCartService` to `ProductService` are in the checkout diagram above.
