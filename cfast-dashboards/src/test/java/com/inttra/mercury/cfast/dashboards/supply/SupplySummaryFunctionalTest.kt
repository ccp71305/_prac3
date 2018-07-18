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
import com.inttra.mercury.cfast.ddbmodel.Forecast
import com.inttra.mercury.cfast.ddbmodel.ForecastDetails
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

class SupplySummaryFunctionalTest : TestFixture() {
    private val yearWeek = 201801
    private val tradeLane = "EU-NA"
    private val rateType = RateType.FAK
    private val carrier1 = 123
    private val carrier2 = 124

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
    fun `should return valid supply summary dashboard`() {
        //given
        val forecast = forecast()
        val supply1 = supply(10, carrier1)
        val supply2 = supply(20, carrier2)
        val allocation1 = allocation(supply1, forecast, 4, 3)
        val allocation2 = allocation(supply2, forecast, 15, 1)
        processData(forecast, supply1, supply2, allocation1, allocation2)

        //when
        val supplySummaryDashboard = supplyDashboardFunctions.getSupplySummaryDashboard(yearWeek, tradeLane, rateType)

        //then
        supplySummaryDashboard.toJson() shouldBe """
        {
            "supplySummaries": [{
                "carrierId": 124,
                "totalSupply": 20,
                "allocatedQty": 15,
                "bookedQty": 1,
                "allocatedPercentage": 75.0,
                "bookedPercentage": 5.0
            },
            {
                "carrierId": 123,
                "totalSupply": 10,
                "allocatedQty": 4,
                "bookedQty": 3,
                "allocatedPercentage": 40.0,
                "bookedPercentage": 30.0
            }]
        }
        """
    }

    private fun forecast() : Forecast {
        val uniqueId = UUID.randomUUID().toString()
        return Forecast.builder()
                .uniqueId(uniqueId)
                .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                .yearAndWeek(yearWeek)
                .details(ForecastDetails.builder().customerKey("KEY").build())
                .distinguishedName(TypedEntity.MAIN_ENTITY_TYPE + "_" + uniqueId)
                .build()
    }

    private fun supply(quantity: Int, carrierId: Int) : Supply {
        return Supply.builder()
                .uniqueId(UUID.randomUUID().toString())
                .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                .teuQuantity(quantity)
                .rateType(rateType)
                .yearAndWeek(yearWeek)
                .details(SupplyDetails.builder()
                        .carrierParticipantId(carrierId)
                        .serviceId(452)
                        .contractId("182")
                        .tradeLane(tradeLane).build())
                .build()
    }

    private fun allocation(supply: Supply, forecast: Forecast, allocatedTeu: Int, bookedTeu: Int) : Allocation {
        val uniqueId = UUID.randomUUID().toString()
        return Allocation.builder()
                .supplyId(supply.uniqueId)
                .forecastId(forecast.uniqueId)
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