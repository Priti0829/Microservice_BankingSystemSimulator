package com.example.banking.transaction.dto;

public class AccountResponse {
    private String accountNumber;
    private Double balance;
    private String status;

    public String getAccountNumber() { return accountNumber; }
    public Double getBalance() { return balance; }
    public String getStatus() { return status; }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public void setBalance(Double balance) {
        this.balance = balance;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
