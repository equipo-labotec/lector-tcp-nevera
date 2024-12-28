package org.entel.tcp_server.infra.database.repo;

import org.entel.tcp_server.domain.entity.Consumer;
import org.entel.tcp_server.infra.database.entity.ConsumerEntity;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface ConsumerEntityMapper {
    ConsumerEntity toEntity(Consumer consumer);

    Consumer toDto(ConsumerEntity consumerEntity);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    ConsumerEntity partialUpdate(Consumer consumer, @MappingTarget ConsumerEntity consumerEntity);
}