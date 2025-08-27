package org.entel.tcp_server.domain.model;

import lombok.Builder;
import lombok.Data;
import org.entel.tcp_server.domain.enums.DeviceStatus;

import java.time.Instant;

@Data
@Builder
public class AuthDeviceResponse {
    private Long id;
    private String imei;
    private String codeStatus;
    private String topic;
    private Instant timestamp;
    private DeviceStatus deviceStatus;

    public static AuthDeviceResponseBuilder builder(){
        return new AuthDeviceResponseBuilder()
                .id(1L)
                .deviceStatus(DeviceStatus.offline)
                .timestamp(Instant.now())
                .imei("")
                .codeStatus("");
    }

    public static AuthDeviceResponse of(String imei) {
        return AuthDeviceResponse.builder()
                .imei(imei)
                .codeStatus("")
                .timestamp(Instant.now())
                .build();
    }

    public void unknown(){
        this.deviceStatus = DeviceStatus.unknown;
    }
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AuthDeviceResponse that)) return false;

        return imei != null && imei.equals(that.imei);
    }

    @Override
    public int hashCode() {
        return imei != null ? imei.hashCode() : 0;
    }

}
