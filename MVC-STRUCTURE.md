# Java package layout (MVC)

All Java code lives in `src/main/java/my/utm/scsc3203/SCSE3203_GROUP_04_FAHH/`.

| Package      | What goes here                                                                 | Examples |
|--------------|--------------------------------------------------------------------------------|----------|
| `controller` | **C** - handles requests, picks the view. No business rules.                   | `WalletController`, `PayoutController`, `DisbursementController` |
| `service`    | Business logic and sample data. Called by controllers.                         | `WalletService`, `AnalyticsService`, `MockDataService`, `DataStore` |
| `domain`     | Core business objects, their enums, and the helpers they rely on.              | `Wallet`, `Transaction`, `Disbursement`, `Attempt`, `Fmt`, `Nric`, `DemoClock` |
| `model`      | **M** - data prepared for pages and forms (rows, charts, forms, results, pages). | `RegistrationForm`, `AdminWalletRow`, `Kpi`, `LineChart`, `Pager`, `User`, `Claim` |
| `config`     | Wiring: interceptors, web config, error pages, model advice.                   | `WebConfig`, `AuthInterceptor`, `SignedInInterceptor`, `FriendlyErrorViewResolver` |

Views (**V**) are the Thymeleaf files in `src/main/resources/templates/`.

Dependency direction: controller -> service -> model / domain. `domain` depends on nothing else.
Add new classes by layer, not by module (no more `m1wallet`, `m5insights`, `m6disbursement` folders).
