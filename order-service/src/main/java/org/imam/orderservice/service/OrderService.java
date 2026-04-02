package org.imam.orderservice.service;

import lombok.RequiredArgsConstructor;
import org.imam.orderservice.dto.PaymentCallbackRequest;
import org.imam.orderservice.entity.Order;
import org.imam.orderservice.repository.OrderRepository;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository repository;

    public void updateOrder(PaymentCallbackRequest request) {
        Order order = repository.findByOrderId(request.getOrderId());

        if (order == null) return;

        if ("SUCCESS".equals(request.getStatus())) {
            order.setStatus("PAID");
        } else {
            order.setStatus("FAILED");
        }

        repository.save(order);
    }
}
