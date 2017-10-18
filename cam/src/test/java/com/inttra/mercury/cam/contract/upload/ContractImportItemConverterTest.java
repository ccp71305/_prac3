package com.inttra.mercury.cam.contract.upload;

import com.amazonaws.util.StringInputStream;
import com.google.common.collect.ImmutableMap;
import com.inttra.mercury.cam.core.model.NetworkParticipant;
import lombok.SneakyThrows;
import org.junit.Before;
import org.junit.Test;

import java.util.List;

import static com.inttra.mercury.cam.contract.upload.ContractImportItemConverter.CANNOT_FIND_CARRIER;
import static com.inttra.mercury.cam.contract.upload.ContractImportItemConverter.CANNOT_PARSE_EXPIRATION_DATE;
import static com.inttra.mercury.cam.contract.upload.ContractImportItemConverter.CANNOT_PARSE_MQC;
import static com.inttra.mercury.cam.contract.upload.ContractImportItemConverter.CANNOT_PARSE_RATE_TYPE;
import static com.inttra.mercury.cam.contract.upload.ContractImportItemConverter.CANNOT_PARSE_START_DATE;
import static com.inttra.mercury.cam.contract.upload.ContractImportItemConverter.CANNOT_RESOLVE_ALIAS;
import static com.inttra.mercury.cam.contract.upload.ContractImportItemConverter.CARRIER_SCAC_BLANK;
import static com.inttra.mercury.cam.contract.upload.ContractImportItemConverter.CONTRACT_NUMBER_BLANK;
import static org.assertj.core.api.Assertions.assertThat;

public class ContractImportItemConverterTest {
    private ContractImportItemConverter converter;

    @Before
    public void setUp() {
        NetworkParticipant carrier = new NetworkParticipant();
        carrier.setId(120);
        converter = new ContractImportItemConverter(190,
                ImmutableMap.of("MAEU", carrier),
                ImmutableMap.of("Nike NJ", 300));
    }

    @Test
    public void shouldHaveNoErrorsForValidRecord() {
        //given
        String csvRow = "MAEU |Contract #2 |2017-10-03|2018-10-09 |No comments | NAC|25 | Nike NJ";
        ContractCsvRecord contractCsvRecord = getCsvRecord(csvRow);

        //when
        ContractImportItem contractImportItem = converter.apply(contractCsvRecord);

        //then
        assertThat(contractImportItem.getValidationErrors()).isEmpty();
    }

    @Test
    public void shouldValidateCarrierScacNotBlank() {
        //given
        String csvRow = "|Contract #2 |2017-10-03|2018-10-09 |No comments | NAC|25 | Nike NJ";
        ContractCsvRecord contractCsvRecord = getCsvRecord(csvRow);

        //when
        ContractImportItem contractImportItem = converter.apply(contractCsvRecord);

        //then
        assertThat(contractImportItem.getValidationErrors()).containsOnly(
                new ContractValidationError(ContractCsvRecord.CARRIER_SCAC, CARRIER_SCAC_BLANK));
    }

    @Test
    public void shouldValidateCarrierScacExists() {
        //given
        String csvRow = "XXXX |Contract #2 |2017-10-03|2018-10-09 |No comments | NAC|25 | Nike NJ";
        ContractCsvRecord contractCsvRecord = getCsvRecord(csvRow);

        //when
        ContractImportItem contractImportItem = converter.apply(contractCsvRecord);

        //then
        assertThat(contractImportItem.getValidationErrors()).containsOnly(
                new ContractValidationError(ContractCsvRecord.CARRIER_SCAC, CANNOT_FIND_CARRIER));
    }

    @Test
    public void shouldValidateContractNumber() {
        //given
        String csvRow = "MAEU |    |2017-10-03|2018-10-09 |No comments | NAC|25 | Nike NJ";
        ContractCsvRecord contractCsvRecord = getCsvRecord(csvRow);

        //when
        ContractImportItem contractImportItem = converter.apply(contractCsvRecord);

        //then
        assertThat(contractImportItem.getValidationErrors()).containsOnly(
                new ContractValidationError(ContractCsvRecord.CONTRACT_NUMBER, CONTRACT_NUMBER_BLANK));
    }

    @Test
    public void shouldValidateDates() {
        //given
        String csvRow = "MAEU | 123 |2017-20-03| December 1, 2018 |No comments | NAC|25 | Nike NJ";
        ContractCsvRecord contractCsvRecord = getCsvRecord(csvRow);

        //when
        ContractImportItem contractImportItem = converter.apply(contractCsvRecord);

        //then
        assertThat(contractImportItem.getValidationErrors()).containsOnly(
                new ContractValidationError(ContractCsvRecord.START_DATE, CANNOT_PARSE_START_DATE),
                new ContractValidationError(ContractCsvRecord.EXPIRATION_DATE, CANNOT_PARSE_EXPIRATION_DATE)
        );
    }

    @Test
    public void shouldValidateRateType() {
        //given
        String csvRow = "MAEU |Contract #2 |2017-10-03|2018-10-09 | | MIXED | 0 | Nike NJ";
        ContractCsvRecord contractCsvRecord = getCsvRecord(csvRow);

        //when
        ContractImportItem contractImportItem = converter.apply(contractCsvRecord);

        //then
        assertThat(contractImportItem.getValidationErrors()).containsOnly(
                new ContractValidationError(ContractCsvRecord.RATE_TYPE, CANNOT_PARSE_RATE_TYPE)
        );
    }

    @Test
    public void shouldValidateMqc() {
        //given
        String csvRow = "MAEU |Contract #2 |2017-10-03|2018-10-09 | | FAK | twenty |";
        ContractCsvRecord contractCsvRecord = getCsvRecord(csvRow);

        //when
        ContractImportItem contractImportItem = converter.apply(contractCsvRecord);

        //then
        assertThat(contractImportItem.getValidationErrors()).containsOnly(
                new ContractValidationError(ContractCsvRecord.MQC, CANNOT_PARSE_MQC)
        );
    }

    @Test
    public void shouldValidateAlias() {
        //given
        String csvRow = "MAEU |Contract #2 |2017-10-03|2018-10-09 | | FAK | 20 | Not Existing Alias";
        ContractCsvRecord contractCsvRecord = getCsvRecord(csvRow);

        //when
        ContractImportItem contractImportItem = converter.apply(contractCsvRecord);

        //then
        assertThat(contractImportItem.getValidationErrors()).containsOnly(
                new ContractValidationError(ContractCsvRecord.ACCOUNT_ALIAS, CANNOT_RESOLVE_ALIAS)
        );
    }

    @SneakyThrows
    private ContractCsvRecord getCsvRecord(String csvRow) {
        StringInputStream stringInputStream = new StringInputStream("Header\n" + csvRow);
        ContractCsvReader reader = new ContractCsvReader();
        List<ContractCsvRecord> read = reader.read(stringInputStream);
        return read.get(0);
    }
}
