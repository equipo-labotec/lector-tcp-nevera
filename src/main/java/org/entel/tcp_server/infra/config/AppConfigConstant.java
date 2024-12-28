package org.entel.tcp_server.infra.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@Data
public class AppConfigConstant {
    @Value("${server.port.tcp}")
    private int tcpServerPort;
}
