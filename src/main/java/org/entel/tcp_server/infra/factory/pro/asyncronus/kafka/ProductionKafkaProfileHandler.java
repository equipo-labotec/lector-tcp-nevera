package org.entel.tcp_server.infra.factory.pro.asyncronus.kafka;

import io.netty.channel.ChannelHandlerContext;
import lombok.RequiredArgsConstructor;
import org.entel.tcp_server.app.constants.util.StatusLogin;
import org.entel.tcp_server.app.constants.util.TypeDataPacket;
import org.entel.tcp_server.app.port.input.PositionRepository;
import org.entel.tcp_server.app.port.output.AuthDeviceService;
import org.entel.tcp_server.app.port.output.DeviceService;
import org.entel.tcp_server.app.port.output.PositionService;
import org.entel.tcp_server.app.util.JsonUtil;
import org.entel.tcp_server.app.util.LoginFactory;
import org.entel.tcp_server.app.util.MessageTypeExtractor;
import org.entel.tcp_server.domain.model.AuthDeviceResponse;
import org.entel.tcp_server.domain.model.DataPosition;
import org.entel.tcp_server.domain.model.LoginWialon;
import org.entel.tcp_server.infra.channels.kafka.KafkaProducerService;
import org.entel.tcp_server.infra.factory.TcpProfileHandler;
import org.entel.tcp_server.infra.metrics.TCPMetrics;
import org.entel.tcp_server.infra.server.ActiveChannelsRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.Set;

import static org.entel.tcp_server.infra.factory.utils.TcpProfileUtils.*;
import static org.entel.tcp_server.infra.server.TCPServerHandler.AUTH_RESPONSE_KEY;


@Component("PRODUCTION_KAFKA")
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.kafka.enabled", havingValue = "true")
public class ProductionKafkaProfileHandler implements TcpProfileHandler {
    private static final Logger log = LoggerFactory.getLogger(ProductionKafkaProfileHandler.class);
    private final AuthDeviceService authDeviceService;
    private final PositionService positionService;
    private final DeviceService deviceService;
    private final KafkaProducerService kafkaProducerService;
    private final PositionRepository positionRepository;
    private final TCPMetrics tcpMetrics;


    @Override
    public void handleMessage(ChannelHandlerContext ctx , String message){
        log.info("Ejecutando perfil produccion con kafka .......");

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
                    associateObjectWithSession(ctx, authData);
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
                    closeChanel(ctx,typeDataPacket);
                    return;
                }

                DataPosition dataPacket = positionService.getDataPacket(message, authResponseFromSession.getImei());
                log.info("DataPacket procesado: {}", dataPacket);

                // Enviar posición al Kafka
                positionRepository.saveOrUpdate(dataPacket.getPosition().getImei(),JsonUtil.toJson(dataPacket.getPosition()));
                kafkaProducerService.sendPosition(authResponseFromSession.getTopic() ,dataPacket.getPosition() );
                sendResponse(ctx, dataPacket.getMessageDecode());
            }
        } catch (IllegalArgumentException ex) {
            log.warn("Mensaje enviado incorrectamente");
            closeChanel(ctx, typeDataPacket);
        }
    }
    private void associateObjectWithSession(ChannelHandlerContext channel, AuthDeviceResponse authData) {
        // Asociar objeto AuthDeviceResponse al canal
        channel.channel().attr(AUTH_RESPONSE_KEY).set(authData);
        tcpMetrics.incrementTcpConnections();
        deviceService.updateStatusDevice(authData.getId(), authData.getDeviceStatus());
        ActiveChannelsRegistry.add(authData, channel);
        log.info("AuthDeviceResponse asociado con la sesión: {}", authData);
    }
}
