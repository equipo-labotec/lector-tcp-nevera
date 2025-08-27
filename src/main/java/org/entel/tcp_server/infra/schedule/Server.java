package org.entel.tcp_server.infra.schedule;

import lombok.RequiredArgsConstructor;
import org.entel.tcp_server.app.port.output.DeviceService;
import org.entel.tcp_server.domain.enums.DeviceStatus;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class Server implements CommandLineRunner {
    private final DeviceService deviceService;
    @Override
    public void run(String... args) {
        deviceService.updateStatusDevices(DeviceStatus.offline);
    }
}
