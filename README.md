# 🎮 Respawn Game Store

> **Capstone 3: E-Commerce API & Site**  
> Year Up United — Application Development, Fall 2026  
> Developed by Wilfredo Concepcion

An e-commerce project for a fictional video game store.

[Backend API](https://github.com/wlfrdoconc/respawn-game-store-api) · [Frontend Client](https://github.com/wlfrdoconc/respawn-game-store-client)

---

## 🕹️ Description

Respawn Game Store is a full-stack e-commerce project focused on video games and gaming products. Customers can browse a game catalog, filter products, manage their shopping cart, update their contact and shipping information, and check out. No payment is collected.

The project builds on the Year Up United Capstone 3 starter application. I chose a video game store theme because of my interest in gaming and wanted to create a storefront that could eventually support consoles, accessories, and trade-ins.

My goal for this capstone is to understand how a complete application connects its user interface, REST API, business logic, and database. I also focused on practicing debugging, authentication, automated testing, and GitHub project management.

---

## ⚙️ Tech Stack

### Backend

| Technology | Purpose |
| --- | --- |
| Java | Application logic and object-oriented programming |
| Spring Boot 4.0.2 | REST API and dependency injection |
| Spring Data JPA / Hibernate | Entity mapping and database operations |
| Spring Security / JWT | Authentication and role-based access |
| MySQL | Relational data persistence |
| Maven | Dependency management, builds, and tests |
| JUnit 5, Mockito, H2 | Unit and repository integration testing |
| Insomnia / OpenAPI | API testing and endpoint documentation |

### Frontend

- **HTML5:** Page structure and semantic markup.
- **CSS3:** Respawn branding, product cards, and responsive layouts.
- **JavaScript:** User interactions and asynchronous API requests.
- **Bootstrap, Mustache, and Axios:** Layout, HTML templates, and HTTP requests.

### Development Tools

- IntelliJ IDEA
- Git and GitHub
- GitHub Projects
- MySQL Workbench
- Insomnia

---

## 🔑 Key Features

- **Dynamic Product Catalog:** Browse video games and filter products by category, price range, and subcategory.

- **Category Management:** Retrieve game categories and support administrator-only category creation, updates, and deletion. A category that still has products can't be deleted.

- **Product Management:** Corrected product search and stock update logic in the starter API.

- **User Authentication:** Register and sign in using JWT-based authentication. Every new account is an ordinary user, and administrative operations are restricted to authorized roles.

- **Persistent Shopping Cart:** Retrieve, add, update quantities, remove one product, and clear the cart. Adding the same product increases its quantity, while updating a quantity replaces its existing value.

- **User Profile Management:** Retrieve and edit personal contact information and shipping addresses.

- **User Isolation:** Cart, profile, checkout, and order history operations derive ownership from the authenticated user rather than trusting a user ID supplied in the request.

- **Checkout System:** Convert shopping cart items into a stored order and order line items, reduce stock, and clear the cart as part of a single transaction. If the cart is empty, the shipping address is incomplete, or there isn't enough stock, nothing is saved and the cart is kept.

- **Estimated Sales Tax:** Use the shipping ZIP code to find the state and apply its sales tax rate. The tax is saved with the order. City and county taxes aren't included, and the order preview points out a ZIP code that doesn't match the state.

- **Order History:** Retrieve the signed-in user's past orders with their items, newest first.

---

## 🚀 Future Features

Ranked from highest to lowest priority.

| Rank | Feature | What it would do | What would need to change |
| --- | --- | --- | --- |
| 1 | **Admin Dashboard** | Manage products, categories, and inventory from the website. | Mostly new storefront pages, because the admin-only endpoints already exist. |
| 2 | **Order Status** | Let customers follow an order after they place it. | A status column on `orders` and an admin-only endpoint to update it. |
| 3 | **Wishlist** | Save games for future purchases. | A new wishlist table, plus an entity, repository, service, and controller like the cart's. |
| 4 | **Payment Integration** | Explore secure payment processing during checkout. | A payment provider's test mode, a payment status on orders, and handling for failed payments. |
| 5 | **Discount Integration** | Support promotional discounts and sales. | A promotions table and pricing rules. Order line items already have a discount column. |
| 6 | **Trade-In System** | Trade in used video games, consoles, and accessories. | New trade-in tables, an admin review step, and store credit that works at checkout. |

---

## 📊 Project Status

Development checkpoint: December 30, 2026.

| Phase | Description | Status |
| --- | --- | --- |
| Phase 1 | Categories | ✅ Complete |
| Phase 2 | Product bug fixes | ✅ Complete |
| Phase 3 | Shopping cart and quantity updates | ✅ Complete |
| Phase 4 | User profile management | ✅ Complete |
| Phase 5 | Checkout and order persistence | ✅ Complete |
| Final Delivery | Frontend, regression testing, documentation, and demo | 🚧 In Progress |

This project uses feature branches, issue-based commits, pull requests, and GitHub Projects to organize development.

The backend has 116 passing automated tests.

---

## 🏁 Quick Start

Follow these steps to configure and run the backend API and frontend application locally.

### 1. Prerequisites

- Java Development Kit (JDK 17 or compatible newer version)
- MySQL
- Git
- IntelliJ IDEA
- Insomnia
- VS Code with Live Server or another static web server

The project was developed using JDK 21, while Maven targets Java 17.

### 2. Clone the Repositories

The backend and frontend are maintained in separate repositories.

```bash
git clone https://github.com/wlfrdoconc/respawn-game-store-api.git

git clone https://github.com/wlfrdoconc/respawn-game-store-client.git
```

Repository access may be required.

### 3. Set Up the Database

Before running the application, initialize the MySQL database.

- Locate `database/create_database_videogamestore.sql`.
- Execute the SQL script in MySQL Workbench or the MySQL CLI.
- Confirm that the database tables and initial product data have been created.

> The script deletes any existing `videogamestore` database and creates it again, so run it only for a first setup.

The backend uses the `videogamestore` database by default.

To expand the catalog to 274 products, run `database/expand_catalog_videogamestore.sql` next.

If you made your database before sales tax was added, run `database/add_order_tax_videogamestore.sql` once before starting the API. It adds one column to `orders` and deletes nothing.

### 4. Launch the Backend API

Open `respawn-game-store-api` as a Maven project in IntelliJ IDEA.

Configure the following environment variables in your run configuration:

| Environment Variable | Description |
| --- | --- |
| `DB_NAME` | Database name (`videogamestore`) |
| `DB_USERNAME` | Your local MySQL username |
| `DB_PASSWORD` | Your local MySQL password |

Run `ECommerceApplication.java` or execute the following command from the backend repository:

```bash
./mvnw spring-boot:run
```

The backend API runs at:

```text
http://localhost:8080
```

Swagger UI is configured at:

```text
http://localhost:8080/swagger-ui.html
```

The OpenAPI specification is available in `openapi.yaml`. Swagger UI reads the copy in `src/main/resources/static/`, so keep the two files the same.

> Keep database credentials, passwords, JWT secrets, and access tokens out of source control. Review security configuration before deploying publicly.

### 5. Launch the Frontend

With the API running:

- Open `respawn-game-store-client` in your preferred code editor.
- Check that `baseUrl` in `js/config.js` is `http://localhost:8080`.
- Launch `index.html` using Live Server or another static web server.

### 6. Create a Test Account

Register a new local test account using the `/register` endpoint.

Log in using `/login` to receive a JWT authentication token.

For authenticated endpoints, include the token in the Authorization header:

```http
Authorization: Bearer YOUR_TOKEN
```

---

## 📡 API Endpoints

### Authentication

| Method | Endpoint | Description |
| --- | --- | --- |
| POST | `/register` | Register a new account (always an ordinary user) |
| POST | `/login` | Authenticate and receive a JWT |

### Products

| Method | Endpoint | Description |
| --- | --- | --- |
| GET | `/products` | Retrieve and filter products |
| GET | `/products/{id}` | Retrieve a specific product |
| POST | `/products` | Create a product (Admin) |
| PUT | `/products/{id}` | Update a product (Admin) |
| DELETE | `/products/{id}` | Delete a product that isn't in a cart or an order (Admin) |

### Categories

| Method | Endpoint | Description |
| --- | --- | --- |
| GET | `/categories` | Retrieve all categories |
| GET | `/categories/{id}` | Retrieve a category |
| GET | `/categories/{categoryId}/products` | Retrieve products by category |
| POST | `/categories` | Create a category (Admin) |
| PUT | `/categories/{id}` | Update a category (Admin) |
| DELETE | `/categories/{id}` | Delete a category that has no products (Admin) |

### Shopping Cart

| Method | Endpoint | Description |
| --- | --- | --- |
| GET | `/cart` | Retrieve the current user's cart |
| POST | `/cart/products/{productId}` | Add a product to the cart |
| PUT | `/cart/products/{productId}` | Update product quantity |
| DELETE | `/cart/products/{productId}` | Remove one product from the cart |
| DELETE | `/cart` | Clear the current user's cart |

### User Profile

| Method | Endpoint | Description |
| --- | --- | --- |
| GET | `/profile` | Retrieve the authenticated user's profile |
| PUT | `/profile` | Update the authenticated user's profile |

### Orders

| Method | Endpoint | Description |
| --- | --- | --- |
| GET | `/orders` | Retrieve the current user's past orders, newest first |
| GET | `/orders/preview` | Show the tax and total before ordering |
| POST | `/orders` | Convert shopping cart into an order, reduce stock, and clear the cart |

---

## 🏗️ Application Architecture

The application follows a layered architecture that separates HTTP requests, business logic, and database operations.

```mermaid
flowchart TD
    A[Frontend / Insomnia] --> B[Spring Security / JWT]
    B --> C[REST Controllers]
    C --> D[Service Layer]
    D --> E[JPA Repositories]
    E --> F[(MySQL Database)]
```

### UML Class Diagrams

See [UML_DIAGRAM.md](docs/UML_DIAGRAM.md) for the classes, their fields, and how they relate to each other.

### Sales Tax Rates

The rates are in `UsState.java`. They are state rates as of July 1, 2026, from the [Tax Foundation](https://taxfoundation.org/data/all/state/2026-sales-tax-rates-midyear/). ZIP code prefixes were worked out from [GeoNames](https://download.geonames.org/export/zip/) data (CC BY 4.0). Military addresses and U.S. territories are not taxed.

### Architecture Layers

- **Controller Layer:** Handles HTTP requests, resolves authenticated users, and returns responses.
- **Service Layer:** Contains business logic, input validation, and transactional operations.
- **Repository Layer:** Communicates with the database using Spring Data JPA.
- **Model Layer:** Represents application entities and domain objects.
- **Security Layer:** Handles JWT authentication and access control.
- **Database Layer:** Stores products, categories, users, profiles, shopping carts, and order data.

---

## 💡 Interesting Piece of Code

### Backend — Checkout as One Transaction

From `OrderService.java`:

```java
@Transactional
public Order checkout(String username) {

    // Validate and construct the order
    Order order = buildOrder(username);

    List<OrderLineItem> lineItems = order.getLineItems();

    // Take the products out of stock, or reject the order
    reduceStock(lineItems);

    // Save the order and obtain its generated ID
    Order savedOrder = orderRepository.saveAndFlush(order);

    // Associate each line item with the saved order
    for (OrderLineItem lineItem : lineItems) {
        lineItem.setOrderId(savedOrder.getOrderId());
    }

    // Save all order line items
    List<OrderLineItem> savedLineItems =
            orderLineItemRepository.saveAllAndFlush(lineItems);

    savedOrder.setLineItems(savedLineItems);

    // Clear only the authenticated user's cart
    shoppingCartService.clearCart(savedOrder.getUserId());

    return savedOrder;
}
```

This code is interesting because one request changes four tables: products, orders, order line items, and the shopping cart.

`@Transactional` makes those changes all or nothing. If one game is out of stock, the exception undoes everything, so there is never half an order and the customer keeps their cart.

The order is saved before its line items because each line item needs the order ID, and the database creates that ID when the order is saved.

### Backend — Authenticated Profile Retrieval

From `ProfileController.java`:

```java
@GetMapping
public Profile getProfile(Principal principal)
{
    // Get the currently logged-in user's username
    String userName = principal.getName();

    // Retrieve the authenticated user
    User user = userService.getByUserName(userName);

    // Retrieve the user's ID
    int userId = user.getId();

    // Return the current user's profile
    return profileService.getByUserId(userId);
}
```

This is one of the parts of the project that I found most interesting because it demonstrates how authentication connects to business logic and database access.

Instead of allowing the client to provide a user ID, the application identifies the currently authenticated user through the Principal object. This ensures that users can only retrieve their own profile information.

Working on this feature helped me better understand how the controller, service, and repository layers work together. It also helped me understand the importance of authentication, encapsulation, and user isolation when developing REST APIs.

### Backend — Shopping Cart Quantity Updates

Another interesting feature was implementing the ability to update the quantity of an existing product in the shopping cart.

```java
// Find the product in the current user's cart
CartItem cartItem = shoppingCartRepository
        .findByUserIdAndProductId(userId, productId);

// Verify that the item exists
if (cartItem == null) {
    throw new ResponseStatusException(
            HttpStatus.NOT_FOUND,
            "Product not found in cart");
}

// Replace the existing quantity
cartItem.setQuantity(quantity);

// Save changes to the database
shoppingCartRepository.save(cartItem);

// Return the updated cart
return getByUserId(userId);
```

This feature was interesting because it required me to consider different scenarios, such as invalid quantities, missing products, unauthorized access, and persistence.

It also helped me understand the difference between adding a product through a POST request and replacing its quantity through a PUT request.

---

## 📁 File Structure

### Backend Repository

```text
respawn-game-store-api/
├── database/
├── docs/
│   ├── screenshots/
│   └── UML_DIAGRAM.md
├── src/
│   ├── main/
│   │   ├── java/org/yearup/
│   │   │   ├── controllers/
│   │   │   │   ├── AuthenticationController.java
│   │   │   │   ├── CategoriesController.java
│   │   │   │   ├── OrdersController.java
│   │   │   │   ├── ProductsController.java
│   │   │   │   ├── ShoppingCartController.java
│   │   │   │   └── ProfileController.java
│   │   │   │
│   │   │   ├── models/
│   │   │   ├── repository/
│   │   │   ├── security/
│   │   │   ├── service/
│   │   │   └── ECommerceApplication.java
│   │   │
│   │   └── resources/
│   │       ├── application.properties
│   │       └── static/
│   │           └── openapi.yaml
│   │
│   └── test/
│       ├── java/org/yearup/
│       │   ├── controllers/
│       │   ├── repository/
│       │   └── service/
│       └── resources/
│
├── openapi.yaml
├── pom.xml
├── mvnw
├── mvnw.cmd
├── .gitignore
└── README.md
```

### Frontend Repository

The frontend is maintained separately in the [Respawn Game Store Client](https://github.com/wlfrdoconc/respawn-game-store-client) repository.

It contains the storefront, JavaScript API integration, CSS styling, and static assets. Its README covers the frontend in detail.

---

## 🧪 Testing

Throughout development, I used JUnit, Mockito, and Insomnia to verify application functionality and prevent regressions.

### Automated Testing

Run all automated tests using:

```bash
./mvnw test
```

Latest test results:

```text
Tests run: 116
Failures: 0
Errors: 0
Skipped: 0

BUILD SUCCESS
```

### Test Coverage

- Product search and filtering
- Product stock updates
- Stock reduction at checkout, including two orders at once
- Category creation, retrieval, updates, and deletion
- Shopping cart retrieval
- Adding products to the cart
- Updating product quantities
- Removing one product and clearing shopping carts
- Checkout validation, order persistence, and cart clearing
- Order history, newest first
- Sales tax by ZIP code
- Profile retrieval and updates
- Input validation
- Missing resource handling
- User isolation and ownership protection
- Registration, including that new accounts are never administrators

### API Testing

Insomnia was used to verify:

- HTTP status codes
- JSON response bodies
- JWT authentication
- Unauthorized access prevention
- Database persistence
- User isolation
- Invalid request handling

---

## 📋 Project Management

GitHub Projects was used to organize the development process into phases, issues, and sub-issues.

Each feature followed a structured workflow:

1. Review the issue requirements.
2. Create or switch to a feature branch.
3. Implement the functionality.
4. Test the API using Insomnia.
5. Write and run automated tests.
6. Commit and push changes.
7. Create a pull request.
8. Merge into the main branch.
9. Complete the associated GitHub issues.

### Feature Branches

| Branch | Purpose |
| --- | --- |
| `feature/categories` | Category management |
| `fix/product-bugs` | Product-related bug fixes |
| `feature/shopping-cart` | Shopping cart functionality |
| `feature/user-profile` | User profile management |
| `feature/checkout` | Checkout and order persistence |
| `fix/register-cart-stock` | Safer registration, removing one cart item, and stock reduction |
| `feature/v5-catalog` | Script that expands the catalog to 274 products |
| `docs/api-update` | README and OpenAPI updates |
| `feature/order-history` | Past orders for signed-in customers |
| `feature/sales-tax` | Estimated sales tax by ZIP code |
| `docs/final-delivery` | Documentation and final delivery |

This workflow helped me practice project organization, version control, incremental development, and software testing.

---

## 📸 Screenshots

### 🎮 Home Page

![The Respawn home page](docs/screenshots/home.jpg)

### 🕹️ Product Catalog

![The catalog showing all games](docs/screenshots/catalog.jpg)

### 🔍 Product Filtering

![Console games filtered to Nintendo 64](docs/screenshots/filters.jpg)

### 🛒 Shopping Cart

![The cart open with two games in it](docs/screenshots/cart.jpg)

### 👤 User Profile

![The profile page with contact and shipping details](docs/screenshots/profile.jpg)

### 📦 Checkout

![The checkout page with sales tax and the total](docs/screenshots/checkout.jpg)

### 🧪 API Testing

Swagger UI lists every endpoint and can send requests to the running API.

![Swagger UI listing the API endpoints](docs/screenshots/swagger.jpg)

The Capstone 3 Insomnia collection passes all 142 checks. I ran it against a separate copy of the API with a fresh starter database, because the tests add and change data.

![Insomnia showing 142 of 142 tests passed](docs/screenshots/insomnia.jpg)

### ✅ Automated Test Results

`./mvnw test` runs all 116 tests:

```text
Tests run: 116, Failures: 0, Errors: 0, Skipped: 0
```

---

## 🙏 Acknowledgements

This project was developed using the Year Up United Capstone 3 starter code and database as a foundation.

I would like to thank my instructors and fellow Application Development colleagues for their guidance, feedback, and support throughout the Technical Academy.

Respawn Game Store represents what I have learned about Java, Spring Boot, SQL, REST APIs, authentication, full-stack integration, testing, and software development practices throughout the program.

---

**Developed by Wilfredo Concepcion**

Year Up United — Application Development, Fall 2026