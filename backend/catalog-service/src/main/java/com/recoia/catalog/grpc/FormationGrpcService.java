package com.recoia.catalog.grpc;

import com.recoia.catalog.entity.Formation;
import com.recoia.catalog.repository.FormationRepository;

import io.grpc.stub.StreamObserver;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FormationGrpcService
        extends FormationServiceGrpc.FormationServiceImplBase {

    private final FormationRepository formationRepository;

    public FormationGrpcService(FormationRepository formationRepository) {
        this.formationRepository = formationRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public void getAllFormations(
            EmptyRequest request,
            StreamObserver<FormationListResponse> responseObserver) {

        try {
            List<Formation> formations = formationRepository.findAll();

            FormationListResponse.Builder response =
                    FormationListResponse.newBuilder();

            for (Formation formation : formations) {

                FormationMessage message = FormationMessage.newBuilder()
                        .setId(formation.getId())
                        .setTitle(formation.getTitle() != null
                                ? formation.getTitle() : "")
                        .setDescription(formation.getDescription() != null
                                ? formation.getDescription() : "")
                        .setLevel(formation.getLevel() != null
                                ? formation.getLevel() : "")
                        .setDurationHours(formation.getDurationHours() != null
                                ? formation.getDurationHours() : 0)
                                .setCategoryName(formation.getCategory() != null
                                                && formation.getCategory().getName() != null
                                                                ? formation.getCategory().getName()
                                                                : "")
                                .setCategoryId(formation.getCategory() != null
                                                && formation.getCategory().getId() != null
                                                                ? formation.getCategory().getId()
                                                                : 0L)
                        .build();

                response.addFormations(message);
            }

            responseObserver.onNext(response.build());
            responseObserver.onCompleted();

        } catch (Exception e) {
            responseObserver.onError(e);
        }
    }
}