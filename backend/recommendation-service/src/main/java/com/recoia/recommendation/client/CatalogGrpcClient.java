package com.recoia.recommendation.client;

import com.recoia.catalog.grpc.EmptyRequest;
import com.recoia.catalog.grpc.FormationListResponse;
import com.recoia.catalog.grpc.FormationServiceGrpc;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;

import org.springframework.stereotype.Component;
import jakarta.annotation.PreDestroy;

import java.util.concurrent.TimeUnit;

@Component
public class CatalogGrpcClient {

    private final ManagedChannel channel; // représente la connexion entre Recommendation Service et Catalog Service.
    private final FormationServiceGrpc.FormationServiceBlockingStub stub;

    public CatalogGrpcClient() {

        this.channel = ManagedChannelBuilder
                .forAddress("localhost", 9090) // indique l'adresse du serveur gRPC.
                .usePlaintext() // utilise une connexion sans chiffrement TLS, adaptée à notre environnement local de développement.
                .build();

        this.stub = FormationServiceGrpc.newBlockingStub(channel); // crée un client qui attend la réponse du serveur avant de continuer.
    }

    public FormationListResponse getAllFormations() {

        return stub.getAllFormations(EmptyRequest.newBuilder().build()); //appelle la méthode gRPC définie dans formation.proto.
    }

    @PreDestroy
    public void shutdown() throws InterruptedException {

        channel.shutdown().awaitTermination(5, TimeUnit.SECONDS); // fermer proprement la connexion.
    }
}