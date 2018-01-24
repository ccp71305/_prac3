package com.inttra.mercury.cam.contract.csv;

import com.amazonaws.util.StringInputStream;
import com.google.common.collect.ImmutableMap;
import com.inttra.mercury.cam.contract.csv.model.ContractCsvRecord;
import com.inttra.mercury.cam.contract.csv.model.ContractImportCsvItem;
import com.inttra.mercury.cam.contract.csv.model.ContractImportValidationError;
import com.inttra.mercury.cam.core.model.NetworkParticipant;
import com.inttra.mercury.cam.customer.model.Customer;
import com.inttra.mercury.cam.customer.service.CustomerService;
import lombok.SneakyThrows;
import org.junit.Before;
import org.junit.Test;

import java.util.List;
import java.util.Optional;

import static com.inttra.mercury.cam.contract.csv.ContractImportItemConverter.CANNOT_FIND_CARRIER;
import static com.inttra.mercury.cam.contract.csv.ContractImportItemConverter.CANNOT_PARSE_EXPIRATION_DATE;
import static com.inttra.mercury.cam.contract.csv.ContractImportItemConverter.CANNOT_PARSE_MQC;
import static com.inttra.mercury.cam.contract.csv.ContractImportItemConverter.CANNOT_PARSE_RATE_TYPE;
import static com.inttra.mercury.cam.contract.csv.ContractImportItemConverter.CANNOT_PARSE_START_DATE;
import static com.inttra.mercury.cam.contract.csv.ContractImportItemConverter.CANNOT_RESOLVE_ALIAS;
import static com.inttra.mercury.cam.contract.csv.ContractImportItemConverter.CARRIER_SCAC_BLANK;
import static com.inttra.mercury.cam.contract.csv.ContractImportItemConverter.CONTRACT_NUMBER_BLANK;
import static com.inttra.mercury.cam.contract.csv.ContractImportItemConverter.CONTRACT_NUMBER_WRONG_FORMAT;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

public class ContractImportItemConverterTest {
    private ContractImportItemConverter converter;
    private CustomerService customerServiceMock = mock(CustomerService.class);

    @Before
    public void setUp() {
        NetworkParticipant carrier = new NetworkParticipant();
        carrier.setId(120);
        given(customerServiceMock.getByAlias(190, "Nike NJ"))
                .willReturn(Optional.of(Customer.builder()
                        .customerKey("customerHashKey")
                        .name("Nike New Jersey")
                        .alias("Nike NJ")
                        .build()));
        converter = new ContractImportItemConverter(customerServiceMock,190,
                ImmutableMap.of("MAEU", carrier));
    }

    @Test
    public void shouldHaveNoErrorsForValidRecord() {
        //given
        String csvRow = "MAEU |Contract-2 |03/10/2017 |09/10/2018 |No comments | NAC|25 | Nike NJ";
        ContractCsvRecord contractCsvRecord = getCsvRecord(csvRow);

        //when
        ContractImportCsvItem contractImportItem = converter.apply(contractCsvRecord);

        //then
        assertThat(contractImportItem.getValidationErrors()).isEmpty();
    }

    @Test
    public void shouldValidateCarrierScacNotBlank() {
        //given
        String csvRow = "|Contract-2 |03/10/2017 |09/10/2018 |No comments | NAC|25 | Nike NJ";
        ContractCsvRecord contractCsvRecord = getCsvRecord(csvRow);

        //when
        ContractImportCsvItem contractImportItem = converter.apply(contractCsvRecord);

        //then
        assertThat(contractImportItem.getValidationErrors()).containsOnly(
                new ContractImportValidationError(ContractCsvRecord.CARRIER_SCAC, CARRIER_SCAC_BLANK));
    }

    @Test
    public void shouldValidateCarrierScacExists() {
        //given
        String csvRow = "XXXX |Contract-2 |03/10/2017 |09/10/2018 |No comments | NAC|25 | Nike NJ";
        ContractCsvRecord contractCsvRecord = getCsvRecord(csvRow);

        //when
        ContractImportCsvItem contractImportItem = converter.apply(contractCsvRecord);

        //then
        assertThat(contractImportItem.getValidationErrors()).containsOnly(
                new ContractImportValidationError(ContractCsvRecord.CARRIER_SCAC, CANNOT_FIND_CARRIER));
    }

