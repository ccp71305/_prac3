package com.inttra.mercury.alliancepartner.persistance;

import com.inttra.mercury.alliancepartner.model.AlliancePartnerEntityType;
import com.inttra.mercury.alliancepartner.model.AlliancePartnerImportStatus;
import com.inttra.mercury.alliancepartner.model.AlliancePartnerStagingDetail;
import com.inttra.mercury.alliancepartner.model.AlliancePartnerStagingDetails;

import jakarta.inject.Inject;

import java.util.List;

public class AlliancePartnerStagingDetailDao {

    private final AlliancePartnerStagingDetailMapper mapper;

    @Inject
    public AlliancePartnerStagingDetailDao(AlliancePartnerStagingDetailMapper mapper) {
        this.mapper = mapper;
    }

    public void insertStagingDetail(AlliancePartnerStagingDetail stagingDetail) {
        mapper.insertStagingDetail(stagingDetail);
    }

    public AlliancePartnerStagingDetails getStagingDetails(Integer fileId,
            AlliancePartnerEntityType entityType,
            AlliancePartnerImportStatus importStatus,
            int batchSize,
            int offset) {
        List<AlliancePartnerStagingDetail> results =
                mapper.getStagingDetails(fileId, entityType, importStatus, batchSize, offset);
        int totalCount = mapper.getStagingDetailsTotalCount(fileId, entityType);

        return AlliancePartnerStagingDetails.builder()
                .totalCount(totalCount)
                .resultsCount(results.size())
                .results(results)
                .build();
    }

    public List<AlliancePartnerStagingDetail> getAllStagingDetails(Integer fileId, AlliancePartnerEntityType entityType) {
        int total = mapper.getStagingDetailsTotalCount(fileId, entityType);
        return mapper.getStagingDetails(fileId, entityType, null, total == 0 ? 1 : total, 0);
    }

    public boolean hasAnyFailures(Integer fileId, AlliancePartnerEntityType entityType) {
        return mapper.getFailedCount(fileId, entityType) > 0;
    }

    public void updateStagingDetail(AlliancePartnerStagingDetail stagingDetail) {
        mapper.updateStagingDetail(stagingDetail);
    }
}
