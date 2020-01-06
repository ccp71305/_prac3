package com.inttra.mercury.shippinginstruction.service;

import com.google.inject.Inject;
import com.inttra.mercury.shippinginstruction.dao.EDIReconcile;
import com.inttra.mercury.shippinginstruction.dao.EDIReconcileDao;
import com.inttra.mercury.shippinginstruction.model.SIAcknowledgementStatus;
import com.inttra.mercury.shippinginstruction.resources.SummaryResponse;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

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
        return LocalDateTime.now().minusDays(daysInRange);
    }

    public SummaryResponse getSISummary(Integer companyId, int daysInRange) {
        LocalDateTime fromDateTime = calculateFromDateTime(daysInRange);
        ElasticSearchResponse elasticSearchResponse = SIElasticSearchService.getSISummary(companyId, fromDateTime);
        List<EDIReconcile> records = new ArrayList<>();
        if(elasticSearchResponse.getSiIds() != null && elasticSearchResponse.getSiIds().size() > 0)
            records=ediReconcileDao.getEDIReconcile(elasticSearchResponse.getSiIds());
        return buildResponse(elasticSearchResponse, records);
    }

    private SummaryResponse buildResponse(ElasticSearchResponse elasticSearchResponse, List<EDIReconcile> records) {
        return new SummaryResponse(elasticSearchResponse.getSubmittedStatusCount(),
                elasticSearchResponse.getAmendedStatusCount(),
                getCountByStatus(records, SIAcknowledgementStatus.ACCEPTED),
                getCountByStatus(records, SIAcknowledgementStatus.REJECTED),
                getCountByStatus(records, SIAcknowledgementStatus.PENDING),
                getCountByStatus(records, SIAcknowledgementStatus.NOACK));
    }

    private long getCountByStatus(List<EDIReconcile> records, SIAcknowledgementStatus acknowledgementStatus) {
        return records.stream()
                .filter(ediReconcile -> ediReconcile.getAckStatus() != null)
                .filter(ediReconcile -> SIAcknowledgementStatus.valueOf(ediReconcile.getAckStatus()) == acknowledgementStatus)
                .count();
    }
}
