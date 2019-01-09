package com.inttra.mercury.cam.forecast.persistence

import com.inttra.mercury.cam.core.model.RateType
import com.inttra.mercury.cam.core.tenant.TenantContext
import com.inttra.mercury.cam.forecast.model.AllocationPreferenceHeader
import com.inttra.mercury.cam.forecast.model.ForecastHeader
import org.assertj.core.api.Assertions.assertThat
import org.junit.Test
import java.util.Arrays.asList

class ForecastHeaderKeyFactoryTest {
    private val forecastHeaderKeyFactory = ForecastHeaderKeyFactory()

    @Test
    fun `should create proper hash key for proper forecast`() {
        //given
        val header = ForecastHeader.builder()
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
        val tenantContext = TenantContext.builder()
                .globalParticipantId(445)
                .build()

        //when
        val searchByHeaderHashKey = forecastHeaderKeyFactory.createHeaderHashKey(tenantContext, header)

        //then
        assertThat(searchByHeaderHashKey)
                .isEqualTo("445|Mr.Bond|789|781|22G0|FAK|781|S3CRET452|824|NAC|782||")
    }

    @Test
    fun `should create proper hash key for empty forecast`() {
        //given
        val header = ForecastHeader.builder()
                .allocationPreferenceHeaders(emptyList()).build()
        val tenantContext = TenantContext.builder()
                .globalParticipantId(445)
                .build()

        //when
        val searchByHeaderHashKey = forecastHeaderKeyFactory.createHeaderHashKey(tenantContext, header)

        //then
        assertThat(searchByHeaderHashKey)
                .isEqualTo("445||||")
    }
}