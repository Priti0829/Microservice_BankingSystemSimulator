//package com.example.banking.notification.dto;
//
//public class NotificationRequest {
//
//    private String transactionId;
//    private String to;
//    private String message;
//
//    public NotificationRequest() {}
//
//    public NotificationRequest(String transactionId, String to, String message) {
//        this.transactionId = transactionId;
//        this.to = to;
//        this.message = message;
//    }
//
//    public String getTransactionId() { return transactionId; }
//    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }
//
//    public String getTo() { return to; }
//    public void setTo(String to) { this.to = to; }
//
//    public String getMessage() { return message; }
//    public void setMessage(String message) { this.message = message; }
//}


package com.example.banking.notification.dto;

import java.time.LocalDateTime;

public class NotificationRequest {

    private String transactionId;
    private String to;
    private String message;

    // Optional fields
    private String type;
    private Double amount;
    private String status;
    private LocalDateTime timestamp;

    public NotificationRequest() {
        this.timestamp = LocalDateTime.now(); // default to current time
    }

    public NotificationRequest(String transactionId, String to, String message) {
        this.transactionId = transactionId;
        this.to = to;
        this.message = message;
        this.timestamp = LocalDateTime.now();
    }

    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }

    public String getTo() { return to; }
    public void setTo(String to) { this.to = to; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
}
