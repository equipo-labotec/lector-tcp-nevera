package org.entel.tcp_server.infra.database.repo;

import org.entel.tcp_server.infra.database.entity.DeviceEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DeviceEntityRepository extends JpaRepository<DeviceEntity, Long> {
    Optional<DeviceEntity> findByImei(String imei);

    void deleteByImei(String imei);
}