    @Test
    public void shouldValidateContractNumber() {
        //given
        String csvRow = "MAEU |    |03/10/2017 |09/10/2018 |No comments | NAC|25 | Nike NJ";
        ContractCsvRecord contractCsvRecord = getCsvRecord(csvRow);

        //when
        ContractImportCsvItem contractImportItem = converter.apply(contractCsvRecord);

        //then
        assertThat(contractImportItem.getValidationErrors()).containsOnly(
                new ContractImportValidationError(ContractCsvRecord.CONTRACT_NUMBER, CONTRACT_NUMBER_BLANK));
    }

    @Test
    public void shouldValidateContractNumberRegexp() {
        //given
        String csvRow = "MAEU |Contract #2|03/10/2017 |09/10/2018 | | NAC | 20 |  Nike NJ";
        ContractCsvRecord contractCsvRecord = getCsvRecord(csvRow);

        //when
        ContractImportCsvItem contractImportItem = converter.apply(contractCsvRecord);

        //then
        assertThat(contractImportItem.getValidationErrors()).containsOnly(
                new ContractImportValidationError(ContractCsvRecord.CONTRACT_NUMBER, CONTRACT_NUMBER_WRONG_FORMAT)
        );
    }

    @Test
    public void shouldValidateDates() {
        //given
        String csvRow = "MAEU | 123 |2017-20-03| December 1, 2018 |No comments | NAC|25 | Nike NJ";
        ContractCsvRecord contractCsvRecord = getCsvRecord(csvRow);

        //when
        ContractImportCsvItem contractImportItem = converter.apply(contractCsvRecord);

        //then
        assertThat(contractImportItem.getValidationErrors()).containsOnly(
                new ContractImportValidationError(ContractCsvRecord.START_DATE, CANNOT_PARSE_START_DATE),
                new ContractImportValidationError(ContractCsvRecord.EXPIRATION_DATE, CANNOT_PARSE_EXPIRATION_DATE)
        );
    }

    @Test
    public void shouldValidateRateType() {
        //given
        String csvRow = "MAEU |Contract-2 |03/10/2017 |09/10/2018 | | MIXED | 0 | Nike NJ";
        ContractCsvRecord contractCsvRecord = getCsvRecord(csvRow);

        //when
        ContractImportCsvItem contractImportItem = converter.apply(contractCsvRecord);

        //then
        assertThat(contractImportItem.getValidationErrors()).containsOnly(
                new ContractImportValidationError(ContractCsvRecord.RATE_TYPE, CANNOT_PARSE_RATE_TYPE)
        );
    }

    @Test
    public void shouldValidateMqc() {
        //given
        String csvRow = "MAEU |Contract-2 |03/10/2017 |09/10/2018 | | FAK | twenty |";
        ContractCsvRecord contractCsvRecord = getCsvRecord(csvRow);

        //when
        ContractImportCsvItem contractImportItem = converter.apply(contractCsvRecord);

        //then
        assertThat(contractImportItem.getValidationErrors()).containsOnly(
                new ContractImportValidationError(ContractCsvRecord.MQC, CANNOT_PARSE_MQC)
        );
    }

    @Test
    public void shouldValidateAlias() {
        //given
        String csvRow = "MAEU |Contract-2 |03/10/2017 |09/10/2018 | | NAC | 20 | Not Existing Alias";
        ContractCsvRecord contractCsvRecord = getCsvRecord(csvRow);

        //when
        ContractImportCsvItem contractImportItem = converter.apply(contractCsvRecord);

        //then
        assertThat(contractImportItem.getValidationErrors()).containsOnly(
                new ContractImportValidationError(ContractCsvRecord.ACCOUNT_ALIAS, CANNOT_RESOLVE_ALIAS)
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
