package com.inttra.mercury.rates.application.parsing.maersk;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.Stream;

import static java.util.stream.Collectors.toList;
import static java.util.stream.Collectors.toMap;

@Slf4j
public class CsvHeaderFactory {
    public static final String REQUIRED_COLUMNS_NOT_PRESENT_ERROR = "Not all of the required requiredColumns are present in the header";
    public static final String MIN_ONE_CONTAINER_ERROR = "At least one container column needs to be present";

    private static final String DELIMITER = ";";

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

    private static final CsvColumn inclusiveSurcharge = new CsvColumn(
            "Inclusive Surcharge",
            (record, value) -> record.getKey().setInclusiveSurcharge(value));

    private static final CsvColumn charge = new CsvColumn(
            "Charge",
            CsvRecord::setCharge);

    private static final CsvColumn rateBasis = new CsvColumn(
            "Rate Basis",
            CsvRecord::setRateBasis);

    private static final CsvColumn container20Dry = new CsvColumn(
            "CNTR_20DRY", containerSetter("CNTR_20DRY"));

    private static final CsvColumn container40Dry = new CsvColumn(
            "CNTR_40DRY", containerSetter("CNTR_40DRY"));

    private static final CsvColumn container40HDry = new CsvColumn(
            "CNTR_40HDRY", containerSetter("CNTR_40HDRY"));

    private static final CsvColumn container45HDry = new CsvColumn(
            "CNTR_45HDRY", containerSetter("CNTR_45HDRY"));

    private static final CsvColumn quoteNumber = new CsvColumn(
            "Quote Number",
            (record, value) -> record.getKey().setQuoteNumber(value));

    private static final CsvColumn customerName = new CsvColumn(
            "Customer Name",
            (record, value) -> record.getKey().setCustomerName(value));

    private static final CsvColumn lastAcceptanceDate = new CsvColumn(
            "Last Acceptance Date",
            (record, value) -> record.getKey().setLastAcceptance(value));

    private static final CsvColumn contractNumber = new CsvColumn(
            "Contract Number",
            (record, value) -> record.getKey().setContractNumber(value));

    private static final CsvColumn carrier = new CsvColumn(
            "Carrier",
            (record, value) -> record.getKey().setCarrier(value));

    private static BiConsumer<CsvRecord, String> containerSetter(String containerType) {
        return (record, value) -> {
            if (StringUtils.isNotBlank(value)) {
                record.getContainers().add(new Container(containerType, value));
            }
        };
    }

    private static final List<CsvColumn> requiredColumns = Arrays.asList(receipt, portOfLoad, portOfDischarge, delivery,
            effectiveDate, expiryDate, serviceMode, commodityName, inclusiveSurcharge, charge, rateBasis, quoteNumber,
            customerName, lastAcceptanceDate, contractNumber, carrier);

    private static final List<CsvColumn> containerColumns = Arrays.asList(container20Dry, container40Dry, container40HDry,
            container45HDry);

    private final Map<String, CsvColumn> columnByName = Stream.of(requiredColumns, containerColumns).flatMap(List::stream)
            .collect(toMap(column -> column.getColumnName().toUpperCase(), Function.identity()));

    public CsvHeader fromString(String header) {
        if (StringUtils.isBlank(header)) {
            throw new IllegalArgumentException("The header cannot be created from an empty string");
        }

        List<String> tokenizedHeader = tokenize(header);
        CsvHeader csvHeader = parseFromTokenizedHeader(tokenizedHeader);

        verifyNecessaryColumnsArePresent(csvHeader);

        return csvHeader;
    }

    private List<String> tokenize(String header) {
        return Arrays.stream(header.split(DELIMITER))
                .map(String::trim)
                .collect(toList());
    }

    private CsvHeader parseFromTokenizedHeader(List<String> tokenizedHeader) {
        List<CsvColumnWithIndex> columnsWithIndex = new ArrayList<>();

        for (int index = 0; index < tokenizedHeader.size(); index++) {
            String columnName = tokenizedHeader.get(index);

            CsvColumn maerskCsvColumn = columnByName.get(columnName.toUpperCase());
            if (maerskCsvColumn == null) {
                log.warn("Column name " + columnName + " could not be identified");
                continue;
            }

            columnsWithIndex.add(new CsvColumnWithIndex(maerskCsvColumn, index));
        }

        return new CsvHeader(columnsWithIndex);
    }

    private void verifyNecessaryColumnsArePresent(CsvHeader csvHeader) {
        List<CsvColumn> presentColumns = csvHeader.getColumns().stream()
                .map(CsvColumnWithIndex::getCsvColumn)
                .collect(toList());

        List<CsvColumn> intersection = requiredColumns.stream()
                .filter(presentColumns::contains)
                .collect(toList());

        if (intersection.size() != requiredColumns.size()) {
            throw new RuntimeException(REQUIRED_COLUMNS_NOT_PRESENT_ERROR);
        }

        if (presentColumns.stream().noneMatch(containerColumns::contains)) {
            throw new RuntimeException(MIN_ONE_CONTAINER_ERROR);
        }
    }
}
