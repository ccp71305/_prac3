package com.inttra.mercury.cam.supply.persistence

import com.inttra.mercury.cam.core.model.RateType
import com.inttra.mercury.cam.core.model.Seaport
import com.inttra.mercury.cam.supply.model.Supply
import com.inttra.mercury.cam.supply.model.SupplyBy
import com.inttra.mercury.cam.supply.model.SupplyDetails
import org.assertj.core.api.Assertions
import org.junit.Test

class SupplyHeaderKeyFactoryTest {
    val supplyHeaderKeyFactory = SupplyHeaderKeyFactory()

    @Test
    fun `should create proper hash key for proper supply`() {
        //given
        val supply = Supply.builder()
                .globalParticipantId(4542)
                .rateType(RateType.NAC)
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
        val searchByHeaderHashKey = supplyHeaderKeyFactory.createHeaderHashKey(supply)

        //then
        Assertions.assertThat(searchByHeaderHashKey)
                .isEqualTo("4542|1545|SUPERSECRET42|EU-NA|154|PORT|NAC|152")
    }

    @Test
    fun `should create proper hash key for empty supply`() {
        //given
        val supply = Supply.builder()
                .globalParticipantId(4542)
                .details(SupplyDetails.builder()
                        .build())
                .build()

        //when
        val searchByHeaderHashKey = supplyHeaderKeyFactory.createHeaderHashKey(supply)

        //then
        Assertions.assertThat(searchByHeaderHashKey)
                .isEqualTo("4542|||||||")
    }
}