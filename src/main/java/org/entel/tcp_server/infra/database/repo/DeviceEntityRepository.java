package org.entel.tcp_server.infra.database.repo;

import org.entel.tcp_server.domain.enums.DeviceStatus;
import org.entel.tcp_server.infra.database.entity.DeviceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

public interface DeviceEntityRepository extends JpaRepository<DeviceEntity, Long> {
    Optional<DeviceEntity> findByImei(String imei);

    void deleteByImei(String imei);

    @Query("update DeviceEntity d set d.status = :deviceStatus  where d.id = :id")
    @Modifying
    @Transactional
    void updateStatusById(@Param("id") Long id, @Param("deviceStatus") DeviceStatus deviceStatus);

    @Query("update DeviceEntity d set d.status = :deviceStatus ")
    @Modifying
    @Transactional
    void updateStatus(@Param("deviceStatus") DeviceStatus deviceStatus);
}