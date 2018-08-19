package com.inttra.mercury.booking.rapidreservation.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.booking.networkservices.common.ConditionEvaluator;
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
import lombok.extern.slf4j.Slf4j;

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
        rangeList.forEach(range -> {
            if(Strings.isNullOrEmpty(range.getRangeId())) {
                range.setRangeId(UUID.randomUUID().toString());
            }
        });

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


    public List<RapidReservationConfiguration> viewRapidReservationConfigurationsForCarrier(String carrierId) {
        return rapidReservationDao.findByCarrierId(carrierId);
    }

    public String getNextCarrierReferenceNumber(String carrierId, String bookerId, Geography placeOfReceipt) {
        String nextCarrierReferenceNumber = "";
        List<RapidReservationConfiguration> rapidReservationConfigurationList = rapidReservationDao.findByCarrierId(carrierId);
        if(rapidReservationConfigurationList.isEmpty()) {
            return "";
        }

        Map<String, String> conditionValueMap = new HashMap<>();

        // PlaceOfReceipt UNLOC
        conditionValueMap.put(ConditionEvaluator.CONDITION_PLACE_OF_RECEIPT_UNLOC, placeOfReceipt.getUnLocode());

        // placeofReceopt CountryCode
        conditionValueMap.put(ConditionEvaluator.CONDITION_PLACE_OF_RECEIPT_COUNTRY_CODE, placeOfReceipt.getCountryCode());

        // booker Id
        conditionValueMap.put(ConditionEvaluator.CONDITION_BOOKERS_INTTRACOMPANYID, bookerId);

        for (RapidReservationConfiguration rrConfig : rapidReservationConfigurationList ) {
            if(rrConfig != null && rrConfig.getConditionList() != null && !rrConfig.getConditionList().isEmpty()) {
                boolean rrConditionStatus = rrConfig.getConditionList().stream().map(condition -> condition.evaluateCondition(conditionValueMap))
                    .reduce((statusX, statusY) -> statusX && statusY).orElse(false);
                if(rrConditionStatus) {
                    Range activeRange = rrConfig.getActiveRange();
                    if(activeRange != null) {
                        Optional<RapidReservationConfiguration> configurationOptional = rapidReservationDao.findByCarrierIdConditionId(carrierId, activeRange.getRangeId());
                        if(configurationOptional.isPresent()) {
                            long nextNumber = configurationOptional.get().getLastUsedValue() + 1;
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

}
