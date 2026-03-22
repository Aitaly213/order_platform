package org.example.orderservice.domain.db;

import org.example.commonlibs.http.order.OrderItemDto;
import org.example.orderservice.domain.db.entities.OrderItemEntity;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;
import org.springframework.stereotype.Component;

@Component
@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface OrderItemMapper {
    OrderItemEntity toEntity(OrderItemDto orderItemDto);

    OrderItemDto toOrderItemDto(OrderItemEntity orderItemEntity);
}