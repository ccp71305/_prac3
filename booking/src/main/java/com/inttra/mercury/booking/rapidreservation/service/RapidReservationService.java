package com.inttra.mercury.booking.rapidreservation.service;

import java.util.function.Function;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.booking.networkservices.subscription.ConditionEvaluator;
import com.inttra.mercury.booking.networkservices.geography.model.Geography;
import com.inttra.mercury.booking.rapidreservation.model.Range;
import com.inttra.mercury.booking.rapidreservation.model.RapidReservationConfiguration;
import com.inttra.mercury.booking.rapidreservation.persistence.RapidReservationDao;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import javax.ws.rs.NotFoundException;
import lombok.extern.slf4j.Slf4j;
import static java.util.stream.Collectors.groupingBy;

@Slf4j
public class RapidReservationService {

    private RapidReservationDao rapidReservationDao;

    @Inject
    public RapidReservationService(RapidReservationDao rapidReservationDao) {
        this.rapidReservationDao = rapidReservationDao;
    }

    public void createOrUpdateRapidReservationConfiguration(RapidReservationConfiguration requestConfiguration) {

        List<Range> rangeList = requestConfiguration.getRangeList();
        List<RapidReservationConfiguration> listToSave = new ArrayList<>();

        // Add RangeID
        rangeList.forEach(range -> {
            if(Strings.isNullOrEmpty(range.getRangeId())) {
                range.setRangeId(UUID.randomUUID().toString());
            }
        });
        // Validate RangeList.
        validateRangeList(rangeList);

        String activeRangeId = rangeList.stream().filter(Range::isActive).map(Range::getRangeId).findFirst().orElse("");

        RapidReservationConfiguration configurationObject = RapidReservationConfiguration.builder()
            .conditionId(Strings.isNullOrEmpty(requestConfiguration.getConditionId())? UUID.randomUUID().toString() : requestConfiguration.getConditionId())
            .carrierId(requestConfiguration.getCarrierId())
            .conditionList(requestConfiguration.getConditionList())
            .rangeList(rangeList)
            .prefix(requestConfiguration.getPrefix())
            .suffix(requestConfiguration.getSuffix())
            .build();
        listToSave.add(configurationObject);

        RapidReservationConfiguration lastUpdatedObject = null;
        if(!Strings.isNullOrEmpty(activeRangeId)) {
            lastUpdatedObject = RapidReservationConfiguration.builder()
                .conditionId(activeRangeId)
                .lastUsedValue(requestConfiguration.getLastUsedValue() == null ? 0 : requestConfiguration.getLastUsedValue())
                .build();
            listToSave.add(lastUpdatedObject);
        }
        rapidReservationDao.save(listToSave);
    }

    public RapidReservationConfiguration addOrUpdateRange(String carrierId, String conditionId,  List<Range> rangeList) {
        Optional<RapidReservationConfiguration> rrConfiguration = rapidReservationDao.findByCarrierIdConditionId(carrierId, conditionId);
        if(!rrConfiguration.isPresent()) {
            throw new NotFoundException(String.format("Rapid reservation not found for carrierId %s", carrierId));
        }
        else {
            // Validate Range
            validateRangeList(rangeList);
            rangeList.forEach(range -> rrConfiguration.get().updateRange(range));
            rapidReservationDao.save(rrConfiguration.get());
            return rrConfiguration.get();
        }
    }




    public List<RapidReservationConfiguration> viewRapidReservationConfigurationsForCarrier(String carrierId) {
        return rapidReservationDao.findByCarrierId(carrierId);
    }

    public void deleteRapidReservationConfigurationsForCarrier(String carrierId) {
        rapidReservationDao.delete(RapidReservationConfiguration.builder().carrierId(carrierId).build());
    }

