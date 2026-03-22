package org.example.orderservice.api;

import org.example.commonlibs.http.payment.PaymentMethod;

public record OrderPaymentRequest(
        PaymentMethod paymentMethod
) {
}
