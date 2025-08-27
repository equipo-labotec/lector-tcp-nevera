package org.entel.tcp_server.infra.schedule;

import lombok.RequiredArgsConstructor;
import org.entel.tcp_server.app.port.output.DeviceService;
import org.entel.tcp_server.domain.enums.DeviceStatus;
import org.entel.tcp_server.infra.server.ActiveChannelsRegistry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
@RequiredArgsConstructor
public class KeepAliveSchedule {
    private final DeviceService deviceService;
    @Value("${seconds.considering.device.status.unknown}")
    private Long minusSecond;
    @Scheduled(fixedRate = 60_000) // cada 60 segundos
    public void keepAlive() {
        ActiveChannelsRegistry.getAllDevices().forEach(device -> {
            Instant lastSeen = device.getTimestamp();
            Instant now = Instant.now();
            //Si el dispositivo no esta activo por tantos minutos se considera en estado desconocido
            if (now.minusSeconds(minusSecond).isAfter(lastSeen)&&!device.getDeviceStatus().equals(DeviceStatus.unknown)) {
                device.unknown();
                deviceService.updateStatusDevice(device.getId(), DeviceStatus.unknown);
            }
        });

    }


}
