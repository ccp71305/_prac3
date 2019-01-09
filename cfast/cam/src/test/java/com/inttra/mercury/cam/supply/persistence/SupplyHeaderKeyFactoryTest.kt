package com.inttra.mercury.cam.supply.persistence

import com.inttra.mercury.cam.core.model.RateType
import com.inttra.mercury.cam.core.tenant.TenantContext
import com.inttra.mercury.cam.supply.model.SupplyBy
import com.inttra.mercury.cam.supply.model.SupplyHeader
import org.assertj.core.api.Assertions
import org.junit.Test

class SupplyHeaderKeyFactoryTest {
    val supplyHeaderKeyFactory = SupplyHeaderKeyFactory()

    @Test
    fun `should create proper hash key for proper supply`() {
        //given
        val header = SupplyHeader.builder()
                .rateType(RateType.NAC)
                .portId(152)
                .carrierParticipantId(1545)
                .contractId("SUPERSECRET42")
                .serviceId(154)
                .tradeLane("EU-NA")
                .supplyBy(SupplyBy.PORT)
                .build()
        val tenantContext = TenantContext.builder()
                .globalParticipantId(4542)
                .build()

        //when
        val searchByHeaderHashKey = supplyHeaderKeyFactory.createHeaderHashKey(tenantContext, header)

        //then
        Assertions.assertThat(searchByHeaderHashKey)
                .isEqualTo("4542|1545|SUPERSECRET42|EU-NA|154|PORT|NAC|152")
    }

    @Test
    fun `should create proper hash key for empty supply`() {
        //given
        val header = SupplyHeader.builder().build()
        val tenantContext = TenantContext.builder()
                .globalParticipantId(4542)
                .build()

        //when
        val searchByHeaderHashKey = supplyHeaderKeyFactory.createHeaderHashKey(tenantContext, header)

        //then
        Assertions.assertThat(searchByHeaderHashKey)
                .isEqualTo("4542|||||||")
    }
}