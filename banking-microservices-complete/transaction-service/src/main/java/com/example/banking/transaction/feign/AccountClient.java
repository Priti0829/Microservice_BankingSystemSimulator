package com.example.banking.transaction.feign;

import com.example.banking.transaction.dto.APIResponse;
import com.example.banking.transaction.dto.AccountResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@FeignClient(name = "account-service", path = "/api/accounts")
public interface AccountClient {

    @GetMapping("/{accountNumber}")
    APIResponse<AccountResponse> getAccount(@PathVariable("accountNumber") String accountNumber);

    @PostMapping("/{accountNumber}/credit")
    APIResponse<AccountResponse> credit(@PathVariable String accountNumber, @RequestBody Map<String, Object> body);

    @PostMapping("/{accountNumber}/debit")
    APIResponse<AccountResponse> debit(@PathVariable String accountNumber, @RequestBody Map<String, Object> body);

    @PutMapping("/{accountNumber}/balance")
    APIResponse<AccountResponse> updateBalance(@PathVariable String accountNumber,
                                               @RequestBody Map<String, Object> body);
}
