package org.example.orderservice.api;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.commonlibs.http.order.CreateOrderDtoRequest;
import org.example.commonlibs.http.order.OrderDto;
import org.example.orderservice.domain.OrderProcessor;
import org.example.orderservice.domain.db.entities.OrderEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderProcessor orderProcessor;

    @PostMapping
    public ResponseEntity<OrderDto> create (
            @RequestBody CreateOrderDtoRequest request) {
        log.info("Creating order for customer");
        
        return ResponseEntity.ok().body(orderProcessor.create(request));
    }

    @GetMapping("/{id}")
    @ResponseBody
    public  ResponseEntity<OrderDto> getById(
            @PathVariable Long id){

        log.info("Retrieving order with id: ");
        return ResponseEntity.ok(orderProcessor.findById(id));
    }



    @PostMapping("/{id}/pay")
    public ResponseEntity<OrderDto> payOrder(
            @PathVariable Long id,
            @RequestBody OrderPaymentRequest request) {
        log.info("Paying order by id = {}",id);


        return ResponseEntity.ok().body(orderProcessor.processPayment(id,request));
    }
}
