package com.inttra.mercury.cam.excel.contract;

import com.inttra.mercury.cam.excel.Cell;
import com.inttra.mercury.cam.excel.ExcelRow;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

public class ContractHeaderMapperTest {

    private ContractHeaderMapper instance;

    @Before
    public void setup() {
        instance = new ContractHeaderMapper();
    }


    @Test
    public void getColumnMapping_returnsAnErrorRowIfThereAreNoRows() {
        final List<String> errors = new ArrayList<>();

        final List<ExcelRow> rows = Collections.emptyList();

        final Map<StaticSpreadsheetColumn, Integer> result = instance.getColumnMapping(rows, 1, errors);

        assertThat(result.isEmpty()).isTrue();
        assertThat(errors.size()).isEqualTo(1);
        assertThat(errors.get(0)).isEqualTo("Excel sheet does not have a header row in the expected location");
    }

    @Test
    public void getColumnMapping_returnsAnErrorRowIfThereAreNoHeaderRows() {
        final List<String> errors = new ArrayList<>();

        final List<ExcelRow> rows = Collections.singletonList(getEmptyRow());

        final Map<StaticSpreadsheetColumn, Integer> result = instance.getColumnMapping(rows, 1, errors);

        assertThat(result.isEmpty()).isTrue();
        assertThat(errors.size()).isEqualTo(1);
        assertThat(errors.get(0)).isEqualTo("Excel sheet does not have a header row in the expected location");
    }

    @Test
    public void getColumnMapping_returnsAnErrorRowIfThereIsAnEmptyHeaderRows() {
        final List<String> errors = new ArrayList<>();

        final List<ExcelRow> rows = Arrays.asList(getEmptyRow(), getEmptyRow());

        final Map<StaticSpreadsheetColumn, Integer> result = instance.getColumnMapping(rows, 1, errors);

        assertThat(result.isEmpty()).isTrue();
        assertThat(errors.size()).isEqualTo(1);
        assertThat(errors.get(0)).isEqualTo("Excel sheet is missing required column(s)");
    }

    @Test
    public void getColumnMapping_returnsAnErrorRowIfTheHeaderRowIsMissingCarrierID() {
        testGetColumnMapping_returnsAnErrorRowIfTheHeadereRowIsMissingSomething("Carrier ID (SCAC)");
    }

    @Test
    public void getColumnMapping_returnsAnErrorRowIfTheHeaderRowIsMissingContractNumber() {
        testGetColumnMapping_returnsAnErrorRowIfTheHeadereRowIsMissingSomething("Contract Number");
    }

    @Test
    public void getColumnMapping_returnsAnErrorRowIfTheHeaderRowIsMissingEffectiveFrom() {
        testGetColumnMapping_returnsAnErrorRowIfTheHeadereRowIsMissingSomething("Effective From");
    }

    @Test
    public void getColumnMapping_returnsAnErrorRowIfTheHeaderRowIsMissingEffectiveUntil() {
        testGetColumnMapping_returnsAnErrorRowIfTheHeadereRowIsMissingSomething("Effective Until");
    }

    @Test
    public void getColumnMapping_returnsAnErrorRowIfTheHeaderRowIsMissingContractMQC() {
        testGetColumnMapping_returnsAnErrorRowIfTheHeadereRowIsMissingSomething("Contract MQC");
    }

    @Test
    public void getColumnMapping_returnsAnErrorRowIfTheHeaderRowIsMissingTradeLane() {
        testGetColumnMapping_returnsAnErrorRowIfTheHeadereRowIsMissingSomething("Trade Lane");
    }

