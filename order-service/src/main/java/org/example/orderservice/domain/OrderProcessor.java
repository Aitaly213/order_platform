package org.example.orderservice.domain;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.commonlibs.http.order.CreateOrderDtoRequest;
import org.example.commonlibs.http.order.OrderDto;
import org.example.commonlibs.http.order.OrderStatus;
import org.example.commonlibs.http.payment.CreatePaymentRequestDto;
import org.example.commonlibs.http.payment.CreatePaymentResponseDto;
import org.example.commonlibs.http.payment.PaymentStatus;
import org.example.commonlibs.kafka.DeliveryAssignedEvent;
import org.example.commonlibs.kafka.OrderPaidEvent;
import org.example.orderservice.api.OrderPaymentRequest;
import org.example.orderservice.domain.db.OrderEntityMapper;
import org.example.orderservice.domain.db.OrderJpaRepository;
import org.example.orderservice.domain.db.entities.OrderEntity;
import org.example.orderservice.domain.db.entities.OrderItemEntity;
import org.example.orderservice.external.PaymentHttpClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.concurrent.ThreadLocalRandom;

@Slf4j
@RequiredArgsConstructor
@Service
public class OrderProcessor {

    private final OrderJpaRepository orderJpaRepository;
    private final OrderEntityMapper orderMapper;
    private final PaymentHttpClient paymentHttpClient;
    private final KafkaTemplate<Long, OrderPaidEvent> kafkaTemplate;

    @Value("${order-paid-topic}")
    private String orderPaidTopic;

    public OrderDto create(CreateOrderDtoRequest orderDto) {
        var entity = orderMapper.toEntityFromRequest(orderDto);
        calculatePricingForOrder(entity);
        entity.setOrderStatus(OrderStatus.PENDING_PAYMENT);
        var saved = orderJpaRepository.save(entity);
        log.info("Order created successfully - id: {}, customerId: {}, address: {}, totalAmount: {}, status: {}, items: {}",
                saved.getId(),
                saved.getCustomerId(),
                saved.getAddress(),
                saved.getTotalAmount(),
                saved.getOrderStatus(),
                saved.getItems().stream()
                        .map(item -> String.format("%s(qty:%d, price:%s)", item.getName(), item.getAmountOfItems(), item.getPriceAtPurchase()))
                        .toList());
        return orderMapper.toOrderDto(saved);
    }

    public OrderDto findById(Long id) {
        var order = orderJpaRepository.findById(id).orElseThrow(() ->
                new EntityNotFoundException("Not found order by id")
        );


        return orderMapper.toOrderDto(order);
    }

    private void calculatePricingForOrder(OrderEntity entity) {
        BigDecimal totalPrice = BigDecimal.ZERO;
        for (OrderItemEntity item : entity.getItems()) {
            var randomPrice = ThreadLocalRandom.current().nextDouble(100, 5000);
            item.setPriceAtPurchase(BigDecimal.valueOf(randomPrice));

            totalPrice = item.getPriceAtPurchase()
                    .multiply(BigDecimal.valueOf(item.getAmountOfItems()))
                    .add(totalPrice);
        }
        entity.setTotalAmount(totalPrice);
    }


    public OrderDto processPayment(Long id, OrderPaymentRequest orderPaymentRequest) {

        var entity = orderMapper.toEntityFromOrderDto(findById(id));

        log.info("STATUS IS = {}", entity.getOrderStatus());

        if (!entity.getOrderStatus().equals(OrderStatus.PENDING_PAYMENT)) {
            throw new RuntimeException("Order must be in status PENDING_PAYMENT");
        }

        var response = paymentHttpClient.createPayment(
                CreatePaymentRequestDto.builder()
                        .orderId(id)
                        .paymentMethod(orderPaymentRequest.paymentMethod())
                        .amount(entity.getTotalAmount())
                        .build()
        );

        var status = response.paymentStatus().equals(PaymentStatus.PAYMENT_SUCCEEDED) ?
                OrderStatus.PAID
                : OrderStatus.PAYMENT_FAILED;



            entity.setOrderStatus(status);

        var saved = orderJpaRepository.save(entity);

        sendOrderPaidEvent(saved, response);

        return orderMapper.toOrderDto(saved);
    }

    private void sendOrderPaidEvent(
            OrderEntity entity,
            CreatePaymentResponseDto responseDto
    ) {
        kafkaTemplate.send(
                orderPaidTopic,
                entity.getId(),
                OrderPaidEvent.builder()
                        .orderId(entity.getId())
                        .amount(entity.getTotalAmount())
                        .paymentMethod(responseDto.paymentMethod())
                        .paymentId(responseDto.paymentId())
                        .build()
        ).thenAccept(result -> {
            log.info("Successfully sent OrderPaidEvent for orderId: {} to topic: {}", entity.getId(), orderPaidTopic);
        });
    }


    @Transactional
    public void processDeliveryAssigned(DeliveryAssignedEvent event) {
        var order = orderJpaRepository.findById(event.orderId()).orElseThrow(() ->
                new EntityNotFoundException("Not found order by id")
                );
        if (!order.getOrderStatus().equals(OrderStatus.PAID)) {
            processIncorrectDeliveryState(order);
            return;
        }

        order.setOrderStatus(OrderStatus.DELIVERY_ASSIGNED);
        order.setCourierName(event.courierName());
        order.setEtaMinutes(event.etaMinutes());
        orderJpaRepository.save(order);
        log.info("Order delivery assigned processed: orderId={}", order.getId());
    }

    private void processIncorrectDeliveryState(OrderEntity order) {
        if (order.getOrderStatus().equals(OrderStatus.DELIVERY_ASSIGNED)) {
            log.info("Order delivery already processed: orderId={}", order.getId());
        } else {
            log.error("Trying to assign delivery but order have incorrect state: state={}", order.getId());
        }
    }


}
