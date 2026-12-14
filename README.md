# BrewShop Admin

BrewShop Admin is the back office for a coffee shop point-of-sale system. A shop owner can change a drink's price, update its recipe, and publish the revised menu to a separate cashier application. The cashier application sends sales and voids back so the back office can adjust stock.

**Status — Local demo under development.** You can explore the admin interface without running the POS. Use a dedicated local database with fictional data.

## How a menu change reaches the counter

1. A tenant administrator creates a product, such as a latte, and gives each size its own price and recipe.
2. The product stays pending until the administrator selects **Sync Changes**.
3. On its next scheduled cycle, the POS uploads outstanding orders, then requests inventory and the published catalog. The current POS schedules this every 30 seconds.
4. Admin records incoming orders by ID. A new paid order reduces stock according to the product's recipe. A later transition from paid to voided restores those ingredients.

Publishing makes changes available for the next pull. The admin server does not initiate a connection to a till.

## Technology

Java 21 · Spring Boot 4.1 · Spring Security · Spring Data JPA · PostgreSQL · Thymeleaf · Gradle Wrapper

## Run locally

Install JDK 21 and PostgreSQL. From a PostgreSQL console, create a separate database for the demo.

```sql
CREATE DATABASE brewshop_admin_db;
```

Open the repository as a Gradle project in IntelliJ IDEA. In **Run → Edit Configurations → AdminApplication**, set **Active profiles** to `demo`. Add the following entries under **Environment variables**. Keep credentials in your local run configuration.

| Variable | Local value |
| --- | --- |
| `DB_URL` | `jdbc:postgresql://localhost:5432/brewshop_admin_db` |
| `DB_USERNAME` | PostgreSQL user with permission to create tables in the demo database |
| `DB_PASSWORD` | Password for that database user |
| `SUPER_ADMIN_EMAIL` | An unused address such as `platform@example.com` |
| `SUPER_ADMIN_PASSWORD` | Choose a demo password at most 72 UTF-8 bytes |
| `SERVER_ADDRESS` | `127.0.0.1` to keep the demo on this machine |

Run `AdminApplication`. For a terminal launch, export the same variables in your shell, set `SPRING_PROFILES_ACTIVE=demo`, then run `./gradlew bootRun` on macOS/Linux or `.\gradlew.bat bootRun` on Windows.

Hibernate updates the schema at startup. The seed script adds a demo branch, categories, and inventory items, skipping IDs already present. The demo initializer creates a super administrator only when none exists. Changing the startup credentials later will not reset that account.

## Try the demo

1. Open [the login page](http://127.0.0.1:8080/login) and sign in with the super administrator credentials.
2. On the onboarding page, enter tenant ID `demo-brew-shop`. Use a different email and password for the shop owner. The ID links the account to the seeded shop.
3. Sign out and log in as the shop owner. Open **Stock Levels** to inspect the seeded inventory.
4. Open **Products**, select **Hot Coffee**, and add a product with a size and price. Select **Sync Changes** to publish it.
5. Restart the app and sign in again as the shop owner to check persistence. Reuse the existing account on subsequent runs.

## POS integration

Every sync request requires one active `X-Branch-Key` header. Admin derives the shop and branch from the key record. Missing, blank, duplicate, unknown, or disabled keys return HTTP 401. A dashboard session or an `X-Tenant-ID` header alone cannot authorize sync. Dashboard requests use the signed-in user's tenant and ignore branch headers.

For local testing, set `BRANCH_KEY=DEMO_ONLY_BRANCH_KEY` in the POS environment. The POS client must send this key on both downloads and the order upload. Older clients that send only a tenant ID on downloads need updating.

The local seed associates `DEMO_ONLY_BRANCH_KEY` with `demo-branch-1` under `demo-brew-shop`. This public sample value must never be used for real operations.

| Method | Endpoint | Purpose |
| --- | --- | --- |
| POST | `/api/v1/sync/orders` | Receive order batches and void updates |
| GET | `/api/v1/sync/inventory` | Return stock levels and low-stock thresholds |
| GET | `/api/v1/sync/catalog` | Return published variants, prices, modifiers, and recipes |

## Check branch authentication

Run `./gradlew test --tests "*TenantFilterTest"` (Windows PowerShell: `.\gradlew.bat test --tests "*TenantFilterTest"`). These filter tests use a mock repository and do not require PostgreSQL.

With the local demo running, the first request should return HTTP 401 and the second should return HTTP 200.

```sh
curl -i http://127.0.0.1:8080/api/v1/sync/catalog
curl -i -H "X-Branch-Key: DEMO_ONLY_BRANCH_KEY" http://127.0.0.1:8080/api/v1/sync/catalog
```

## Current limitations

- Keep the server local. The seeded key is public. Outside the sync routes, missing tenant context can still fall back to the demo shop. Tenant isolation is not ready for real customer data.
- The demo profile controls super administrator creation. The SQL seed script currently runs independently of that profile.
- Onboarding creates a tenant administrator. Branch key provisioning and first-login password changes are still manual or unfinished.
- Catalog and inventory pulls return full snapshots.
