package com.inttra.mercury.cam.excel.contract;

import com.inttra.atlantida.helper.ErrorString;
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
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import static com.inttra.atlantida.helper.ErrorString.wrap;
import static org.assertj.core.api.Assertions.assertThat;

public class ContractRecordParserTest {
    private static final String SCAC = "MAEU";

    private final ContractRecordParser parser = new ContractRecordParser();
    private final int rowIndex = 2;

    @Test
    public void shouldParseWithFullBodyAndOneCommitment() {
        //given
        List<Cell> cells = createRowBodyCells();
        cells.addAll(createSingleCommitmentCells());
        ExcelRow excelRow = new ExcelRow(rowIndex, cells);

        //when
        ProcessedRecord<ContractExcelRecord> processedRecord = parser.parse(excelRow);

        //then
        assertSuccess(processedRecord, excelRow, new CommitmentExcelRecord(RateType.NAC, 1232, Arrays.asList("The Alias", "The second one")));
    }

    @Test
    public void shouldParseWithoutOptionalFields() {
        //given
        List<Cell> cells = createRowBodyCells();
        cells.addAll(createSingleCommitmentCells());
        setCell(cells.get(ContractExcelRecord.Column.COMMENT), "");
        ExcelRow excelRow = new ExcelRow(rowIndex, cells);

        //when
        ProcessedRecord<ContractExcelRecord> processedRecord = parser.parse(excelRow);

        //then
        assertSuccess(processedRecord, excelRow, new CommitmentExcelRecord(RateType.NAC, 1232, Arrays.asList("The Alias", "The second one")));
    }

    @Test
    public void shouldNotParseWithoutScac() {
        //given
        List<Cell> cells = createRowBodyCells();
        cells.addAll(createSingleCommitmentCells());
        setCell(cells.get(ContractExcelRecord.Column.CARRIER_SCAC), "");
        ExcelRow excelRow = new ExcelRow(rowIndex, cells);

        //when
        ProcessedRecord<ContractExcelRecord> processedRecord = parser.parse(excelRow);

        //then
        assertFailure(processedRecord, wrap(ExcelErrorMessages.CARRIER_SCAC_INVALID, ""));
    }

    @Test
    public void shouldNotParseWithInvalidScac() {
        //given
        List<Cell> cells = createRowBodyCells();
        cells.addAll(createSingleCommitmentCells());
        String invalidScacDescription = "sd5f855@!!5ds5&&";
        setCell(cells.get(ContractExcelRecord.Column.CARRIER_SCAC), invalidScacDescription);
        ExcelRow excelRow = new ExcelRow(rowIndex, cells);

        //when
        ProcessedRecord<ContractExcelRecord> processedRecord = parser.parse(excelRow);

        //then
        assertFailure(processedRecord, wrap(ExcelErrorMessages.CARRIER_SCAC_INVALID, invalidScacDescription));
    }

    @Test
    public void shouldNotParseWithoutContractNumber() {
        //given
        List<Cell> cells = createRowBodyCells();
        cells.addAll(createSingleCommitmentCells());
        setCell(cells.get(ContractExcelRecord.Column.CONTRACT_ID), "");
        ExcelRow excelRow = new ExcelRow(rowIndex, cells);

        //when
        ProcessedRecord<ContractExcelRecord> processedRecord = parser.parse(excelRow);

        //then
        assertFailure(processedRecord, wrap(ExcelErrorMessages.CONTRACT_NUMBER_INVALID, ""));
    }

    @Test
    public void shouldReportMultipleErrorsOnMultipleErrors() {
        //given
        String contractNumber = "sdklf;sd%$$@!!5d";
        List<Cell> cells = createRowBodyCells();
        cells.addAll(createSingleCommitmentCells());
        setCell(cells.get(ContractExcelRecord.Column.CONTRACT_ID), contractNumber);
        setCell(cells.get(ContractExcelRecord.Column.CARRIER_SCAC), "");
        ExcelRow excelRow = new ExcelRow(rowIndex, cells);

        //when
        ProcessedRecord<ContractExcelRecord> processedRecord = parser.parse(excelRow);

        //then
        assertFailure(processedRecord,
                wrap(ExcelErrorMessages.CARRIER_SCAC_INVALID, ""),
                wrap(ExcelErrorMessages.CONTRACT_NUMBER_INVALID, contractNumber));
    }

