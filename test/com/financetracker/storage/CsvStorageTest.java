package com.financetracker.storage;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;

import com.financetracker.exception.InvalidTransactionException;
import com.financetracker.model.Transaction;
import com.financetracker.model.TransactionType;
import java.util.LinkedHashMap;
import java.util.List;

public class CsvStorageTest {
    @TempDir
    Path tempDir;

    @Test
    void missingFile() {
        Path csvFile = tempDir.resolve("Missing.csv");
        CsvStorage obj = new CsvStorage(csvFile);
        LinkedHashMap<Integer, Transaction> transactions = new LinkedHashMap<>();
        int nextId = obj.loadAll(transactions);
        assertTrue(transactions.isEmpty());
        assertEquals(1, nextId);

    }

    @Test
    void saveAndLoad() throws InvalidTransactionException {
        Path csvFile = tempDir.resolve("test-transactions.csv");
        CsvStorage storage = new CsvStorage(csvFile);
        LinkedHashMap<Integer, Transaction> originalTransactions = new LinkedHashMap<>();
        originalTransactions.put(1, new Transaction(1, LocalDate.of(2026, 12, 5), TransactionType.INCOME, "Food",
                new BigDecimal("200.88"), " "));
        storage.saveAll(originalTransactions);
        LinkedHashMap<Integer, Transaction> loadedMap = new LinkedHashMap<>();
        int nextId = storage.loadAll(loadedMap);
        assertEquals(2, nextId);

        originalTransactions.put(5, new Transaction(5, LocalDate.of(2026, 12, 2), TransactionType.EXPENSE, " Travel  ",
                new BigDecimal("3000"), "trip "));
        storage.saveAll(originalTransactions);
        loadedMap.clear();

        nextId = storage.loadAll(loadedMap);
        assertEquals(6, nextId);
        assertEquals(2, loadedMap.size());
        assertTransactionEquals(originalTransactions.get(1), loadedMap.get(1));
        assertTransactionEquals(originalTransactions.get(5), loadedMap.get(5));

    }

    @Test
    void overWrite() throws InvalidTransactionException {
        CsvStorage storage = new CsvStorage(tempDir.resolve("test.transaction.csv"));
        LinkedHashMap<Integer, Transaction> originalTransaction = new LinkedHashMap<>();
        Transaction tx1 = new Transaction(1, LocalDate.of(2026, 12, 1), TransactionType.INCOME, "work",
                new BigDecimal("200"), "Bonus");
        Transaction tx2 = new Transaction(2, LocalDate.of(2026, 12, 2), TransactionType.EXPENSE, "bus travel",
                new BigDecimal("10"), " ");
        originalTransaction.put(tx1.getId(), tx1);
        originalTransaction.put(tx2.getId(), tx2);
        storage.saveAll(originalTransaction);
        LinkedHashMap<Integer, Transaction> loadedMap = new LinkedHashMap<>();
        storage.loadAll(loadedMap);
        assertEquals(2, loadedMap.size());

        originalTransaction.remove(2);

        storage.saveAll(originalTransaction);
        loadedMap.clear();
        int nextId = storage.loadAll(loadedMap);
        assertEquals(2, nextId);
        assertEquals(1, loadedMap.size());
        assertTransactionEquals(originalTransaction.get(1), loadedMap.get(1));

    }

    @Test
    void corruptRow() throws  IOException {
        Path csvFile = tempDir.resolve("test-transactions.csv");
        CsvStorage storage = new CsvStorage(csvFile);
        String line1 = "1,2026-12-03,INCOME,one time returns,10000.00,ff";
        String line2 = " 10,2026-12-03,EXPENSE,food,200.00,daily food";
        String line3 = "3,2026-12-03,EXPENSE";
        String line4 = "abc,,EXPENSE,food,50.00,bad";
        String line5 = "13,2026-11-11,EXPENSE,food,,bad";
        String line6 = "11,2026-11-11,EXPENSE,food,-100,bad";
        String line7 = "12,2026-11-11,ates,food,100.00,bad";
        String line8 = "1,2026-11-11,EXPENSE,food,100.00,duplicate";
        Files.write(csvFile, List.of(line1, "", line3, line4, line5, line6, line7, line2, line8));

        LinkedHashMap<Integer, Transaction> loadedMap = new LinkedHashMap<>();
        int nextId = storage.loadAll(loadedMap);
        assertEquals(2, loadedMap.size());
        assertEquals(11, nextId);

    }

    private void assertTransactionEquals(Transaction expected, Transaction actual) {
        assertNotNull(actual);
        assertEquals(expected.getId(), actual.getId());
        assertEquals(expected.getDate(), actual.getDate());
        assertEquals(expected.getType(), actual.getType());
        assertEquals(expected.getCategory(), actual.getCategory());
        assertEquals(expected.getAmount(), actual.getAmount());
        assertEquals(expected.getDescription(), actual.getDescription());
    }
}