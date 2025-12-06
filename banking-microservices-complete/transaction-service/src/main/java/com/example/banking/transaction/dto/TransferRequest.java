package com.example.banking.transaction.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class TransferRequest {
    @NotBlank
    private String sourceAccount;
    @NotBlank
    private String destinationAccount;
    @NotNull
    private Double amount;

    public TransferRequest() {}

    public TransferRequest(String sourceAccount, String destinationAccount, Double amount) {
        this.sourceAccount = sourceAccount;
        this.destinationAccount = destinationAccount;
        this.amount = amount;
    }

    public String getSourceAccount(){ return sourceAccount; }
    public void setSourceAccount(String sourceAccount){ this.sourceAccount = sourceAccount; }

    public String getDestinationAccount(){ return destinationAccount; }
    public void setDestinationAccount(String destinationAccount){ this.destinationAccount = destinationAccount; }

    public Double getAmount(){ return amount; }
    public void setAmount(Double amount){ this.amount = amount; }
}
