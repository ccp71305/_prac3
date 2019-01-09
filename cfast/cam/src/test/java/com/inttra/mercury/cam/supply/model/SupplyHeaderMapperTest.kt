package com.inttra.mercury.cam.supply.model

import com.inttra.mercury.cam.core.model.RateType
import com.inttra.mercury.cam.core.model.Seaport
import org.assertj.core.api.Assertions.assertThat
import org.junit.Test

class SupplyHeaderMapperTest {
    private val supplyHeaderMapper = SupplyHeaderMapper()

    @Test
    fun `should map supply properly`() {
        //given
        val supply = Supply.builder()
                .globalParticipantId(4542)
                .rateType(RateType.NAC)
                .yearAndWeek(201902)
                .uniqueId("sddssd25")
                .port(Seaport.builder().locationId(152).build())
                .details(SupplyDetails.builder()
                        .carrierParticipantId(1545)
                        .contractId("SUPERSECRET42")
                        .serviceId(154)
                        .tradeLane("EU-NA")
                        .supplyBy(SupplyBy.PORT)
                        .build())
                .build()

        //when
        val header = supplyHeaderMapper.toHeader(supply)

        //then
        assertThat(header).isEqualTo(
                SupplyHeader.builder()
                        .rateType(RateType.NAC)
                        .portId(152)
                        .carrierParticipantId(1545)
                        .contractId("SUPERSECRET42")
                        .serviceId(154)
                        .tradeLane("EU-NA")
                        .supplyBy(SupplyBy.PORT)
                        .build()
        )
    }
}