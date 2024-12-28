package org.entel.tcp_server.infra.database.mapper;

import org.entel.tcp_server.domain.entity.Device;
import org.entel.tcp_server.infra.database.entity.DeviceEntity;
import org.mapstruct.*;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface DeviceEntityMapper {
    DeviceEntity toEntity(Device deviceModel);

    Device toDto(DeviceEntity deviceEntity);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    DeviceEntity partialUpdate(Device deviceModel, @MappingTarget DeviceEntity deviceEntity);
}