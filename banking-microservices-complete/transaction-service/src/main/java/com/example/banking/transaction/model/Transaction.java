package com.example.banking.transaction.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "transactions")
public class Transaction {
    @Id
    private String id;
    private String transactionId;
    private String type;
    private Double amount;
    private Instant timestamp;
    private String status;
    private String sourceAccount;
    private String destinationAccount;

    public Transaction() {
        this.timestamp = Instant.now();
    }

    public Transaction(String transactionId, String type, Double amount, String status, String source, String dest){
        this.transactionId = transactionId;
        this.type = type;
        this.amount = amount;
        this.status = status;
        this.sourceAccount = source;
        this.destinationAccount = dest;
        this.timestamp = Instant.now();
    }

    // getters / setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTransactionId(){ return transactionId; }
    public void setTransactionId(String transactionId){ this.transactionId = transactionId; }

    public String getType(){ return type; }
    public void setType(String type){ this.type = type; }

    public Double getAmount(){ return amount; }
    public void setAmount(Double amount){ this.amount = amount; }

    public Instant getTimestamp() { return timestamp; }
    public void setTimestamp(Instant timestamp) { this.timestamp = timestamp; }

    public String getStatus(){ return status; }
    public void setStatus(String status){ this.status = status; }

    public String getSourceAccount(){ return sourceAccount; }
    public void setSourceAccount(String sourceAccount){ this.sourceAccount = sourceAccount; }

    public String getDestinationAccount(){ return destinationAccount; }
    public void setDestinationAccount(String destinationAccount){ this.destinationAccount = destinationAccount; }
}
