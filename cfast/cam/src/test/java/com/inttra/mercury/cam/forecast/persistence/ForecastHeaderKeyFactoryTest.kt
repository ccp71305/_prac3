package com.inttra.mercury.cam.forecast.persistence

import com.inttra.mercury.cam.core.model.RateType
import com.inttra.mercury.cam.core.model.Seaport
import com.inttra.mercury.cam.forecast.model.AllocationPreference
import com.inttra.mercury.cam.forecast.model.Forecast
import com.inttra.mercury.cam.forecast.model.ForecastDetails
import org.assertj.core.api.Assertions.assertThat
import org.junit.Test
import java.util.Arrays.asList

class ForecastHeaderKeyFactoryTest {
    private val forecastHeaderKeyFactory = ForecastHeaderKeyFactory()

    @Test
    fun `should create proper hash key for proper forecast`() {
        //given
        val forecast = Forecast.builder()
                .globalParticipantId(123)
                .details(ForecastDetails.builder()
                        .customerKey("Mr.Bond")
                        .portOfLoad(Seaport.builder().locationId(789).build())
                        .portOfDischarge(Seaport.builder().locationId(781).build())
                        .containerType("22G0")
                        .allocationPreferences(asList(
                                AllocationPreference.builder()
                                        .rateType(RateType.FAK)
                                        .carrierParticipantId(781)
                                        .contractId("S3CRET452")
                                        .serviceId(824)
                                        .build(),
                                AllocationPreference.builder()
                                        .rateType(RateType.NAC)
                                        .carrierParticipantId(782)
                                        .build()
                        ))
                        .build())
                .build()

        //when
        val searchByHeaderHashKey = forecastHeaderKeyFactory.createHeaderHashKey(forecast)

        //then
        assertThat(searchByHeaderHashKey)
                .isEqualTo("123|Mr.Bond|789|781|22G0|FAK|781|S3CRET452|824|NAC|782||")
    }

    @Test
    fun `should create proper hash key for empty forecast`() {
        //given
        val forecast = Forecast.builder()
                .globalParticipantId(7452)
                .details(ForecastDetails.builder()
                        .allocationPreferences(asList(
                                AllocationPreference.builder()
                                        .build()
                        ))
                        .build())
                .build()

        //when
        val searchByHeaderHashKey = forecastHeaderKeyFactory.createHeaderHashKey(forecast)

        //then
        assertThat(searchByHeaderHashKey)
                .isEqualTo("7452||||||||")
    }
}