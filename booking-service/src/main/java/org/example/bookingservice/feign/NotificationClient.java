package org.example.bookingservice.feign;

import org.example.bookingservice.DTO.EmailRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "notification-service")
public interface NotificationClient {
    @PostMapping("/mail/send")
    void sendEmail(@RequestBody EmailRequest emailRequest);
}
