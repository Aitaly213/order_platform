package org.example.commonlibs.kafka;

import lombok.Builder;
import org.example.commonlibs.http.payment.PaymentMethod;

import java.math.BigDecimal;

@Builder
public record OrderPaidEvent(
        Long orderId,
        Long paymentId,
        BigDecimal amount,
        PaymentMethod paymentMethod
) {
}
