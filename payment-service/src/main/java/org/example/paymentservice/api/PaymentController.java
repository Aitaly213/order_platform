package org.example.paymentservice.api;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.commonlibs.http.payment.CreatePaymentRequestDto;
import org.example.commonlibs.http.payment.CreatePaymentResponseDto;
import org.example.paymentservice.domain.PaymentService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;


    @PostMapping
    public CreatePaymentResponseDto createPayment(
            @RequestBody CreatePaymentRequestDto requestDto){

        log.info("Received payment {}",requestDto);

        return paymentService.makePayment(requestDto);

    }
}
