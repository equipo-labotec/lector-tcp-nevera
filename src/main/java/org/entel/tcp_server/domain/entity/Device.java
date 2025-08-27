package org.entel.tcp_server.domain.entity;

import lombok.*;
import org.entel.tcp_server.domain.enums.DeviceStatus;

import java.io.Serializable;

/**
 * DTO for {@link org.entel.tcp_server.infra.database.entity.DeviceEntity}
 */
@AllArgsConstructor
@Getter
@ToString
@Builder
@Setter
public class Device implements Serializable {
    private  Long id;
    private  String imei;
    private  String password;
    private  Long idConsumer;
    private String topic;
    private DeviceStatus status;

}