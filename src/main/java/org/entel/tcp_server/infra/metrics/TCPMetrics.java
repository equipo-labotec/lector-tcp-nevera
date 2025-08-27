package org.entel.tcp_server.infra.metrics;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TCPMetrics {

    private final TcpConnectionsMetrics tcpConnectionsMetrics;
    private final TcpRequestsMetrics tcpRequestsMetrics;

    public void incrementTcpConnections() {
        tcpConnectionsMetrics.incrementTcpConnections();
    }

    public void decrementTcpConnections() {tcpConnectionsMetrics.decrementTcpConnections();}

    public void incrementTcpRequests() {
        tcpRequestsMetrics.incrementTcpRequests();
    }


}
