package com.financetracker.storage;

import com.financetracker.model.Transaction;

import  java.util.Map;

public interface  TransactionRepository {
    int loadAll(Map<Integer,Transaction> transaction);
    void saveAll(Map<Integer,Transaction> transaction);
        
    
    
}
