package com.inttra.mercury.cfast.dashboards.supply

import com.inttra.mercury.auth.model.User
import com.inttra.mercury.cfast.dashboards.TestFixture
import com.inttra.mercury.cfast.dashboards.carrier.resource.SocketUtils
import com.inttra.mercury.cfast.dashboards.functions.SupplyDashboardFunctions
import com.inttra.mercury.cfast.dashboards.shouldBe
import com.inttra.mercury.cfast.dashboards.supply.resource.SupplyDashboardResource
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

class SupplyDetailFunctionalTest : TestFixture() {
    private val yearWeek = 201801
    private val tradeLane = "EU-NA"
    private val rateType = RateType.FAK
    private val carrier = 123
    private val service1 = 452;
    private val service2 = 453;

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
    fun `should return valid supply detail dashboard`() {
        //given
        val supply1 = supply(10, service1)
        val supply2 = supply(5, service1)
        val supply3 = supply(20, service2)
        val allocation1 = allocation(supply1, 4, 3)
        val allocation2 = allocation(supply3, 15, 1)
        processData(supply1, supply2, supply3, allocation1, allocation2)

        //when
        val supplySummaryDashboard = supplyDashboardFunctions.getSupplyDetailDashboard(carrier, yearWeek, tradeLane, rateType)

        //then
        supplySummaryDashboard.toJson() shouldBe """
        {
            "carrierId": 123,
            "yearWeek": 201801,
            "totalSupply": 35,
            "tradeLane": "EU-NA",
            "rateType": "FAK",
            "supplyDetails": [{
                "serviceId": 453,
                "totalSupply": 20,
                "allocatedQty": 15,
                "bookedQty": 1,
                "allocatedPercentage": 75.0,
                "bookedPercentage": 5.0
            },
            {
                "serviceId": 452,
                "totalSupply": 15,
                "allocatedQty": 4,
                "bookedQty": 3,
                "allocatedPercentage": 27.0,
                "bookedPercentage": 20.0
            }]
        }
        """
    }

    private fun supply(quantity: Int, serviceId: Int) : Supply {
        return Supply.builder()
                .uniqueId(UUID.randomUUID().toString())
                .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                .teuQuantity(quantity)
                .rateType(rateType)
                .yearAndWeek(yearWeek)
                .details(SupplyDetails.builder()
                        .carrierParticipantId(carrier)
                        .serviceId(serviceId)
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