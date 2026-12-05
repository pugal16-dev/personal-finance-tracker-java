# Personal Finance Tracker (Core Java CLI)

A command-line application for tracking personal income and expenses with automatic CSV persistence, keeping your transaction history saved to disk across restarts. Built in pure Core Java with zero external application frameworks, emphasizing layered architecture, Dependency Inversion, exact `BigDecimal` math, crash-proof input validation, and automated JUnit 5 unit testing.

## Features

- **Full Transaction CRUD:** Add transactions (with optional default-to-today date and optional description), view all records, find by ID, update descriptions, and delete records with `Y/N` confirmation.
- **Exact Financial Analytics:** Computes total income, total expenses, and net balance using `BigDecimal` with consistent 2-decimal precision.
- **Expense Breakdown & Filtering:** Aggregates spending per category (excluding income) and filters transactions by year and month.
- **Automatic CSV Persistence:** Loads saved transactions on startup, maintains auto-incrementing IDs, saves changes on every mutation, and safely handles empty descriptions or corrupt rows.
- **Crash-Proof CLI Input Handling:** Gracefully recovers from non-numeric entries, invalid dates, malformed amounts, unknown IDs, out-of-range months, and invalid menu selections without terminating the session.
- **Automated Unit Testing:** Covers domain validation rules, core service logic, calculations, state mutations, startup ID continuity, exception boundaries, and isolated `@TempDir` CSV persistence/corrupt-row recovery using JUnit 5.

## Architecture

The application follows a strict layered design with Dependency Inversion—high-level business logic depends on a storage abstraction rather than a concrete file implementation:

```text
Startup Wiring:  Main ──► CsvStorage (as TransactionRepository) ──► FinanceService ──► ConsoleUI
Runtime Flow:    User ──► ConsoleUI ──► FinanceService ──► TransactionRepository ◄── CsvStorage
                                              │
                                     model & exception

Test Flow:       FinanceServiceTest ──► FinanceService ──► TransactionRepository ◄── InMemoryTransactionRepository
                 TransactionTest    ──► Transaction (model validation & CSV serialization)
                 CsvStorageTest     ──► CsvStorage (@TempDir file I/O, overwrite & corrupt-row recovery)
```

### Project Structure

```text
├── src/
│   └── com/financetracker/
│       ├── Main.java
│       ├── exception/
│       │   └── InvalidTransactionException.java
│       ├── model/
│       │   ├── Transaction.java
│       │   └── TransactionType.java
│       ├── storage/
│       │   ├── CsvStorage.java
│       │   └── TransactionRepository.java
│       ├── service/
│       │   └── FinanceService.java
│       └── ui/
│           └── ConsoleUI.java
└── test/
    └── com/financetracker/
        ├── model/
        │   └── TransactionTest.java
        ├── service/
        │   └── FinanceServiceTest.java
        └── storage/
            ├── CsvStorageTest.java
            └── InMemoryTransactionRepository.java
```

### File Breakdown

| File | Responsibility |
| :--- | :--- |
| `Main.java` | Thin composition root. Opens `Scanner` inside `try-with-resources`, wires `CsvStorage` behind the `TransactionRepository` interface into `FinanceService`, injects `FinanceService` and `Scanner` into `ConsoleUI`, and starts the app loop. |
| `ConsoleUI.java` | Interactive CLI layer. Renders the menu, validates and retries terminal inputs, formats outputs, and routes actions to `FinanceService`. Has zero access to file I/O or internal collections. |
| `FinanceService.java` | Business logic and in-memory ledger (`LinkedHashMap`). Handles CRUD operations, exact `BigDecimal` totals, category rollups, and monthly filtering, calling `TransactionRepository` only on load and state mutations with zero knowledge of CSV files. |
| `TransactionRepository.java` | Storage interface defining the persistence contract (`loadAll` and `saveAll`), decoupling business logic from how data is stored. |
| `CsvStorage.java` | Concrete `TransactionRepository` implementation for file persistence. Reads from and writes to `transactions.csv` (or an injected `Path`), reconstructs `Transaction` objects, tracks the next available ID on load, and isolates file I/O from business rules. |
| `Transaction.java` | Core domain entity encapsulating validated transaction fields (`id`, `LocalDate`, `TransactionType`, `category`, `BigDecimal` amount, `description`), CSV serialization, and custom `toString()` formatting. |
| `TransactionType.java` | Enum defining valid transaction types (`INCOME`, `EXPENSE`) for type-safe comparisons. |
| `InvalidTransactionException.java` | Custom checked exception signaling domain validation errors (negative amounts, commas in text fields, blank categories) and missing-ID lookups. |
| `InMemoryTransactionRepository.java` | Lightweight RAM-backed `TransactionRepository` stub for testing. Tracks persistence call counts (`saveCount`) and supports pre-seeding records without touching disk. |
| `FinanceServiceTest.java` | JUnit 5 test suite covering totals, case-insensitive category aggregation, update/delete persistence, monthly filtering, startup ID continuity, and invalid-ID/month exceptions. |
| `TransactionTest.java` | JUnit 5 unit tests verifying `Transaction` constructor validation rules, normalization, `setDescription` constraints, and CSV serialization. |
| `CsvStorageTest.java` | JUnit 5 persistence tests using `@TempDir` to verify missing-file startup, save/load round-trips, file overwrites, and malformed/duplicate-row recovery without touching production CSV files. |

## Key Engineering Decisions

