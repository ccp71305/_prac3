package com.inttra.mercury.cfast.dashboards.supply.resources

import com.inttra.mercury.auth.model.User
import com.inttra.mercury.cfast.dashboards.TestFixture
import com.inttra.mercury.cfast.dashboards.carrier.resource.SocketUtils
import com.inttra.mercury.cfast.dashboards.functions.SupplyDashboardFunctions
import com.inttra.mercury.cfast.dashboards.shouldBe
import com.inttra.mercury.cfast.dashboards.toJson
import com.inttra.mercury.cfast.ddbmodel.Allocation
import com.inttra.mercury.cfast.ddbmodel.Audit
import com.inttra.mercury.cfast.ddbmodel.RateType
import com.inttra.mercury.cfast.ddbmodel.Supply
import com.inttra.mercury.cfast.ddbmodel.SupplyDetails
import com.inttra.mercury.cfast.ddbmodel.TypedEntity
import io.dropwizard.auth.AuthValueFactoryProvider
import io.dropwizard.auth.oauth.OAuthCredentialAuthFilter
import io.dropwizard.testing.junit.ResourceTestRule
import org.junit.Rule
import org.junit.Test
import java.util.Optional
import java.util.UUID

class SupplyFunctionalTest : TestFixture() {
    private val yearWeek = 201801
    private val tradeLane = "EU-NA"
    private val rateType = RateType.FAK
    private val carrier = 129
    private val service = 452;

    @get:Rule
    val resource = ResourceTestRule.builder()
            .setTestContainerFactory(SocketUtils.createTestContainerFactory())
            .addProvider(AuthValueFactoryProvider.Binder<User>(User::class.java))
            .addProvider(OAuthCredentialAuthFilter.Builder<User>()
                    .setAuthenticator { credentials -> Optional.of(user) }
                    .setPrefix("Bearer")
                    .buildAuthFilter())
            .addResource(injector.getInstance(SupplyDashboardResource::class.java))
            .build()

    private val supplyDashboardFunctions = SupplyDashboardFunctions(resource)

    @Test
    fun `should return valid supplies`() {
        //given
        val supply1 = supply(15)
        val supply2 = supply(20)
        val allocation = allocation(supply1, 5, 6)
        processData(supply1, supply2, allocation)

        //when
        val supplies = supplyDashboardFunctions.getSupplies(
                carrier, service, yearWeek, tradeLane, rateType)

        //then
        supplies.toJson() shouldBe """
        [{
            "uniqueId": "${supplies[0].uniqueId}",
            "globalParticipantId": 123,
            "carrierParticipantId": 129,
            "serviceId": 452,
            "contractId": "182",
            "tradeLane": "EU-NA",
            "qty": 20,
            "allocatedQty": 0,
            "allocationBookedQty": 0,
            "supplyBookedQty": 0,
            "yearAndWeek": 201801,
            "rateType": "FAK",
            "portOfLoad": 0
        },
        {
            "uniqueId": "${supplies[1].uniqueId}",
            "globalParticipantId": 123,
            "carrierParticipantId": 129,
            "serviceId": 452,
            "contractId": "182",
            "tradeLane": "EU-NA",
            "qty": 15,
            "allocatedQty": 5,
            "allocationBookedQty": 6,
            "supplyBookedQty": 0,
            "yearAndWeek": 201801,
            "rateType": "FAK",
            "portOfLoad": 0
        }]
        """
    }

    private fun supply(quantity: Int) : Supply {
        return Supply.builder()
                .uniqueId(UUID.randomUUID().toString())
                .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                .teuQuantity(quantity)
                .rateType(rateType)
                .yearAndWeek(yearWeek)
                .details(SupplyDetails.builder()
                        .carrierParticipantId(carrier)
                        .serviceId(service)
                        .contractId("182")
                        .tradeLane(tradeLane).build())
                .build()
    }

    private fun allocation(supply: Supply, allocatedTeu: Int, bookedTeu: Int) : Allocation {
        val uniqueId = UUID.randomUUID().toString()
        return Allocation.builder()
                .supplyId(supply.uniqueId)
                .forecastId(UUID.randomUUID().toString())
                .allocationId(uniqueId)
                .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                .quantity(allocatedTeu)
                .bookedTeu(bookedTeu)
                .yearAndWeek(yearWeek)
                .distinguishedName(TypedEntity.ALLOCATION_ENTITY_TYPE + "_" + uniqueId)
                .audit(Audit.builder().build())
                .build()
    }
}