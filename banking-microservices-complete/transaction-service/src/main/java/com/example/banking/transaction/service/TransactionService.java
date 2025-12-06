package com.example.banking.transaction.service;

import com.example.banking.transaction.dto.APIResponse;
import com.example.banking.transaction.dto.AccountResponse;
import com.example.banking.transaction.exception.InsufficientBalanceException;
import com.example.banking.transaction.exception.TransactionFailedException;
import com.example.banking.transaction.feign.AccountClient;
import com.example.banking.transaction.feign.NotificationClient;
import com.example.banking.transaction.model.Transaction;
import com.example.banking.transaction.repo.TransactionRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class TransactionService {

    private final AccountClient accountClient;
    private final NotificationClient notificationClient;
    private final TransactionRepository repo;
    private static final Logger log = LoggerFactory.getLogger(TransactionService.class);

    public TransactionService(AccountClient accountClient,
                              NotificationClient notificationClient,
                              TransactionRepository repo) {
        this.accountClient = accountClient;
        this.notificationClient = notificationClient;
        this.repo = repo;
    }

    // ------------------- DEPOSIT -------------------
    @CircuitBreaker(name = "accountService", fallbackMethod = "depositFallback")
    public Transaction deposit(String accountNumber, Double amount) {
        // create and persist pending tx first (so there's a record even if downstream fails)
        Transaction tx = createPendingTx("DEPOSIT", amount, null, accountNumber);
        repo.save(tx);

        try {
            AccountResponse acc = getAccountOrFail(accountNumber);
            checkAccountActive(acc, tx);

            accountClient.credit(accountNumber, Map.of("amount", amount));

            // mark success and save
            tx.setStatus("SUCCESS");
            tx.setTimestamp(Instant.now());
            repo.save(tx);

            // notify (best-effort)
            safeNotify(tx.getTransactionId(), accountNumber, "Deposit successful");

            return tx;
        } catch (InsufficientBalanceException | TransactionFailedException e) {
            // domain errors - persist failed status and propagate
            tx.setStatus("FAILED");
            tx.setTimestamp(Instant.now());
            repo.save(tx);

            log.warn("Deposit domain error for {}: {}", accountNumber, e.getMessage());
            throw e;
        } catch (Exception ex) {
            // any downstream error
            tx.setStatus("FAILED");
            tx.setTimestamp(Instant.now());
            repo.save(tx);

            log.error("Deposit failed for account {}: {}", accountNumber, ex.getMessage(), ex);
            throw new TransactionFailedException("Deposit failed", ex);
        }
    }

    // Fallback must match original params + Throwable
    public Transaction depositFallback(String accountNumber, Double amount, Throwable t) {
        Transaction tx = createFailedTx("DEPOSIT", amount, null, accountNumber);
        repo.save(tx);
        log.warn("Deposit fallback triggered for {}: {}", accountNumber, t == null ? "unknown" : t.getMessage());
        return tx;
    }

    // ------------------- WITHDRAW -------------------
    @CircuitBreaker(name = "accountService", fallbackMethod = "withdrawFallback")
    public Transaction withdraw(String accountNumber, Double amount) {
        Transaction tx = createPendingTx("WITHDRAW", amount, accountNumber, null);
        repo.save(tx);

        try {
            AccountResponse acc = getAccountOrFail(accountNumber);
            checkAccountActive(acc, tx);

            if (acc.getBalance() == null || acc.getBalance() < amount) {
                tx.setStatus("FAILED");
                tx.setTimestamp(Instant.now());
                repo.save(tx);
                throw new InsufficientBalanceException("Insufficient balance for account " + accountNumber);
            }

            accountClient.debit(accountNumber, Map.of("amount", amount));

            tx.setStatus("SUCCESS");
            tx.setTimestamp(Instant.now());
            repo.save(tx);

            safeNotify(tx.getTransactionId(), accountNumber, "Withdraw successful");
            return tx;
        } catch (InsufficientBalanceException | TransactionFailedException e) {
            tx.setStatus("FAILED");
            tx.setTimestamp(Instant.now());
            repo.save(tx);
            log.warn("Withdraw domain error for {}: {}", accountNumber, e.getMessage());
            throw e;
        } catch (Exception ex) {
            tx.setStatus("FAILED");
            tx.setTimestamp(Instant.now());
            repo.save(tx);
            log.error("Withdraw failed for account {}: {}", accountNumber, ex.getMessage(), ex);
            throw new TransactionFailedException("Withdraw failed", ex);
        }
    }

    public Transaction withdrawFallback(String accountNumber, Double amount, Throwable t) {
        Transaction tx = createFailedTx("WITHDRAW", amount, accountNumber, null);
        repo.save(tx);
        log.warn("Withdraw fallback triggered for {}: {}", accountNumber, t == null ? "unknown" : t.getMessage());
        return tx;
    }

    // ------------------- TRANSFER -------------------
    @CircuitBreaker(name = "accountService", fallbackMethod = "transferFallback")
    public Transaction transfer(String source, String dest, Double amount) {
        Transaction tx = createPendingTx("TRANSFER", amount, source, dest);
        repo.save(tx);

        try {
            AccountResponse srcAcc = getAccountOrFail(source);
            AccountResponse destAcc = getAccountOrFail(dest);

            checkAccountActive(srcAcc, tx);
            checkAccountActive(destAcc, tx);

            if (srcAcc.getBalance() == null || srcAcc.getBalance() < amount) {
                tx.setStatus("FAILED");
                tx.setTimestamp(Instant.now());
                repo.save(tx);
                throw new InsufficientBalanceException("Insufficient funds in source account " + source);
            }

            // perform debit then credit
            accountClient.debit(source, Map.of("amount", amount));
            accountClient.credit(dest, Map.of("amount", amount));

            tx.setStatus("SUCCESS");
            tx.setTimestamp(Instant.now());
            repo.save(tx);

            safeNotify(tx.getTransactionId(), source, "Transfer successful");
            safeNotify(tx.getTransactionId(), dest, "You received a transfer");

            return tx;
        } catch (InsufficientBalanceException | TransactionFailedException e) {
            tx.setStatus("FAILED");
            tx.setTimestamp(Instant.now());
            repo.save(tx);
            log.warn("Transfer domain error source={} dest={}: {}", source, dest, e.getMessage());
            throw e;
        } catch (Exception ex) {
            tx.setStatus("FAILED");
            tx.setTimestamp(Instant.now());
            repo.save(tx);
            log.error("Transfer failed: source={} dest={} cause={}", source, dest, ex.getMessage(), ex);
            throw new TransactionFailedException("Transfer failed", ex);
        }
    }

    public Transaction transferFallback(String source, String dest, Double amount, Throwable t) {
        Transaction tx = createFailedTx("TRANSFER", amount, source, dest);
        repo.save(tx);
        log.warn("Transfer fallback triggered: source={} dest={} cause={}", source, dest, t == null ? "unknown" : t.getMessage());
        return tx;
    }

    // ------------------- HELPERS -------------------
    private AccountResponse getAccountOrFail(String accountNumber) {
        try {
            APIResponse<AccountResponse> apiRes = accountClient.getAccount(accountNumber);
            if (apiRes == null || apiRes.getData() == null) {
                throw new TransactionFailedException("Account " + accountNumber + " not found or response empty");
            }
            return apiRes.getData();
        } catch (TransactionFailedException e) {
            // rethrow domain TransactionFailedException as-is
            throw e;
        } catch (Exception e) {
            log.error("Failed to fetch account {}: {}", accountNumber, e.getMessage(), e);
            // wrap downstream exception in TransactionFailedException to satisfy tests (Option A)
            throw new TransactionFailedException("Account " + accountNumber + " not reachable", e);
        }
    }

    private void checkAccountActive(AccountResponse acc, Transaction tx) {
        if (acc == null || acc.getStatus() == null || !"ACTIVE".equalsIgnoreCase(acc.getStatus())) {
            tx.setStatus("FAILED");
            tx.setTimestamp(Instant.now());
            repo.save(tx);
            throw new TransactionFailedException("Account " + (acc == null ? "unknown" : acc.getAccountNumber()) + " is not active");
        }
    }

    private Transaction createPendingTx(String type, Double amount, String source, String dest) {
        Transaction tx = new Transaction("TXN-" + UUID.randomUUID(), type, amount, "PENDING", source, dest);
        tx.setTimestamp(Instant.now());
        return tx;
    }

    private Transaction createFailedTx(String type, Double amount, String source, String dest) {
        Transaction tx = new Transaction("TXN-" + UUID.randomUUID(), type, amount, "FAILED", source, dest);
        tx.setTimestamp(Instant.now());
        return tx;
    }

    public void safeNotify(String transactionId, String to, String message) {
        try {
            if (notificationClient != null) {
                notificationClient.send(Map.of("transactionId", transactionId, "to", to, "message", message));
            } else {
                log.debug("Notification client not available for tx {}", transactionId);
            }
        } catch (Exception e) {
            log.warn("Notification failed for tx {} to {}: {}", transactionId, to, e.getMessage());
        }
    }

    public List<Transaction> getTransactionsForAccount(String accountNumber) {
        log.info("Fetching transactions for account: {}", accountNumber);
        List<Transaction> txs = repo.findByAccountNumber(accountNumber);
        log.info("Found {} transactions for account {}", txs == null ? 0 : txs.size(), accountNumber);
        return txs == null ? List.of() : txs;
    }

}
