package org.entel.tcp_server.infra.server;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import org.springframework.stereotype.Component;

@Component
public class ChannelMessageSender {

    // Funcion para enviar un mensaje al cliente
    public static void sendClientMessage(ChannelHandlerContext ctx, String message) {
        // Convertir el mensaje a ByteBuf
        ByteBuf responseBuf = MessageHandler.handleOutput(message);

        // Enviar el mensaje al cliente con un listener para manejar errores
        ctx.writeAndFlush(responseBuf).addListener(ChannelFutureListener.FIRE_EXCEPTION_ON_FAILURE);
    }
}
