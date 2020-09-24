package com.inttra.mercury.sefeed.dao;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.sefeed.util.CCarriageVO;
import com.inttra.mercury.sefeed.util.CEventDateVO;
import com.inttra.mercury.sefeed.util.CEventReferenceVO;
import com.inttra.mercury.sefeed.util.CLocationDetailsVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Slf4j
@Singleton
public class SERepository {
    private final SEFeedMapper mapper;

    @Inject
    public SERepository(SEFeedMapper mapper) {
        this.mapper = mapper;
    }

    public Optional<List<String>> getBKMatchData(String transactionId) {
        long startTime = System.currentTimeMillis();
        List<String> result = mapper.getBKMatchData(transactionId);
        log.info("Processed getBKMatchData with TransactionId : {} in {}ms",transactionId, (System.currentTimeMillis() - startTime));
        return Optional.ofNullable(result);
    }

    public Optional<List<String>> getSIMatchData(String transactionId) {
        long startTime = System.currentTimeMillis();
        List<String> result = mapper.getSIMatchData(transactionId);
        log.info("Processed getSIMatchData with TransactionId : {} in {}ms",transactionId, (System.currentTimeMillis() - startTime));
        return Optional.ofNullable(result);
    }

    public Optional<List<String>> getBKPartiesWithAccess(String transactionId) {
        long startTime = System.currentTimeMillis();
        List<String> result = mapper.getBKPartiesWithAccess(transactionId);
        log.info("Processed getBKPartiesWithAccess with TransactionId : {} in {}ms",transactionId, (System.currentTimeMillis() - startTime));
        return Optional.ofNullable(result);
    }

    public Optional<Set<String>> getSIPartiesWithAccess(String transactionId) {
        long startTime = System.currentTimeMillis();
        Set<String> result = mapper.getSIPartiesWithAccess(transactionId);
        log.info("Processed getSIPartiesWithAccess with TransactionId : {} in {}ms",transactionId, (System.currentTimeMillis() - startTime));
        return Optional.ofNullable(result);
    }

    public Optional<Set<String>> getFFPartiesWithAccess(String transactionId) {
        long startTime = System.currentTimeMillis();
        Set<String> result = mapper.getFFPartiesWithAccess(transactionId);
        log.info("Processed getFFPartiesWithAccess with TransactionId : {} in {}ms",transactionId, (System.currentTimeMillis() - startTime));
        return Optional.ofNullable(result);
    }

    public Optional<Set<String>> getCarrierForAccess(String transactionId) {
        long startTime = System.currentTimeMillis();
        Set<String> result = mapper.getCarrierForAccess(transactionId);
        log.info("Processed getCarrierForAccess with TransactionId : {} in {}ms",transactionId, (System.currentTimeMillis() - startTime));
        return Optional.ofNullable(result);
    }

    public Optional<CCarriageVO> getCarriage(String transactionId) {
        long startTime = System.currentTimeMillis();
        CCarriageVO result = mapper.getCarriage(transactionId);
        log.info("Processed getCarriage with TransactionId : {} in {}ms",transactionId, (System.currentTimeMillis() - startTime));
        return Optional.ofNullable(result);
    }

    public Optional<List<CLocationDetailsVO>> getLocations(String transactionId) {
        long startTime = System.currentTimeMillis();
        List<CLocationDetailsVO> list = mapper.getLocations(transactionId);
        log.info("Processed getLocations with TransactionId : {} in {}ms",transactionId, (System.currentTimeMillis() - startTime));
        return Optional.ofNullable(list);
    }

    public Optional<List<CEventDateVO>> getEventDateDetails(String transactionId) {
        long startTime = System.currentTimeMillis();
        List<CEventDateVO> list = mapper.getEventDateDetails(transactionId);
        log.info("Processed getEventDateDetails with TransactionId : {} in {}ms",transactionId, (System.currentTimeMillis() - startTime));
        return Optional.ofNullable(list);
    }

    public Optional<EventCode> getEventCodeDetails(@Param("transactionId") String transactionId) {
        long startTime = System.currentTimeMillis();
        EventCode eventCode = mapper.getEventCodeDetails(transactionId);
        log.info("Processed getEventCodeDetails with TransactionId : {} in {}ms",transactionId, (System.currentTimeMillis() - startTime));
        return Optional.ofNullable(eventCode);
    }

    public Optional<List<CEventReferenceVO>> getEventReferenceDetails(String transactionId) {
        long startTime = System.currentTimeMillis();
        List<CEventReferenceVO> list = mapper.getEventReferenceDetails(transactionId);
        log.info("Processed getEventReferenceDetails with TransactionId : {} in {}ms",transactionId, (System.currentTimeMillis() - startTime));
        return Optional.ofNullable(list);
    }

    public Optional<ReportingEntity> getReportingEntity(String transactionId) {
        long startTime = System.currentTimeMillis();
        ReportingEntity reportingEntity = mapper.getReportingEntity(transactionId);
        log.info("Processed getReportingEntity with TransactionId : {} in {}ms",transactionId, (System.currentTimeMillis() - startTime));
        return Optional.ofNullable(reportingEntity);
    }

    public EquipmentDetails getEquipmentDetailsAndFullIndicator(String transactionId) {
        long startTime = System.currentTimeMillis();
        EquipmentDetails equipmentDetails = mapper.getEquipmentDetailsAndFullIndicator(transactionId);
        log.info("Processed getEquipmentDetailsAndFullIndicator with TransactionId : {} in {}ms",transactionId, (System.currentTimeMillis() - startTime));
        return equipmentDetails;
    }

    public Optional<EventLocationDetails> getEventLocationDetails(String transactionId) {
        long startTime = System.currentTimeMillis();
        EventLocationDetails eventDetails = mapper.getEventLocationDetails(transactionId);
        log.info("Processed getEventLocationDetails with TransactionId : {} in {}ms",transactionId, (System.currentTimeMillis() - startTime));
        return Optional.ofNullable(eventDetails);
    }

    public StatusEventHeaderInfo getStatusEventHeaderInfo(String transactionId) {
        long startTime = System.currentTimeMillis();
        StatusEventHeaderInfo matchIndicator = mapper.getStatusEventHeaderInfo(transactionId);
        log.info("Processed getStatusEventHeaderInfo with TransactionId : {} in {}ms",transactionId, (System.currentTimeMillis() - startTime));
        return matchIndicator;
    }
}
