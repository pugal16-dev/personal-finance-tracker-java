package com.financetracker.ui;

import java.math.BigDecimal;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.Scanner;

import com.financetracker.service.FinanceService;
import com.financetracker.exception.InvalidTransactionException;
import com.financetracker.model.Transaction;
import com.financetracker.model.TransactionType;

import java.util.List;
import java.util.Map;

public class ConsoleUI {
    private final FinanceService financeService;
    private final Scanner input;

    public ConsoleUI(Scanner input, FinanceService financeService) {
        if (input == null || financeService == null) {
            throw new IllegalArgumentException("Scanner or Financeservice is Null.");
        }

        this.input = input;
        this.financeService = financeService;
    }

    private void printMenu() {
        System.out.println();
        System.out.print("1.Add transaction");
        System.out.print("\n2.View all transactions");
        System.out.print("\n3.Find transaction by ID");
        System.out.print("\n4.Update transaction description");
        System.out.print("\n5.Delete transaction");
        System.out.print("\n6.View financial summary");
        System.out.print("\n7.View category-wise expense breakdown");
        System.out.print("\n8.Filter transactions by Year and Month");
        System.out.print("\n9.Exit");

    }

    private boolean readConfirmation(String prompt) {
        System.out.print(prompt);
        while (true) {
            System.out.print("\nEnter Y/N : ");

            String raw = input.nextLine().trim().toUpperCase();
            if (raw.equalsIgnoreCase("Y")) {

                return true;

            }
            if (raw.equals("N")) {
                return false;
            }

        }
    }

    private int readInt(String prompt) {
        while (true) {

            System.out.print(prompt);
            String raw = input.nextLine().trim();
            try {
                return Integer.parseInt(raw);
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Please enter digits only.\n");
            }
        }
    }

    private LocalDate readDate(String prompt) {
        while (true) {
            System.out.print(prompt);
            String strDate = input.nextLine().trim();
            try {
                if (!strDate.isEmpty()) {
                    LocalDate date = LocalDate.parse(strDate);
                    return date;
                }
                return LocalDate.now();

            } catch (DateTimeException e) {
                System.out.println("Follow the YYYY-MM-DD Date format.");
            }

        }

    }

    private TransactionType readType(String prompt) {
        while (true) {
            System.out.print(prompt);
            String type = input.nextLine().toUpperCase().trim();
            try {
                return TransactionType.valueOf(type);
            } catch (IllegalArgumentException e) {
                System.out.println("Transaction Type Either INCOME or EXPENSE. ");
            }
        }
    }

    private String readCategory(String prompt) {
        while(true){
        System.out.print(prompt);
        String category = input.nextLine().trim().toLowerCase();
        if (!(category.isEmpty() || category.contains(","))) {
            return category;
        }
        System.out.println("Category should not be empty or contains(,).");
    }
    }

