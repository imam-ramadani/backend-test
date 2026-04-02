package org.imam.javapaymentservice.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "payments",
        uniqueConstraints = @UniqueConstraint(columnNames = "transactionId"))
@Data
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String orderId;
    private String transactionId;
    private Double amount;
    private String status;
}