package org.example.orderservice.domain.db;

import org.example.commonlibs.http.order.CreateOrderDtoRequest;
import org.example.commonlibs.http.order.OrderDto;
import org.example.orderservice.domain.db.entities.OrderEntity;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE,componentModel = MappingConstants.ComponentModel.SPRING)
public interface OrderEntityMapper {

    OrderEntity toEntityFromRequest(CreateOrderDtoRequest requestDto);

    OrderEntity toEntityFromOrderDto(OrderDto orderDto);



    @AfterMapping
    default void linkOrderItemEntities(@MappingTarget OrderEntity orderEntity){
        orderEntity
                .getItems()
                .forEach(orderItemEntity -> orderItemEntity.setOrder(orderEntity));
    }

    OrderDto toOrderDto(OrderEntity orderEntity);

}
