# Personal Finance Tracker (Core Java CLI)

A command-line application for tracking personal income and expenses with automatic CSV persistence, keeping your transaction history saved to disk across restarts. Built in pure Core Java with zero external frameworks, emphasizing layered architecture, exact `BigDecimal` math, and crash-proof input validation.

## Features

- **Full Transaction CRUD:** Add transactions (with optional default-to-today date and optional description), view all records, find by ID, update descriptions, and delete records with `Y/N` confirmation.
- **Exact Financial Analytics:** Computes total income, total expenses, and net balance using `BigDecimal` with consistent 2-decimal precision.
- **Expense Breakdown & Filtering:** Aggregates spending per category (excluding income) and filters transactions by year and month.
- **Automatic CSV Persistence:** Loads saved transactions on startup, maintains auto-incrementing IDs, saves changes on every mutation, and safely handles empty descriptions or corrupt rows.
- **Crash-Proof CLI Input Handling:** Gracefully recovers from non-numeric entries, invalid dates, malformed amounts, unknown IDs, out-of-range months, and invalid menu selections without terminating the session.

## Architecture

The application follows a strict layered design with Dependency Inversion—high-level business logic depends on a storage abstraction rather than a concrete file implementation:

```text
Startup Wiring:  Main ──► CsvStorage (as TransactionRepository) ──► FinanceService ──► ConsoleUI
Runtime Flow:    User ──► ConsoleUI ──► FinanceService ──► TransactionRepository ◄── CsvStorage
                                              │
                                     model & exception
```

### Project Structure

```text
src/
└── com/financetracker/
    ├── Main.java
    ├── exception/
    │   └── InvalidTransactionException.java
    ├── model/
    │   ├── Transaction.java
    │   └── TransactionType.java
    ├── storage/
    │   ├── CsvStorage.java
    │   └── TransactionRepository.java
    ├── service/
    │   └── FinanceService.java
    └── ui/
        └── ConsoleUI.java
```

### File Breakdown

| File | Responsibility |
| :--- | :--- |
| `Main.java` | Thin composition root. Opens `Scanner` inside `try-with-resources`, wires `CsvStorage` behind the `TransactionRepository` interface into `FinanceService`, injects `FinanceService` and `Scanner` into `ConsoleUI`, and starts the app loop. |
| `ConsoleUI.java` | Interactive CLI layer. Renders the menu, validates and retries terminal inputs, formats outputs, and routes actions to `FinanceService`. Has zero access to file I/O or internal collections. |
| `FinanceService.java` | Business logic and in-memory ledger (`LinkedHashMap`). Handles CRUD operations, exact `BigDecimal` totals, category rollups, and monthly filtering, calling `TransactionRepository` only on load and state mutations with zero knowledge of CSV files. |
| `TransactionRepository.java` | Storage interface defining the persistence contract (`loadAll` and `saveAll`), decoupling business logic from how data is stored. |
| `CsvStorage.java` | Concrete `TransactionRepository` implementation for file persistence. Reads from and writes to `transactions.csv`, reconstructs `Transaction` objects, tracks the next available ID on load, and isolates file I/O from business rules. |
| `Transaction.java` | Core domain entity encapsulating validated transaction fields (`id`, `LocalDate`, `TransactionType`, `category`, `BigDecimal` amount, `description`), CSV serialization, and custom `toString()` formatting. |
| `TransactionType.java` | Enum defining valid transaction types (`INCOME`, `EXPENSE`) for type-safe comparisons. |
| `InvalidTransactionException.java` | Custom checked exception signaling domain validation errors (negative amounts, commas in text fields, blank categories) and missing-ID lookups. |

## Key Engineering Decisions

- **Dependency Inversion & Constructor Injection:** `FinanceService` depends on the `TransactionRepository` interface rather than `CsvStorage` directly. `Main` injects the concrete `CsvStorage` implementation at startup, allowing storage backends to be swapped without modifying business logic.
- **Exact Monetary Arithmetic:** Uses `BigDecimal` (constructed from `String` inputs, scaled to 2 decimal places with `RoundingMode.HALF_UP`) instead of `double` to prevent binary floating-point drift.
- **Encapsulation & Defensive Copying:** Keeps the in-memory `LinkedHashMap` private inside `FinanceService` and exposes records as fresh `List<Transaction>` copies, preserving insertion order while preventing external code from desyncing memory and disk.
- **CSV Data Integrity:** Rejects commas inside category and description fields at the validation layer, preserves blank optional descriptions during parsing, and only writes to disk after validation succeeds.
- **Scanner Buffer Safety:** Reads all CLI prompts via `nextLine().trim()` and parses explicitly inside retry helpers, eliminating `Scanner` newline-skipping bugs.

## Prerequisites & How to Run

- **Prerequisites:** Java Development Kit (JDK) 17 or higher.

### Compile & Run (Windows PowerShell)

```powershell
javac -d out src\com\financetracker\exception\*.java src\com\financetracker\model\*.java src\com\financetracker\storage\*.java src\com\financetracker\service\*.java src\com\financetracker\ui\*.java src\com\financetracker\Main.java
java -cp out com.financetracker.Main
```

### Compile & Run (macOS / Linux)

```bash
javac -d out src/com/financetracker/exception/*.java src/com/financetracker/model/*.java src/com/financetracker/storage/*.java src/com/financetracker/service/*.java src/com/financetracker/ui/*.java src/com/financetracker/Main.java
java -cp out com.financetracker.Main
```

> `transactions.csv` is created automatically in the project root directory on the first save.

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

- Add JUnit 5 unit tests using an in-memory `TransactionRepository` stub to test `Transaction` validation and `FinanceService` edge cases without disk I/O.
- Implement a `JdbcTransactionRepository` (PostgreSQL/MySQL) using the existing `TransactionRepository` interface to support multi-user database persistence without changing `FinanceService`.
- Support date-range filtering, sorting by amount or date, and monthly category budget alerts.