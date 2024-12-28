package org.entel.tcp_server.domain.model;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AuthDeviceResponse {
    private String imei;
    private String codeStatus;
    private String topic;
}
