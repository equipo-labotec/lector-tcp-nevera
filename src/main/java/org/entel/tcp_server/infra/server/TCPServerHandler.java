package org.entel.tcp_server.infra.server;

import io.netty.buffer.ByteBuf;
import io.netty.channel.*;
import io.netty.handler.timeout.IdleStateEvent;
import io.netty.handler.timeout.IdleStateHandler;
import lombok.AllArgsConstructor;
import org.entel.tcp_server.app.constants.server.ProfileServerTcp;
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
import org.entel.tcp_server.infra.config.AppConfigConstant;
import org.entel.tcp_server.infra.config.KafkaProducerService;
import org.entel.tcp_server.infra.metrics.TCPMetrics;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import static org.entel.tcp_server.app.constants.service.DataPacketError.STRUCTURE_ERROR;
import static org.entel.tcp_server.app.factory.ErrorDataPacketFactory.getErrorForDataPacket;

@Component
@AllArgsConstructor
public class TCPServerHandler extends ChannelInboundHandlerAdapter {

    private static final Logger log = LoggerFactory.getLogger(TCPServerHandler.class);
    private final AuthDeviceService authDeviceService;
    private final PositionService deviceService;
    private final KafkaProducerService kafkaProducerService;
    private final AppConfigConstant appConfigConstant;
    private final PositionRepository positionRepository;
    private final TCPMetrics tcpMetrics;
    // Clave para almacenar y recuperar AuthDeviceResponse
    private static final io.netty.util.AttributeKey<AuthDeviceResponse> AUTH_RESPONSE_KEY =
            io.netty.util.AttributeKey.valueOf("authResponse");
    private static final long INACTIVITY_TIMEOUT = 1L; // Tiempo de inactividad en minutos

