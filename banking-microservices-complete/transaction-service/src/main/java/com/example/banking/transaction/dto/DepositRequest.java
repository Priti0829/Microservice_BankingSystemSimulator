package com.example.banking.transaction.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class DepositRequest {
    @NotBlank
    private String accountNumber;
    @NotNull
    private Double amount;

    public DepositRequest() {}

    public DepositRequest(String accountNumber, Double amount) {
        this.accountNumber = accountNumber;
        this.amount = amount;
    }

    public String getAccountNumber(){ return accountNumber; }
    public void setAccountNumber(String accountNumber){ this.accountNumber = accountNumber; }

    public Double getAmount(){ return amount; }
    public void setAmount(Double amount){ this.amount = amount; }
}
