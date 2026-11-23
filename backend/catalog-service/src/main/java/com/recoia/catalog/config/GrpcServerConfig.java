package com.recoia.catalog.config;

import com.recoia.catalog.grpc.FormationGrpcService;

import io.grpc.Server;
import io.grpc.ServerBuilder;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;

@Configuration
public class GrpcServerConfig {

    @Bean(initMethod = "start", destroyMethod = "shutdown")
    public Server grpcServer(FormationGrpcService formationGrpcService)
            throws IOException {

        return ServerBuilder
                .forPort(9090)
                .addService(formationGrpcService)
                .build();
    }
}
// role : pour démarrer le serveur gRPC.