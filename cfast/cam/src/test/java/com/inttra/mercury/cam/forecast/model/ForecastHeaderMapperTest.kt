package com.inttra.mercury.cam.forecast.model

import com.inttra.mercury.cam.core.model.RateType
import com.inttra.mercury.cam.core.model.Seaport
import org.assertj.core.api.Assertions.assertThat
import org.junit.Test
import java.util.Arrays
import java.util.Arrays.asList

class ForecastHeaderMapperTest {
    private val forecastHeaderMapper = ForecastHeaderMapper()

    @Test
    fun `should map forecast properly`() {
        //given
        val forecast = Forecast.builder()
                .globalParticipantId(123)
                .details(ForecastDetails.builder()
                        .customerKey("Mr.Bond")
                        .portOfLoad(Seaport.builder().locationId(789).build())
                        .portOfDischarge(Seaport.builder().locationId(781).build())
                        .containerType("22G0")
                        .allocationPreferences(Arrays.asList(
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
        val header = forecastHeaderMapper.toHeader(forecast)

        //then
        assertThat(header).isEqualTo(
                ForecastHeader.builder()
                        .containerType("22G0")
                        .customerKey("Mr.Bond")
                        .portOfLoadId(789)
                        .portOfDischargeId(781)
                        .allocationPreferenceHeaders(asList(
                                AllocationPreferenceHeader.builder()
                                        .rateType(RateType.FAK)
                                        .carrierParticipantId(781)
                                        .contractId("S3CRET452")
                                        .serviceId(824)
                                        .build(),
                                AllocationPreferenceHeader.builder()
                                        .rateType(RateType.NAC)
                                        .carrierParticipantId(782)
                                        .build()
                        ))
                        .build()
        )
    }
}