package com.inttra.mercury.cam.excel;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collection;

import static org.assertj.core.api.Assertions.assertThat;

@RunWith(Parameterized.class)
public class ExcelDateConverterTest {
    @Parameterized.Parameters(name = "ExcelDateConverterTest for {1}")
    public static Collection<Object[]> data() {
        return Arrays.asList(new Object[][]{
                {43912.0, LocalDate.of(2020, 3, 22)},
                {44642.0, LocalDate.of(2022, 3, 22)},
                {13912.0, LocalDate.of(1938, 2, 1)},
        });
    }

    private double daysFromEpochExcel;
    private LocalDate expectedDate;

    public ExcelDateConverterTest(double daysFromEpochExcel, LocalDate expectedDate) {
        this.daysFromEpochExcel = daysFromEpochExcel;
        this.expectedDate = expectedDate;
    }

    @Test
    public void shouldConvertDate() {
        //given
        //when
        LocalDate actualDate = ExcelDateConverter.getLocalDate(daysFromEpochExcel);

        //then
        assertThat(actualDate).isEqualTo(expectedDate);
    }
}
