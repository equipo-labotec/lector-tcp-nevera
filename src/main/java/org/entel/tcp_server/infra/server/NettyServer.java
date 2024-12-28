package org.entel.tcp_server.infra.server;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import lombok.AllArgsConstructor;

import org.entel.tcp_server.app.port.output.AuthDeviceService;
import org.entel.tcp_server.app.port.output.PositionService;
import org.entel.tcp_server.infra.config.AppConfigConstant;
import org.entel.tcp_server.infra.config.KafkaProducerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class NettyServer implements CommandLineRunner {
    private final AuthDeviceService authDeviceService;
    private final PositionService deviceService;
    private final KafkaProducerService kafkaProducerService;
    private final AppConfigConstant appConfigConstant;
    private final Logger logger = LoggerFactory.getLogger(NettyServer.class);
    public void startServer() throws InterruptedException {
        // Hilos para manejar conexiones
        EventLoopGroup bossGroup = new NioEventLoopGroup(1);  // Grupo principal (boss)
        EventLoopGroup workerGroup = new NioEventLoopGroup();  // Grupo de trabajadores (worker)
        try {
            ServerBootstrap serverBootstrap = new ServerBootstrap();
            serverBootstrap.group(bossGroup, workerGroup)
                    .channel(NioServerSocketChannel.class)
                    .childHandler(new ChannelInitializer<SocketChannel>() {
                        @Override
                        public void initChannel(SocketChannel ch) throws Exception {
                            ch.pipeline().addLast(new TCPServerHandler(authDeviceService,deviceService,kafkaProducerService));
                        }
                    })
                    .option(ChannelOption.SO_BACKLOG, 128)
                    .childOption(ChannelOption.SO_KEEPALIVE, true);

            // Iniciar el servidor en el puerto 12345
            ChannelFuture future = serverBootstrap.bind(appConfigConstant.getTcpServerPort()).sync();
            logger.info("Servidor TCP iniciado en el puerto {}", appConfigConstant.getTcpServerPort());
            future.channel().closeFuture().sync();
        } finally {
            bossGroup.shutdownGracefully();
            workerGroup.shutdownGracefully();
        }
    }

    @Override
    public void run(String... args) throws Exception {
        startServer();
    }

}
