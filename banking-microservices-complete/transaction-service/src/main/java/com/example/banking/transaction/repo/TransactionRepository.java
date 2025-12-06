package com.example.banking.transaction.repo;

import com.example.banking.transaction.model.Transaction;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.util.List;

public interface TransactionRepository extends MongoRepository<Transaction, String> {

    // Null-safe query to fetch transactions where account is source or destination
    @Query("{ $or: [ { sourceAccount: ?0 }, { destinationAccount: ?0 } ] }")
    List<Transaction> findByAccountNumber(String accountNumber);
}