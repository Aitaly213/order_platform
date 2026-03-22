package org.example.commonlibs.http.order;

import java.util.Set;

public record CreateOrderDtoRequest(
        Long customerId,
        String address,
        Set<CreateOrderItemDtoRequest> items
) {
}
