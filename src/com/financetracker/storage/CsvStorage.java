package com.financetracker.storage;

import java.util.Map;

import com.financetracker.model.TransactionType;
import com.financetracker.exception.InvalidTransactionException;
import com.financetracker.model.Transaction;

import java.time.DateTimeException;
import java.time.LocalDate;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;

import java.io.BufferedReader;
import java.io.BufferedWriter;

import java.nio.file.Path;

public class CsvStorage implements TransactionRepository {
    private final File file;

    public CsvStorage(String filePath) {
        this.file = new File(filePath);
    }

    public CsvStorage(Path filPath) {
        this(filPath.toString());
    }

    @Override
    public int loadAll(Map<Integer, Transaction> transactions) {
        int nextId = 1;

        int skipedCount = 0;
        if (!file.exists()) {
            return nextId;

        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {

                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split(",", -1);
                if (parts.length != 6) {
                    skipedCount++;
                    System.out.println("Skipping malformed line: " + line);
                    continue;
                }

                try {
                    int id = Integer.parseInt(parts[0].trim());
                    if (transactions.containsKey(id)) {
                        skipedCount++;
                        System.out.println("Skipping duplicate ID: " + id);
                        continue;
                    }
                    LocalDate date = LocalDate.parse(parts[1].trim());
                    TransactionType type = TransactionType.valueOf(parts[2].trim().toUpperCase());
                    String category = parts[3].trim();
                    BigDecimal amount = new BigDecimal(parts[4].trim());
                    String description = parts[5].trim();

                    transactions.put(id, new Transaction(id, date, type, category, amount, description));
                    if (id >= nextId) {
                        nextId = id + 1;
                    }
                } catch (InvalidTransactionException | DateTimeException | IllegalArgumentException e) {
                    skipedCount++;
                    System.out.println("Skipping invalid record: " + e.getMessage());
                }

            }
        } catch (IOException e) {
            System.out.println("File reading failed.");
        }

        if (skipedCount > 0) {
            System.out.println("Total skipped invalid lines: " + skipedCount);
        }

        return nextId;
    }

    @Override
    public void saveAll(Map<Integer, Transaction> transactions) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file, false))) {
            for (Transaction tx : transactions.values()) {
                writer.write(tx.toCsv());
                writer.newLine();
            }

        } catch (IOException e) {
            System.out.println("Failed writing." + e.getMessage());
        }

    }

}
