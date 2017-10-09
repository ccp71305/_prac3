package com.inttra.mercury.cam.core.service;

import com.inttra.mercury.cam.core.model.ContainerType;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Singleton
public class ContainerTypeService {
    private final NetworkParticipantServiceClient participantServiceClient;
    private Map<String, ContainerType> codeToContainerTypeMap;

    @Inject
    public ContainerTypeService(NetworkParticipantServiceClient participantServiceClient) {
        this.participantServiceClient = participantServiceClient;
    }

    public Optional<ContainerType> getContainerType(String code) {
        // lazily provide list of containers
        if (codeToContainerTypeMap == null) {
            codeToContainerTypeMap = participantServiceClient.getContainerTypes()
                    .stream().collect(Collectors.toMap(ContainerType::getCode, Function.identity()));
        }
        return Optional.ofNullable(codeToContainerTypeMap.get(code));
    }
}