    @Test
    public void shouldNotParseWithoutCommitments() {
        //given
        List<Cell> cells = createRowBodyCells();
        ExcelRow excelRow = new ExcelRow(rowIndex, cells);

        //when
        ProcessedRecord<ContractExcelRecord> processedRecord = parser.parse(excelRow);

        //then
        assertFailure(processedRecord, wrap(ExcelErrorMessages.NO_TERMS));
    }

    @Test
    public void shouldNotParseWithInvalidDate() {
        //given
        List<Cell> cells = createRowBodyCells();
        cells.addAll(createSingleCommitmentCells());
        String effectiveFrom = "31/00/1000";
        setCell(cells.get(ContractExcelRecord.Column.EFFECTIVE_FROM), effectiveFrom);
        String effectiveUntil = "31-60-1000";
        setCell(cells.get(ContractExcelRecord.Column.EFFECTIVE_UNTIL), effectiveUntil);
        ExcelRow excelRow = new ExcelRow(rowIndex, cells);

        //when
        ProcessedRecord<ContractExcelRecord> processedRecord = parser.parse(excelRow);

        //then
        assertFailure(processedRecord,
                wrap(ExcelErrorMessages.EFFECTIVE_FROM_INVALID, effectiveFrom),
                wrap(ExcelErrorMessages.EFFECTIVE_UNTIL_INVALID, effectiveUntil));
    }

    @Test
    public void shouldNotParseWithInvalidTradelane() {
        //given
        List<Cell> cells = createRowBodyCells();
        cells.addAll(createSingleCommitmentCells());
        String tradeLane = "Africa-EU";
        setCell(cells.get(ContractExcelRecord.Column.TRADELANE), tradeLane);
        ExcelRow excelRow = new ExcelRow(rowIndex, cells);

        //when
        ProcessedRecord<ContractExcelRecord> processedRecord = parser.parse(excelRow);

        //then
        assertFailure(processedRecord, wrap(ExcelErrorMessages.INVALID_TRADELANE, tradeLane));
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
        ProcessedRecord<ContractExcelRecord> processedRecord = parser.parse(excelRow);

        //then
        assertSuccess(processedRecord, excelRow,
                new CommitmentExcelRecord(RateType.NAC, 23, Collections.singletonList("The Account")),
                new CommitmentExcelRecord(RateType.FAK, 2666, Collections.emptyList()));
    }

    @Test
    public void shouldNotParseWithNACWithoutAlias() {
        //given
        List<Cell> cells = createRowBodyCells();
        cells.addAll(toCells("NAC", "232225", StringUtils.EMPTY));
        ExcelRow excelRow = new ExcelRow(rowIndex, cells);

        //when
        ProcessedRecord<ContractExcelRecord> processedRecord = parser.parse(excelRow);

        //then
        assertFailure(processedRecord, wrap(ExcelErrorMessages.NO_ACCOUNT_ALIAS));
    }

    @Test
    public void shouldNotParseWithInvalidMQC() {
        //given
        List<Cell> cells = createRowBodyCells();
        cells.addAll(toCells("FAK", "-1s", StringUtils.EMPTY));
        ExcelRow excelRow = new ExcelRow(rowIndex, cells);

        //when
        ProcessedRecord<ContractExcelRecord> processedRecord = parser.parse(excelRow);

        //then
        assertFailure(processedRecord, wrap(ErrorMessages.CONTAINER_QUANTITY_INVALID));
    }

    @Test
    public void shouldNotParseWithMQCOutOfRange() {
        //given
        List<Cell> cells = createRowBodyCells();
        cells.addAll(toCells("FAK", "-1", StringUtils.EMPTY));
        ExcelRow excelRow = new ExcelRow(rowIndex, cells);

        //when
        ProcessedRecord<ContractExcelRecord> processedRecord = parser.parse(excelRow);

        //then
        assertFailure(processedRecord, wrap(ErrorMessages.CONTAINER_QUANTITY_INVALID));
    }

