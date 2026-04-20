package com.inttra.mercury.commercialentity.persistance;

import com.inttra.mercury.commercialentity.model.CommercialEntityImportStatus;
import com.inttra.mercury.commercialentity.model.CommercialEntityStagingDetail;
import com.inttra.mercury.commercialentity.model.CommercialEntityStagingDetails;
import com.inttra.mercury.commercialentity.model.EntityPartnerType;
import lombok.extern.slf4j.Slf4j;

import jakarta.inject.Inject;
import java.util.List;
import java.util.Optional;

@Slf4j
public class CommercialEntityStagingDetailDao {

    private final CommercialEntityStagingDetailMapper mapper;

    @Inject
    public CommercialEntityStagingDetailDao(CommercialEntityStagingDetailMapper mapper) {
        this.mapper = mapper;
    }

    public void insertStagingDetail(CommercialEntityStagingDetail stagingDetail) {
        mapper.insertStagingDetail(stagingDetail);
    }

    public CommercialEntityStagingDetails getStagingDetails(
            Integer fileId,
            EntityPartnerType entityType,
            CommercialEntityImportStatus importStatus,
            int batchSize,
            int offset) {
        List<CommercialEntityStagingDetail> results =
                mapper.getStagingDetails(fileId, entityType, importStatus, batchSize, offset);
        int totalCount = mapper.getStagingDetailsTotalCount(fileId, entityType);
        return CommercialEntityStagingDetails.builder()
                .totalCount(totalCount)
                .resultsCount(results.size())
                .results(results)
                .build();
    }

    /**
     * Fetch ALL staging rows for a file (no pagination); used for result Excel generation.
     */
    public List<CommercialEntityStagingDetail> getAllStagingDetails(Integer fileId, EntityPartnerType entityType) {
        int total = mapper.getStagingDetailsTotalCount(fileId, entityType);
        return mapper.getStagingDetails(fileId, entityType, null, total == 0 ? 1 : total, 0);
    }

    public boolean hasAnyFailures(Integer fileId, EntityPartnerType entityType) {
        return mapper.getFailedCount(fileId, entityType) > 0;
    }

    public void updateStagingDetail(CommercialEntityStagingDetail stagingDetail) {
        mapper.updateStagingDetail(stagingDetail);
    }
}






