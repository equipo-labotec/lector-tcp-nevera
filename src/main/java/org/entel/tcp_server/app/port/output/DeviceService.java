package org.entel.tcp_server.app.port.output;

import org.entel.tcp_server.domain.dto.CreateDeviceDTO;
import org.entel.tcp_server.domain.dto.UpdateDeviceDTO;
import org.entel.tcp_server.domain.entity.Device;
import org.entel.tcp_server.domain.enums.DeviceStatus;
import org.entel.tcp_server.domain.model.AuthDeviceResponse;

public interface DeviceService {
    Device create(CreateDeviceDTO deviceDTO);

    Device update(UpdateDeviceDTO deviceDTO, String imei);

    void delete(String imei);

    void updateStatusDevice(Long id, DeviceStatus deviceStatus);

    void updateStatusDevices(DeviceStatus deviceStatus);
}
