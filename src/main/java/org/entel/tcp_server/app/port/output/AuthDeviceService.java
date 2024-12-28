package org.entel.tcp_server.app.port.output;


import org.entel.tcp_server.domain.model.AuthDeviceResponse;
import org.entel.tcp_server.domain.model.LoginWialon;

public interface AuthDeviceService {
    AuthDeviceResponse getAuthorization(LoginWialon loginWialon);
}
