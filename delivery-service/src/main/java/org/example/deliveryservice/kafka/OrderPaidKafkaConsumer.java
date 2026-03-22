package org.example.deliveryservice.kafka;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.commonlibs.kafka.OrderPaidEvent;
import org.example.deliveryservice.domain.DeliveryProcessor;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.annotation.KafkaListener;

@Slf4j
@EnableKafka
@Configuration
@AllArgsConstructor
public class OrderPaidKafkaConsumer {

    private final DeliveryProcessor deliveryProcessor;

    @KafkaListener(
            topics = "${order-paid-topic}",
            containerFactory = "orderPaidEventListenerFactory"
    )
    public void listen(OrderPaidEvent orderPaidEvent) {


        log.info("Received order paid event: {}", orderPaidEvent);
        deliveryProcessor.processOrderPaid(orderPaidEvent);

    }
}
