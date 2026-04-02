package org.imam.notificationservice.controller;

import lombok.extern.slf4j.Slf4j;
import org.imam.notificationservice.dto.PaymentCallbackRequest;
import org.springframework.web.bind.annotation.*;

@RestController
@Slf4j
public class NotificationController {

    @PostMapping("/notify")
    public void notify(@RequestBody PaymentCallbackRequest request) {
        log.info("Sending notification for order: {}", request.getOrderId());
    }
}