    @Test
    public void getColumnMapping_mapsCorrectlyForRequiredHeaders() {
        final List<String> errors = new ArrayList<>();

        final List<String> columnHeaders = getRequiredHeaders();
        final List<Cell> headerCells = columnHeaders.stream().map(Cell::new).collect(Collectors.toList());

        final List<ExcelRow> rows = Arrays.asList(getEmptyRow(), new ExcelRow(1, headerCells));

        final Map<StaticSpreadsheetColumn, Integer> result = instance.getColumnMapping(rows, 1, errors);

        assertThat(result.size()).isEqualTo(headerCells.size());
        assertThat(result.get(StaticSpreadsheetColumn.CARRIER_SCAC)).isEqualTo(3);
        assertThat(result.get(StaticSpreadsheetColumn.CONTRACT_ID)).isEqualTo(1);
        assertThat(result.get(StaticSpreadsheetColumn.EFFECTIVE_FROM)).isEqualTo(4);
        assertThat(result.get(StaticSpreadsheetColumn.EFFECTIVE_UNTIL)).isEqualTo(0);
        assertThat(result.get(StaticSpreadsheetColumn.CONTRACT_VERSION_NUMBER)).isNull();
        assertThat(result.get(StaticSpreadsheetColumn.COMMENT)).isNull();
        assertThat(result.get(StaticSpreadsheetColumn.CONTRACT_MQC)).isEqualTo(2);
        assertThat(result.get(StaticSpreadsheetColumn.TRADELANE)).isEqualTo(5);

        assertThat(errors.size()).isEqualTo(0);
    }

    @Test
    public void getColumnMapping_mapsCorrectlyForAllKnownHeaders() {
        final List<String> errors = new ArrayList<>();

        final List<String> columnHeaders = getAllKnownHeaders();
        final List<Cell> headerCells = columnHeaders.stream().map(Cell::new).collect(Collectors.toList());

        final List<ExcelRow> rows = Arrays.asList(getEmptyRow(), new ExcelRow(1, headerCells));

        final Map<StaticSpreadsheetColumn, Integer> result = instance.getColumnMapping(rows, 1, errors);

        assertThat(result.size()).isEqualTo(headerCells.size());
        assertThat(result.get(StaticSpreadsheetColumn.CARRIER_SCAC)).isEqualTo(7);
        assertThat(result.get(StaticSpreadsheetColumn.CONTRACT_ID)).isEqualTo(6);
        assertThat(result.get(StaticSpreadsheetColumn.EFFECTIVE_FROM)).isEqualTo(5);
        assertThat(result.get(StaticSpreadsheetColumn.EFFECTIVE_UNTIL)).isEqualTo(4);
        assertThat(result.get(StaticSpreadsheetColumn.CONTRACT_VERSION_NUMBER)).isEqualTo(3);
        assertThat(result.get(StaticSpreadsheetColumn.COMMENT)).isEqualTo(2);
        assertThat(result.get(StaticSpreadsheetColumn.CONTRACT_MQC)).isEqualTo(1);
        assertThat(result.get(StaticSpreadsheetColumn.TRADELANE)).isEqualTo(0);

        assertThat(errors.size()).isEqualTo(0);
    }

    @Test
    public void getColumnMapping_mapsCorrectlyForAllKnownHeadersEvenThoughThereAreDuplicates() {
        final List<String> errors = new ArrayList<>();

        final List<String> columnHeaders = getAllKnownHeadersWithDuplicates();
        final List<Cell> headerCells = columnHeaders.stream().map(Cell::new).collect(Collectors.toList());

        final List<ExcelRow> rows = Arrays.asList(getEmptyRow(), new ExcelRow(1, headerCells));

        final Map<StaticSpreadsheetColumn, Integer> result = instance.getColumnMapping(rows, 1, errors);

        assertThat(result.size()).isEqualTo(headerCells.size() - 1); // -1 because the duplicate column will not be there
        assertThat(result.get(StaticSpreadsheetColumn.CARRIER_SCAC)).isEqualTo(8);
        assertThat(result.get(StaticSpreadsheetColumn.CONTRACT_ID)).isEqualTo(7);
        // Column 6 is where the duplicate header was.
        assertThat(result.get(StaticSpreadsheetColumn.EFFECTIVE_FROM)).isEqualTo(5);
        assertThat(result.get(StaticSpreadsheetColumn.EFFECTIVE_UNTIL)).isEqualTo(4);
        assertThat(result.get(StaticSpreadsheetColumn.CONTRACT_VERSION_NUMBER)).isEqualTo(3);
        assertThat(result.get(StaticSpreadsheetColumn.COMMENT)).isEqualTo(2);
        assertThat(result.get(StaticSpreadsheetColumn.CONTRACT_MQC)).isEqualTo(1);
        assertThat(result.get(StaticSpreadsheetColumn.TRADELANE)).isEqualTo(0);

        assertThat(errors.size()).isEqualTo(1);
        assertThat(errors.get(0)).isEqualTo("Column \"Comment\" is specified multiple times.");
    }

