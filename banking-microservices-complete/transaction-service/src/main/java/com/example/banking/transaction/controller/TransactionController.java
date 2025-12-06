//package com.example.banking.transaction.controller;
//
//import com.example.banking.transaction.dto.DepositRequest;
//import com.example.banking.transaction.dto.TransferRequest;
//import com.example.banking.transaction.model.Transaction;
//import com.example.banking.transaction.service.TransactionService;
//import jakarta.validation.Valid;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.List;
//
//@RestController
//@RequestMapping("/api/transactions")
//public class TransactionController {
//
//    private final TransactionService srv;
//
//    public TransactionController(TransactionService srv){
//        this.srv = srv;
//    }
//
//    @PostMapping("/deposit")
//    public ResponseEntity<Transaction> deposit(@Valid @RequestBody DepositRequest req){
//        Transaction tx = srv.deposit(req.getAccountNumber(), req.getAmount());
//        return ResponseEntity.ok(tx);
//    }
//
//    @PostMapping("/withdraw")
//    public ResponseEntity<Transaction> withdraw(@Valid @RequestBody DepositRequest req){
//        Transaction tx = srv.withdraw(req.getAccountNumber(), req.getAmount());
//        return ResponseEntity.ok(tx);
//    }
//
//    @PostMapping("/transfer")
//    public ResponseEntity<Transaction> transfer(@Valid @RequestBody TransferRequest req){
//        Transaction tx = srv.transfer(req.getSourceAccount(), req.getDestinationAccount(), req.getAmount());
//        return ResponseEntity.ok(tx);
//    }
//
//    @GetMapping("/account/{accountNumber}")
//    public ResponseEntity<List<Transaction>> getAccountTransactions(@PathVariable String accountNumber){
//        return ResponseEntity.ok(srv.getTransactionsForAccount(accountNumber));
//    }
//}



package com.example.banking.transaction.controller;

import com.example.banking.transaction.dto.DepositRequest;
import com.example.banking.transaction.dto.TransferRequest;
import com.example.banking.transaction.model.Transaction;
import com.example.banking.transaction.service.TransactionService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService srv;
    private static final Logger log = LoggerFactory.getLogger(TransactionController.class);

    public TransactionController(TransactionService srv){
        this.srv = srv;
    }

    @PostMapping("/deposit")
    public ResponseEntity<Transaction> deposit(@Valid @RequestBody DepositRequest req){
        log.info("Deposit requested: account={} amount={}", req.getAccountNumber(), req.getAmount());
        Transaction tx = srv.deposit(req.getAccountNumber(), req.getAmount());
        return ResponseEntity.ok(tx);
    }

    @PostMapping("/withdraw")
    public ResponseEntity<Transaction> withdraw(@Valid @RequestBody DepositRequest req){
        log.info("Withdraw requested: account={} amount={}", req.getAccountNumber(), req.getAmount());
        Transaction tx = srv.withdraw(req.getAccountNumber(), req.getAmount());
        return ResponseEntity.ok(tx);
    }

    @PostMapping("/transfer")
    public ResponseEntity<Transaction> transfer(@Valid @RequestBody TransferRequest req){
        log.info("Transfer requested: source={} dest={} amount={}", req.getSourceAccount(), req.getDestinationAccount(), req.getAmount());
        Transaction tx = srv.transfer(req.getSourceAccount(), req.getDestinationAccount(), req.getAmount());
        return ResponseEntity.ok(tx);
    }

    @GetMapping("/account/{accountNumber}")
    public ResponseEntity<List<Transaction>> getAccountTransactions(@PathVariable String accountNumber){
        log.info("Fetch transactions for account={}", accountNumber);
        return ResponseEntity.ok(srv.getTransactionsForAccount(accountNumber));
    }
}
