package com.financetracker.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import com.financetracker.exception.InvalidTransactionException;

import java.math.BigDecimal;
import java.time.LocalDate;

public class TransactionTest {

    private static final LocalDate VALID_DATE = LocalDate.of(2026, 12, 1);
    private static final BigDecimal VALID_AMOUNT = new BigDecimal("100.00");

    @Test
    void validateId() throws InvalidTransactionException {
        Transaction tx = new Transaction(1, VALID_DATE, TransactionType.EXPENSE, "food", VALID_AMOUNT, "null");
        assertEquals(1, tx.getId());

        InvalidTransactionException ex = assertThrows(InvalidTransactionException.class, () -> {
            new Transaction(-5, VALID_DATE, TransactionType.EXPENSE, "food", VALID_AMOUNT, " ");

        });
        assertEquals("Id should not be negative or zero.", ex.getMessage());
        InvalidTransactionException ex1 = assertThrows(InvalidTransactionException.class, () -> {
            new Transaction(0, VALID_DATE, TransactionType.EXPENSE, "food", VALID_AMOUNT, " ");

        });
        assertEquals("Id should not be negative or zero.", ex1.getMessage());

    }

    @Test
    void validateDate() throws InvalidTransactionException {
        Transaction tx = new Transaction(1, VALID_DATE, TransactionType.INCOME, "Food", VALID_AMOUNT, "");
        assertEquals(VALID_DATE, tx.getDate());
        InvalidTransactionException ex = assertThrows(InvalidTransactionException.class, () -> {
            new Transaction(1, LocalDate.now().plusDays(1), TransactionType.INCOME, "Food", VALID_AMOUNT, "");

        });
        assertTrue(ex.getMessage().toLowerCase().contains("future date"));
        InvalidTransactionException ex1 = assertThrows(InvalidTransactionException.class, () -> {
            new Transaction(1, null, TransactionType.INCOME, "Food", VALID_AMOUNT, "");

        });
        assertTrue(ex1.getMessage().toLowerCase().contains("null"));
    }

    @Test
    void validateType() throws InvalidTransactionException {
        Transaction tx = new Transaction(1, VALID_DATE,
                TransactionType.INCOME, "Food", VALID_AMOUNT, "");
        assertEquals(TransactionType.INCOME, tx.getType());
        InvalidTransactionException ex = assertThrows(InvalidTransactionException.class, () -> {
            new Transaction(1, VALID_DATE, null, "food", VALID_AMOUNT, "");

        });
        assertTrue(ex.getMessage().toLowerCase().contains("type"));

    }

    @Test
    void validateCategory() throws InvalidTransactionException {
        Transaction tx = new Transaction(1, VALID_DATE, TransactionType.INCOME, "Food", VALID_AMOUNT, "");
        assertEquals("food", tx.getCategory());
        Transaction tx1 = new Transaction(1, VALID_DATE, TransactionType.INCOME, " Food ", VALID_AMOUNT, "");
        assertEquals("food", tx1.getCategory());
        InvalidTransactionException ex = assertThrows(InvalidTransactionException.class, () -> {
            new Transaction(1, VALID_DATE, TransactionType.INCOME, null, VALID_AMOUNT, "");

        });
        assertTrue(ex.getMessage().toLowerCase().contains("category"));
        InvalidTransactionException ex1 = assertThrows(InvalidTransactionException.class, () -> {
            new Transaction(1, VALID_DATE, TransactionType.INCOME, "  ", VALID_AMOUNT, "");

        });
        assertTrue(ex1.getMessage().toLowerCase().contains("category"));
        InvalidTransactionException ex2 = assertThrows(InvalidTransactionException.class, () -> {
            new Transaction(1, VALID_DATE, TransactionType.INCOME, "food,food", VALID_AMOUNT, "");

        });
        assertTrue(ex2.getMessage().toLowerCase().contains("category"));

    }

    @Test
    void validateAmount() throws InvalidTransactionException {
        Transaction tx = new Transaction(1, VALID_DATE, TransactionType.INCOME, "Food", VALID_AMOUNT, "");
        assertEquals(new BigDecimal("100.00"), tx.getAmount());
        Transaction tx1 = new Transaction(1, VALID_DATE, TransactionType.INCOME, "Food", new BigDecimal("100"), "");

        assertEquals(new BigDecimal("100.00"), tx1.getAmount());
        InvalidTransactionException ex = assertThrows(InvalidTransactionException.class, () -> {
            new Transaction(1, VALID_DATE, TransactionType.INCOME, "Food", BigDecimal.ZERO, "");

        });
        assertTrue(ex.getMessage().toLowerCase().contains("amount"));
        InvalidTransactionException ex1 = assertThrows(InvalidTransactionException.class, () -> {
            new Transaction(1, VALID_DATE, TransactionType.INCOME, "Food", new BigDecimal("-100.00"), "");

        });
        assertTrue(ex1.getMessage().toLowerCase().contains("amount"));
        InvalidTransactionException ex2 = assertThrows(InvalidTransactionException.class, () -> {
            new Transaction(1, VALID_DATE, TransactionType.INCOME, "Food", null, "");

        });
        assertTrue(ex2.getMessage().toLowerCase().contains("amount"));

    }

    @Test
    void validateDescription() throws InvalidTransactionException {
        Transaction tx = new Transaction(1, VALID_DATE, TransactionType.INCOME, "Food", VALID_AMOUNT, "hello hello");
        assertEquals("hello hello", tx.getDescription());

        InvalidTransactionException exNull = assertThrows(InvalidTransactionException.class, () -> {
            new Transaction(1, VALID_DATE, TransactionType.INCOME, "Food", VALID_AMOUNT, null);

        });
        assertTrue(exNull.getMessage().toLowerCase().contains("description"));
        InvalidTransactionException exComma = assertThrows(InvalidTransactionException.class, () -> {
            new Transaction(1, VALID_DATE, TransactionType.INCOME, "Food", VALID_AMOUNT, "milk, coco");

        });
        assertTrue(exComma.getMessage().toLowerCase().contains("description"));
        InvalidTransactionException exDecs = assertThrows(InvalidTransactionException.class, () -> {
            tx.setDescription("hello,hello");
        });
        assertTrue(exDecs.getMessage().toLowerCase().contains("description"));

        assertEquals("hello hello", tx.getDescription());
        tx.setDescription(" update note ");
        assertEquals("update note", tx.getDescription());

    }

    @Test
    void validateCsv() throws InvalidTransactionException {
        Transaction tx = new Transaction(1, VALID_DATE, TransactionType.EXPENSE, "food", VALID_AMOUNT, "ytt");
        assertEquals("1,2026-12-01,EXPENSE,food,100.00,ytt", tx.toCsv());

    }

}