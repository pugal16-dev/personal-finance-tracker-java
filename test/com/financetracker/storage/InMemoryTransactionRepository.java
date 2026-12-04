package com.financetracker.storage;

import java.util.LinkedHashMap;
import java.util.Map;

import com.financetracker.model.Transaction;

public class InMemoryTransactionRepository implements TransactionRepository {
    private final Map<Integer, Transaction> store = new LinkedHashMap<>();

    private int saveCount = 0;

    @Override
    public int loadAll(Map<Integer, Transaction> transactions) {

        transactions.putAll(store);
        int maxId = 0;
        for (int id : store.keySet()) {
            if (id > maxId) {
                maxId = id;
            }
        }
        return maxId + 1;

    }

    @Override
    public void saveAll(Map<Integer, Transaction> transactions) {
        store.clear();
        store.putAll(transactions);
        saveCount++;

    }

    public int getSaveCount() {
        return saveCount;
    }

    public void seed(Transaction tx){
       
        store.put( tx.getId(),tx);
    }

}