    @Test
    public void getColumnMapping_mapsCorrectlyForAllKnownHeadersWithUnknownOnesToo() {
        final List<String> errors = new ArrayList<>();

        final List<String> columnHeaders = getKnownHeadersPlusOtherUnknownOnes();
        final List<Cell> headerCells = columnHeaders.stream().map(Cell::new).collect(Collectors.toList());

        final List<ExcelRow> rows = Arrays.asList(getEmptyRow(), new ExcelRow(1, headerCells));

        final Map<StaticSpreadsheetColumn, Integer> result = instance.getColumnMapping(rows, 1, errors);

        assertThat(result.size()).isEqualTo(getAllKnownHeaders().size());
        assertThat(result.get(StaticSpreadsheetColumn.CARRIER_SCAC)).isEqualTo(11);
        assertThat(result.get(StaticSpreadsheetColumn.CONTRACT_ID)).isEqualTo(10);
        assertThat(result.get(StaticSpreadsheetColumn.EFFECTIVE_FROM)).isEqualTo(8);
        assertThat(result.get(StaticSpreadsheetColumn.EFFECTIVE_UNTIL)).isEqualTo(7);
        assertThat(result.get(StaticSpreadsheetColumn.CONTRACT_VERSION_NUMBER)).isEqualTo(6);
        assertThat(result.get(StaticSpreadsheetColumn.COMMENT)).isEqualTo(4);
        assertThat(result.get(StaticSpreadsheetColumn.CONTRACT_MQC)).isEqualTo(2);
        assertThat(result.get(StaticSpreadsheetColumn.TRADELANE)).isEqualTo(1);

        assertThat(errors.size()).isEqualTo(0);
    }

    private void testGetColumnMapping_returnsAnErrorRowIfTheHeadereRowIsMissingSomething(final String theSomething) {
        final List<String> errors = new ArrayList<>();

        final List<String> columnHeaders = getRequiredHeaders();
        columnHeaders.remove(theSomething);

        final List<Cell> headerCells = columnHeaders.stream().map(Cell::new).collect(Collectors.toList());

        final List<ExcelRow> rows = Arrays.asList(
                getEmptyRow(),
                new ExcelRow(1, headerCells));

        final Map<StaticSpreadsheetColumn, Integer> result = instance.getColumnMapping(rows, 1, errors);

        assertThat(result.size()).isEqualTo(headerCells.size());
        assertThat(errors.size()).isEqualTo(1);
        assertThat(errors.get(0)).isEqualTo("Excel sheet is missing required column(s)");
    }

    private List<String> getRequiredHeaders() {
        return new ArrayList<>(Arrays.asList(
                "Effective Until",
                "Contract Number",
                "Contract MQC",
                "Carrier ID (SCAC)",
                "Effective From",
                "Trade Lane"
        ));
    }

    private List<String> getAllKnownHeaders() {
        return new ArrayList<>(Arrays.asList(
                "Trade Lane",
                "Contract MQC",
                "Comment",
                "Version Number",
                "Effective Until",
                "Effective From",
                "Contract Number",
                "Carrier ID (SCAC)"
        ));
    }

    private List<String> getAllKnownHeadersWithDuplicates() {
        return new ArrayList<>(Arrays.asList(
                "Trade Lane",
                "Contract MQC",
                "Comment",
                "Version Number",
                "Effective Until",
                "Effective From",
                "Comment",
                "Contract Number",
                "Carrier ID (SCAC)"
        ));
    }

    private List<String> getKnownHeadersPlusOtherUnknownOnes() {
        return new ArrayList<>(Arrays.asList(
                "Awesomeness",
                "Trade Lane",
                "Contract MQC",
                "Coolness",
                "Comment",
                "Fun Level",
                "Version Number",
                "Effective Until",
                "Effective From",
                "Fear Factor",
                "Contract Number",
                "Carrier ID (SCAC)"
        ));
    }

    private ExcelRow getEmptyRow() {
        final List<Cell> cells = Collections.emptyList();
        return new ExcelRow(0, cells);
    }
}