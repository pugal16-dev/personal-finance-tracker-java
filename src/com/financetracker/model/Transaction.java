package com.financetracker.model;

import java.time.LocalDate;

import com.financetracker.exception.InvalidTransactionException;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class Transaction {

    private final int id;
    private final LocalDate date;
    private final TransactionType type;
    private final String category;
    private final BigDecimal amount;
    private String description;

    public Transaction(int id, LocalDate date, TransactionType type, String category, BigDecimal amount,
            String description)
            throws InvalidTransactionException {
        this.id = validateId(id);
        this.date = validateDate(date);
        this.type = validateType(type);
        this.category = validateCategory(category);
        this.amount = validateAmount(amount);
        setDescription(description);

    }

    private int validateId(int id) throws InvalidTransactionException {
        if (id <= 0) {
            throw new InvalidTransactionException("Id should not be negative or zero.");
        }
        return id;

    }

    private LocalDate validateDate(LocalDate date) throws InvalidTransactionException {
        if (date == null || date.isAfter(LocalDate.now())) {
            throw new InvalidTransactionException("Date should not be null and no future date.");
        }
        return date;

    }

    private TransactionType validateType(TransactionType type) throws InvalidTransactionException {
        if (type == null) {
            throw new InvalidTransactionException("Transaction type must be Either INCOME Or EXPENSE.");
        }
        return type;
    }

    private String validateCategory(String category) throws InvalidTransactionException {
        if (category == null || category.trim().isEmpty() || category.contains(",")) {
            throw new InvalidTransactionException("Category should not be null or empty or contains (,).");
        }
        return category.trim().toLowerCase();
    }

    private BigDecimal validateAmount(BigDecimal amount) throws InvalidTransactionException {
        if (amount == null) {
            throw new InvalidTransactionException("Amount must be positive value.");
        }
        BigDecimal scaled = amount.setScale(2, RoundingMode.HALF_UP);

        if (scaled.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidTransactionException("Amount must be positive value.");
        }
        return scaled;
    }

    public void setDescription(String description) throws InvalidTransactionException {
        if (description == null || description.contains(",")) {
            throw new InvalidTransactionException("Description should not be null  or contains (,).");
        }
        this.description = description.trim();
    }

    public int getId() {
        return id;
    }

    public LocalDate getDate() {
        return date;
    }

    public TransactionType getType() {
        return type;
    }

    public String getCategory() {
        return category;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getDescription() {
        return description;
    }

    public String toCsv() {
        return id + "," + date + "," + type + "," + category + "," + amount.toPlainString() + "," + description;
    }

   @Override 
    public String toString() {
        return String.format("#%d | %s | %s | %s | Rs.%s | %s ", id, date, type, category, amount, description);
    }

}