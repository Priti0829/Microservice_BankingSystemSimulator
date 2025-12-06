package com.example.banking.account.service;

import com.example.banking.account.exception.AccountNotFoundException;
import com.example.banking.account.model.Account;
import com.example.banking.account.repo.AccountRepository;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.data.mongodb.core.MongoOperations;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;

class AccountServiceTest {

    @Test
    void getByAccountNumber_notFound() {
        AccountRepository repo = Mockito.mock(AccountRepository.class);
        MongoOperations mongo = Mockito.mock(MongoOperations.class);
        Mockito.when(repo.findByAccountNumber("ACC999")).thenReturn(Optional.empty());
        AccountService srv = new AccountService(repo, mongo);
        assertThrows(AccountNotFoundException.class, () -> srv.getByAccountNumber("ACC999"));
    }

    @Test
    void createAccount_success() {
        AccountRepository repo = Mockito.mock(AccountRepository.class);
        MongoOperations mongo = Mockito.mock(MongoOperations.class);
        Mockito.when(repo.existsByAccountNumber("ACC1")).thenReturn(false);
        Mockito.when(repo.save(any(Account.class))).thenAnswer(i -> i.getArgument(0));
        AccountService srv = new AccountService(repo, mongo);
        var acc = srv.createAccount(new com.example.banking.account.dto.AccountRequest(){{
            setAccountNumber("ACC1"); setHolderName("Test");
        }});
        assertEquals("ACC1", acc.getAccountNumber());
    }
}
