package org.entel.tcp_server.infra.database.repo;

import org.entel.tcp_server.infra.database.entity.ConsumerEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConsumerEntityRepository extends JpaRepository<ConsumerEntity, Long> {
}