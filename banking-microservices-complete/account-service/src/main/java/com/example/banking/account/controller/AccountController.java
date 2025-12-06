package com.example.banking.account.controller;

import com.example.banking.account.dto.AccountRequest;
import com.example.banking.account.dto.BalanceUpdateRequest;
import com.example.banking.account.model.Account;
import com.example.banking.account.service.AccountService;
import com.example.banking.account.util.APIResponse;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService srv;
    private static final Logger log = LoggerFactory.getLogger(AccountController.class);

    public AccountController(AccountService srv) {
        this.srv = srv;
    }

    @PostMapping
    public ResponseEntity<APIResponse<Account>> create(@Valid @RequestBody AccountRequest req) {
        log.info("Creating account: {}", req.getAccountNumber());
        Account acc = srv.createAccount(req);
        return ResponseEntity.status(201).body(new APIResponse<>(true, "Account created", acc));
    }

    @GetMapping("/{accountNumber}")
    public ResponseEntity<APIResponse<Account>> get(@PathVariable String accountNumber) {
        log.info("Fetching account: {}", accountNumber);
        Account acc = srv.getByAccountNumber(accountNumber);
        return ResponseEntity.ok(new APIResponse<>(true, "Account fetched", acc));
    }

    @PutMapping("/{accountNumber}/balance")
    public ResponseEntity<APIResponse<Account>> setBalance(@PathVariable String accountNumber,
                                                           @Valid @RequestBody BalanceUpdateRequest req) {
        log.info("Updating balance for account: {}", accountNumber);
//        try {
//            Thread.sleep(5000);  // 5000 milliseconds = 5 seconds
//        } catch (InterruptedException e) {
//            Thread.currentThread().interrupt();
//            log.error("Thread interrupted during sleep", e);
//        }

        Account acc = srv.setBalance(accountNumber, req.getBalance());
        return ResponseEntity.ok(new APIResponse<>(true, "Balance updated", acc));
    }

    @PostMapping("/{accountNumber}/debit")
    public ResponseEntity<APIResponse<Account>> debit(@PathVariable String accountNumber,
                                                      @RequestBody java.util.Map<String, Object> body) {
        Double amount = Double.valueOf(body.get("amount").toString());
        Account acc = srv.debitIfSufficient(accountNumber, amount);
        return ResponseEntity.ok(new APIResponse<>(true, "Debited successfully", acc));
    }

    @PostMapping("/{accountNumber}/credit")
    public ResponseEntity<APIResponse<Account>> credit(@PathVariable String accountNumber,
                                                       @RequestBody java.util.Map<String, Object> body) {
        Double amount = Double.valueOf(body.get("amount").toString());
        Account acc = srv.credit(accountNumber, amount);
        return ResponseEntity.ok(new APIResponse<>(true, "Credited successfully", acc));
    }

    @PutMapping("/{accountNumber}/status")
    public ResponseEntity<APIResponse<Void>> changeStatus(@PathVariable String accountNumber,
                                                          @RequestBody java.util.Map<String, String> body) {
        srv.changeStatus(accountNumber, body.get("status"));
        return ResponseEntity.ok(new APIResponse<>(true, "Status updated", null));
    }
}
