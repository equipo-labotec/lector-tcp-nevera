package org.entel.tcp_server.app.port.input;

import org.entel.tcp_server.domain.dto.CreateDeviceDTO;
import org.entel.tcp_server.domain.entity.Device;
import org.entel.tcp_server.domain.enums.DeviceStatus;

import java.util.Optional;

public interface DeviceRepository {
    Optional<Device>getDeviceByImei(String imi);
    Device saveDevice(CreateDeviceDTO device);
    Device save(Device device);
    void deleteDevice(Long deviceId);

    void deleteDeviceByImei(String imei);

    void updateStatusDevice(Long id, DeviceStatus deviceStatus);

    void updateStatusDevices(DeviceStatus deviceStatus);
}
