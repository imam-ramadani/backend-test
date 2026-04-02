package org.imam.orderservice.dto;

import lombok.Data;

@Data
public class PaymentCallbackRequest {

    private String orderId;
    private String transactionId;
    private Double amount;
    private String status;

}
