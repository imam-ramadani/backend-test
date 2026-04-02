package org.imam.javapaymentservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.imam.javapaymentservice.dto.PaymentCallbackRequest;
import org.imam.javapaymentservice.entity.Payment;
import org.imam.javapaymentservice.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {

    private final PaymentRepository repository;
    private final RestTemplate restTemplate;

    public void processPayment(String orderId, Double amount) {
        log.info("Processing payment for order {}", orderId);

        log.info("Waiting for callback from payment gateway...");
    }

    public void handleCallback(PaymentCallbackRequest request) {

        Optional<Payment> existing =
                repository.findByTransactionId(request.getTransactionId());

        if (existing.isPresent()) {
            log.info("Duplicate callback ignored: {}", request.getTransactionId());
            return;
        }

        Payment payment = new Payment();
        payment.setOrderId(request.getOrderId());
        payment.setTransactionId(request.getTransactionId());
        payment.setAmount(request.getAmount());
        payment.setStatus(request.getStatus());

        repository.save(payment);

        updateOrder(request);
        sendNotification(request);
    }

    private void updateOrder(PaymentCallbackRequest request) {
        try {
            restTemplate.postForObject(
                    "http://localhost:8082/orders/update",
                    request,
                    Void.class
            );
        } catch (Exception e) {
            log.error("Failed update order");
        }
    }

    private void sendNotification(PaymentCallbackRequest request) {
        try {
            restTemplate.postForObject(
                    "http://localhost:8083/notify",
                    request,
                    Void.class
            );
        } catch (Exception e) {
            log.error("Failed send notification");
        }
    }
}