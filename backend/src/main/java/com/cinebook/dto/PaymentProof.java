package com.cinebook.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "Proof")
public record PaymentProof(
    String razorpay_order_id, String razorpay_payment_id, String razorpay_signature) {}
