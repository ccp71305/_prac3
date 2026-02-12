package com.inttra.mercury.visibility.inbound.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.messaging.model.MetaData;
import com.inttra.mercury.visibility.inbound.model.cargo.visibility.CargoVisibilityBatchResponse;
import com.inttra.mercury.visibility.inbound.model.cargo.visibility.CargoVisibilityRequest;
import com.inttra.mercury.visibility.inbound.validator.CargoVisibilityValidator;
import jakarta.inject.Inject;
import lombok.extern.slf4j.Slf4j;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Service for handling cargo visibility business logic
 */
@Slf4j
public class CargoVisibilityService {

    private static final String COMPONENT_CARGO_VISIBILITY_API = "cargo-visibility-api";

    private final CargoVisibilityValidator validator;


    @Inject
    public CargoVisibilityService(CargoVisibilityValidator validator) {

        this.validator = validator;
    }

    /**
     * Process JSON bulk submission
     */
    public CargoVisibilityBatchResponse processJsonSubmission(List<CargoVisibilityRequest> requests,
                                                              InttraPrincipal actor) {
        String rootWorkflowId = UUID.randomUUID().toString();
        String fileName = rootWorkflowId + "/cargo_visibility_submission_" + rootWorkflowId + ".json";
        String bucketName = "bucket";

        MetaData rootMetaData = createMetaData(rootWorkflowId, bucketName, fileName);

        // Validate permission
        validator.validatePermission(actor, rootMetaData);


        return CargoVisibilityBatchResponse.builder()
                .status("SUCCESS")
                .build();
    }

    /**
     * Process CSV submission
     */
    public CargoVisibilityBatchResponse processCsvSubmission(InputStream inputStream,
                                                             InttraPrincipal actor) throws Exception {
        String rootWorkflowId = UUID.randomUUID().toString();
        String fileName = rootWorkflowId+"/cargo_visibility_submission_" + rootWorkflowId + ".csv";
        String bucketName = "bucket";;

        MetaData rootMetaData = createMetaData(rootWorkflowId, bucketName, fileName);

        // Validate permission
        validator.validatePermission(actor, rootMetaData);

        return CargoVisibilityBatchResponse.builder()
                .status("SUCCESS")
                .build();
    }

    /**
     * Create metadata for tracking
     */
    private MetaData createMetaData(String rootWorkflowId, String bucketName, String fileName) {
        return new MetaData.Builder(
                rootWorkflowId,
                rootWorkflowId,
                rootWorkflowId,
                bucketName,
                fileName,
                COMPONENT_CARGO_VISIBILITY_API,
                LocalDateTime.now()
        ).build();
    }
}