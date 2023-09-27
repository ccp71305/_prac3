package com.inttra.mercury.manage.geography.services;

import com.google.inject.Inject;
import com.inttra.mercury.geography.model.GeographyIdentifier;
import com.inttra.mercury.geography.model.Subdivision;
import com.inttra.mercury.geography.persistence.SubdivisionDao;
import com.inttra.mercury.manage.geography.model.Constants;
import com.inttra.mercury.manage.geography.model.GeographyActionType;
import com.inttra.mercury.manage.geography.model.GeographyImportStatus;
import com.inttra.mercury.manage.geography.model.GeographyStagingDetail;
import com.inttra.mercury.manage.geography.persistence.GeographyStagingDetailDao;
import lombok.extern.slf4j.Slf4j;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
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
        List<Subdivision> matchingSubdivisions = getMatchingSubdivisions(detail);
        switch (detail.getGeographyActionType()) {
            case ADD:

                 /*
                    During Add, Make sure no Subdivisions are present with
                        1. Same ID
                        2. Same Standard Name (withing a country)
                        3. At least one matching identifier (along with the country)
                 */

                if(matchingSubdivisions != null && !matchingSubdivisions.isEmpty()) {
                    detail.setImportStatus(GeographyImportStatus.FAILED);
                    detail.setImportStatusReason(Constants.FAILED_REASON_DUPLICATE_DATA_MASTER_DB);
                }
                break;
            case UPDATE:

                /*
                    During Update - Make sure
                    1. Subdivision with the same ID exists
                    2. No Other Subdivision exists with same name & at least one matching identifier (update request)
                 */

                if(!matchingSubdivisions.stream().anyMatch(matchingSubdivision -> detail.hasSameGeographyEntityId(matchingSubdivision))) {
                    detail.setImportStatus(GeographyImportStatus.FAILED);
                    detail.setImportStatusReason(Constants.FAILED_REASON_ENTITY_NOT_FOUND);
                }
                else {
                    List<Subdivision> otherMatchedSubdivisions = matchingSubdivisions.stream()
                            .filter(matchingSubdivision -> !detail.hasSameGeographyEntityId(matchingSubdivision))
                            .collect(Collectors.toList());

                    if(otherMatchedSubdivisions.stream().anyMatch(otherMatchedSubdivision ->
                                           detail.hasSameGeographyStandardName(otherMatchedSubdivision))) {
                        detail.setImportStatus(GeographyImportStatus.FAILED);
                        detail.setImportStatusReason(Constants.FAILED_REASON_DUPLICATE_DATA_MASTER_DB_NAME);
                    }

                    if(otherMatchedSubdivisions.stream().anyMatch(otherMatchedSubdivision ->
                                           detail.hasAtleastOneMatchingIdentifier(otherMatchedSubdivision))) {
                        detail.setImportStatus(GeographyImportStatus.FAILED);
                        detail.setImportStatusReason(Constants.FAILED_REASON_DUPLICATE_DATA_MASTER_DB_IDENTIFIER);
                    }
                }
                break;
            case DELETE:
                if(!matchingSubdivisions.stream().anyMatch(matchingSubdivision -> detail.hasSameGeographyEntityId(matchingSubdivision))) {
                    detail.setImportStatus(GeographyImportStatus.FAILED);
                    detail.setImportStatusReason(Constants.FAILED_REASON_ENTITY_NOT_FOUND);
                }
                break;
        }
        return !detail.importFailed();
    }

    private List<Subdivision> getMatchingSubdivisions(GeographyStagingDetail detail) {
        Map<Integer, Subdivision> matchingSubdivisions = new HashMap<>();
        try {

            if (detail.getSubdivisionId() != null && detail.getSubdivisionId() > 0) {
                Optional.ofNullable(subdivisionDao.getSubdivisionById(detail.getSubdivisionId()))
                        .ifPresent(matchedSubdivision -> matchingSubdivisions.put(matchedSubdivision.getId(),
                                                                                  matchedSubdivision));
            }

            // if Action is DELETE than do not need to check further for duplicate standard name and identifier
            if (!GeographyActionType.DELETE.equals(detail.getGeographyActionType())) {
                Subdivision subDivisionSearchRequest = Subdivision.builder()
                        .standardName(detail.getStandardName())
                        .countryReference(detail.getCountryId())
                        .build();

                subdivisionDao.getSubdivision(subDivisionSearchRequest).stream()
                        .filter(Objects::nonNull)
                        .filter(subdivision -> !matchingSubdivisions.containsKey(subdivision.getId()))
                        .forEach(subdivision -> matchingSubdivisions.put(subdivision.getId(), subdivision));


                if (detail.getGeographyIdentifier() != null) {
                    for (GeographyIdentifier geographyIdentifier : detail.getGeographyIdentifier()) {
                        Subdivision subdivisionSearchByIdentifier = Subdivision.builder()
                                .identifiers(Collections.singletonList(geographyIdentifier))
                                .countryReference(detail.getCountryId())
                                .build();
                        subdivisionDao.getSubdivision(subdivisionSearchByIdentifier)
                                .stream().filter(subdivision -> !matchingSubdivisions.containsKey(subdivision.getId()))
                                .forEach(subdivision -> matchingSubdivisions.put(subdivision.getId(), subdivision));
                    }
                }
            }
        }
        catch (Exception ex) {
            log.error("Exception while fetching matching subdivisions ", ex);
        }
        return matchingSubdivisions.values().stream().collect(Collectors.toList());
    }

    @Override
    protected boolean validateAutomaticRules(GeographyStagingDetail detail) {
        // to be implemented
        return !detail.importFailed();
    }
}
