package org.example.commonlibs.http.order;


import java.math.BigDecimal;

public record OrderItemDto(Long id, Long itemId, Integer amountOfItems, BigDecimal priceAtPurchase) {
}