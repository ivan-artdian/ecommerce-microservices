package com.ecommerce.inventory.config;

import io.grpc.BindableService;
import io.grpc.Server;
import io.grpc.netty.shaded.io.grpc.netty.NettyServerBuilder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.SmartLifecycle;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Component
@Slf4j
public class GrpcServerLifecycle implements SmartLifecycle {

    private final int port;
    private final List<BindableService> services;
    private Server server;
    private volatile boolean running = false;

    public GrpcServerLifecycle(
            @Value("${grpc.server.port:9091}") int port,
            List<BindableService> services) {
        this.port = port;
        this.services = services;
    }

    @Override
    public void start() {
        NettyServerBuilder builder = NettyServerBuilder.forPort(port)
                .keepAliveTime(2, TimeUnit.HOURS)
                .keepAliveTimeout(20, TimeUnit.SECONDS)
                .permitKeepAliveWithoutCalls(false);
        services.forEach(builder::addService);
        try {
            server = builder.build().start();
            running = true;
            log.info("gRPC server started on port {}", port);
        } catch (IOException e) {
            throw new RuntimeException("Failed to start gRPC server on port " + port, e);
        }
    }

    @Override
    public void stop() {
        if (server != null) {
            server.shutdown();
            try {
                server.awaitTermination(5, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                server.shutdownNow();
            }
            running = false;
            log.info("gRPC server stopped");
        }
    }

    @Override
    public boolean isRunning() {
        return running;
    }
}
