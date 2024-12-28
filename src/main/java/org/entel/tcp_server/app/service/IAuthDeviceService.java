package org.entel.tcp_server.app.service;

import lombok.AllArgsConstructor;
import org.entel.tcp_server.app.constants.StatusLogin;
import org.entel.tcp_server.app.port.input.DeviceRepository;
import org.entel.tcp_server.app.port.input.annotation.AppService;
import org.entel.tcp_server.app.port.output.AuthDeviceService;
import org.entel.tcp_server.domain.model.AuthDeviceResponse;
import org.entel.tcp_server.domain.model.LoginWialon;


@AllArgsConstructor
@AppService
public class IAuthDeviceService implements AuthDeviceService {
    private final DeviceRepository deviceRepository;
    @Override
    public AuthDeviceResponse getAuthorization(LoginWialon loginWialon) {
        var device = deviceRepository.getDeviceByImei(loginWialon.getImei());
        if (device.isEmpty()){
            return AuthDeviceResponse.builder()
                    .imei("")
                    .codeStatus(StatusLogin.AUTH_FAILED)
                    .topic("")
                    .build();
        }
        if (!device.get().getPassword().equals(loginWialon.getPassword())){
            return AuthDeviceResponse.builder()
                    .codeStatus(StatusLogin.AUTH_NOT_AUTHORIZED)
                    .imei("")
                    .topic("")
                    .build();
        }
        return AuthDeviceResponse.builder()
                .imei(device.get().getImei())
                .codeStatus(StatusLogin.AUTH_SUCCESSFUL)
                .topic(device.get().getTopic())
                .build();
    }
}
