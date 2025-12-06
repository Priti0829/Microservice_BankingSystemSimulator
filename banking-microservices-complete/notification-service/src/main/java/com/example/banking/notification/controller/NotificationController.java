//package com.example.banking.notification.controller;
//
//import com.example.banking.notification.dto.NotificationRequest;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//
//@RestController
//@RequestMapping("/api/notifications")
//public class NotificationController {
//
//    private final Logger log = LoggerFactory.getLogger(NotificationController.class);
//
//    @PostMapping("/send")
//    public ResponseEntity<Void> send(@RequestBody NotificationRequest request){
//        log.info("Notification received: txId={} to={} message={}", request.getTransactionId(), request.getTo(), request.getMessage());
//        return ResponseEntity.accepted().build();
//    }
//}


package com.example.banking.notification.controller;

import com.example.banking.notification.dto.NotificationRequest;
import com.example.banking.notification.dto.NotificationResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.UUID;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final Logger log = LoggerFactory.getLogger(NotificationController.class);

    @PostMapping("/send")
    public ResponseEntity<NotificationResponse> send(@RequestBody NotificationRequest request) {
        if (request.getTransactionId() == null || request.getTransactionId().isEmpty()
                || request.getTo() == null || request.getTo().isEmpty()
                || request.getMessage() == null || request.getMessage().isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(new NotificationResponse("ERROR", "transactionId, to, and message are required", null));
        }

        String notificationId = UUID.randomUUID().toString();

        log.info("Notification [{}] received: txId={} to={} message={}", notificationId,
                request.getTransactionId(), request.getTo(), request.getMessage());

        NotificationResponse response = new NotificationResponse(
                "SUCCESS",
                "Notification logged",
                notificationId
        );

        return ResponseEntity.accepted().body(response);
    }
}
