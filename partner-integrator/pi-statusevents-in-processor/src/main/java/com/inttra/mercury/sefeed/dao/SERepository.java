package com.inttra.mercury.sefeed.dao;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.sefeed.util.CCarriageVO;
import com.inttra.mercury.sefeed.util.CEventDateVO;
import com.inttra.mercury.sefeed.util.CEventReferenceVO;
import com.inttra.mercury.sefeed.util.CLocationDetailsVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Singleton
public class SERepository {
    private final SEFeedMapper mapper;

    @Inject
    public SERepository(SEFeedMapper mapper) {
        this.mapper = mapper;
    }

    public Optional<List<String>> getBKMatchData(String transactionId) {
        List<String> result = mapper.getBKMatchData(transactionId);
        return Optional.ofNullable(result);
    }

    public Optional<List<String>> getSIMatchData(String transactionId) {
        List<String> result = mapper.getSIMatchData(transactionId);
        return Optional.ofNullable(result);
    }

    public Optional<List<String>> getBKPartiesWithAccess(String transactionId) {
        List<String> result = mapper.getBKPartiesWithAccess(transactionId);
        return Optional.ofNullable(result);
    }

    public Optional<Set<String>> getSIPartiesWithAccess(String transactionId) {
        Set<String> result = mapper.getSIPartiesWithAccess(transactionId);
        return Optional.ofNullable(result);
    }

    public Optional<Set<String>> getFFPartiesWithAccess(String transactionId) {
        Set<String> result = mapper.getFFPartiesWithAccess(transactionId);
        return Optional.ofNullable(result);
    }

    public Optional<Set<String>> getCarrierForAccess(String transactionId) {
        Set<String> result = mapper.getCarrierForAccess(transactionId);
        return Optional.ofNullable(result);
    }

    public Optional<CCarriageVO> getCarriage(String transactionId) {
        CCarriageVO result = mapper.getCarriage(transactionId);
        return Optional.ofNullable(result);
    }

    public Optional<List<CLocationDetailsVO>> getLocations(String transactionId) {
        List<CLocationDetailsVO> list = mapper.getLocations(transactionId);
        return Optional.ofNullable(list);
    }

    public Optional<List<CEventDateVO>> getEventDateDetails(String transactionId) {
        List<CEventDateVO> list = mapper.getEventDateDetails(transactionId);
        return Optional.ofNullable(list);
    }

    public Optional<EventCode> getEventCodeDetails(@Param("transactionId") String transactionId) {
        EventCode eventCode = mapper.getEventCodeDetails(transactionId);
        return Optional.ofNullable(eventCode);
    }

    public Optional<List<CEventReferenceVO>> getEventReferenceDetails(String transactionId) {
        List<CEventReferenceVO> list = mapper.getEventReferenceDetails(transactionId);
        return Optional.ofNullable(list);
    }

    public Optional<ReportingEntity> getReportingEntity(String transactionId) {
        ReportingEntity reportingEntity = mapper.getReportingEntity(transactionId);
        return Optional.ofNullable(reportingEntity);
    }

    public EquipmentDetails getEquipmentDetailsAndFullIndicator(String transactionId) {
        EquipmentDetails equipmentDetails = mapper.getEquipmentDetailsAndFullIndicator(transactionId);
        return equipmentDetails;
    }

    public Optional<EventLocationDetails> getEventLocationDetails(String transactionId) {
        EventLocationDetails eventDetails = mapper.getEventLocationDetails(transactionId);
        return Optional.ofNullable(eventDetails);
    }

    public StatusEventHeaderInfo getStatusEventHeaderInfo(String transactionId) {
        StatusEventHeaderInfo matchIndicator = mapper.getStatusEventHeaderInfo(transactionId);
        return matchIndicator;
    }
}