    private BigDecimal readAmount(String prompt) {
        while (true) {
            System.out.print(prompt);
            String strAmount = input.nextLine().trim();
            try {
                BigDecimal amount = new BigDecimal(strAmount);
                if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                    System.out.println("Amount must be greater than zero.");
                    continue;
                }
                return amount;
            } catch (NumberFormatException e) {
                System.out.println("Invalid amount. Enter a valid number like 250.00.");
            }
        }
    }

    private String readDescription(String prompt) {
        System.out.print(prompt);
        String description = input.nextLine().trim();
        return description;
    }

    private void handleAddTransaction() {
        LocalDate date = readDate(
                "Enter date in YYYY-MM-DD format or leave blank to set Today's date: ");
        TransactionType type = readType("Enter the transaction type Either INCOME or EXPENSE: ");
        String category = readCategory("Enter the category of transaction: ");
        BigDecimal amount = readAmount("Enter the amount: ");
        String description = readDescription("Enter the description(Optional): ");
        try {
            Transaction tx = financeService.addTransaction(date, type, category, amount, description);
            System.out.println("Transaction added successfully: " + tx);
        } catch (InvalidTransactionException e) {
            System.out.println("Add transaction failed: " + e.getMessage());
        }

    }

    private void handleViewAllTransaction() {
        List<Transaction> transactions = financeService.getAllTransactions();
        if (transactions.isEmpty()) {
            System.out.println("No transactions found.");

        } else {
            for (Transaction tx : transactions) {
                System.out.println("Transaction: " + tx);
            }
            System.out.println("++++++END OF TRANSACTION++++++");
        }

    }

    private void handleGetTransactionByID() {
        int id = readInt("Enter transaction ID: ");

        try {
            Transaction transaction = financeService.getTransactionById(id);
            System.out.println("ID match found:" + transaction);

        } catch (InvalidTransactionException e) {
            System.out.println(e.getMessage());

        }
    }

    private void handleUpdateDescription() {
        int id = readInt("Enter the ID: ");
        String description = readDescription("\nEnter the description : ");
        try {
            Transaction tx = financeService.updateTransactionDescription(id, description);
            System.out.println("Description updated successfully: " + tx);
        } catch (InvalidTransactionException e) {
            System.out.println(e.getMessage());
            System.out.println();
        }

    }

    private void handleDeleteTransaction() {
        int id = readInt("Enter ID: ");
        try {
            Transaction transaction = financeService.getTransactionById(id);
            System.out.println("ID match found:" + transaction);

        } catch (InvalidTransactionException e) {
            System.out.println(e.getMessage());
            return;

        }

        boolean confirmation = readConfirmation("\nEnter Y for confirmation N for get back.");
        if (confirmation) {

            try {
                Transaction tx = financeService.deleteTransaction(id);
                System.out.println("Transaction deleted: " + tx);
            } catch (InvalidTransactionException e) {
                System.out.println(e.getMessage());

            }
        } else {
            System.out.println("Deletion process aborted.");
        }
    }

    private void handleFinancialSummary() {
        System.out.println("Total Income:Rs. " + financeService.getTotalIncome());
        System.out.println("Total expense:Rs. " + financeService.getTotalExpense());
        System.out.println("Net balance:Rs. " + financeService.getNetBalance());
    }

    private void handleCategoryWise() {
        Map<String, BigDecimal> categoryWiseSpending = financeService.getSpendingByCategory();
        if (categoryWiseSpending.isEmpty()) {
            System.out.println("No spending records found.");
        } else {
            for (Map.Entry<String, BigDecimal> entry : categoryWiseSpending.entrySet()) {
                System.out.println(entry.getKey() + " : Rs. " + entry.getValue());
            }
        }

    }

    private void handleFilterByMonth() {
        int year = readInt("\nEnter year: ");
        int month = readInt("\nEnter month: ");
        try {
            List<Transaction> monthWise = financeService.getTransactionsByMonth(year, month);
            if (monthWise.isEmpty()) {
                System.out.printf("%nNo transaction found for year: %d and month: %d%n", year, month);
            }
            for (Transaction tx : monthWise) {
                System.out.println("Transaction: " + tx);
            }
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    public void start() {
        boolean keepRunning = true;
        while (keepRunning) {
            printMenu();

            int menuOption = readInt("\nEnter the number: ");
            switch (menuOption) {
                case 1: {
                    handleAddTransaction();

                    break;

                }
                case 2: {
                    handleViewAllTransaction();
                    break;
                }
                case 3: {
                    handleGetTransactionByID();
                    break;
                }
                case 4: {
                    handleUpdateDescription();
                    break;
                }
                case 5: {
                    handleDeleteTransaction();
                    break;
                }
                case 6: {
                    handleFinancialSummary();
                    break;
                }
                case 7: {
                    handleCategoryWise();

                    break;
                }
                case 8: {
                    handleFilterByMonth();
                    break;
                }
                case 9: {
                    System.out.println("Goodbye.");
                    keepRunning = false;
                    break;

                }

                default: {
                    System.out.println("Enter a valid menu option.");
                    System.out.println();
                    break;
                }
            }

        }
    }
}
