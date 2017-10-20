package com.inttra.mercury.cam.contract.csv;

import com.amazonaws.util.StringInputStream;
import com.inttra.mercury.cam.contract.csv.model.ContractCsvRecord;
import org.junit.Test;

import java.io.UnsupportedEncodingException;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class ContractCsvReaderTest {
    private ContractCsvReader reader = new ContractCsvReader();

    @Test
    public void shouldParseValidInputCsv() throws UnsupportedEncodingException {
        //given
        String header = "Carrier ID | Contract Number |Start Date |Expiration Date| Comment|Rate Type|MQC|Account Alias\n";
        String row = "MAEU |Contract #2 |2017-10-03|2018-10-09 |No comments | NAC|25 | Nike Global\n";

        //when
        List<ContractCsvRecord> records = reader.read(new StringInputStream(header + row));

        //then
        assertThat(records).hasSize(1);
        ContractCsvRecord record = records.get(0);
        assertThat(record.getCarrierScac()).isEqualTo("MAEU");
        assertThat(record.getContractNumber()).isEqualTo("Contract #2");
        assertThat(record.getStartDate()).isEqualTo("2017-10-03");
        assertThat(record.getExpirationDate()).isEqualTo("2018-10-09");
        assertThat(record.getComment()).isEqualTo("No comments");
        assertThat(record.getRateType()).isEqualTo("NAC");
        assertThat(record.getMqc()).isEqualTo("25");
        assertThat(record.getAccountAlias()).isEqualTo("Nike Global");
    }

    @Test
    public void shouldThrowExceptionForInvalidInputCsv() throws UnsupportedEncodingException {
        //given
        String header = "Here is header\n";
        String errorRow = " MAEU,Contract #2,2017-10-03, 2018-10-09 |No comments | NAC|25 | Nike Global\n";

        //when/then
        assertThatThrownBy(() -> reader.read(new StringInputStream(header + errorRow)))
                .isInstanceOf(ContractCsvReader.CannotParseContractsCsvFileException.class)
                .hasMessageContaining("Index for header 'Rate Type' is 5 but CSVRecord only has 5 values!");
    }
}
