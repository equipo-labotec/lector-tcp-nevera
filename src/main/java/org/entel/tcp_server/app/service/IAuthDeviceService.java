package org.entel.tcp_server.app.service;

import lombok.AllArgsConstructor;
import org.entel.tcp_server.app.constants.util.StatusLogin;
import org.entel.tcp_server.app.port.input.DeviceRepository;
import org.entel.tcp_server.app.port.input.annotation.AppService;
import org.entel.tcp_server.app.port.output.AuthDeviceService;
import org.entel.tcp_server.domain.entity.Device;
import org.entel.tcp_server.domain.enums.DeviceStatus;
import org.entel.tcp_server.domain.model.AuthDeviceResponse;
import org.entel.tcp_server.domain.model.LoginWialon;

import static org.entel.tcp_server.app.constants.service.AuthDeviceConstant.EMPTY_STRING;

@AllArgsConstructor
@AppService
public class IAuthDeviceService implements AuthDeviceService {
    private final DeviceRepository deviceRepository;

    @Override
    public AuthDeviceResponse getAuthorization(LoginWialon loginWialon) {
        return deviceRepository.getDeviceByImei(loginWialon.getImei())
                .map(device -> authorizeDevice(device, loginWialon))
                .orElseGet(this::buildAuthFailedResponse);
    }
    private AuthDeviceResponse authorizeDevice(Device device, LoginWialon loginWialon) {
        if (!device.getPassword().equals(loginWialon.getPassword())) {
            return buildNotAuthorizedResponse();
        }
        return buildSuccessfulResponse(device);
    }

    private AuthDeviceResponse buildAuthFailedResponse() {
        return AuthDeviceResponse.builder()
                .id(0L)
                .imei(EMPTY_STRING)
                .deviceStatus(DeviceStatus.offline)
                .codeStatus(StatusLogin.AUTH_FAILED)
                .topic(EMPTY_STRING)
                .build();
    }

    private AuthDeviceResponse buildNotAuthorizedResponse() {
        return AuthDeviceResponse.builder()
                .id(0L)
                .deviceStatus(DeviceStatus.offline)
                .codeStatus(StatusLogin.AUTH_NOT_AUTHORIZED)
                .imei(EMPTY_STRING)
                .topic(EMPTY_STRING)
                .build();
    }

    private AuthDeviceResponse buildSuccessfulResponse(Device device) {
        return AuthDeviceResponse.builder()
                .id(device.getId())
                .deviceStatus(DeviceStatus.online)
                .imei(device.getImei())
                .codeStatus(StatusLogin.AUTH_SUCCESSFUL)
                .topic(device.getTopic())
                .build();
    }
}