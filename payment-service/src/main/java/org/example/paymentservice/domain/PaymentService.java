package org.example.paymentservice.domain;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.commonlibs.http.payment.CreatePaymentRequestDto;
import org.example.commonlibs.http.payment.CreatePaymentResponseDto;
import org.example.commonlibs.http.payment.PaymentMethod;
import org.example.commonlibs.http.payment.PaymentStatus;
import org.example.paymentservice.domain.entities.PaymentEntitiesRepository;
import org.example.paymentservice.domain.entities.PaymentEntityMapper;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentEntitiesRepository repository;
    private final PaymentEntityMapper mapper;


    public CreatePaymentResponseDto makePayment(CreatePaymentRequestDto requestDto) {
        var found = repository.findByOrderId(requestDto.orderId());
        if (found.isPresent()) {
            log.info("Payment already exists for orderId={}", requestDto.orderId());
            return mapper.toResponseDto(found.get());
        }

        var entity = mapper.toEntity(requestDto);

        var status = requestDto.paymentMethod().equals(PaymentMethod.QR)
                ? PaymentStatus.PAYMENT_FAILED
                : PaymentStatus.PAYMENT_SUCCEEDED;

        entity.setPaymentStatus(status);

        var savedEntity = repository.save(entity);
        return mapper.toResponseDto(savedEntity);

    }
}
