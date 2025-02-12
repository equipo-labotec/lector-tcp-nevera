package org.entel.tcp_server.app.port.input;

public interface PositionRepository {
    void saveOrUpdate(String imei,String position);
}
