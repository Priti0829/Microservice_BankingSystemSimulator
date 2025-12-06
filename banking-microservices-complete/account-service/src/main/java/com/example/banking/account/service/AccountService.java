package com.example.banking.account.service;

import com.example.banking.account.dto.AccountRequest;
import com.example.banking.account.exception.AccountNotFoundException;
import com.example.banking.account.exception.InsufficientBalanceException;
import com.example.banking.account.model.Account;
import com.example.banking.account.repo.AccountRepository;

import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.util.Random;

@Service
public class AccountService {

    private final AccountRepository repo;
    private final MongoOperations mongo;
    private final Random random = new Random();

    public AccountService(AccountRepository repo, MongoOperations mongo) {
        this.repo = repo;
        this.mongo = mongo;
    }

    // CREATE ACCOUNT

    public Account createAccount(AccountRequest req) {

        String accountNumber = req.getAccountNumber();

        // Auto-generate if not provided
        if (accountNumber == null || accountNumber.isBlank()) {
            accountNumber = generateUniqueAccountNumber();
        }
        // Validate uniqueness if given by user
        else if (repo.existsByAccountNumber(accountNumber)) {
            throw new RuntimeException("Account number already exists: " + accountNumber);
        }

        Account acc = new Account(accountNumber, req.getHolderName());
        acc.setStatus("ACTIVE");
        return repo.save(acc);
    }

    // Generate a unique "ACCxxxxxx" number
    private String generateUniqueAccountNumber() {
        String accountNumber;
        do {
            accountNumber = "ACC" + (100000 + random.nextInt(900000));
        } while (repo.existsByAccountNumber(accountNumber));
        return accountNumber;
    }

    // FETCH ACCOUNT

    public Account getByAccountNumber(String accountNumber) {
        return repo.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(accountNumber));
    }

    // SET BALANCE (Direct Update)

    public Account setBalance(String accountNumber, Double balance) {
        Query query = new Query(Criteria.where("accountNumber").is(accountNumber));
        Update update = new Update().set("balance", balance);

        Account acc = mongo.findAndModify(query, update,
                FindAndModifyOptions.options().returnNew(true),
                Account.class);

        if (acc == null) throw new AccountNotFoundException(accountNumber);
        return acc;
    }

    // DEBIT (Atomic, Prevents negative balance)

    public Account debitIfSufficient(String accountNumber, Double amount) {

        Query query = new Query(
                Criteria.where("accountNumber").is(accountNumber)
                        .and("balance").gte(amount) // ensures sufficient balance BEFORE modifying
        );

        Update update = new Update().inc("balance", -amount);

        Account acc = mongo.findAndModify(query, update,
                FindAndModifyOptions.options().returnNew(true),
                Account.class);

        if (acc == null) throw new InsufficientBalanceException(accountNumber);
        return acc;
    }

    // CREDIT (Atomic)

    public Account credit(String accountNumber, Double amount) {

        Query query = new Query(Criteria.where("accountNumber").is(accountNumber));
        Update update = new Update().inc("balance", amount);

        Account acc = mongo.findAndModify(query, update,
                FindAndModifyOptions.options().returnNew(true),
                Account.class);

        if (acc == null) throw new AccountNotFoundException(accountNumber);
        return acc;
    }

    // CHANGE STATUS

    public void changeStatus(String accountNumber, String status) {

        Account acc = repo.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException(accountNumber));

        acc.setStatus(status.toUpperCase());
        repo.save(acc);
    }
}
