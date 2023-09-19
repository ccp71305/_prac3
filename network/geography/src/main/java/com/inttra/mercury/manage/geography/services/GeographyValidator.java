package com.inttra.mercury.manage.geography.services;

import com.google.common.base.Strings;
import com.inttra.mercury.manage.geography.model.Constants;
import com.inttra.mercury.manage.geography.model.GeographyActionType;
import com.inttra.mercury.manage.geography.model.GeographyIdentifier;
import com.inttra.mercury.manage.geography.model.GeographyImportStatus;
import com.inttra.mercury.manage.geography.model.GeographyStagingDetail;
import com.inttra.mercury.manage.geography.model.GeographyType;
import com.inttra.mercury.manage.geography.persistence.GeographyStagingDetailDao;

import javax.validation.constraints.NotNull;
import java.util.Optional;

public abstract class GeographyValidator {

    private GeographyStagingDetailDao geographyStagingDetailDao;

    public GeographyValidator(GeographyStagingDetailDao geographyStagingDetailDao) {
        this.geographyStagingDetailDao = geographyStagingDetailDao;
    }

    public boolean validateGeographyStagingDetail(GeographyStagingDetail detail) {
        return validateCellMissingValues(detail)
                && validateISO8859CertifiedString(detail)
                && validateMasterDetails(detail)
                && validateAutomaticRules(detail);
    }

    private boolean validateISO8859CertifiedString(GeographyStagingDetail detail) {
        if (! (detail.isISO8859CertifiedStandardName()
                && detail.isISO8859CertifiedIdentifiers()
                && detail.isISO8859CertifiedAlternateNames())) {
            detail.setImportStatus(GeographyImportStatus.FAILED);
            if (Strings.isNullOrEmpty(detail.getImportStatusReason())) {
                detail.setImportStatusReason(Constants.FAILED_REASON_INVALID_CHARACTER);
            }
        }
        return !detail.importFailed();
    }

    protected boolean validateCellMissingValues(GeographyStagingDetail detail) {
        if(detail.isGeographyEntityMissingValues()) {
            detail.setImportStatus(GeographyImportStatus.FAILED);
            if (Strings.isNullOrEmpty(detail.getImportStatusReason())) {
                detail.setImportStatusReason(Constants.FAILED_REASON_MISSING_DATA);
            }
        }
        return !detail.importFailed();
    }

    protected boolean validateStagingDuplicateDetails(GeographyStagingDetail detail) {
        Optional<GeographyStagingDetail> latestStagingDetail = getLatestGeographyStagingDetail(detail);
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
                    break;
            }
        }

        return !detail.importFailed();
    }

    private Optional<GeographyStagingDetail> getLatestGeographyStagingDetail(GeographyStagingDetail detail) {
        Optional<GeographyStagingDetail> detailFromDB = getLatestGeographyStagingDetailByNameId(detail.getGeographyType(), detail.getStandardName(), detail.getId());
        // ignore if same request
        if(detailFromDB.isPresent() && detail.getId() == detailFromDB.get().getId()) {
            detailFromDB = Optional.empty();
        }

        if(detailFromDB.isEmpty()) {
            for (GeographyIdentifier identifier: detail.getIdentifiers()) {
                detailFromDB = getLatestGeographyStagingDetailByAttribute(detail.getGeographyType(), identifier.getType(), identifier.getValue());
                // ignore if same request
                if(detailFromDB.isPresent() && detail.getId() == detailFromDB.get().getId()) {
                    detailFromDB = Optional.empty();
                }
                if(detailFromDB.isPresent()) {
                    break;
                }
            }
        }
        return detailFromDB;
    }

    private Optional<GeographyStagingDetail> getLatestGeographyStagingDetailByNameId(GeographyType geographyType, @NotNull String standardName, @NotNull int stagingId) {
        return geographyStagingDetailDao.getLatestGeographyStagingDetailByNameId(geographyType, standardName, stagingId);
    }

    protected Optional<GeographyStagingDetail> getLatestGeographyStagingDetailByAttribute(GeographyType geographyType, String attributeType, String attributeValue) {
        return geographyStagingDetailDao.getLatestGeographyStagingDetailByAttribute(geographyType, attributeType, attributeValue);
    }

    protected abstract boolean validateMasterDetails(GeographyStagingDetail detail);

    protected abstract boolean validateAutomaticRules(GeographyStagingDetail detail);
}
