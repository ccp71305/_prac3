package com.inttra.mercury.shippinginstruction.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.shippinginstruction.dao.EDIReconcile;
import com.inttra.mercury.shippinginstruction.dao.EDIReconcileDao;
import com.inttra.mercury.shippinginstruction.model.SIAcknowledgementStatus;
import com.inttra.mercury.shippinginstruction.resources.SummaryResponse;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
public class SIService {
    private SIElasticSearchService SIElasticSearchService;
    private EDIReconcileDao ediReconcileDao;

    @Inject
    public SIService(SIElasticSearchService SIElasticSearchService, EDIReconcileDao ediReconcileDao) {
        this.SIElasticSearchService = SIElasticSearchService;
        this.ediReconcileDao = ediReconcileDao;
    }

    private LocalDateTime calculateFromDateTime(int daysInRange) {
        return LocalDate.now().atStartOfDay().minusDays(daysInRange);
    }

    public SummaryResponse getSISummary(Integer companyId, int daysInRange) {
        try {
            LocalDateTime fromDateTime = calculateFromDateTime(daysInRange);
            ElasticSearchResponse elasticSearchResponse = SIElasticSearchService.getSISummary(companyId, fromDateTime);
            List<EDIReconcile> records = new ArrayList<>();
            if (elasticSearchResponse.getInttraRefIds() != null && elasticSearchResponse.getInttraRefIds().size() > 0)
                records = ediReconcileDao.getEDIReconcile(elasticSearchResponse.getInttraRefIds());
            return buildResponse(elasticSearchResponse, records);
        } catch (Exception ex) {
            String errorMsg = String.format("Error in SI Service. CompanyId : %s, DaysInRange : %s, Error ->", companyId, daysInRange);
            log.error(errorMsg + ex.getMessage(), ex);
            throw new RuntimeException(ex);
        }
    }

    private SummaryResponse buildResponse(ElasticSearchResponse elasticSearchResponse, List<EDIReconcile> records) {
        return new SummaryResponse(elasticSearchResponse.getSubmittedStatusCount(),
                elasticSearchResponse.getAmendedStatusCount(),
                getCountByStatus(records, SIAcknowledgementStatus.ACCEPTED),
                getCountByStatus(records, SIAcknowledgementStatus.REJECTED),
                getCountByStatus(records, SIAcknowledgementStatus.PENDING),
                getNAAckCounts(elasticSearchResponse.getInttraRefIds(), records));
    }

    private long getCountByStatus(List<EDIReconcile> records, SIAcknowledgementStatus acknowledgementStatus) {
        return records.stream()
                .filter(ediReconcile -> ediReconcile.getAckStatus() != null)
                .filter(ediReconcile -> SIAcknowledgementStatus.fromValue(ediReconcile.getAckStatus()) == acknowledgementStatus)
                .count();
    }

    private long getNAAckCounts(List<String> siIds, List<EDIReconcile> ediReconciles) {
        List<String> reconciledSIIds = ediReconciles.stream().map(EDIReconcile::getSiId).collect(Collectors.toList());
        long nonReconciledSiIdCounts = siIds.stream().filter(siId -> !reconciledSIIds.contains(siId)).count();
        return nonReconciledSiIdCounts +
                ediReconciles.stream()
                        .filter(ediReconcile ->
                                Strings.isNullOrEmpty(ediReconcile.getAckStatus()) ||
                                        SIAcknowledgementStatus.fromValue(ediReconcile.getAckStatus()) == SIAcknowledgementStatus.NOACK)
                        .count();
    }

    public boolean updateSIAcknowledge(String siInttraRef, String status) {
        log.info(String.format("SI InttraReference : %s, Status : %s", siInttraRef, status));
        return ediReconcileDao.updateReconcile(siInttraRef, SIAcknowledgementStatus.valueOf(status.toUpperCase()));
    }
}
