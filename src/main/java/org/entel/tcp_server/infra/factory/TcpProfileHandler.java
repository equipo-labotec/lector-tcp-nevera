package org.entel.tcp_server.infra.factory;

import io.netty.channel.ChannelHandlerContext;

public interface TcpProfileHandler {
    void handleMessage(ChannelHandlerContext ctx, String message);

}
