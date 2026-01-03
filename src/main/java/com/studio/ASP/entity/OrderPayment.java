package com.studio.ASP.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Data
@Table(name = "asp_mast_order")
public class OrderPayment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;  // Primary Key

    @Column(name = "booking_id")
    private String bookingId;

    @Column(name = "razorpay_order_id")
    private String razorPayOrderId;

    @Column(name = "razorpay_status")
    private String razorPayStatus;

    @Column(name = "advance_amount")
    private String advanceAmount;

    @Column(name = "status")
    private String status;
}
