package com.inttra.mercury.manage.geography.services;

import com.google.inject.Inject;
import com.inttra.mercury.geography.model.Subdivision;
import com.inttra.mercury.geography.model.SubdivisionIdentifierType;
import com.inttra.mercury.geography.persistence.SubdivisionDao;
import com.inttra.mercury.manage.geography.model.Constants;
import com.inttra.mercury.manage.geography.model.GeographyImportStatus;
import com.inttra.mercury.manage.geography.model.GeographyStagingDetail;
import com.inttra.mercury.manage.geography.persistence.GeographyStagingDetailDao;
import lombok.extern.slf4j.Slf4j;

import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
public class SubdivisionValidator extends GeographyValidator {

    private final SubdivisionDao subdivisionDao;
    private final GeographyStagingDetailDao geographyStagingDetailDao;

    @Inject
    public SubdivisionValidator(SubdivisionDao subdivisionDao, GeographyStagingDetailDao geographyStagingDetailDao) {
        super(geographyStagingDetailDao);
        this.subdivisionDao = subdivisionDao;
        this.geographyStagingDetailDao = geographyStagingDetailDao;
    }

    @Override
    protected boolean validateMasterDetails(GeographyStagingDetail detail) {
        Optional<Subdivision> subdivision = getSubdivision(detail);
        switch (detail.getGeographyActionType()) {
            case ADD:
                if(subdivision.isPresent() && detail.matches(subdivision.get(), detail.getGeographyActionType())) {
                    detail.setImportStatus(GeographyImportStatus.FAILED);
                    detail.setImportStatusReason(Constants.FAILED_REASON_DUPLICATE_DATA_MASTER_DB);
                }
                break;
            case UPDATE:
                if(subdivision.isPresent() && detail.matches(subdivision.get(), detail.getGeographyActionType())) {
                    detail.setImportStatus(GeographyImportStatus.FAILED);
                    detail.setImportStatusReason(Constants.FAILED_REASON_DUPLICATE_DATA_MASTER_DB);
                }
                else if(subdivision.isEmpty()) {
                    detail.setImportStatus(GeographyImportStatus.FAILED);
                    detail.setImportStatusReason(Constants.FAILED_REASON_ENTITY_NOT_FOUND);
                }
                break;

            case DELETE:
                if(subdivision.isEmpty()) {
                    detail.setImportStatus(GeographyImportStatus.FAILED);
                    detail.setImportStatusReason(Constants.FAILED_REASON_ENTITY_NOT_FOUND);
                }
                break;
        }
        return !detail.importFailed();
    }

    private Optional<Subdivision> getSubdivision(GeographyStagingDetail detail) {
        Optional<Subdivision> subdivision = Optional.empty();
        try {
            if (detail.getSubdivisionId() != null) {
                subdivision = Optional.ofNullable(subdivisionDao.getSubdivisionById(detail.getSubdivisionId()));
            }

            if(subdivision.isEmpty()) {
                Subdivision searchRequest = Subdivision.builder()
                        .standardName(detail.getStandardName())
                        .countryReference(detail.getCountryId())
                        .identifiers(detail.getGeographyIdentifier().stream().map(identifier ->
                                (com.inttra.mercury.geography.model.GeographyIdentifier<SubdivisionIdentifierType>) identifier)
                                .collect(Collectors.toList()))
                        .build();
                subdivision = subdivisionDao.getSubdivision(searchRequest).stream().findFirst();
            }
        }
        catch (Exception ex) {
            subdivision = Optional.empty();
        }
        return subdivision;
    }

    @Override
    protected boolean validateAutomaticRules(GeographyStagingDetail detail) {
        // to be implemented
        return !detail.importFailed();
    }
}
