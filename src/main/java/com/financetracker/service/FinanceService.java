package com.financetracker.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.financetracker.exception.InvalidTransactionException;
import com.financetracker.model.Transaction;
import com.financetracker.model.TransactionType;
import  com.financetracker.storage.TransactionRepository;



public class FinanceService{
    private final LinkedHashMap<Integer, Transaction> transactions = new LinkedHashMap<>();
    private final TransactionRepository storage;
    private int nextId;

    public FinanceService(TransactionRepository storage) {

        if (storage == null) {
            throw new IllegalArgumentException("Storage cannot be null.");
        }
        this.storage = storage;
        this.nextId = this.storage.loadAll(this.transactions);

    }

    public Transaction addTransaction(LocalDate date, TransactionType type, String category, BigDecimal amount,
            String description) throws InvalidTransactionException {

        Transaction tx = new Transaction(nextId, date, type, category, amount, description);
        transactions.put(nextId, tx);
        nextId++;
        storage.saveAll(transactions);
        return tx;

    }

    public List<Transaction> getAllTransactions() {
        return new ArrayList<>(transactions.values());
    }

    public Transaction getTransactionById(int id) throws InvalidTransactionException {
        Transaction tx = transactions.get(id);
        if (tx == null) {
            throw new InvalidTransactionException("No transaction found with ID: " + id);
        }
        return tx;
    }

    public Transaction updateTransactionDescription(int id, String description) throws InvalidTransactionException {

        Transaction tx = getTransactionById(id);
        tx.setDescription(description);
        storage.saveAll(transactions);
        return tx;
    }

    public Transaction deleteTransaction(int id) throws InvalidTransactionException {
        Transaction removed = transactions.remove(id);
        if (removed == null) {
            throw new InvalidTransactionException("No transaction found with ID: " + id);
        }
        storage.saveAll(transactions);
        return removed;
    }

    public BigDecimal getTotalIncome() {
        BigDecimal totalIncome = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        for (Transaction tx : transactions.values()) {
            if (tx.getType() == TransactionType.INCOME) {

                totalIncome = totalIncome.add(tx.getAmount());

            }

        }

        return totalIncome;
    }

    public BigDecimal getTotalExpense() {

        BigDecimal totalExpense = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        for (Transaction tx : transactions.values()) {
            if (tx.getType() == TransactionType.EXPENSE) {

                totalExpense = totalExpense.add(tx.getAmount());

            }

        }

        return totalExpense;
    }

    public BigDecimal getNetBalance() {
        BigDecimal totalIncome = getTotalIncome();
        BigDecimal totalExpense = getTotalExpense();
        BigDecimal netBalance = totalIncome.subtract(totalExpense);
        return netBalance;
    }

    public Map<String, BigDecimal> getSpendingByCategory() {
        LinkedHashMap<String, BigDecimal> categoryWiseSpendings = new LinkedHashMap<>();
        for (Transaction tx : transactions.values()) {
            if (tx.getType() == TransactionType.EXPENSE) {

                BigDecimal current = categoryWiseSpendings.getOrDefault(tx.getCategory(), BigDecimal.ZERO);
                categoryWiseSpendings.put(tx.getCategory(), current.add(tx.getAmount()));

            }
        }
        return categoryWiseSpendings;

    }

    public List<Transaction> getTransactionsByMonth(int year, int month) {
        if (month < 1 || month > 12) {
            throw new IllegalArgumentException("Month must be between 1 and 12. Received: " + month);
        }
        ArrayList<Transaction> monthWiseTransaction = new ArrayList<>();
        for (Transaction tx : transactions.values()) {
            if (tx.getDate().getYear() == year && tx.getDate().getMonthValue() == month) {
                monthWiseTransaction.add(tx);

            }
        }
        return monthWiseTransaction;
    }

}
