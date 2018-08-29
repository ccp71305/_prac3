package com.inttra.mercury.rates.batch.application.parsing.maersk;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.toList;

public class CsvRecordToUnresolvedRateMapper {

    public static final String RECORDS_NOT_SAME_KEY_ERROR = "All records need to have the same key";

    public List<UnresolvedRate> map(List<CsvRecord> recordsOfSameKey) {
        Objects.requireNonNull(recordsOfSameKey, "recordsOfSameKey");
        if (!haveSameKey(recordsOfSameKey)) {
            throw new IllegalArgumentException(RECORDS_NOT_SAME_KEY_ERROR);
        }

        List<UnresolvedRate> recordsSplitByContainerType = recordsOfSameKey.stream()
                .map(this::splitByContainerType)
                .flatMap(Collection::stream)
                .collect(toList());

        List<UnresolvedRate> rates = recordsSplitByContainerType.stream()
                .collect(groupingBy(UnresolvedRate::getContainerType))
                .values().stream()
                .map(this::squashByKey)
                .collect(toList());

        return rates;
    }


    private List<UnresolvedRate> splitByContainerType(CsvRecord record) {
        List<UnresolvedRate> unresolvedRates = new ArrayList<>();

        for (CsvContainer container : record.getContainers()) {
            UnresolvedRate unresolvedRate = createUnresolvedRate(
                    record.getKey(),
                    container,
                    record.getCharge(),
                    record.getRateBasis());
            unresolvedRates.add(unresolvedRate);
        }

        return unresolvedRates;
    }

    private UnresolvedRate createUnresolvedRate(
            UnresolvedRateKey key,
            CsvContainer container,
            String charge,
            String rateBasis) {
        return UnresolvedRate.builder()
                .key(key)
                .containerType(container.getContainerType())
                .isNonOperatingReefer(container.isNonOperatingReefer())
                .charges(Collections.singletonList(CsvCharge.builder()
                        .rateBasis(rateBasis)
                        .chargeCode(charge)
                        .cost(container.getCost())
                        .build()))
                .build();
    }

    private UnresolvedRate squashByKey(List<UnresolvedRate> rates) {
        return UnresolvedRate.builder()
                .key(rates.get(0).getKey())
                .containerType(rates.get(0).getContainerType())
                .isNonOperatingReefer(rates.get(0).isNonOperatingReefer())
                .charges(rates.stream()
                        .map(UnresolvedRate::getCharges)
                        .flatMap(Collection::stream)
                        .collect(toList()))
                .build();
    }

    private boolean haveSameKey(List<CsvRecord> records) {
        return records.isEmpty() || records.stream()
                .map(CsvRecord::getKey)
                .allMatch(records.get(0).getKey()::equals);
    }
}
