package com.vuz.demo.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnProperty(value = "grpc.server.enabled", havingValue = "false")
public class GrpcConfig {
    // Эта конфигурация отключит gRPC сервер если grpc.server.enabled=false
}