package com.example.banking.transaction.service;

import com.example.banking.transaction.exception.InsufficientBalanceException;
import com.example.banking.transaction.exception.TransactionFailedException;
import com.example.banking.transaction.feign.AccountClient;
import com.example.banking.transaction.feign.NotificationClient;
import com.example.banking.transaction.model.Transaction;
import com.example.banking.transaction.repo.TransactionRepository;
import com.example.banking.transaction.dto.AccountResponse;
import com.example.banking.transaction.dto.APIResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TransactionServiceTest {

    private AccountClient accountClient;
    private NotificationClient notificationClient;
    private TransactionRepository repo;
    private TransactionService service;

    @BeforeEach
    void setup() {
        accountClient = mock(AccountClient.class);
        notificationClient = mock(NotificationClient.class);
        repo = mock(TransactionRepository.class);
        service = new TransactionService(accountClient, notificationClient, repo);

        when(repo.save(any(Transaction.class))).thenAnswer(i -> i.getArgument(0));
    }

    private APIResponse<AccountResponse> activeAccount(String accountNumber, double balance) {
        AccountResponse acc = new AccountResponse();
        acc.setAccountNumber(accountNumber);
        acc.setBalance(balance);
        acc.setStatus("ACTIVE");
        return new APIResponse<>(true, "Success", acc);
    }

    private APIResponse<AccountResponse> inactiveAccount(String accountNumber, double balance) {
        AccountResponse acc = new AccountResponse();
        acc.setAccountNumber(accountNumber);
        acc.setBalance(balance);
        acc.setStatus("INACTIVE");
        return new APIResponse<>(true, "Success", acc);
    }

    // ------------------ DEPOSIT ------------------
    @Test
    void deposit_success() {
        when(accountClient.getAccount("ACC1")).thenReturn(activeAccount("ACC1", 100.0));
        when(accountClient.credit(eq("ACC1"), any())).thenReturn(activeAccount("ACC1", 200.0));

        Transaction tx = service.deposit("ACC1", 100.0);

        assertEquals("DEPOSIT", tx.getType());
        assertEquals("SUCCESS", tx.getStatus());
        verify(notificationClient, times(1)).send(any());
    }

    @Test
    void deposit_accountNotActive_shouldFail() {
        when(accountClient.getAccount("ACC2")).thenReturn(inactiveAccount("ACC2", 100.0));

        TransactionFailedException ex = assertThrows(TransactionFailedException.class,
                () -> service.deposit("ACC2", 50.0));

        assertTrue(ex.getMessage().contains("is not active"));
    }

    @Test
    void deposit_accountNotFound_shouldFail() {
        when(accountClient.getAccount("ACC3")).thenThrow(new RuntimeException("Service down"));

        TransactionFailedException ex = assertThrows(TransactionFailedException.class,
                () -> service.deposit("ACC3", 50.0));

        assertTrue(ex.getCause() instanceof Exception);
    }

    // ------------------ WITHDRAW ------------------
    @Test
    void withdraw_success() {
        when(accountClient.getAccount("ACC1")).thenReturn(activeAccount("ACC1", 200.0));
        when(accountClient.debit(eq("ACC1"), any())).thenReturn(activeAccount("ACC1", 100.0));

        Transaction tx = service.withdraw("ACC1", 100.0);

        assertEquals("WITHDRAW", tx.getType());
        assertEquals("SUCCESS", tx.getStatus());
        verify(notificationClient, times(1)).send(any());
    }

    @Test
    void withdraw_insufficientBalance_shouldFail() {
        when(accountClient.getAccount("ACC1")).thenReturn(activeAccount("ACC1", 50.0));

        InsufficientBalanceException ex = assertThrows(InsufficientBalanceException.class,
                () -> service.withdraw("ACC1", 100.0));

        assertTrue(ex.getMessage().contains("Insufficient balance"));
    }

    @Test
    void withdraw_accountNotFound_shouldFail() {
        when(accountClient.getAccount("ACC4")).thenThrow(new RuntimeException("Service down"));

        TransactionFailedException ex = assertThrows(TransactionFailedException.class,
                () -> service.withdraw("ACC4", 50.0));

        assertTrue(ex.getCause() instanceof Exception);
    }

    // ------------------ TRANSFER ------------------
    @Test
    void transfer_success() {
        when(accountClient.getAccount("SRC")).thenReturn(activeAccount("SRC", 500.0));
        when(accountClient.getAccount("DST")).thenReturn(activeAccount("DST", 200.0));
        when(accountClient.debit(eq("SRC"), any())).thenReturn(activeAccount("SRC", 400.0));
        when(accountClient.credit(eq("DST"), any())).thenReturn(activeAccount("DST", 300.0));

        Transaction tx = service.transfer("SRC", "DST", 100.0);

        assertEquals("TRANSFER", tx.getType());
        assertEquals("SUCCESS", tx.getStatus());
        verify(notificationClient, times(2)).send(any());
    }

    @Test
    void transfer_insufficientFunds_shouldFail() {
        when(accountClient.getAccount("SRC")).thenReturn(activeAccount("SRC", 50.0));
        when(accountClient.getAccount("DST")).thenReturn(activeAccount("DST", 100.0));

        InsufficientBalanceException ex = assertThrows(InsufficientBalanceException.class,
                () -> service.transfer("SRC", "DST", 100.0));

        assertTrue(ex.getMessage().contains("Insufficient funds"));
    }

    @Test
    void transfer_destinationNotActive_shouldFail() {
        when(accountClient.getAccount("SRC")).thenReturn(activeAccount("SRC", 500.0));
        when(accountClient.getAccount("DST")).thenReturn(inactiveAccount("DST", 200.0));

        TransactionFailedException ex = assertThrows(TransactionFailedException.class,
                () -> service.transfer("SRC", "DST", 100.0));

        assertTrue(ex.getMessage().contains("is not active"));
    }

    @Test
    void transfer_sourceNotFound_shouldFail() {
        when(accountClient.getAccount("SRC")).thenThrow(new RuntimeException("Service down"));
        when(accountClient.getAccount("DST")).thenReturn(activeAccount("DST", 200.0));

        TransactionFailedException ex = assertThrows(TransactionFailedException.class,
                () -> service.transfer("SRC", "DST", 100.0));

        assertTrue(ex.getCause() instanceof Exception);
    }

    @Test
    void transfer_destinationNotFound_shouldFail() {
        when(accountClient.getAccount("SRC")).thenReturn(activeAccount("SRC", 500.0));
        when(accountClient.getAccount("DST")).thenThrow(new RuntimeException("Service down"));

        TransactionFailedException ex = assertThrows(TransactionFailedException.class,
                () -> service.transfer("SRC", "DST", 100.0));

        assertTrue(ex.getCause() instanceof Exception);
    }
}