    @Override
    public void channelActive(ChannelHandlerContext ctx) throws Exception {
        super.channelActive(ctx);
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) throws Exception {
        tcpMetrics.desactiveSession();
        log.warn("La conexión con el cliente se ha cerrado.");
        super.channelInactive(ctx);
    }

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) {
        String message = MessageHandler.handleInput((ByteBuf) msg);
        tcpMetrics.incrementTcpRequests();
        switch (appConfigConstant.getProfileServerTcp()) {
            case PRODUCTION -> {
                log.info("Ejecutando perfil producción");
                handlerMessageProduction(ctx, message);
            }
            case TEST -> {
                log.info("Ejecutando perfil test");
                handlerMessageTest(ctx, message);
            }
            case NO_AUTH -> {
                log.info("Ejecutando perfil sin autenticación");
                handlerMessageNoAuth(ctx, message);
            }
        }
    }

    private void handlerMessageTest(ChannelHandlerContext ctx, String message) {
        log.info("Mensaje del cliente test: {}", message);
        TypeDataPacket typeDataPacket = MessageTypeExtractor.getMessageType(message);

        try {
            if (typeDataPacket.equals(TypeDataPacket.LOGIN)) {
                LoginWialon loginWialon = LoginFactory.getLogin(message);
                log.info("Login del vehículo sin kafka: {}", loginWialon);
                tcpMetrics.activeSession();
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

                if (authResponseFromSession != null) {
                    log.info("AuthDeviceResponse recuperado de la sesión : {}", authResponseFromSession);
                } else {
                    log.warn("AuthDeviceResponse no encontrado en la sesión. ");
                }

                DataPosition dataPacket = deviceService.getDataPacket(message, authResponseFromSession.getImei());
                log.info("DataPacket procesado : {}", dataPacket);
                positionRepository.saveOrUpdate(dataPacket.getPosition().getImei(),JsonUtil.toJson(dataPacket.getPosition()));

                sendResponse(ctx, dataPacket.getMessageDecode());
            }
        } catch (IllegalArgumentException ex) {
            log.warn("Mensaje enviado incorrectamente test");
            Optional<String> messageError = getErrorForDataPacket(typeDataPacket, STRUCTURE_ERROR);
            messageError.ifPresent(s -> sendResponse(ctx, s));
            if (messageError.isEmpty()) ctx.close();

        }
    }

    private void handlerMessageNoAuth(ChannelHandlerContext ctx, String message) {
        log.info("Mensaje del cliente : {}", message);
        TypeDataPacket typeDataPacket = MessageTypeExtractor.getMessageType(message);
        try{
            if (Set.of(
                    TypeDataPacket.EXTENDED,
                    TypeDataPacket.MESSAGE,
                    TypeDataPacket.SHORT
            ).contains(typeDataPacket)) {

                // Recuperar AuthDeviceResponse desde la sesión
                AuthDeviceResponse authResponseFromSession =
                        ctx.channel().attr(AUTH_RESPONSE_KEY).get();

                if (authResponseFromSession != null) {
                    log.info("Auth recuperado de la sesión: {}", authResponseFromSession);
                } else {
                    log.warn("Auth no encontrado en la sesión.");
                }

                DataPosition dataPacket = deviceService.getDataPacket(message, authResponseFromSession.getImei());
                log.info("DataPacket procesado : {}", dataPacket);

                sendResponse(ctx, dataPacket.getMessageDecode());
            }
        }catch (IllegalArgumentException ex){
            log.warn("Mensaje enviado incorrectamente ");
            Optional<String> messageError = getErrorForDataPacket(typeDataPacket, STRUCTURE_ERROR);
            messageError.ifPresent(s -> sendResponse(ctx, s));
            if (messageError.isEmpty()) tcpMetrics.decrementTcpConnections(); ctx.close();
        }
    }


    private void handlerMessageProduction(ChannelHandlerContext ctx , String message){
        log.info("Mensaje del cliente: {}", message);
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

                if (authResponseFromSession != null) {
                    log.info("AuthDeviceResponse recuperado de la sesión: {}", authResponseFromSession);
                } else {
                    log.warn("AuthDeviceResponse no encontrado en la sesión.");
                }

                DataPosition dataPacket = deviceService.getDataPacket(message, authResponseFromSession.getImei());
                log.info("DataPacket procesado: {}", dataPacket);

                // Enviar posición al Kafka
                positionRepository.saveOrUpdate(dataPacket.getPosition().getImei(),JsonUtil.toJson(dataPacket.getPosition()));
                kafkaProducerService.sendPosition(authResponseFromSession.getTopic() ,dataPacket.getPosition() );
                sendResponse(ctx, dataPacket.getMessageDecode());
            }
        } catch (IllegalArgumentException ex) {
            log.warn("Mensaje enviado incorrectamente");
            Optional<String> messageError = getErrorForDataPacket(typeDataPacket, STRUCTURE_ERROR);
            messageError.ifPresent(s -> sendResponse(ctx, s));
            if (messageError.isEmpty()) ctx.close();

        }
    }
    private void associateObjectWithSession(Channel channel, AuthDeviceResponse authData) {
        // Asociar objeto AuthDeviceResponse al canal
        channel.attr(AUTH_RESPONSE_KEY).set(authData);
        tcpMetrics.incrementTcpConnections();
        log.info("AuthDeviceResponse asociado con la sesión: {}", authData);
    }

    private void authHandlerDevice(AuthDeviceResponse authData, ChannelHandlerContext ctx) {
        log.info("Estado de autenticación: {}", authData);

        sendResponse(ctx, authData.getCodeStatus());  // Usar el método para enviar la respuesta

        // Si la autenticación falla o no está autorizada, cerrar la conexión
        if (authData.getCodeStatus().equals(StatusLogin.AUTH_FAILED) ||
                authData.getCodeStatus().equals(StatusLogin.AUTH_NOT_AUTHORIZED)) {
            log.warn("Autenticación fallida para el cliente. Cerrando la conexión...");
            ctx.close(); // Cierra la conexión
        }
    }

    private void sendResponse(ChannelHandlerContext ctx, String message) {
        // Convierte el mensaje a ByteBuf
        ByteBuf responseBuf = MessageHandler.handleOutput(message);

        // Envía el mensaje al cliente con un listener para manejar errores
        ctx.write(responseBuf).addListener(ChannelFutureListener.FIRE_EXCEPTION_ON_FAILURE);
        ctx.flush();
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
        cause.printStackTrace();
        ctx.close();
    }

    @Override
    public void handlerAdded(ChannelHandlerContext ctx) throws Exception {
        ChannelPipeline pipeline = ctx.pipeline();
        pipeline.addLast(new IdleStateHandler(1, 0, 0, TimeUnit.MINUTES));
    }

    @Override
    public void userEventTriggered(ChannelHandlerContext ctx, Object evt) throws Exception {
        if (evt instanceof IdleStateEvent event) {
            if (event.state() == IdleStateEvent.READER_IDLE_STATE_EVENT.state()) {
                log.warn("No se ha recibido mensaje del cliente durante 1 minuto. Cerrando la conexión.");
                ctx.close();
            }
        }
    }
}