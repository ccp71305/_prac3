package com.inttra.mercury.manage.geography.services;

import com.google.inject.Inject;
import com.inttra.mercury.manage.geography.model.GeographyImportStatus;
import com.inttra.mercury.manage.geography.model.GeographyStagingDetail;
import com.inttra.mercury.manage.geography.persistence.GeographyStagingDetailDao;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@Slf4j
public class ImportValidationService {

    private GeographyStagingDetailDao geographyStagingDetailDao;
    private ImportValidator importValidator;

    private final int BATCH_SIZE = 25;
    private final int MAX_FETCH_COUNT = 40;

    @Inject
    public ImportValidationService(GeographyStagingDetailDao geographyStagingDetailDao, ImportValidator importValidator) {
        this.geographyStagingDetailDao = geographyStagingDetailDao;
        this.importValidator = importValidator;
    }

    /**
     * Validation should be initiated asynchronously
     */
    public void initiateValidation() {
        CompletableFuture.runAsync(() -> initiate());
    }

    /**
     * Fetch staged records and execute validations on each.
     */
    private void initiate() {
        int counter = 0;
        while (counter < MAX_FETCH_COUNT) {
            counter++;
            List<GeographyStagingDetail> geographyStagingDetails =  geographyStagingDetailDao.getStagedGeographyStagingDetail(BATCH_SIZE);
            if(geographyStagingDetails.isEmpty()) {
                break;
            }
            for (GeographyStagingDetail stagedGeoStgDetail : geographyStagingDetails) {
                if(importValidator.validate(stagedGeoStgDetail)) {
                    stagedGeoStgDetail.setImportStatus(GeographyImportStatus.PENDING_APPROVAL);
                    stagedGeoStgDetail.setImportStatusReason(null);
                }
                geographyStagingDetailDao.updateValidationStatus(stagedGeoStgDetail);
            }
        }

    }
}