- **Dependency Inversion & Constructor Injection:** `FinanceService` depends on the `TransactionRepository` interface rather than `CsvStorage` directly. `Main` injects `CsvStorage` in production while unit tests inject `InMemoryTransactionRepository`, allowing storage backends to be swapped without modifying business logic.
- **Layered & Isolated Unit Testing:** Follows the Arrange–Act–Assert pattern across all non-UI layers—using `@BeforeEach` in-memory stubs for `FinanceService` and disposable `@TempDir` directories for `CsvStorage` so tests leave zero side effects on disk.
- **Exact Monetary Arithmetic:** Uses `BigDecimal` (constructed from `String` inputs, scaled to 2 decimal places with `RoundingMode.HALF_UP`) instead of `double` to prevent binary floating-point drift.
- **Encapsulation & Defensive Copying:** Keeps the in-memory `LinkedHashMap` private inside `FinanceService` and exposes records as fresh `List<Transaction>` copies, preserving insertion order while preventing external code from desyncing memory and disk.
- **CSV Data Integrity:** Rejects commas inside category and description fields at the validation layer, preserves blank optional descriptions during parsing, and only writes to disk after validation succeeds.
- **Scanner Buffer Safety:** Reads all CLI prompts via `nextLine().trim()` and parses explicitly inside retry helpers, avoiding `Scanner` newline-skipping bugs.

## Prerequisites & How to Run

- **Prerequisites:** Java Development Kit (JDK) 17 or higher.

### Compile & Run the Application (Windows PowerShell)

```powershell
javac -d out src\com\financetracker\exception\*.java src\com\financetracker\model\*.java src\com\financetracker\storage\*.java src\com\financetracker\service\*.java src\com\financetracker\ui\*.java src\com\financetracker\Main.java
java -cp out com.financetracker.Main
```

### Compile & Run the Application (macOS / Linux)

```bash
javac -d out src/com/financetracker/exception/*.java src/com/financetracker/model/*.java src/com/financetracker/storage/*.java src/com/financetracker/service/*.java src/com/financetracker/ui/*.java src/com/financetracker/Main.java
java -cp out com.financetracker.Main
```

> `transactions.csv` is created automatically in the project root directory on the first save.

### Running Unit Tests (JUnit 5)

1. **Download the JUnit Platform Console Standalone JAR into `lib/`:**

   **Windows PowerShell:**
   ```powershell
   New-Item -ItemType Directory -Force -Path lib | Out-Null
   Invoke-WebRequest -Uri "[https://repo1.maven.org/maven2/org/junit/platform/junit-platform-console-standalone/1.11.4/junit-platform-console-standalone-1.11.4.jar](https://repo1.maven.org/maven2/org/junit/platform/junit-platform-console-standalone/1.11.4/junit-platform-console-standalone-1.11.4.jar)" -OutFile "lib\junit-platform-console-standalone-1.11.4.jar"
   ```

   **macOS / Linux:**
   ```bash
   mkdir -p lib
   curl -L -o lib/junit-platform-console-standalone-1.11.4.jar [https://repo1.maven.org/maven2/org/junit/platform/junit-platform-console-standalone/1.11.4/junit-platform-console-standalone-1.11.4.jar](https://repo1.maven.org/maven2/org/junit/platform/junit-platform-console-standalone/1.11.4/junit-platform-console-standalone-1.11.4.jar)
   ```

2. **Compile `src/` + `test/` and execute the test suite:**

   **Windows PowerShell:**
   ```powershell
   javac -cp "lib\junit-platform-console-standalone-1.11.4.jar" -d out `
     src\com\financetracker\exception\*.java `
     src\com\financetracker\model\*.java `
     src\com\financetracker\storage\*.java `
     src\com\financetracker\service\*.java `
     src\com\financetracker\ui\*.java `
     src\com\financetracker\Main.java `
     test\com\financetracker\model\*.java `
     test\com\financetracker\storage\*.java `
     test\com\financetracker\service\*.java

   java -jar "lib\junit-platform-console-standalone-1.11.4.jar" execute --class-path out --scan-class-path
   ```

   **macOS / Linux:**
   ```bash
   javac -cp "lib/junit-platform-console-standalone-1.11.4.jar" -d out \
     src/com/financetracker/exception/*.java \
     src/com/financetracker/model/*.java \
     src/com/financetracker/storage/*.java \
     src/com/financetracker/service/*.java \
     src/com/financetracker/ui/*.java \
     src/com/financetracker/Main.java \
     test/com/financetracker/model/*.java \
     test/com/financetracker/storage/*.java \
     test/com/financetracker/service/*.java

   java -jar "lib/junit-platform-console-standalone-1.11.4.jar" execute --class-path out --scan-class-path
   ```

## Sample Terminal Session

```text
1.Add transaction
2.View all transactions
3.Find transaction by ID
4.Update transaction description
5.Delete transaction
6.View financial summary
7.View category-wise expense breakdown
8.Filter transactions by Year and Month
9.Exit

Enter the number: 1
Enter date in YYYY-MM-DD format or leave blank to set Today's date:
Enter the transaction type Either INCOME or EXPENSE: INCOME
Enter the category of transaction: Salary
Enter the amount: 25000.00
Enter the description(Optional): Monthly salary
Transaction added successfully: #1 | 2026-12-03 | INCOME | salary | Rs.25000.00 | Monthly salary

Enter the number: 6
Total Income: Rs. 25000.00
Total expense: Rs. 500.50
Net balance: Rs. 24499.50
```

## Future Enhancements

- Implement a `JdbcTransactionRepository` (PostgreSQL/MySQL) using the existing `TransactionRepository` interface to support multi-user database persistence without changing `FinanceService`.
- Support date-range filtering, sorting by amount or date, and monthly category budget alerts.