package org.entel.tcp_server.app.service;

import jakarta.persistence.EntityNotFoundException;
import lombok.AllArgsConstructor;
import org.entel.tcp_server.app.port.input.DeviceRepository;
import org.entel.tcp_server.app.port.input.annotation.AppService;
import org.entel.tcp_server.app.port.output.DeviceService;
import org.entel.tcp_server.domain.dto.CreateDeviceDTO;
import org.entel.tcp_server.domain.dto.UpdateDeviceDTO;
import org.entel.tcp_server.domain.entity.Device;
import org.entel.tcp_server.domain.enums.DeviceStatus;

@AppService
@AllArgsConstructor
public class IDeviceService implements DeviceService {
    private final DeviceRepository deviceRepository;
    @Override
    public Device create(CreateDeviceDTO deviceDTO) {
        return deviceRepository.save(Device.builder()
                        .topic(deviceDTO.getTopic())
                        .imei(deviceDTO.getImei())
                        .password(deviceDTO.getPassword())
                        .idConsumer(deviceDTO.getIdConsumer())
                .build());
    }

    @Override
    public Device update(UpdateDeviceDTO deviceDTO, String imei) {
        Device device = deviceRepository.getDeviceByImei(imei).orElseThrow(()-> new EntityNotFoundException("El dispositivo no se encuentra "+ imei));
        device.setTopic(deviceDTO.getTopic());
        device.setImei(deviceDTO.getImei());
        device.setPassword(deviceDTO.getPassword());
        device.setIdConsumer(deviceDTO.getIdConsumer());
        return deviceRepository.save(device);}

    @Override
    public void delete(String imei) {
        deviceRepository.deleteDeviceByImei(imei);
    }

    @Override
    public void updateStatusDevice(Long id, DeviceStatus deviceStatus) {
        deviceRepository.updateStatusDevice(id, deviceStatus);
    }

    @Override
    public void updateStatusDevices(DeviceStatus deviceStatus) {
        deviceRepository.updateStatusDevices(deviceStatus);
    }
}
