package org.entel.tcp_server.app.port.output;

import org.entel.tcp_server.domain.model.DataPosition;

public interface PositionService {
    DataPosition getDataPacket(Object message, String imei);

}
