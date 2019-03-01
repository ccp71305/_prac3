package com.inttra.mercury.rates.batch.application.parsing.maersk;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import static java.util.Arrays.asList;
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
                .collect(groupingBy(this::containerTypeKey))
                .values().stream()
                .map(this::squashByKey)
                .collect(toList());

        return rates;
    }

    private List<?> containerTypeKey(UnresolvedRate rate) {
        return asList(rate.getKey().getContainerType(), rate.getKey().isNonOperatingReefer());
    }


    private List<UnresolvedRate> splitByContainerType(CsvRecord record) {
        List<UnresolvedRate> unresolvedRates = new ArrayList<>();

        for (CsvContainer container : record.getContainers()) {
            UnresolvedRate unresolvedRate = createUnresolvedRate(
                    record.getKey(),
                    container,
                    record.getCurrency(),
                    record.getCharge(),
                    record.getRateBasis());
            unresolvedRates.add(unresolvedRate);
        }

        return unresolvedRates;
    }

    private UnresolvedRate createUnresolvedRate(
            CsvRecordKey key,
            CsvContainer container,
            String currency,
            String charge,
            String rateBasis) {
        UnresolvedRateKey unresolvedRateKey = unresolvedRateKeyFrom(
                key,
                container.getContainerType(),
                container.isNonOperatingReefer()
        );
        return UnresolvedRate.builder()
                .key(unresolvedRateKey)
                .charges(Collections.singletonList(CsvCharge.builder()
                        .rateBasis(rateBasis)
                        .chargeCode(charge)
                        .cost(CsvCost.builder()
                                .amount(container.getCostAmount())
                                .currency(currency)
                                .build())
                        .build()))
                .build();
    }

    private UnresolvedRate squashByKey(List<UnresolvedRate> rates) {
        return UnresolvedRate.builder()
                .key(rates.get(0).getKey())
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

    private UnresolvedRateKey unresolvedRateKeyFrom(
            CsvRecordKey csvRecordKey,
            String containerType,
            boolean isNonOperatingReefer) {
        return UnresolvedRateKey.builder()
                .containerType(containerType)
                .isNonOperatingReefer(isNonOperatingReefer)
                .receipt(csvRecordKey.getReceipt())
                .portOfLoad(csvRecordKey.getPortOfLoad())
                .portOfDischarge(csvRecordKey.getPortOfDischarge())
                .delivery(csvRecordKey.getDelivery())
                .effectiveDate(csvRecordKey.getEffectiveDate())
                .expiryDate(csvRecordKey.getExpiryDate())
                .serviceMode(csvRecordKey.getServiceMode())
                .commodityName(csvRecordKey.getCommodityName())
                .inclusiveSurcharges(csvRecordKey.getInclusiveSurcharges())
                .quoteNumber(csvRecordKey.getQuoteNumber())
                .customerName(csvRecordKey.getCustomerName())
                .lastAcceptance(csvRecordKey.getLastAcceptance())
                .contractNumber(csvRecordKey.getContractNumber())
                .carrier(csvRecordKey.getCarrier())
                .build();
    }
}
