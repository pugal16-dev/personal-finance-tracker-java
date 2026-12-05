package com.financetracker.service;

import com.financetracker.exception.InvalidTransactionException;
import com.financetracker.model.Transaction;
import com.financetracker.model.TransactionType;
import com.financetracker.storage.InMemoryTransactionRepository;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.LocalDate;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;


class FinanceServiceTest {
    private InMemoryTransactionRepository fakeRepo;
    private FinanceService service;

    @BeforeEach
    void setUp() {
        fakeRepo = new InMemoryTransactionRepository();
        service = new FinanceService(fakeRepo);
    }

    @Test
    void addTransactions_calculateTotalsAndSavesTofakeRepo() throws InvalidTransactionException {
        service.addTransaction(LocalDate.of(2026, 12, 1), TransactionType.INCOME, "Salary", new BigDecimal("200000.00"),
                "");
        service.addTransaction(LocalDate.now(), TransactionType.EXPENSE, "food", new BigDecimal("200.50"), "Breakfast");

        assertEquals(new BigDecimal("200000.00"), service.getTotalIncome());
        assertEquals(new BigDecimal("200.50"), service.getTotalExpense());
        assertEquals(new BigDecimal("199799.50"), service.getNetBalance());

        assertEquals(2, fakeRepo.getSaveCount());

    }

    @Test
    void getCategoryWiseSpending_GroupByExpenseAndIgnoreIncome() throws InvalidTransactionException {

        service.addTransaction(LocalDate.now(), TransactionType.INCOME, "Salary", new BigDecimal("20000.1"), "income");
        service.addTransaction(LocalDate.of(2026, 12, 1), TransactionType.EXPENSE, "Food", new BigDecimal("200.10"),
                "Breakfast");
        service.addTransaction(LocalDate.of(2026, 12, 2), TransactionType.EXPENSE, "TeA", new BigDecimal("20.20"),
                "orning Tea");
        service.addTransaction(LocalDate.of(2026, 11, 1), TransactionType.EXPENSE, "Food", new BigDecimal("200"),
                "Breakfast");

        Map<String, BigDecimal> breakdown = service.getSpendingByCategory();

        assertEquals(2, breakdown.size());
        assertEquals(new BigDecimal("400.10"), breakdown.get("food"));
        assertEquals(new BigDecimal("20.20"), breakdown.get("tea"));

        assertEquals(4, fakeRepo.getSaveCount());

    }

    @Test
    void updateAndDeleteById() throws InvalidTransactionException {
        Transaction tx = service.addTransaction(LocalDate.now(), TransactionType.EXPENSE, "milk", new BigDecimal("200"),
                "");

        assertEquals(1, fakeRepo.getSaveCount());
        int txId = tx.getId();

        Transaction tx1 = service.updateTransactionDescription(txId, "Hot milk");
        int id1 = tx1.getId();
        assertEquals(2, fakeRepo.getSaveCount());

        assertEquals(txId, id1);
        assertEquals("Hot milk", tx1.getDescription());

        service.deleteTransaction(txId);
        assertTrue(service.getAllTransactions().isEmpty());
        assertEquals(3, fakeRepo.getSaveCount());

    }

    @Test
    void getTransactionFilteredByMonthAndInvalidFilterGuard() throws InvalidTransactionException {
        service.addTransaction(LocalDate.of(2025, 11, 12), TransactionType.EXPENSE, "milk", new BigDecimal("200"), "");
       service.addTransaction(LocalDate.of(2026, 11, 10), TransactionType.EXPENSE, "bus",
                new BigDecimal("2020"), "Travel");
        List<Transaction> byMonth = service.getTransactionsByMonth(2026, 11);
        assertEquals(1, byMonth.size());
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
          service.getTransactionsByMonth(2020, 19);
        });
        assertEquals("Month must be between 1 and 12. Received: 19", exception.getMessage());

    }

    @Test
    void idNotfoundException() {
        int id = 999;
        InvalidTransactionException exception = assertThrows(InvalidTransactionException.class, () -> {

            service.getTransactionById(id);

        });
        assertEquals("No transaction found with ID: " + id, exception.getMessage());
    }

    @Test
    void loadSeededRecords_advancesNextId() throws InvalidTransactionException {
        Transaction t1 = new Transaction(1, LocalDate.of(2026, 11, 11), TransactionType.EXPENSE, "car",
                new BigDecimal("200"), "");
        Transaction t2 = new Transaction(5, LocalDate.now(), TransactionType.EXPENSE, "Traval", new BigDecimal("150"),
                "trtr");
        fakeRepo.seed(t1);
        fakeRepo.seed(t2);
        FinanceService loadedService = new FinanceService(fakeRepo);

        Transaction tx = loadedService.addTransaction(LocalDate.now(), TransactionType.EXPENSE, "jim",
                new BigDecimal("200"), "");
        List<Transaction> getAll = loadedService.getAllTransactions();
        assertEquals(3, getAll.size());
        assertEquals(6, tx.getId());

    }
}
