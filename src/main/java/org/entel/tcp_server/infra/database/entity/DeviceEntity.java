package org.entel.tcp_server.infra.database.entity;

import jakarta.persistence.*;
import lombok.*;
import org.entel.tcp_server.domain.enums.DeviceStatus;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.Comment;

@Entity()
@Table(name = "tbl_dispositivo", schema = "tcp_server",indexes = {
        @Index(name = "idx_imei", columnList = "imei"),
        @Index(name = "idx_consumidor_id", columnList = "consumidor_id")
})
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DeviceEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "imei", unique = true, nullable = false, length = 50)
    private String imei;

    @Column(name = "contraseña", nullable = false, length = 255)
    private String password;

    @Column(name = "consumidor_id", nullable = false, length = 50)
    private Long idConsumer;

    @Column(name = "topic" ,nullable = false)
    private String topic;


    @Column(name = "device_status", nullable = false)
    @Enumerated(EnumType.STRING)
    @ColumnDefault("'offline'")
    @Comment("Estado del dispositivo online - offline - unknown")
    private DeviceStatus status;
}
