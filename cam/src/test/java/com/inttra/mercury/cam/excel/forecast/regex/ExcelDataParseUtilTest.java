package com.inttra.mercury.cam.excel.forecast.regex;

import com.inttra.mercury.cam.excel.ContractNumber;
import com.inttra.mercury.cam.excel.ExcelDataParseUtil;
import org.junit.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

public class ExcelDataParseUtilTest {

    @Test
    public void shouldParseScacCode() {
        assertThat(ExcelDataParseUtil.parseCarrierScac("MAEU - Maersk Line")).isEqualTo("MAEU");
    }

    @Test
    public void shouldThrowExceptionIfCantParseScac() {
        //when
        Throwable throwable = catchThrowable(() -> ExcelDataParseUtil.parseCarrierScac("bad str MAEU - Maersk Line"));

        //then
        assertThat(throwable).isNotNull();
    }

    @Test
    public void shouldParseContainerType() {
        assertThat(ExcelDataParseUtil.parseContainerTypeCode("22R1 - 20 Reefer")).isEqualTo("22R1");
    }

    @Test
    public void shouldThrowExceptionIfCantParseContainer() {
        //when
        Throwable throwable = catchThrowable(() -> ExcelDataParseUtil.parseCarrierScac("22R1 20 Reefer"));

        //then
        assertThat(throwable).isNotNull();
    }

    @Test
    public void shouldParseContractNumber() {
        assertThat(ExcelDataParseUtil.parseContract("123456789 111111 (05-Oct-2017-06-Oct-2018)").getNumber())
                .isEqualTo("123456789 111111");
    }

    @Test
    public void shouldParseContractNumberWithNoDates() {
        assertThat(ExcelDataParseUtil.parseContract("123456789.11111_1").getNumber())
                .isEqualTo("123456789.11111_1");
    }


    @Test
    public void shouldParseContractStartDate() {
        //when
        ContractNumber actual = ExcelDataParseUtil.parseContract("123456789111111 (05-Oct-2017-06-Oct-2018)");

        //then
        LocalDate expected = LocalDate.parse("05-Oct-2017", ExcelDataParseUtil.DATE_FORMATTER);
        assertThat(actual.getEffectiveFrom()).isEqualTo(expected);
    }

    @Test
    public void shouldParseContractEndDate() {
        //when
        ContractNumber actual = ExcelDataParseUtil.parseContract("123456789111111 (05-Oct-2017-06-Oct-2018)");

        //then
        LocalDate expected = LocalDate.parse("06-Oct-2018", ExcelDataParseUtil.DATE_FORMATTER);

        assertThat(actual.getEffectiveUntil())
                .isEqualTo(expected);
    }

    @Test
    public void shouldThrowExceptionOnInvalidContractNumber() {
        Throwable throwable = catchThrowable(() -> ExcelDataParseUtil.parseContract("1234567891111111111! (05/10/17-06/10/18)"));
        assertThat(throwable).hasMessage("Invalid Contract Number format: 1234567891111111111! (05/10/17-06/10/18)");
    }

    @Test
    public void shouldThrowExceptionOnInvalidContractStartDate() {
        Throwable throwable = catchThrowable(() -> ExcelDataParseUtil.parseContract("123456789111111 (052/10/17-06-Oct-18)"));
        assertThat(throwable).hasMessage("Invalid Contract Number format: 123456789111111 (052/10/17-06-Oct-18)");
    }

    @Test
    public void shouldThrowExceptionOnInvalidContractEndDate() {
        Throwable throwable = catchThrowable(() -> ExcelDataParseUtil.parseContract("123456789111111 (05-Oct-2017-06/10/218)"));
        assertThat(throwable).hasMessage("Invalid Contract Number format: 123456789111111 (05-Oct-2017-06/10/218)");
    }

    @Test
    public void shouldParseYearAndWeek() {
        assertThat(ExcelDataParseUtil.parseYearAndWeek("Wk 34, 2017").toString())
                .isEqualTo("201734");
    }

    @Test
    public void shouldParseYearAndWeekWithOneDigitInWeek() {
        assertThat(ExcelDataParseUtil.parseYearAndWeek("Wk 1,2017").toString())
                .isEqualTo("201701");
    }
}