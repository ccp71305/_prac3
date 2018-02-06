package com.inttra.mercury.cam.excel.customer;

import com.inttra.mercury.cam.excel.Cell;
import com.inttra.mercury.cam.excel.ExcelErrorMessages;
import com.inttra.mercury.cam.excel.ExcelRow;
import com.inttra.mercury.cam.excel.ProcessedRecord;
import org.junit.Test;

import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static com.inttra.mercury.cam.excel.ExcelErrorMessages.ADDRESS_CITY_BLANK;
import static com.inttra.mercury.cam.excel.ExcelErrorMessages.ADDRESS_COUNTRY_BLANK;
import static com.inttra.mercury.cam.excel.ExcelErrorMessages.ADDRESS_STATE_BLANK;
import static com.inttra.mercury.cam.excel.ExcelErrorMessages.ADDRESS_STREET1_BLANK;
import static com.inttra.mercury.cam.excel.ExcelErrorMessages.CUSTOMER_ALIAS_BLANK;
import static com.inttra.mercury.cam.excel.ExcelErrorMessages.CUSTOMER_NAME_BLANK;
import static com.inttra.mercury.cam.excel.ExcelErrorMessages.HEADQUARTERS_INVALID;
import static java.util.stream.Collectors.toList;
import static org.assertj.core.api.Assertions.assertThat;

public class CustomerRecordParserTest {
    private static final int ROW_INDEX = 25;
    private CustomerRecordParser parser = new CustomerRecordParser();

    @Test
    public void shouldParseRowSuccessTrimming() {
        //given
        ExcelRow row = createRow("name ", " alias",
                " street1 ", "street2 ", " city", " state", "country ", "postalCode ",
                "N", "parentAlias\t", "\tmanagingParticipantAlias");

        //when
        ProcessedRecord<CustomerExcelRow> parsed = parser.parse(row);

        //then
        assertThat(parsed.getRowIndex()).isEqualTo(ROW_INDEX);
        assertThat(parsed.getErrors()).isEmpty();

        CustomerExcelRow customerRow = parsed.getBean();
        assertThat(customerRow).hasNoNullFieldsOrProperties();
        assertThat(customerRow.getName()).isEqualTo("name");
        assertThat(customerRow.getAlias()).isEqualTo("alias");
        assertThat(customerRow.getStreet1()).isEqualTo("street1");
        assertThat(customerRow.getStreet2()).isEqualTo("street2");
        assertThat(customerRow.getCity()).isEqualTo("city");
        assertThat(customerRow.getState()).isEqualTo("state");
        assertThat(customerRow.getCountry()).isEqualTo("country");
        assertThat(customerRow.getPostalCode()).isEqualTo("postalCode");
        assertThat(customerRow.getHeadquarters()).isFalse();
        assertThat(customerRow.getParentAlias()).isEqualTo("parentAlias");
        assertThat(customerRow.getControllingBranchAlias()).isEqualTo("managingParticipantAlias");
    }

    @Test
    public void shouldFailParseBlankFields() {
        //given
        ExcelRow row = createRow(" ", " ", "  ", " ", " ", " ", " ", " ", "X", "\t", "\t");

        //when
        ProcessedRecord<CustomerExcelRow> parsed = parser.parse(row);

        //then
        assertThat(parsed.getErrors()).containsOnly(
                CUSTOMER_NAME_BLANK,
                CUSTOMER_ALIAS_BLANK,
                ADDRESS_STREET1_BLANK,
                ADDRESS_STATE_BLANK,
                ADDRESS_CITY_BLANK,
                ADDRESS_COUNTRY_BLANK,
                HEADQUARTERS_INVALID
        );
        CustomerExcelRow customerRow = parsed.getBean();
        assertThat(customerRow.getName()).isNull();
        assertThat(customerRow.getAlias()).isNull();
        assertThat(customerRow.getStreet1()).isNull();
        assertThat(customerRow.getStreet2()).isNull();
        assertThat(customerRow.getCity()).isNull();
        assertThat(customerRow.getState()).isNull();
        assertThat(customerRow.getCountry()).isNull();
        assertThat(customerRow.getPostalCode()).isNull();
        assertThat(customerRow.getHeadquarters()).isNull();
        assertThat(customerRow.getParentAlias()).isNull();
        assertThat(customerRow.getControllingBranchAlias()).isNull();
    }

    @Test
    public void shouldFailParseTooLongFields() {
        //given
        String length1000 = IntStream.range(0, 1000)
                .mapToObj(Integer::toString)
                .collect(Collectors.joining());
        ExcelRow tooLongRow = ExcelRow.fromCells(ROW_INDEX,
                IntStream.range(0, 100).mapToObj(i -> length1000)
                        .map(Cell::new).collect(toList()));

        //when
        ProcessedRecord<CustomerExcelRow> parsed = parser.parse(tooLongRow);

        //then
        assertThat(parsed.getErrors()).containsOnly(
                ExcelErrorMessages.CUSTOMER_NAME_TOO_LONG,
                ExcelErrorMessages.CUSTOMER_ALIAS_TOO_LONG,
                ExcelErrorMessages.PARENT_CUSTOMER_ALIAS_TOO_LONG,
                ExcelErrorMessages.HEADQUARTERS_INVALID,
                ExcelErrorMessages.ADDRESS_CITY_TOO_LONG,
                ExcelErrorMessages.ADDRESS_COUNTRY_TOO_LONG,
                ExcelErrorMessages.ADDRESS_STATE_TOO_LONG,
                ExcelErrorMessages.ADDRESS_POSTAL_CODE_TOO_LONG,
                ExcelErrorMessages.ADDRESS_STREET1_TOO_LONG,
                ExcelErrorMessages.ADDRESS_STREET2_TOO_LONG
        );
    }

    @Test
    public void shouldNotAllowChildRecordToBeHeadquarter() {
        //given
        ExcelRow row = createRow("Child Record", "alias",
                " street1 ", "street2 ", " city", " state", "country ", "postalCode ",
                "Y", "parentAlias\t", "\tmanagingParticipantAlias");

        //when
        ProcessedRecord<CustomerExcelRow> parsed = parser.parse(row);

        //then
        assertThat(parsed.getRowIndex()).isEqualTo(ROW_INDEX);
        assertThat(parsed.getErrors()).containsOnly(
                ExcelErrorMessages.INVALID_CHILD_HEADQUARTER
        );
    }

    private ExcelRow createRow(String name, String alias, String street1, String street2, String city, String state, String country, String postalCode, String headquarters, String parentAlias, String managingParticipantAlias) {
        return ExcelRow.fromCells(ROW_INDEX,
                Stream.of(name, alias,
                        street1, street2, city, state, country, postalCode,
                        headquarters, parentAlias, managingParticipantAlias)
                        .map(Cell::new).collect(toList()));
    }
}
