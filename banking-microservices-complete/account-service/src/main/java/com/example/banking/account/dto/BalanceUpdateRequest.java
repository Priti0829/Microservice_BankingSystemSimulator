package com.example.banking.account.dto;

import jakarta.validation.constraints.NotNull;

public class BalanceUpdateRequest {
    @NotNull
    private Double balance;
    public Double getBalance(){ return balance; }
    public void setBalance(Double balance){ this.balance = balance; }
}
