package com.inttra.mercury.cfast.dashboards.functions

import com.inttra.mercury.cfast.dashboards.supply.model.SupplyDetailDashboard
import com.inttra.mercury.cfast.dashboards.supply.model.SupplySummaryDashboard
import com.inttra.mercury.cfast.ddbmodel.RateType
import io.dropwizard.testing.junit.ResourceTestRule

class SupplyDashboardFunctions(val resource: ResourceTestRule) {
    fun getSupplySummaryDashboard(yearWeek: Int, tradeLane: String, rateType: RateType) : SupplySummaryDashboard {
        return resource.target("/supplies")
                .queryParam("yearWeek", yearWeek)
                .queryParam("tradeLane", tradeLane)
                .queryParam("rateType", rateType)
                .request()
                .header("Authorization", "Bearer TOKEN")
                .get(SupplySummaryDashboard::class.java)
    }

    fun getSupplyDetailDashboard(carrierId: Int, yearWeek: Int, tradeLane: String, rateType: RateType) : SupplyDetailDashboard {
        return resource.target("/supplies/" + carrierId)
                .queryParam("yearWeek", yearWeek)
                .queryParam("tradeLane", tradeLane)
                .queryParam("rateType", rateType)
                .request()
                .header("Authorization", "Bearer TOKEN")
                .get(SupplyDetailDashboard::class.java)
    }
}
