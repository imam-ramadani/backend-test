package org.imam.notificationservice.dto;

import lombok.Data;

@Data
public class PaymentCallbackRequest {

    private String orderId;
    private String transactionId;
    private Double amount;
    private String status;

}
