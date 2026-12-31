# Capstone 3 — Video Game Store API: Requirements & Backlog

**Owner:** Wilfredo Concepcion | **Scope:** all five backend phases, including cart quantity bonus | **Status:** proposed baseline for review

## Objective and sources
Extend the existing Year Up E-Commerce API (Version 1) into a tested Version 2 for the video game storefront. Sources: instructor's *Capstone 3 - E-Commerce API and Site - Solo v7.2Y* (pp. 2–17), `openapi.yaml`, the current controllers/services and `database/create_database_videogamestore.sql`. The provided frontend remains a consumer, not an implementation target. Phases 1–2 are required; phases 3–5 are optional in the rubric but selected for this project. Existing product search and product update starter issues are preserved.

## Actors and boundaries
- Guest: browse categories and products; register/login.
- Shopper (authenticated): own persistent cart, own profile, checkout.
- Admin: category/product CRUD; no access to other users' carts or profiles through those routes.
- Out of scope: redesign, real payment or shipping integration, order history endpoint, deployment, and new inventory/discount policy unless approved.
- Preserve existing endpoints, JSON field names and layered architecture: client -> controllers -> services -> JPA repositories -> MySQL. Keep CORS compatible with the provided storefront.

## Functional requirements / acceptance contract
| ID | Endpoint | Actor | Expected behavior |
|---|---|---|---|
| C1 | GET /categories | Public | 200; all categories |
| C2 | GET /categories/{id} | Public | 200 for known category; 404 unknown |
| C3 | GET /categories/{categoryId}/products | Public | 200 matching products (empty array for empty existing category); 404 unknown category |
| C4 | POST /categories | Admin | 201; create and return category |
| C5 | PUT /categories/{id} | Admin | 200; validate and persist edits; 404 missing |
| C6 | DELETE /categories/{id} | Admin | 204; delete unused category; reject conflicts safely; 404 missing |
| B1 | GET /products | Public | No filters returns every product row; optional cat, minPrice, maxPrice, subCategory filters individually and combined return all matches, inclusive price bounds |
| B2 | PUT /products/{id} | Admin | Persist all editable fields including stock, verified by reread |
| S1 | GET /cart | Shopper | 200; items keyed by product ID, full products, quantities, line totals, total |
| S2 | POST /cart/products/{productId} | Shopper | 200; add quantity 1 or increment by 1; unknown product 404 |
| S3 | PUT /cart/products/{productId} | Shopper | 200; existing item quantity replaced with positive integer; 400 invalid; 404 missing item |
| S5 | DELETE /cart/products/{productId} | Shopper | 200; only that item removed, updated cart returned; 404 missing item |
| S4 | DELETE /cart | Shopper | 200 per OpenAPI; only own rows deleted, idempotent |
| P1 | GET /profile | Shopper | 200; current user's profile |
| P2 | PUT /profile | Shopper | 200; persist own profile fields; user identity derived from token |
| O1 | POST /orders | Shopper | 200 per OpenAPI; no body; order plus line items persisted; cart cleared atomically |

Category create/delete response codes follow controller comments (201/204), which differ from starter OpenAPI's 200; reconcile specification and tests during implementation. Use 401 for missing/invalid authentication and 403 for role restriction where security configuration supports these; confirm actual behavior with Insomnia and align contract. Existing register/login behavior is regression-tested.

## Data requirements and engineering defaults to review
- Use existing tables: users, profiles, categories, products, shopping_cart, orders, order_line_items. Cart items are unique per user/product; profile has user's key; order belongs to user; line item belongs to order and product.
- Use BigDecimal for monetary amounts; use product prices at checkout to snapshot sales_price, quantities and existing discount values (zero unless defined). Do not implement real charges. Shipping amount initially zero, per schema default.
- Derive every cart/profile/order owner from the authenticated principal, never request-supplied user IDs.
- Checkout uses shipping address from current profile; reject missing address and empty cart; order and line items persist in one transaction, then clear cart. Failure rolls back and preserves the cart.
- No forced stock decrement/reservation or inventory policy beyond Bug 2 unless instructor agrees; discuss inventory rules as a potential future feature.
- Cart PUT positive integer only; items are removed with DELETE, one at a time or all at once. Category deletion with dependent products returns a controlled conflict (proposed 409) rather than deleting products.
- Keep config external; review public registration role assignment and secrets before public submission. If privilege escalation is found, document and fix before exposing the application. Rotate any real credential that has been shared; never include private tokens or passwords in commits.

