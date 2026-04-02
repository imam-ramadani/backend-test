package org.imam.javapaymentservice.controller;

import lombok.RequiredArgsConstructor;
import org.imam.javapaymentservice.dto.PaymentRequest;
import org.imam.javapaymentservice.dto.PaymentCallbackRequest;
import org.imam.javapaymentservice.service.PaymentService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService service;

    @PostMapping("/process")
    public String process(@RequestBody PaymentRequest request) {
        service.processPayment(request.getOrderId(), request.getAmount());
        return "Payment initiated";
    }

    @PostMapping("/callback")
    public String callback(@RequestBody PaymentCallbackRequest request) {
        service.handleCallback(request);
        return "Callback received";
    }
}