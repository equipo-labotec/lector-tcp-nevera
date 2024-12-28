package org.entel.tcp_server.app.port.input.controller;

import org.entel.tcp_server.domain.dto.CreateDeviceDTO;
import org.entel.tcp_server.domain.dto.UpdateDeviceDTO;
import org.entel.tcp_server.domain.entity.Device;
import org.springframework.http.ResponseEntity;

public interface DeviceController {

    ResponseEntity<Void> create(CreateDeviceDTO deviceDTO);
    ResponseEntity<Void> update(UpdateDeviceDTO deviceDTO,String imei);
    ResponseEntity<Void> delete(String imei);
}
