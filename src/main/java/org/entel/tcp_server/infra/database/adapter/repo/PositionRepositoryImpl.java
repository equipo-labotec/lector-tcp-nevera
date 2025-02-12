package org.entel.tcp_server.infra.database.adapter.repo;

import lombok.AllArgsConstructor;
import org.entel.tcp_server.app.port.input.PositionRepository;
import org.entel.tcp_server.infra.database.repo.LogsEntityRepository;
import org.springframework.stereotype.Repository;

@Repository
@AllArgsConstructor
public class PositionRepositoryImpl implements PositionRepository {
    private final LogsEntityRepository logsEntityRepository;
    @Override
    public void saveOrUpdate(String imei, String position) {
        logsEntityRepository.insertUpdate(imei,position);
    }
}
