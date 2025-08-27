package org.entel.tcp_server.infra.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.entel.tcp_server.domain.model.AuthDeviceResponse;
import org.entel.tcp_server.infra.server.ActiveChannelsRegistry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.lang.management.ManagementFactory;
import java.lang.management.ThreadMXBean;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/server")
@RequiredArgsConstructor
@Tag(name = "Server API", description = "Obtener informacion del servidor")
public class ServerController {

    @Value("${server.port}")
    private int httpPort;

    @Value("${server.port.tcp}")
    private int tcpPort;

    @Value("${seconds.considering.device.status.unknown}")
    private Long unknownSeconds;

    @Value("${server.profile.tcp}")
    private String tcpProfile;


    @GetMapping("/status")
    public String getStatus() {
        return "Server is running";
    }
    @GetMapping("/devices")
    public List<AuthDeviceResponse> allDevicesConnected() {
        return ActiveChannelsRegistry.getAllDevices();
    }

    @GetMapping("/info-devices")
    public Map<String, Object> getDevicesConnected() {
        return Map.of(
                "connectedDevices", ActiveChannelsRegistry.getAllDevices().size(),
                "lastConnectedDevices", ActiveChannelsRegistry.getMostRecent()
        );

    }
    @GetMapping("/system")
    public Map<String, Object> getSystemInfo() {
        Runtime runtime = Runtime.getRuntime();
        ThreadMXBean threadMXBean = ManagementFactory.getThreadMXBean();

        return Map.of(
                "availableProcessors", runtime.availableProcessors(), // núcleos lógicos disponibles
                "activeThreads", Thread.activeCount(),               // hilos vivos en la JVM
                "peakThreadCount", threadMXBean.getPeakThreadCount(),// máximo de hilos alcanzado
                "totalStartedThreadCount", threadMXBean.getTotalStartedThreadCount(), // total hilos desde inicio
                "heapMemoryUsedMB", runtime.totalMemory() / (1024 * 1024),
                "heapMemoryFreeMB", runtime.freeMemory() / (1024 * 1024),
                "heapMemoryMaxMB", runtime.maxMemory() / (1024 * 1024)
        );
    }
    @GetMapping("/config")
    public Map<String, Object> getConfig() {
        return Map.of(
                "httpPort", httpPort,
                "tcpPort", tcpPort,
                "unknownTimeoutSeconds", unknownSeconds,
                "tcpProfile", tcpProfile
        );
    }
}
