package com.inttra.mercury.cam.excel.forecast.regex;

import com.inttra.mercury.cam.excel.Result;
import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class ForecastRegexUtilTest {

    @Test
    public void shouldParseScacCode() {
        assertThat(ForecastRegexUtil.parseCarrierScac("MAEU - Maersk Line")).isEqualTo("MAEU");
    }

    @Test
    public void shouldReturnRawStringIfCantParse() {
        assertThat(ForecastRegexUtil.parseCarrierScac("bad str MAEU - Maersk Line"))
                .isEqualTo("bad str MAEU - Maersk Line");
    }

    @Test
    public void shouldParseContainerType() {
        assertThat(ForecastRegexUtil.parseContainerTypeCode("22R1 - 20 Reefer")).isEqualTo("22R1");
    }

    @Test
    public void shouldReturnRawContainerTypeIfCantParse() {
        assertThat(ForecastRegexUtil.parseCarrierScac("22R1 20 Reefer"))
                .isEqualTo("22R1 20 Reefer");
    }

    @Test
    public void shouldParseContractNumber() {
        assertThat(ForecastRegexUtil.parseContractNumber("123456789 111111 (05-Oct-2017-06-Oct-2018)").get())
                .isEqualTo("123456789 111111");
    }

    @Test
    public void shouldParseContractNumberWithNoDates() {
        assertThat(ForecastRegexUtil.parseContractNumber("123456789.11111_1").get())
                .isEqualTo("123456789.11111_1");
    }


    @Test
    public void shouldParseContractStartDate() {
        assertThat(ForecastRegexUtil.parseContractEffectiveFrom("123456789111111 (05-Oct-2017-06-Oct-2018)").get()).isEqualTo("05-Oct-2017");
    }

    @Test
    public void shouldParseContractEndDate() {
        assertThat(ForecastRegexUtil.parseContractEffectiveTo("123456789111111 (05-Oct-2017-06-Oct-2018)").get()).isEqualTo("06-Oct-2018");
    }

    @Test
    public void shouldThrowExceptionOnInvalidContractNumber() {
        Result<String> result = ForecastRegexUtil.parseContractNumber("1234567891111111111! (05/10/17-06/10/18)");
        assertThat(result.getErrors()).contains("Invalid contract number format: 1234567891111111111! (05/10/17-06/10/18)");
    }

    @Test
    public void shouldThrowExceptionOnInvalidContractStartDate() {
        Result<String> result = ForecastRegexUtil.parseContractEffectiveFrom("123456789111111 (052/10/17-06-Oct-18)");
        assertThat(result.getErrors()).contains("Invalid contract number format: 123456789111111 (052/10/17-06-Oct-18)");
    }

    @Test
    public void shouldThrowExceptionOnInvalidContractEndDate() {
        Result<String> result = ForecastRegexUtil.parseContractEffectiveTo("123456789111111 (05-Oct-2017-06/10/218)");
        assertThat(result.getErrors()).contains("Invalid contract number format: 123456789111111 (05-Oct-2017-06/10/218)");
    }

    @Test
    public void shouldParseYearAndWeek() {
        assertThat(ForecastRegexUtil.toYearWeekString("Wk 34, 2017").get())
                .isEqualTo("201734");
    }

    @Test
    public void shouldParseYearAndWeekWithOneDigitInWeek() {
        assertThat(ForecastRegexUtil.toYearWeekString("Wk 1,2017").get())
                .isEqualTo("201701");
    }
}