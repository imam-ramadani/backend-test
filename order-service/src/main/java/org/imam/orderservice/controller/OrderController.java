package org.imam.orderservice.controller;

import lombok.extern.slf4j.Slf4j;
import org.imam.orderservice.dto.PaymentCallbackRequest;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/orders")
@Slf4j
public class OrderController {

    @PostMapping("/update")
    public void updateOrder(@RequestBody PaymentCallbackRequest request) {
        log.info("Order updated: {} → {}", request.getOrderId(), request.getStatus());
    }
}