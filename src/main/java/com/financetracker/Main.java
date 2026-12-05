package com.financetracker;

import com.financetracker.service.FinanceService;
import com.financetracker.storage.TransactionRepository;
import com.financetracker.storage.CsvStorage;
import com.financetracker.ui.ConsoleUI;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {

        try (Scanner input = new Scanner(System.in)) {
            TransactionRepository storage = new CsvStorage("transactions.csv");

            FinanceService financeService = new FinanceService(storage);

            ConsoleUI ui = new ConsoleUI(input, financeService);
            ui.start();
        } catch (IllegalArgumentException e) {
            System.out.println("Failed: " + e.getMessage());
        }

    }

}