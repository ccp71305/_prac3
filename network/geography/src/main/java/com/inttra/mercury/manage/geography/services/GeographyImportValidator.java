package com.inttra.mercury.manage.geography.services;

import com.inttra.mercury.manage.geography.model.Constants;
import com.inttra.mercury.manage.geography.model.GeographyActionType;
import com.inttra.mercury.manage.geography.model.GeographyIdentifier;
import com.inttra.mercury.manage.geography.model.GeographyImportStatus;
import com.inttra.mercury.manage.geography.model.GeographyStagingDetail;
import com.inttra.mercury.manage.geography.model.GeographyType;
import com.inttra.mercury.manage.geography.persistence.GeographyStagingDetailDao;

import jakarta.validation.constraints.NotNull;
import java.util.Optional;

public abstract class GeographyImportValidator {

    private GeographyStagingDetailDao geographyStagingDetailDao;

    public GeographyImportValidator(GeographyStagingDetailDao geographyStagingDetailDao) {
        this.geographyStagingDetailDao = geographyStagingDetailDao;
    }

    public void validateGeographyStagingDetail(GeographyStagingDetail detail) {
        validateCellMissingValues(detail);
        validateStagingDuplicateDetails(detail);
        validateMasterDuplicateDetails(detail);
        validateAutomaticRules(detail);
    }

    protected void validateCellMissingValues(GeographyStagingDetail detail) {
        if(detail.isGeographyEntityMissingValues()) {
            detail.setImportStatus(GeographyImportStatus.FAILED);
            detail.setImportStatusReason(Constants.FAILED_REASON_MISSING_DATA);
        }
    }

    protected void validateStagingDuplicateDetails(GeographyStagingDetail detail) {
        Optional<GeographyStagingDetail> latestStagingDetail = getLatestGeographyStagingDetailByName(detail.getGeographyType(), detail.getStandardName());
        if(latestStagingDetail.isEmpty()) {
            for (GeographyIdentifier identifier: detail.getIdentifiers()) {
                latestStagingDetail = getLatestGeographyStagingDetailByAttribute(detail.getGeographyType(), identifier.getType(), identifier.getValue());
                if(latestStagingDetail.isPresent()) {
                    break;
                }
            }

        }

        if(latestStagingDetail.isPresent()) {
            switch (detail.getGeographyActionType()) {
                case ADD:
                    if(GeographyActionType.ADD.equals(latestStagingDetail.get().getGeographyActionType()) ||
                            GeographyActionType.UPDATE.equals(latestStagingDetail.get().getGeographyActionType())) {
                        detail.setImportStatus(GeographyImportStatus.FAILED);
                        detail.setImportStatusReason(Constants.FAILED_REASON_DUPLICATE_DATA);
                    }
                    break;

                case DELETE:
                    if(GeographyActionType.DELETE.equals(latestStagingDetail.get().getGeographyActionType())) {
                        detail.setImportStatus(GeographyImportStatus.FAILED);
                        detail.setImportStatusReason(Constants.FAILED_REASON_DUPLICATE_DATA);
                    }
                    break;

                case UPDATE:
                    if(latestStagingDetail.get().hasSameGeographyEntityId(detail)
                        && latestStagingDetail.get().hasSameGeographyStandardName(detail)
                        && latestStagingDetail.get().hasSameGeographyIdentifiers(detail)
                        && latestStagingDetail.get().hasSameGeographyAlternateNames(detail)) {
                        detail.setImportStatus(GeographyImportStatus.FAILED);
                        detail.setImportStatusReason(Constants.FAILED_REASON_DUPLICATE_DATA);
                    }
            }
        }
    }

    protected Optional<GeographyStagingDetail> getLatestGeographyStagingDetailByName(GeographyType geographyType, @NotNull String standardName) {
        return geographyStagingDetailDao.getLatestGeographyStagingDetail(geographyType, standardName);
    }

    protected Optional<GeographyStagingDetail> getLatestGeographyStagingDetailByAttribute(GeographyType geographyType, String attributeType, String attributeValue) {
        return geographyStagingDetailDao.getLatestGeographyStagingDetailByAttribute(geographyType, attributeType, attributeValue);
    }

    protected abstract void validateMasterDuplicateDetails(GeographyStagingDetail detail);

    protected abstract void validateAutomaticRules(GeographyStagingDetail detail);

    protected boolean hasSameGeographyEntityId(GeographyStagingDetail existingDetail, GeographyStagingDetail newDetail) {
        return existingDetail.getGeographyEntityId().equals(newDetail.getGeographyEntityId());
    }
}
