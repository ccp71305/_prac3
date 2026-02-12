package com.inttra.mercury.visibility.inbound.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.visibility.inbound.model.cargo.visibility.CargoVisibilityBatchResponse;
import com.inttra.mercury.visibility.inbound.model.cargo.visibility.CargoVisibilityRequest;
import jakarta.inject.Inject;
import lombok.extern.slf4j.Slf4j;

import java.io.InputStream;
import java.util.List;

/**
 * Service for handling cargo visibility business logic
 */
@Slf4j
public class CargoVisibilityService {

    @Inject
    public CargoVisibilityService() {

    }

    /**
     * Process JSON bulk submission
     */
    public CargoVisibilityBatchResponse processJsonSubmission(List<CargoVisibilityRequest> requests,
                                                              InttraPrincipal actor) {
        return CargoVisibilityBatchResponse.builder().build();
    }

    /**
     * Process CSV submission
     */
    public CargoVisibilityBatchResponse processCsvSubmission(InputStream inputStream,
                                                        InttraPrincipal actor) throws Exception {

        return CargoVisibilityBatchResponse.builder().build();
    }
}

