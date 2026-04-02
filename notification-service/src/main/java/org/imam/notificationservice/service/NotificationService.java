package org.imam.notificationservice.service;

import lombok.extern.slf4j.Slf4j;
import org.imam.notificationservice.dto.PaymentCallbackRequest;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class NotificationService {

    public void notify(PaymentCallbackRequest request) {
        log.info("Notify user: order {} status {}",
                request.getOrderId(),
                request.getStatus());
    }
}
