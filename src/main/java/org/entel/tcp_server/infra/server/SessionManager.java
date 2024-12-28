package org.entel.tcp_server.infra.server;
import io.netty.channel.ChannelHandlerContext;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Component
public class SessionManager {

    private static final ConcurrentMap<ChannelHandlerContext, String> sessions = new ConcurrentHashMap<>();

    public static void associateSessionWithImei(ChannelHandlerContext ctx, String imei) {
        sessions.put(ctx, imei);
    }

    public static String getImeiForSession(ChannelHandlerContext ctx) {
        return sessions.get(ctx);
    }

    public static void removeSession(ChannelHandlerContext ctx) {
        sessions.remove(ctx);
    }
}