## Backlog and proposed implementation order
Existing issues:
- [#1 — Product search completeness](https://github.com/wlfrdoconc/capstone-3-videogamestore-api/issues/1) and [#2 — Product update persistence](https://github.com/wlfrdoconc/capstone-3-videogamestore-api/issues/2): reproduce and fix with unit regressions. Instructor asks to fix bugs before new features, although phase numbering lists categories first. Do these first; then Phase 1.
- [#3 — [Phase 1] Browse categories and category products](https://github.com/wlfrdoconc/capstone-3-videogamestore-api/issues/3) (required)
- [#4 — [Phase 1] Manage categories as an administrator](https://github.com/wlfrdoconc/capstone-3-videogamestore-api/issues/4) (required)
- [#5 — [Phase 3] Retrieve a persistent shopping cart](https://github.com/wlfrdoconc/capstone-3-videogamestore-api/issues/5) (selected optional)
- [#6 — [Phase 3] Add products to the shopping cart](https://github.com/wlfrdoconc/capstone-3-videogamestore-api/issues/6) (selected optional)
- [#7 — [Phase 3] Update shopping cart quantities (bonus)](https://github.com/wlfrdoconc/capstone-3-videogamestore-api/issues/7) (selected optional)
- [#8 — [Phase 3] Clear the shopping cart](https://github.com/wlfrdoconc/capstone-3-videogamestore-api/issues/8) (selected optional)
- [#9 — [Phase 4] View and update my user profile](https://github.com/wlfrdoconc/capstone-3-videogamestore-api/issues/9) (selected optional)
- [#10 — [Phase 5] Design and persist order entities](https://github.com/wlfrdoconc/capstone-3-videogamestore-api/issues/10) (selected optional)
- [#11 — [Phase 5] Checkout and convert cart into an order](https://github.com/wlfrdoconc/capstone-3-videogamestore-api/issues/11) (selected optional)
- [#12 — [Delivery] Regression testing, README and capstone demonstration](https://github.com/wlfrdoconc/capstone-3-videogamestore-api/issues/12) (required)

Dependencies: #3 before #4; #1 before #3 (product search consistency). #5 before #6/#7/#8; #6 before #7. #9 and #10 can be planned after required work; #5–#10 before #11. #12 is continuous, with final verification after #11. Work on one ticket/branch at a time; suggested board columns Backlog, Ready, In progress, Review/testing, Done. Move issues when actual work changes status.

## Definition of done
- Requirement and edge cases pass automated tests and manual Insomnia checks; guest/user/admin and cross-user access cases covered.
- No unrelated source changes; clean feature branch, meaningful commits referencing issue number, reviewed diff.
- Database writes verified by read-back; existing auth and storefront still function. Update OpenAPI if behavior changes.
- README describes project, setup, screenshots, and an interesting code example; future ideas ranked with likely architecture changes.
- Rubric requires a public GitHub repository for submission. Keep private while reviewing credentials and instructor starter assets; owner must approve public change. The demo is ten minutes: demonstrate website ordering, Insomnia API testing, interesting code and questions.

## Brainstorming / future release candidates (not current scope)
1. Inventory availability and stock reservation — transactional inventory validation and concurrency handling.
2. Order history — owner-scoped order queries and frontend history view.
3. Wishlist — new wishlist entity/repository/service/controller.
4. Search pagination and sorting — query changes and UI controls.
5. Promotions — pricing/discount rules and additional validation.

## Outstanding decisions for review
Confirm checkout stock policy, shipping amount policy, cart quantity bounds, category-delete conflict status, public registration role policy, and any instructor preferences for OpenAPI status codes. These are explicit design defaults, not additional rubric mandates. No implementation begins until a ticket is picked up.
