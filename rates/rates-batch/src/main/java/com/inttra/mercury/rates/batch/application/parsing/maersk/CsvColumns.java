package com.inttra.mercury.rates.batch.application.parsing.maersk;

import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.stream.Stream;

import static java.util.stream.Collectors.toList;

class CsvColumns {
    private static final CsvColumn receipt = new CsvColumn(
            "Receipt",
            (record, value) -> record.getKey().setReceipt(value));

    private static final CsvColumn portOfLoad = new CsvColumn(
            "Port of Loading",
            (record, value) -> record.getKey().setPortOfLoad(value));

    private static final CsvColumn portOfDischarge = new CsvColumn(
            "Port Of Discharge",
            (record, value) -> record.getKey().setPortOfDischarge(value));

    private static final CsvColumn delivery = new CsvColumn(
            "Delivery",
            (record, value) -> record.getKey().setDelivery(value));

    private static final CsvColumn effectiveDate = new CsvColumn(
            "Effective Date",
            (record, value) -> record.getKey().setEffectiveDate(value));

    private static final CsvColumn expiryDate = new CsvColumn(
            "Expiry Date",
            (record, value) -> record.getKey().setExpiryDate(value));

    private static final CsvColumn serviceMode = new CsvColumn(
            "Service Mode",
            (record, value) -> record.getKey().setServiceMode(value));

    private static final CsvColumn commodityName = new CsvColumn(
            "Commodity Name",
            (record, value) -> record.getKey().setCommodityName(value));

    private static final CsvColumn inclusiveSurcharges = new CsvColumn(
            "Inclusive Surcharge",
            (record, value) -> {
                List<String> splitCharges = Arrays.stream(value.split(","))
                        .map(String::trim).collect(toList());
                record.getKey().setInclusiveSurcharges(splitCharges);
            });

    private static final CsvColumn charge = new CsvColumn(
            "Charge",
            CsvRecord::setCharge);

    private static final CsvColumn rateBasis = new CsvColumn(
            "Rate Basis",
            CsvRecord::setRateBasis);

    private static final CsvColumn container20Dry = new CsvColumn(
            "CNTR_20DRY", setterForContainer("20DRY", false));

    private static final CsvColumn container40Dry = new CsvColumn(
            "CNTR_40DRY", setterForContainer("40DRY", false));

    private static final CsvColumn container40HDry = new CsvColumn(
            "CNTR_40HDRY", setterForContainer("40HDRY", false));

    private static final CsvColumn container45HDry = new CsvColumn(
            "CNTR_45HDRY", setterForContainer("45HDRY", false));

    private static final CsvColumn container20Reef = new CsvColumn(
            "CNTR_20REEF", setterForContainer("20REEF", false));

    private static final CsvColumn container40HRef = new CsvColumn(
            "CNTR_40HREF", setterForContainer("40HREF", false));

    private static final CsvColumn container20ReefNor = new CsvColumn(
            "CNTR_20REEF NOR", setterForContainer("20REEF", true));

    private static final CsvColumn container40HRefNor = new CsvColumn(
            "CNTR_40HREF NOR", setterForContainer("40HREF", true));

    private static final CsvColumn quoteNumber = new CsvColumn(
            "Quote Number",
            (record, value) -> record.getKey().setQuoteNumber(value));

    private static final CsvColumn customerName = new CsvColumn(
            "Customer Name",
            (record, value) -> record.getKey().setCustomerName(value));

    private static final CsvColumn lastAcceptanceDate = new CsvColumn(
            "Last Acceptance Date",
            (record, value) -> record.getKey().setLastAcceptance(value));

    public static final CsvColumn contractNumber = new CsvColumn(
            "Contract Number",
            (record, value) -> record.getKey().setContractNumber(value));

    public static final CsvColumn carrier = new CsvColumn(
            "Carrier",
            (record, value) -> record.getKey().setCarrier(value));

    private static BiConsumer<CsvRecord, String> setterForContainer(String containerType, boolean isNonOperatingReefer) {
        return (record, value) -> {
            if (StringUtils.isNotBlank(value)) {
                record.getContainers().add(
                        new CsvContainer(
                                containerType,
                                costFrom(value),
                                isNonOperatingReefer)
                );
            }
        };
    }

    private static CsvCost costFrom(String costString) {
        String[] costSplit = costString.split("\\s+");

        if (costSplit.length != 2) {
            throw new RuntimeException("Could not parse cost into an amount and currency: " + costString);
        }

        return CsvCost.builder()
                .amount(costSplit[0])
                .currency(costSplit[1])
                .build();
    }

    public List<CsvColumn> requiredColumns() {
        return Arrays.asList(receipt, portOfLoad, portOfDischarge, delivery,
                effectiveDate, expiryDate, serviceMode, commodityName, inclusiveSurcharges, charge, rateBasis, quoteNumber,
                customerName, lastAcceptanceDate, contractNumber, carrier);
    }

    public List<CsvColumn> containerColumns() {
        return Arrays.asList(container20Dry, container40Dry, container40HDry, container45HDry, container20Reef,
                container40HRef, container20ReefNor, container40HRefNor);
    }

    public Optional<CsvColumn> columnByName(String name) {
        return Stream.of(requiredColumns(), containerColumns())
                .flatMap(List::stream)
                .filter(column -> columnsAreEqual(column.getColumnName(), name))
                .findFirst();
    }

    private boolean columnsAreEqual(String column1, String column2) {
        List<String> column1Tokens = splitByWhitespace(column1).stream()
                .map(String::toUpperCase).collect(toList());

        List<String> column2Tokens = splitByWhitespace(column2).stream()
                .map(String::toUpperCase).collect(toList());

        return column1Tokens.equals(column2Tokens);
    }

    private List<String> splitByWhitespace(String string) {
        return Arrays.stream(string.split("\\s+"))
                .map(String::trim)
                .collect(toList());
    }
}
