package com.inttra.mercury.cam.excel.contract;

import com.inttra.mercury.cam.core.model.RateType;
import com.inttra.mercury.cam.core.validation.ErrorMessages;
import com.inttra.mercury.cam.excel.Cell;
import com.inttra.mercury.cam.excel.ExcelDataParseUtil;
import com.inttra.mercury.cam.excel.ExcelErrorMessages;
import com.inttra.mercury.cam.excel.ExcelRow;
import com.inttra.mercury.cam.excel.ProcessedRecord;
import org.apache.commons.lang3.StringUtils;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

public class ContractRecordParserTest {
    public static final String SCAC = "MAEU";
    
    private final ContractRecordParser parser = new ContractRecordParser();
    private final int rowIndex = 2;

    @Test
    public void shouldParseWithFullBodyAndOneCommitment() {
        //given
        List<Cell> cells = createRowBodyCells();
        cells.addAll(createSingleCommitmentCells());
        ExcelRow excelRow = new ExcelRow(rowIndex, cells);

        //when
        ProcessedRecord<ContractExcelRow> processedRecord = parser.parse(excelRow);

        //then
        assertSuccess(processedRecord, excelRow, new ContractExcelRow.Commitment(RateType.NAC, 1232, "The Alias"));
    }

    @Test
    public void shouldParseWithoutOptionalFields() {
        //given
        List<Cell> cells = createRowBodyCells();
        cells.addAll(createSingleCommitmentCells());
        setCell(cells.get(ContractExcelRow.Column.EFFECTIVE_FROM), "");
        setCell(cells.get(ContractExcelRow.Column.EFFECTIVE_UNTIL), "");
        setCell(cells.get(ContractExcelRow.Column.COMMENT), "");
        ExcelRow excelRow = new ExcelRow(rowIndex, cells);

        //when
        ProcessedRecord<ContractExcelRow> processedRecord = parser.parse(excelRow);

        //then
        assertSuccess(processedRecord, excelRow, new ContractExcelRow.Commitment(RateType.NAC, 1232, "The Alias"));
    }

    @Test
    public void shouldNotParseWithoutScac() {
        //given
        List<Cell> cells = createRowBodyCells();
        cells.addAll(createSingleCommitmentCells());
        setCell(cells.get(ContractExcelRow.Column.CARRIER_SCAC), "");
        ExcelRow excelRow = new ExcelRow(rowIndex, cells);

        //when
        ProcessedRecord<ContractExcelRow> processedRecord = parser.parse(excelRow);

        //then
        assertFailure(processedRecord, String.format(ExcelErrorMessages.CARRIER_SCAC_INVALID, ""));
    }

    @Test
    public void shouldNotParseWithInvalidScac() {
        //given
        List<Cell> cells = createRowBodyCells();
        cells.addAll(createSingleCommitmentCells());
        String invalidScacDescription = "sd5f855@!!5ds5&&";
        setCell(cells.get(ContractExcelRow.Column.CARRIER_SCAC), invalidScacDescription);
        ExcelRow excelRow = new ExcelRow(rowIndex, cells);

        //when
        ProcessedRecord<ContractExcelRow> processedRecord = parser.parse(excelRow);

        //then
        assertFailure(processedRecord, String.format(ExcelErrorMessages.CARRIER_SCAC_INVALID, invalidScacDescription));
    }

    @Test
    public void shouldNotParseWithoutContractNumber() {
        //given
        List<Cell> cells = createRowBodyCells();
        cells.addAll(createSingleCommitmentCells());
        setCell(cells.get(ContractExcelRow.Column.CONTRACT_ID), "");
        ExcelRow excelRow = new ExcelRow(rowIndex, cells);

        //when
        ProcessedRecord<ContractExcelRow> processedRecord = parser.parse(excelRow);

        //then
        assertFailure(processedRecord, String.format(ExcelErrorMessages.CONTRACT_NUMBER_INVALID, ""));
    }

    @Test
    public void shouldReportMultipleErrorsOnMultipleErrors() {
        //given
        String contractNumber = "sdklf;sd%$$@!!5d";
        List<Cell> cells = createRowBodyCells();
        cells.addAll(createSingleCommitmentCells());
        setCell(cells.get(ContractExcelRow.Column.CONTRACT_ID), contractNumber);
        setCell(cells.get(ContractExcelRow.Column.CARRIER_SCAC), "");
        ExcelRow excelRow = new ExcelRow(rowIndex, cells);
        
        //when
        ProcessedRecord<ContractExcelRow> processedRecord = parser.parse(excelRow);

        //then
        assertFailure(processedRecord,
                String.format(ExcelErrorMessages.CARRIER_SCAC_INVALID, ""),
                String.format(ExcelErrorMessages.CONTRACT_NUMBER_INVALID, contractNumber));
    }

    @Test
    public void shouldNotParseWithoutCommitments() {
        //given
        List<Cell> cells = createRowBodyCells();
        ExcelRow excelRow = new ExcelRow(rowIndex, cells);

        //when
        ProcessedRecord<ContractExcelRow> processedRecord = parser.parse(excelRow);

        //then
        assertFailure(processedRecord, ExcelErrorMessages.NO_TERMS);
    }

    @Test
    public void shouldNotParseWithInvalidDate() {
        //given
        List<Cell> cells = createRowBodyCells();
        cells.addAll(createSingleCommitmentCells());
        String effectiveFrom = "31/00/1000";
        setCell(cells.get(ContractExcelRow.Column.EFFECTIVE_FROM), effectiveFrom);
        String effectiveUntil = "31-60-1000";
        setCell(cells.get(ContractExcelRow.Column.EFFECTIVE_UNTIL), effectiveUntil);
        ExcelRow excelRow = new ExcelRow(rowIndex, cells);

        //when
        ProcessedRecord<ContractExcelRow> processedRecord = parser.parse(excelRow);

        //then
        assertFailure(processedRecord,
                String.format(ExcelErrorMessages.EFFECTIVE_FROM_INVALID, effectiveFrom),
                String.format(ExcelErrorMessages.EFFECTIVE_UNTIL_INVALID, effectiveUntil));
    }

