package org.entel.tcp_server.infra.factory.pro.sincronous.rest;

import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import lombok.RequiredArgsConstructor;
import org.entel.tcp_server.app.constants.util.StatusLogin;
import org.entel.tcp_server.app.constants.util.TypeDataPacket;
import org.entel.tcp_server.app.port.input.PositionRepository;
import org.entel.tcp_server.app.port.output.AuthDeviceService;
import org.entel.tcp_server.app.port.output.PositionService;
import org.entel.tcp_server.app.util.JsonUtil;
import org.entel.tcp_server.app.util.LoginFactory;
import org.entel.tcp_server.app.util.MessageTypeExtractor;
import org.entel.tcp_server.domain.model.AuthDeviceResponse;
import org.entel.tcp_server.domain.model.DataPosition;
import org.entel.tcp_server.domain.model.LoginWialon;
import org.entel.tcp_server.infra.channels.rest.RestProduccer;
import org.entel.tcp_server.infra.factory.TcpProfileHandler;
import org.entel.tcp_server.infra.metrics.TCPMetrics;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Set;

import static org.entel.tcp_server.infra.factory.utils.TcpProfileUtils.*;
import static org.entel.tcp_server.infra.factory.utils.TcpProfileUtils.closeChanel;
import static org.entel.tcp_server.infra.server.TCPServerHandler.AUTH_RESPONSE_KEY;

@Component("PRODUCTION_REST")
@RequiredArgsConstructor
public class RestProfileHandler implements TcpProfileHandler {
    private static final Logger log = LoggerFactory.getLogger(RestProfileHandler.class);
    private final AuthDeviceService authDeviceService;
    private final PositionService deviceService;
    private final RestProduccer restProduccer;
    private final PositionRepository positionRepository;
    private final TCPMetrics tcpMetrics;
    @Override
    public void handleMessage(ChannelHandlerContext ctx, String message) {

        log.info("Ejecutando perfil produccion con rest .......");

        log.debug(" Mensaje del cliente: {}", message);
        TypeDataPacket typeDataPacket = MessageTypeExtractor.getMessageType(message);

        try {
            if (typeDataPacket.equals(TypeDataPacket.LOGIN)) {
                LoginWialon loginWialon = LoginFactory.getLogin(message);
                log.info("Login del vehículo: {}", loginWialon);

                AuthDeviceResponse authData = authDeviceService.getAuthorization(loginWialon);

                // Manejar autenticación y asociar objeto
                authHandlerDevice(authData, ctx);
                if (authData.getCodeStatus().equals(StatusLogin.AUTH_SUCCESSFUL)) {
                    associateObjectWithSession(ctx.channel(), authData);
                }
            }

            if (Set.of(
                    TypeDataPacket.EXTENDED,
                    TypeDataPacket.MESSAGE,
                    TypeDataPacket.SHORT
            ).contains(typeDataPacket)) {

                // Recuperar AuthDeviceResponse desde la sesión
                AuthDeviceResponse authResponseFromSession =
                        ctx.channel().attr(AUTH_RESPONSE_KEY).get();

                if (verifySession(ctx, authResponseFromSession, typeDataPacket)) return;

                DataPosition dataPacket = deviceService.getDataPacket(message, authResponseFromSession.getImei());
                log.info("DataPacket procesado: {}", dataPacket);
                restProduccer.sendMessage(dataPacket.getPosition());
                // Enviar posición al Kafka
                positionRepository.saveOrUpdate(dataPacket.getPosition().getImei(), JsonUtil.toJson(dataPacket.getPosition()));
                sendResponse(ctx, dataPacket.getMessageDecode());
            }
        } catch (IllegalArgumentException ex) {
            log.warn("Mensaje enviado incorrectamente");
            closeChanel(ctx, typeDataPacket);
        } catch (Exception e){
            closeChanel(ctx,typeDataPacket);
        }
    }

    private static boolean verifySession(ChannelHandlerContext ctx, AuthDeviceResponse authResponseFromSession, TypeDataPacket typeDataPacket) {
        if (authResponseFromSession != null) {
            log.info("AuthDeviceResponse recuperado de la sesión: {}", authResponseFromSession);
        } else {
            log.warn("AuthDeviceResponse no encontrado en la sesión.");
            closeChanel(ctx, typeDataPacket);
            return true;
        }
        return false;
    }

    private void associateObjectWithSession(Channel channel, AuthDeviceResponse authData) {
        // Asociar objeto AuthDeviceResponse al canal
        channel.attr(AUTH_RESPONSE_KEY).set(authData);
        tcpMetrics.incrementTcpConnections();
        log.info("AuthDeviceResponse asociado con la sesión: {}", authData);
    }

}
