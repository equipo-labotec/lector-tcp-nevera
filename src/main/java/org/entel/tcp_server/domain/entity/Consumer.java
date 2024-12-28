package org.entel.tcp_server.domain.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;

import java.io.Serializable;

/**
 * DTO for {@link org.entel.tcp_server.infra.database.entity.ConsumerEntity}
 */
@AllArgsConstructor
@Getter
@ToString
public class Consumer implements Serializable {
    private final Long id;
    private final String name;
    private final String email;
    private final String phone;
}