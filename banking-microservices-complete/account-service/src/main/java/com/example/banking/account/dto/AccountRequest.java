package com.example.banking.account.dto;

import jakarta.validation.constraints.NotBlank;

public class AccountRequest {
//    @NotBlank
    private String accountNumber;
    @NotBlank
    private String holderName;
    public String getAccountNumber(){ return accountNumber; }
    public void setAccountNumber(String accountNumber){ this.accountNumber = accountNumber; }
    public String getHolderName(){ return holderName; }
    public void setHolderName(String holderName){ this.holderName = holderName; }
}
