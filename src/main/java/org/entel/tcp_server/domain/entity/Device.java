package org.entel.tcp_server.domain.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;

import java.io.Serializable;

/**
 * DTO for {@link org.entel.tcp_server.infra.database.entity.DeviceEntity}
 */
@AllArgsConstructor
@Getter
@ToString
public class Device implements Serializable {
    private final Long id;
    private final String imei;
    private final String password;
    private final Long idConsumer;
    private String topic;
}