package com.inttra.mercury.rates.infrastructure.utils

import com.inttra.mercury.rates.api.infrastructure.utils.DateTimeUtils
import org.assertj.core.api.Assertions.assertThat
import org.junit.Test
import java.time.LocalDate

class DateTimeUtilsTest {
    @Test
    fun `should calculate 0 week difference for 7 days difference`() {
        //given
        val from = LocalDate.of(2019, 3, 18)
        val to = LocalDate.of(2019, 3, 24)

        //when
        val amountOfWeeksBetween = DateTimeUtils.amountOfWeeksBetween(from, to)

        //then
        assertThat(amountOfWeeksBetween).isEqualTo(0)
    }

    @Test
    fun `should calculate 1 week difference for 8 days difference`() {
        //given
        val from = LocalDate.of(2019, 3, 18)
        val to = LocalDate.of(2019, 3, 25)

        //when
        val amountOfWeeksBetween = DateTimeUtils.amountOfWeeksBetween(from, to)

        //then
        assertThat(amountOfWeeksBetween).isEqualTo(1)
    }

    @Test
    fun `should calculate 1 week difference for 6 days difference`() {
        //given
        val from = LocalDate.of(2019, 3, 18)
        val to = LocalDate.of(2019, 3, 26)

        //when
        val amountOfWeeksBetween = DateTimeUtils.amountOfWeeksBetween(from, to)

        //then
        assertThat(amountOfWeeksBetween).isEqualTo(1)
    }
}