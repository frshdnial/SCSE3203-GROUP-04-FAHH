# Etiqa+ eWallet Payout Platform

**Course:** SCSE3203 Special Topics | **Group:** 04 (FAHH)
**Stack:** Java 21, Spring Boot 4.2.0, Thymeleaf, Maven

A web prototype of an eWallet that lets Etiqa+ pay insurance and Takaful payouts instantly into a customer wallet, instead of by slow bank transfer. The prototype runs on in-memory sample data, so no database or external service is needed.

---

## Table of Contents

1. [Introduction](#1-introduction)
2. [Team and Module Allocation](#2-team-and-module-allocation)
3. [Features](#3-features)
4. [Technology Stack](#4-technology-stack)
5. [Project Structure and MVC Architecture](#5-project-structure-and-mvc-architecture)
6. [Prerequisites](#6-prerequisites)
7. [Setup and Run Locally](#7-setup-and-run-locally)
8. [Demo Accounts and Walkthrough](#8-demo-accounts-and-walkthrough)
9. [Running the Tests](#9-running-the-tests)
10. [Troubleshooting](#10-troubleshooting)
11. [Known Limitations](#11-known-limitations)
12. [Contributing Workflow](#12-contributing-workflow)

---

## 1. Introduction

### Background

Etiqa is a leading insurance and Takaful provider in Malaysia and part of the Maybank Group. Today, claims, surrender values, surplus sharing and cashback are paid to customers by conventional bank transfer. This project adds an eWallet inside the Etiqa+ app so that payouts can be credited to a wallet instead. From the wallet, customers can withdraw to a bank, reinvest into an insurance or Takaful plan, or donate to charity.

### Problem Statement

| Problem | Description |
|---|---|
| Slow and failure-prone | Failed or delayed bank credits leave customers waiting days with no alternative. |
| Fragmented systems | Claims, refunds, surplus and rewards sit in different systems, so tracking is inconsistent. |
| Manual work | Manual crediting and reconciliation add cost, delay and risk of human error. |
| No visibility or control | Customers cannot see balances or history, or choose to reinvest or withdraw. |
| Compliance burden | Validating transactions and preparing Bank Negara Malaysia (BNM) reports is slow and error-prone. |
| Behind digital peers | Competitors offer instant eWallet payouts, so tech-savvy customers may leave. |

### Solution

- **Instant and automated payouts** into a wallet, with automatic retries on failure.
- **Customer choice** to withdraw, reinvest or donate.
- **Financial inclusion** by letting underinsured and unbanked customers hold funds in a compliant account.
- **Compliance by design** through wallet limits, fraud risk scoring, reconciliation and audit-ready reports.

---

## 2. Team and Module Allocation

The system is split into eight modules (M1 to M8). Each team member owns two modules.

| Member | Matric No. | Modules |
|---|---|---|
| Muhammad Farish Danial bin Abdul Hamid | A24CS0131 | **M2** Payout Approval and Request, **M6** Disbursement and Performance Analytics |
| Mohamad Hafiz Haziq bin Matdaim | A24CS0115 | **M3** Withdrawal, Reinvestment and Donation Management, **M7** Reconciliation and Unclaimed Funds Analytics |
| Nurul Athierah Nabilah binti Zaiman | A24CS0174 | **M1** Customer Wallet Management, **M5** Customer Engagement Analytics |
| Hani Batrisyia binti Harian | A24CS0079 | **M4** Access and Limits Configuration, **M8** Fraud and Compliance Analytics |

### Module Summary and Use Cases

| Module | Purpose | Use cases |
|---|---|---|
| **M1** Customer Wallet Management | Entry point for customers to own a digital wallet. Foundation for all other modules. | UC101 Create wallet account, UC102 View wallet balance, UC103 View transaction history |
| **M2** Payout Approval and Request | Maker-checker flow: the Claims Officer creates requests and the Finance Officer approves or rejects. | UC201 Create and submit payout request, UC202 Approve or reject payout request, UC203 Cancel payout request |
| **M3** Withdrawal, Reinvestment and Donation | Lets customers use their wallet funds inside the app. | UC301 Request bank withdrawal, UC302 Reinvest into insurance plan, UC303 Make charity donation |
| **M4** Access and Limits Configuration | Controls who can use the platform, the account state, and the regulatory ceiling limits. | UC401 Manage wallet access, UC402 Manage wallet limit, UC403 Set daily withdrawal limit |
| **M5** Customer Engagement Analytics | Read-only insights from wallet and transaction data. | UC501 Track fund utilization, UC502 Generate customer financial insights (Admin), UC503 View customer analytics dashboard |
| **M6** Disbursement and Performance Analytics | The system credits wallets and retries failures. A dashboard shows speed, success rate and failure reasons. | UC601 Process approved payout, UC602 Retry failed disbursement, UC603 Monitor disbursement performance |
| **M7** Reconciliation and Unclaimed Funds | Automates financial reconciliation and tracks unclaimed funds for regulatory compliance. | UC701 Run automated reconciliation, UC702 Track unclaimed funds, UC703 Generate regulatory audit report |
| **M8** Fraud and Compliance Analytics | Automated risk intelligence, fraud interception and auditable governance. | UC801 Compute fraud risk score, UC802 View compliance analytics dashboard, UC803 Generate compliance reports |

---

## 3. Features

The app has five roles. Each role signs in from its own tab on the login page and sees its own sidebar.

### Customer

- Register for a wallet (opens at RM 0.00), reset a forgotten PIN, and sign in.
- Dashboard with total coverage, upcoming premium, policy cards and items needing attention.
- **My Wallet:** balance, tiered limits and full transaction history with filters and paging.
- **Withdraw** to a linked bank account, **Reinvest** into an insurance or Takaful plan, **Donate** to a charity.
- **Insights:** fund utilization (withdrawn, reinvested, donated), balance trend chart and summary cards.
- **Payouts:** request payment for approved claims and follow each request.
- **Daily withdrawal limit:** set a personal limit; the change applies after a 12-hour cooling period and a pending change can be cancelled.
- **Settings:** profile details, change PIN, wallet account status, and close the wallet (only when it is empty).

### Claims Officer

- **Payout queue** with an approval limit per officer (RM 10,000 or RM 100,000 in the sample data).
- **Wallet lookup** by name, NRIC, wallet ID or email, to check a wallet can receive a payout.
- Create, edit (while Draft), submit and cancel (before approval) payout requests.
- Review a payout and approve or reject it. A rejection requires a comment.

### Wallet Administrator

- **Wallet directory:** search any customer wallet, open its detail page, and see its status history.
- **Analytics:** system-wide engagement, active wallet numbers, total payout funds and dormant wallets.

### Finance Officer

- **Disbursement performance dashboard:** average turnaround time, success and failure rates, failure reasons and SLA breaches.
- **Disbursement log** and **failed queue:** each payout shows every attempt. The system retries automatically up to 3 times. After that the officer checks the reason and retries manually. A retry cannot change the amount or wallet.
- **Reconciliation:** run automated reconciliation that matches daily wallet transactions against bank statements, review transactions, and export a report.
- **Unclaimed funds:** track funds left untouched over a long period, for aging account management.

### Compliance Officer

- **Compliance dashboard:** float, active wallets, high risk alerts, flagged amounts, restricted wallets, retention rate and trend charts, with Today, 7-day and 30-day filters.
- **Risk alerts:** fraud risk score per wallet, based on transaction velocity, structuring patterns, dormancy spikes and new devices. High-score accounts are flagged.
- **Alert investigation:** see the score breakdown and transaction audit trail, then decide on the account with remarks.
- **Limits:** set limit values per wallet tier to follow updated regulatory guidance.
- **Report export** for BNM RMiT style compliance documentation.

### Shared

- Profile dropdown in the top bar (settings icon and log out).
- Friendly error pages for 404 and 500.
- Responsive layout. The sidebar becomes a bottom tab bar on small screens.

---

## 4. Technology Stack

| Layer | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 4.2.0 (`spring-boot-starter-webmvc`) |
| View engine | Thymeleaf (`spring-boot-starter-thymeleaf`) |
| Build tool | Maven (Maven Wrapper included, uses Maven 3.10.2) |
| Front end | Server-rendered HTML, hand-written CSS and vanilla JavaScript |
| Charts | Server-built SVG charts, plus Chart.js (loaded from CDN) on the compliance dashboard |
| Data | In-memory mock data (no database) |
| Testing | JUnit with Spring Boot test starters (`MockMvc`) |

---

## 5. Project Structure and MVC Architecture

### What is MVC

MVC (Model, View, Controller) splits a web application into three responsibilities:

| Part | Responsibility | In this project |
|---|---|---|
| **Model** | The data and business rules. | `domain`, `model` and `service` packages |
| **View** | What the user sees. It only displays data it is given. | Thymeleaf templates in `src/main/resources/templates` |
| **Controller** | Receives the HTTP request, calls the model layer, and chooses which view to show. | `controller` package |

A typical request flows like this:

```
Browser  ->  Controller  ->  Service  ->  Domain / Model objects
   ^             |
   |             v
   +------  View (Thymeleaf template, rendered to HTML)
```

For example, when a customer opens `/customer/wallet`, `WalletController` asks `WalletService` for the signed-in customer's wallet, puts a `WalletOverview` object into the model, and returns the name of the `m1-wallet/wallet` template, which renders the page.

### Why we use MVC

- **Separation of concerns.** Business rules (for example the maker-checker approval limit, or the 3-attempt retry rule) live in services and the domain, not in HTML or request handling code. Changing a page layout cannot break a rule.
- **Parallel teamwork.** Four members build eight modules at the same time. Each person mostly touches their own controller, service and templates, which keeps merge conflicts small.
- **Testability.** Services and domain objects can be tested without a browser. Controllers and views can be tested with `MockMvc`.
- **Reuse.** Shared view fragments (sidebar, top bar, icons, charts) and shared services are written once and used by every module.
- **Fit for the framework.** Spring Boot and Thymeleaf are designed around this pattern, so the code follows the framework instead of fighting it.

### Directory Layout

```
SCSE3203-GROUP-04-FAHH/
|-- pom.xml                         Maven build file
|-- mvnw, mvnw.cmd                  Maven Wrapper (Linux/macOS and Windows)
|-- MVC-STRUCTURE.md                Short note on the Java package layout
|-- src/
    |-- main/
    |   |-- java/my/utm/scsc3203/SCSE3203_GROUP_04_FAHH/
    |   |   |-- Scse3203Group04FahhApplication.java    Application entry point
    |   |   |-- controller/    C: handle requests, pick the view
    |   |   |-- service/       Business logic and sample data
    |   |   |-- domain/        Core business objects, enums and helpers
    |   |   |-- model/         Data prepared for pages and forms
    |   |   |-- config/        Interceptors, web config, error pages
    |   |-- resources/
    |       |-- application.properties
    |       |-- static/
    |       |   |-- css/       etiqa.css (shared), m1m5.css, m3-wallet.css, m6.css, m7.css
    |       |   |-- js/        app.js (shared), m1m5.js, m3-wallet.js
    |       |-- templates/     V: Thymeleaf views
    |-- test/java/...          Automated tests
```

### Java Packages

| Package | What goes here | Examples |
|---|---|---|
| `controller` | **C.** Handles requests and picks the view. No business rules. | `WalletController`, `PayoutController`, `DisbursementController`, `ComplianceController`, `ReconciliationController` |
| `service` | Business logic and sample data. Called by controllers. | `WalletService`, `AnalyticsService`, `DisbursementService`, `ReconciliationService`, `MockDataService`, `DataStore` |
| `domain` | Core business objects, their enums, and helpers they rely on. | `Wallet`, `Transaction`, `Disbursement`, `Attempt`, `WalletStatus`, `Fmt`, `Nric`, `DemoClock` |
| `model` | **M.** Data prepared for pages and forms: rows, charts, forms, results. | `RegistrationForm`, `AdminWalletRow`, `Kpi`, `LineChart`, `Pager`, `User`, `RiskAlert` |
| `config` | Wiring: interceptors, web config, error pages, global model attributes. | `WebConfig`, `AuthInterceptor`, `SignedInInterceptor`, `GlobalModelAdvice`, `FriendlyErrorViewResolver` |

**Dependency direction:** `controller` -> `service` -> `model` / `domain`. The `domain` package depends on nothing else.
**Rule for new code:** add classes by layer, not by module. Do not create per-module folders such as `m1wallet` or `m6disbursement`.

### Views (Templates)

| Folder | Content |
|---|---|
| `fragments/` | Shared parts: `layout.html` (head, icons, sidebar, top bar with profile dropdown, footer), `m1m5.html`, `m6.html`, `ui.html`, `icons.html`, `chart-bars.html`, `chart-line.html` |
| `login.html`, `index.html`, `error.html` | Public pages |
| `customer-dashboard.html`, `customer/` | Customer dashboard, payouts, wallet limits |
| `m1-wallet/` | Wallet, registration, settings, officer wallet lookup, admin wallet directory |
| `m3-wallet/` | Withdraw, reinvest, donate |
| `m5-insights/` | Customer insights and admin analytics |
| `officer/` | Claims officer payout queue and review |
| `finance/` | Disbursements, failed queue, performance, reconciliation, unclaimed funds |
| `compliance/` | Compliance dashboard, risk alerts, alert detail, limits |

### Access Control

| Component | What it does |
|---|---|
| `AuthController` | Handles login, logout and the role check on the login tabs. |
| `AuthInterceptor` | Protects `/customer/**`, `/officer/**`, `/admin/**` and `/finance/**`. Each role may only open its own area and is redirected home otherwise. |
| `SignedInInterceptor` | Protects `/settings/**` for any signed-in role. |
| `GlobalModelAdvice` | Makes the signed-in user available to every template as `${currentUser}`. |
| `FriendlyErrorViewResolver` | Shows `error.html` with a clear message for 404 and other errors. |

---

## 6. Prerequisites

| Requirement | Version | Notes |
|---|---|---|
| JDK | **21 or newer** | Required. The project sets `java.version` to 21. |
| Git | Any recent version | To clone the repository. |
| Internet connection | | Needed on first run to download Maven and dependencies, and while using the app for Google Fonts and the Chart.js CDN. |
| Web browser | Any modern browser | Chrome, Edge, Firefox or Safari. |
| IDE (optional) | IntelliJ IDEA, VS Code with Java extensions, or Eclipse/STS | |

You do **not** need to install Maven separately. The Maven Wrapper (`mvnw`) downloads the correct version on first use.

Check your Java version:

```bash
java -version
```

The output should show version 21 or higher.

---

## 7. Setup and Run Locally

### Step 1: Get the code

```bash
git clone <repository-url>
cd SCSE3203-GROUP-04-FAHH
```

If you received the project as a zip file, extract it and open a terminal in the extracted `SCSE3203-GROUP-04-FAHH` folder (the one that contains `pom.xml`).

### Step 2: Run the application

**Windows (Command Prompt or PowerShell):**

```bat
mvnw.cmd spring-boot:run
```

**Linux or macOS:**

```bash
chmod +x mvnw
./mvnw spring-boot:run
```

The first run downloads Maven and all dependencies, so it takes a few minutes. Later runs start in seconds.

### Step 3: Open the app

When the console shows `Started Scse3203Group04FahhApplication`, open:

```
http://localhost:8080
```

You will be redirected to the login page. Use one of the accounts in [section 8](#8-demo-accounts-and-walkthrough).

### Step 4: Stop the app

Press `Ctrl + C` in the terminal.

### Optional: Build and run a jar

```bash
./mvnw clean package
java -jar target/SCSE3203-GROUP-04-FAHH-0.0.1-SNAPSHOT.jar
```

(Use `mvnw.cmd` on Windows.) To skip tests while packaging, add `-DskipTests`.

### Optional: Run from an IDE

1. Open the folder as a Maven project (IntelliJ: File > Open and choose `pom.xml`).
2. Set the project SDK to JDK 21.
3. Run the `Scse3203Group04FahhApplication` class.

### Optional: Change the port

Add this line to `src/main/resources/application.properties`:

```
server.port=9090
```

Or pass it at start-up: `./mvnw spring-boot:run -Dspring-boot.run.arguments=--server.port=9090`

---

## 8. Demo Accounts and Walkthrough

On the login page, **pick the tab that matches the account's role first**, then enter the email and password. A mismatch shows an error that names the correct tab.

| Role (login tab) | Email | Password | Lands on |
|---|---|---|---|
| Customer | `aisyah@etiqa.demo` | `customer123` | Customer dashboard |
| Customer | `daniel@etiqa.demo` | `customer123` | Customer dashboard |
| Claims officer | `nurul@etiqa.demo` | `officer123` | Payout queue (approval limit RM 10,000) |
| Claims officer | `rajesh@etiqa.demo` | `officer123` | Payout queue (approval limit RM 100,000) |
| Admin | `meiling@etiqa.demo` | `admin123` | Wallet directory |
| Compliance officer | `oscar@etiqa.demo` | `compliance123` | Compliance dashboard |
| Finance officer | `hakim@etiqa.demo` | `finance123` | Disbursement dashboard |

These are sample credentials for the prototype only.

### Suggested demo flow

1. Sign in as **Aisyah** and open My Wallet, Insights, then Withdraw, Reinvest and Donate.
2. Sign in as **Nurul** and look up a wallet, then review a payout and approve or reject it.
3. Sign in as **Hakim** and open the disbursement log, the failed queue, and run reconciliation.
4. Sign in as **Oscar** and open the risk alerts, investigate WLT-1001, and record a decision.
5. Sign in as **Mei Ling** and open the wallet directory and analytics.

### Sample data notes

- The app uses a **fixed demo date of 30 November 2026** (`DemoClock`), so dates and "days left" values stay the same on every run.
- All data lives in memory. **Restarting the app resets everything** to the original sample data.

---

## 9. Running the Tests

```bash
./mvnw test
```

(Use `mvnw.cmd test` on Windows.)

| Test class | What it covers |
|---|---|
| `Scse3203Group04FahhApplicationTests` | The application context starts. |
| `M1M5PageTests` | Wallet, settings and insights pages render and behave correctly. |
| `ReconciliationServiceTests` | Reconciliation matching logic. |

Test reports are written to `target/surefire-reports/`.

---

## 10. Troubleshooting

| Problem | Likely cause | Fix |
|---|---|---|
| `release version 21 not supported` or `invalid target release: 21` | JDK older than 21 is being used. | Install JDK 21 or newer, then set `JAVA_HOME` to it and reopen the terminal. Verify with `java -version` and `./mvnw -v`. |
| `JAVA_HOME is not defined correctly` or `mvnw` cannot find Java | `JAVA_HOME` is missing or points to a wrong folder. | Set `JAVA_HOME` to the JDK folder (not the `bin` folder). Windows: System Properties > Environment Variables. Linux/macOS: `export JAVA_HOME=/path/to/jdk-21`. |
| `Permission denied: ./mvnw` | The wrapper script is not executable (common on Linux/macOS or after unzipping). | Run `chmod +x mvnw`. |
| Maven cannot download dependencies, or `Could not transfer artifact` | No internet, proxy, or firewall. | Check your connection. Behind a proxy, configure it in `~/.m2/settings.xml`. Then retry. |
| Build fails with odd errors after a failed download | Corrupted local Maven cache. | Delete the affected folder under `~/.m2/repository` (or the whole folder), then run again. |
| `Port 8080 was already in use` | Another program uses port 8080. | Stop that program, or run on another port (see "Change the port" above). On Windows, find it with `netstat -ano | findstr :8080`. |
| Page looks unstyled after pulling new changes | The browser cached the old CSS. | Hard refresh with `Ctrl + F5` (`Cmd + Shift + R` on macOS). Bump the `?v=` number on the stylesheet link in `fragments/layout.html` if it keeps happening. |
| Fonts look different, or the compliance charts are blank | No internet. Google Fonts and Chart.js load from a CDN. | Connect to the internet and refresh. |
| Login says "This is a customer account. Switch to the Customer tab." | The wrong role tab is selected. | Select the tab that matches the account (see the table in section 8). |
| Redirected to the login page or another page unexpectedly | Session expired, or the role cannot open that area. | Log in again with the correct role. Restarting the server also clears all sessions. |
| "Something went wrong" page (Error 500) | An exception in a controller, service or template. | Read the stack trace in the terminal. The first `Caused by:` line names the failing class or template expression. Common causes: a template calls a getter that does not exist, or a controller passes a model attribute the template does not receive. |
| "Page not found" page (Error 404) | The URL has no controller, or the link points to a page that is not built yet (see Known Limitations). | Check the URL against the controller mappings. |
| Data I created has disappeared | Data is in memory only. | Expected. Restarting the app resets all data. |
| Changes to templates or CSS do not show | The app is serving an older build. | Stop and re-run `./mvnw spring-boot:run`. If it still persists, run `./mvnw clean` first. |
| `NoSuchMethodError` or strange class errors after switching branches | Stale compiled classes in `target/`. | Run `./mvnw clean spring-boot:run`. |
| Tests fail after merging teammates' work | Method signatures changed (for example a service now takes the signed-in `User`). | Pull the latest code, update the callers, and run `./mvnw clean test`. |

---

## 11. Known Limitations

- This is a **prototype**. There is no database, no real bank or payment gateway, and no real authentication provider. Passwords are plain text sample data.
- Some sidebar entries are placeholders and show a "coming soon" toast or a Page not found page: Customer My Policies and Claims, Claims Officer claim assessment, Admin Access and limits, and Compliance Access.
- The notification bell is a placeholder.
- The Compliance area (`/compliance/**`) checks for a signed-in user in its controller. It is not yet covered by `AuthInterceptor` like the other roles, so adding it to the interceptor's path list in `WebConfig` is a recommended improvement.
- Charts on the compliance dashboard use illustrative numbers for the 7-day and 30-day views.
- The demo date is fixed, so time-based logic does not move with the real calendar.

---

## 12. Contributing Workflow

1. Create a branch per module or feature (for example `Module_3`).
2. Follow the package layout in [section 5](#5-project-structure-and-mvc-architecture): add classes by layer, not by module.
3. Keep business rules in `service` and `domain`. Keep controllers thin and templates free of logic.
4. Reuse the shared fragments in `templates/fragments/` for the sidebar, top bar and icons.
5. Run `./mvnw clean test` before opening a pull request.
6. Open a pull request into the main branch and ask a teammate to review it.

---

*SCSE3203 Special Topics, Group 04 (FAHH), Universiti Teknologi Malaysia.*
