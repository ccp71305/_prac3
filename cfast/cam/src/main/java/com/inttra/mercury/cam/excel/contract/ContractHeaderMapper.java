package com.inttra.mercury.cam.excel.contract;

import com.google.common.base.Strings;
import com.google.common.collect.ImmutableSet;
import com.inttra.mercury.cam.excel.Cell;
import com.inttra.mercury.cam.excel.ExcelRow;

import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Maps a set of expected column header strings to their column numbers. This allows the spreadsheet upload to be
 * more flexible, and gracefully handle if additional columns are present, or if optional columns are missing.
 */
public class ContractHeaderMapper {

    /**
     * These columns must be present. If they are not, the import will fail.
     */
    private static final Set<StaticSpreadsheetColumn> REQUIRED_COLUMNS = ImmutableSet.<StaticSpreadsheetColumn>builder()
            .add(StaticSpreadsheetColumn.CARRIER_SCAC)
            .add(StaticSpreadsheetColumn.CONTRACT_ID)
            .add(StaticSpreadsheetColumn.EFFECTIVE_FROM)
            .add(StaticSpreadsheetColumn.EFFECTIVE_UNTIL)
            .add(StaticSpreadsheetColumn.CONTRACT_MQC)
            .add(StaticSpreadsheetColumn.TRADELANE)
            .build();


    /**
     * Gets a Map that maps from an expected column enum to the 0-based index on the uploaded sheet.
     *
     * @param excelRows the excel rows of the uploaded worksheet
     * @param zeroBasedHeaderRowNumber the 0-based row number at which the header row should be found
     * @param headerErrors a collection of error messages to which any error messages are appended
     *
     * @return the map, which may be empty but will never be null.
     */
    public Map<StaticSpreadsheetColumn, Integer> getColumnMapping(
            final List<ExcelRow> excelRows,
            final int zeroBasedHeaderRowNumber,
            final Collection<String> headerErrors) {
        final Optional<ExcelRow> headerRow = excelRows.stream().skip(zeroBasedHeaderRowNumber).findFirst();

        if (headerRow.isPresent()) {
            return mapHeaderRow(headerRow.get(), headerErrors);
        } else {
            headerErrors.add("Excel sheet does not have a header row in the expected location");
            return Collections.emptyMap();
        }
    }


    /**
     * Gets a Map that maps from an expected column enum to the 0-based index on supplied header row.
     *
     * @param headerRow the excel row for the column headers
     * @param headerErrors a collection of error messages to which any error messages are appended
     *
     * @return the map, which may be empty but will never be null.
     */
    private Map<StaticSpreadsheetColumn, Integer> mapHeaderRow(final ExcelRow headerRow, final Collection<String> headerErrors) {
        /*
         * The set of recognized column headers that are found. This will be compared to REQUIRED_COLUMNS to see if any
         * are missing.
         */
        final Set<StaticSpreadsheetColumn> foundHeaders = EnumSet.noneOf(StaticSpreadsheetColumn.class);

        final Map<StaticSpreadsheetColumn, Integer> returnValue = new EnumMap<>(StaticSpreadsheetColumn.class);

        for (int columnNumber = 0; columnNumber < headerRow.getCells().size(); columnNumber++) {
            final Cell cell = headerRow.getCell(columnNumber);
            final Optional<StaticSpreadsheetColumn> column = getColumnHeader(cell);
            if (column.isPresent()) {
                final StaticSpreadsheetColumn recognizedColumn = column.get();
                if (returnValue.containsKey(recognizedColumn)) {
                    headerErrors.add(String.format("Column \"%s\" is specified multiple times.", cell.getV()));
                } else {
                    returnValue.put(recognizedColumn, columnNumber);
                    foundHeaders.add(recognizedColumn);
                }
            }
        }

        if (!foundHeaders.containsAll(REQUIRED_COLUMNS)) {
            headerErrors.add("Excel sheet is missing required column(s)");
        }

        return returnValue;
    }


    private Optional<StaticSpreadsheetColumn> getColumnHeader(final Cell cell) {
        final String headerText = Strings.nullToEmpty(cell.getV()).toLowerCase().trim();
        switch (headerText) {
            case "carrier id (scac)":
                return Optional.of(StaticSpreadsheetColumn.CARRIER_SCAC);
            case "contract number":
                return Optional.of(StaticSpreadsheetColumn.CONTRACT_ID);
            case "effective from":
                return Optional.of(StaticSpreadsheetColumn.EFFECTIVE_FROM);
            case "effective until":
                return Optional.of(StaticSpreadsheetColumn.EFFECTIVE_UNTIL);
            case "version number":
                return Optional.of(StaticSpreadsheetColumn.CONTRACT_VERSION_NUMBER);
            case "comment":
                return Optional.of(StaticSpreadsheetColumn.COMMENT);
            case "contract mqc":
                return Optional.of(StaticSpreadsheetColumn.CONTRACT_MQC);
            case "tradelane":
            case "trade lane":
                return Optional.of(StaticSpreadsheetColumn.TRADELANE);
            default:
                return Optional.empty();
        }
    }
}