    @Test
    public void shouldParseWithGapsInCommitments() {
        //given
        List<Cell> cells = createRowBodyCells();

        List<Cell> terms = toCells(
                StringUtils.EMPTY, StringUtils.EMPTY, StringUtils.EMPTY,
                "NAC", "23", "The Account",
                StringUtils.EMPTY, StringUtils.EMPTY, StringUtils.EMPTY,
                "FAK", "2666", StringUtils.EMPTY,
                StringUtils.EMPTY, StringUtils.EMPTY, StringUtils.EMPTY
        );
        cells.addAll(terms);

        ExcelRow excelRow = new ExcelRow(rowIndex, cells);

        //when
        ProcessedRecord<ContractExcelRow> processedRecord = parser.parse(excelRow);

        //then
        assertSuccess(processedRecord, excelRow,
                new ContractExcelRow.Commitment(RateType.NAC, 23, "The Account"),
                new ContractExcelRow.Commitment(RateType.FAK, 2666, null));
    }

    @Test
    public void shouldNotParseWithNACWithoutAlias() {
        //given
        List<Cell> cells = createRowBodyCells();
        cells.addAll(toCells("NAC", "23", StringUtils.EMPTY));
        ExcelRow excelRow = new ExcelRow(rowIndex, cells);

        //when
        ProcessedRecord<ContractExcelRow> processedRecord = parser.parse(excelRow);

        //then
        assertFailure(processedRecord, ExcelErrorMessages.NO_ACCOUNT_ALIAS);
    }

    @Test
    public void shouldNotParseWithInvalidMQC() {
        //given
        List<Cell> cells = createRowBodyCells();
        cells.addAll(toCells("FAK", "-1s", StringUtils.EMPTY));
        ExcelRow excelRow = new ExcelRow(rowIndex, cells);

        //when
        ProcessedRecord<ContractExcelRow> processedRecord = parser.parse(excelRow);

        //then
        assertFailure(processedRecord, ErrorMessages.CONTAINER_QUANTITY_INVALID);
    }

    @Test
    public void shouldIgnoreFAKAccountAlias() {
        //given
        List<Cell> cells = createRowBodyCells();
        cells.addAll(toCells("FAK", "123", "Account Alias"));
        ExcelRow excelRow = new ExcelRow(rowIndex, cells);

        //when
        ProcessedRecord<ContractExcelRow> processedRecord = parser.parse(excelRow);

        //then
        assertSuccess(processedRecord, excelRow, new ContractExcelRow.Commitment(RateType.FAK, 123, null));
    }

    private void assertContractExcelRowBody(ExcelRow excelRow, ContractExcelRow contractExcelRow) {
        assertThat(contractExcelRow).isNotNull();
        assertThat(contractExcelRow.getCarrierScac()).isEqualTo(SCAC);
        assertThat(contractExcelRow.getContractId())
                .isEqualTo(excelRow.getColumnValue(ContractExcelRow.Column.CONTRACT_ID));
        assertThat(contractExcelRow.getEffectiveFrom())
                .isEqualTo(ExcelDataParseUtil.toLocalDate(excelRow.getColumnValue(ContractExcelRow.Column.EFFECTIVE_FROM)));
        assertThat(contractExcelRow.getEffectiveUntil()).isEqualTo(ExcelDataParseUtil.toLocalDate(excelRow.getColumnValue(ContractExcelRow.Column.EFFECTIVE_UNTIL)));
        assertThat(contractExcelRow.getComment()).isEqualTo(excelRow.getColumnValue(ContractExcelRow.Column.COMMENT));
    }

    private List<Cell> createRowBodyCells() {
        Cell scac = new Cell(SCAC + " - The Carrier");
        Cell contractNumber = new Cell("The Contract Number");
        Cell effectiveFrom = new Cell("22-Mar-2020");
        Cell effectiveUntil = new Cell("23-Mar-2020");
        Cell comment = new Cell("The comment");
        return new ArrayList<>(Arrays.asList(scac, contractNumber, effectiveFrom, effectiveUntil, comment));
    }

    private List<Cell> createSingleCommitmentCells() {
        Cell rateType = new Cell("NAC");
        Cell mqc = new Cell("1232");
        Cell accountAlias = new Cell("The Alias");
        return Arrays.asList(rateType, mqc, accountAlias);
    }

    private void assertFailure(ProcessedRecord<ContractExcelRow> processedRecord, String... expectedErrors) {
        assertThat(processedRecord.getRowIndex()).isEqualTo(rowIndex);
        assertThat(processedRecord.getErrors()).containsExactly(expectedErrors);
    }

    private void assertSuccess(ProcessedRecord<ContractExcelRow> processedRecord, ExcelRow excelRow, ContractExcelRow.Commitment... commitments) {
        assertThat(processedRecord.getRowIndex()).isEqualTo(rowIndex);
        assertThat(processedRecord.getErrors()).isEmpty();

        ContractExcelRow contractExcelRow = processedRecord.getBean();
        assertContractExcelRowBody(excelRow, contractExcelRow);

        assertThat(contractExcelRow.getCommitments()).containsExactly(commitments);
    }

    private void setCell(Cell cell, String value) {
        cell.setV(value);
        cell.setW(value);
    }

    private List<Cell> toCells(String... cells) {
        return Arrays.stream(cells).map(Cell::new).collect(Collectors.toList());
    }
}