    public String getNextCarrierReferenceNumber(String carrierId, String bookerId, Geography placeOfReceipt) {
        String nextCarrierReferenceNumber = "";
        List<RapidReservationConfiguration> rapidReservationConfigurationList = rapidReservationDao.findByCarrierId(carrierId);
        Map<String, String> conditionValueMap = getConditionValueMap(bookerId, placeOfReceipt);
        for (RapidReservationConfiguration rrConfig : rapidReservationConfigurationList ) {
            if(rrConfig != null && rrConfig.getConditionList() != null && !rrConfig.getConditionList().isEmpty()) {
                    // Evaluate Conditions.
                boolean rrConditionStatus = rrConfig.getConditionList().stream().filter(Objects::nonNull)
                    .map(condition -> condition.evaluateCondition(conditionValueMap))
                    .reduce((statusX, statusY) -> statusX && statusY).orElse(false);

                if(rrConditionStatus) {
                    // Condition satisfied. get Next Number and persist the new number.
                    Range activeRange = rrConfig.getActiveRange();
                    if(activeRange != null) {
                        Optional<RapidReservationConfiguration> configurationOptional = getLastUsedConfiguration(activeRange.getRangeId(), rapidReservationConfigurationList);
                        if(configurationOptional.isPresent()) {
                            long lastUsedNumber = configurationOptional.get().getLastUsedValue();
                            if(lastUsedNumber == 0) {
                                lastUsedNumber = activeRange.getStartingValue();
                            }
                            long nextNumber = lastUsedNumber++;
                            if(checkIfNumberInRange(nextNumber, activeRange)) {
                                saveNextNumber(carrierId, activeRange.getRangeId(), nextNumber);
                                nextCarrierReferenceNumber = String.join("",
                                    Arrays.asList(rrConfig.getPrefix(), String.valueOf(nextNumber), rrConfig.getSuffix())
                                        .stream().filter(Objects::nonNull).collect(Collectors.toList()));

                                // break the loop as the next carrier number is obtained.
                                break;
                            }
                        }
                    }
                }
            }
        }

        return nextCarrierReferenceNumber;
    }

    private Optional<RapidReservationConfiguration> getLastUsedConfiguration(String conditionId, List<RapidReservationConfiguration> rapidReservationConfigurationList) {
        return  rapidReservationConfigurationList.stream().filter(Objects::nonNull)
            .filter(rrConfig -> rrConfig.getConditionId().equals(conditionId)).findFirst();
    }

    private Map<String, String> getConditionValueMap(String bookerId, Geography placeOfReceipt) {
        Map<String, String> conditionValueMap = new HashMap<>();
        conditionValueMap.put(ConditionEvaluator.CONDITION_PLACE_OF_RECEIPT_UNLOC, placeOfReceipt.getUnLocode()); // PlaceOfReceipt UNLOC
        conditionValueMap.put(ConditionEvaluator.CONDITION_PLACE_OF_RECEIPT_COUNTRY_CODE, placeOfReceipt.getCountryCode()); // placeofReceopt CountryCode
        conditionValueMap.put(ConditionEvaluator.CONDITION_BOOKERS_INTTRACOMPANYID, bookerId);// booker Id
        return conditionValueMap;
    }

    private boolean checkIfNumberInRange(long currentValue, Range range) {
        return range.getStartingValue() <= currentValue && currentValue <= range.getEndingValue();
    }

    private void saveNextNumber(String carrierId, String conditionId, Long nextNumber) {
        RapidReservationConfiguration updateLastUsedValue = RapidReservationConfiguration.builder()
            .carrierId(carrierId)
            .conditionId(conditionId)
            .lastUsedValue(nextNumber)
            .build();
        rapidReservationDao.save(updateLastUsedValue);
    }

    private void validateRangeList(List<Range> rangeList) {
        rangeList.forEach(range -> {
            if(range.getStartingValue() < 0) {
                throw new IllegalArgumentException(String.format("Starting value '%s' for range cannot be less than 0", range.getStartingValue().toString()));
            }

            if(range.getStartingValue() >= range.getEndingValue()) {
                throw new IllegalArgumentException(String.format("Starting value '%s' for range cannot be greater than or equal to ending value '%s'",
                    range.getStartingValue().toString(), range.getEndingValue().toString()));
            }
        });

        Map<String, Long> groupedRangeValueMap = rangeList.stream().map(range -> range.getStartingValue().toString() + "_" + range.getEndingValue().toString())
            .collect(groupingBy(Function.identity(), Collectors.counting()));
        if(groupedRangeValueMap.values().stream().anyMatch(x -> x > 1)){
            throw new IllegalArgumentException("Duplicate range found.");
        }

        if(rangeList.stream().filter(Objects::nonNull).filter(Range::isActive).count() > 1) {
            throw new IllegalArgumentException("Multiple range cannot be active.");
        }
    }

}
