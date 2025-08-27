package org.entel.tcp_server.infra.database.adapter.repo;

import lombok.AllArgsConstructor;
import org.entel.tcp_server.app.port.input.DeviceRepository;
import org.entel.tcp_server.domain.dto.CreateDeviceDTO;
import org.entel.tcp_server.domain.entity.Device;
import org.entel.tcp_server.domain.enums.DeviceStatus;
import org.entel.tcp_server.infra.database.entity.DeviceEntity;
import org.entel.tcp_server.infra.database.mapper.DeviceEntityMapper;
import org.entel.tcp_server.infra.database.repo.DeviceEntityRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@AllArgsConstructor
public class DeviceRepositoryImpl implements DeviceRepository {
    private final DeviceEntityRepository deviceEntityRepository;
    private final DeviceEntityMapper deviceEntityMapper;
    @Override
    public Optional<Device> getDeviceByImei(String imei) {
        var deviceEntity = deviceEntityRepository.findByImei(imei);
        return deviceEntity.map(deviceEntityMapper::toDto);
    }

    @Override
    public Device saveDevice(CreateDeviceDTO device) {
        return deviceEntityMapper.toDto(deviceEntityRepository.save(DeviceEntity.builder()
                        .imei(device.getImei())
                        .password(device.getPassword())
                        .idConsumer(device.getIdConsumer())
                .build()));
    }

    @Override
    public Device save(Device device) {
        return deviceEntityMapper.toDto(deviceEntityRepository.save(deviceEntityMapper.toEntity(device)));
    }

    @Override
    public void deleteDevice(Long deviceId) {
        deviceEntityRepository.deleteById(deviceId);
    }

    @Override
    public void deleteDeviceByImei(String imei) {
        deviceEntityRepository.deleteByImei(imei);
    }

    @Override
    public void updateStatusDevice(Long id, DeviceStatus deviceStatus) {
        deviceEntityRepository.updateStatusById(id,deviceStatus);
    }

    @Override
    public void updateStatusDevices(DeviceStatus deviceStatus) {
        deviceEntityRepository.updateStatus(deviceStatus);
    }
}
