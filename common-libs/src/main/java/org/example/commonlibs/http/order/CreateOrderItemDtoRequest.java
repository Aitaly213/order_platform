package org.example.commonlibs.http.order;

public record CreateOrderItemDtoRequest(
        Long itemId, Integer amountOfItems, String name
) {
}
