//package com.example.banking.transaction.feign;
//
//import org.springframework.cloud.openfeign.FeignClient;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestBody;
//
//import java.util.Map;
//
//@FeignClient(name = "notification-service", path = "/api/notifications")
//public interface NotificationClient {
//    @PostMapping("/send")
//    void send(@RequestBody Map<String, Object> body);
//}


package com.example.banking.transaction.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

@FeignClient(name = "notification-service", path = "/api/notifications")
public interface NotificationClient {
    @PostMapping("/send")
    void send(@RequestBody Map<String, Object> body);
}