    @Test
    public void shouldParseFAKAccountAlias() {
        //given
        List<Cell> cells = createRowBodyCells();
        cells.addAll(toCells("FAK", "123", "Account Alias"));
        ExcelRow excelRow = new ExcelRow(rowIndex, cells);

        //when
        ProcessedRecord<ContractExcelRecord> processedRecord = parser.parse(excelRow);

        //then
        assertSuccess(processedRecord, excelRow, new CommitmentExcelRecord(RateType.FAK, 123, Collections.singletonList("Account Alias")));
    }

    private void assertContractExcelRowBody(ExcelRow excelRow, ContractExcelRecord contractExcelRecord) {
        assertThat(contractExcelRecord).isNotNull();
        assertThat(contractExcelRecord.getCarrierScac()).isEqualTo(SCAC);
        assertThat(contractExcelRecord.getContractId())
                .isEqualTo(excelRow.getColumnValue(ContractExcelRecord.Column.CONTRACT_ID));
        assertThat(contractExcelRecord.getEffectiveFrom())
                .isEqualTo(ExcelDataParseUtil.toLocalDate(excelRow.getColumnValue(ContractExcelRecord.Column.EFFECTIVE_FROM)));
        assertThat(contractExcelRecord.getEffectiveUntil()).isEqualTo(ExcelDataParseUtil.toLocalDate(excelRow.getColumnValue(ContractExcelRecord.Column.EFFECTIVE_UNTIL)));
        assertThat(contractExcelRecord.getComment()).isEqualTo(excelRow.getColumnValue(ContractExcelRecord.Column.COMMENT));
        assertThat(contractExcelRecord.getContractMqc()).isEqualTo(Integer.parseInt(excelRow.getColumnValue(ContractExcelRecord.Column.CONTRACT_MQC)));
    }

    private List<Cell> createRowBodyCells() {
        Cell scac = new Cell(SCAC + " - The Carrier");
        Cell contractNumber = new Cell("The Contract Number");
        Cell effectiveFrom = new Cell("22-Mar-2020");
        Cell effectiveUntil = new Cell("23-Mar-2020");
        Cell comment = new Cell("The comment");
        Cell contractMqc = new Cell("544");
        Cell tradeLane = new Cell("Africa-Europe");
        return new ArrayList<>(Arrays.asList(scac, contractNumber, effectiveFrom, effectiveUntil, comment, contractMqc, tradeLane));
    }

    private List<Cell> createSingleCommitmentCells() {
        Cell rateType = new Cell("NAC");
        Cell mqc = new Cell("1232");
        Cell accountAlias = new Cell("The Alias~  The second one  ");
        return Arrays.asList(rateType, mqc, accountAlias);
    }

    private void assertFailure(ProcessedRecord<ContractExcelRecord> processedRecord, ErrorString... expectedErrors) {
        assertThat(processedRecord.getRowIndex()).isEqualTo(rowIndex);
        assertThat(processedRecord.getErrors()).containsExactly(expectedErrors);
    }

    private void assertSuccess(ProcessedRecord<ContractExcelRecord> processedRecord, ExcelRow excelRow, CommitmentExcelRecord... commitments) {
        assertThat(processedRecord.getRowIndex()).isEqualTo(rowIndex);
        assertThat(processedRecord.getErrors()).isEmpty();

        ContractExcelRecord contractExcelRecord = processedRecord.getBean();
        assertContractExcelRowBody(excelRow, contractExcelRecord);

        assertThat(contractExcelRecord.getCommitments()).containsExactly(commitments);
    }

    private void setCell(Cell cell, String value) {
        cell.setV(value);
        cell.setW(value);
    }

    private List<Cell> toCells(String... cells) {
        return Arrays.stream(cells).map(Cell::new).collect(Collectors.toList());
    }
}
