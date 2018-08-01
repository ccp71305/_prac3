package com.inttra.mercury.cam.dashboards.supply;

import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.contract.model.AllocationBooking;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.customer.model.CustomerUnit;
import com.inttra.mercury.cam.dashboards.supply.model.Booked;
import com.inttra.mercury.cam.dashboards.supply.model.ExpansionRow;
import com.inttra.mercury.cam.forecast.api.ForecastFinder;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.model.ForecastDetails;
import com.inttra.mercury.cam.supply.model.Supply;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Singleton
public class ForecastExpansionRowsResolver {
    private final ForecastFinder forecastService;

    @Inject
    public ForecastExpansionRowsResolver(ForecastFinder forecastService) {
        this.forecastService = forecastService;
    }

    List<ExpansionRow> getExpansionRows(TenantContext tenantContext, List<Supply> supplies) {
        List<ExpansionRow> expansionRows = new ArrayList<>();
        List<Forecast> forecasts = fetchForecastsFromAllocations(tenantContext, supplies);

        Map<String, Forecast> idToForecast = forecasts.stream()
                .collect(Collectors.toMap(Forecast::getUniqueId, Function.identity()));

        for (Supply supply : supplies) {
            if (supply.getAllocations() != null) {
                for (Allocation allocation : supply.getAllocations()) {
                    Forecast forecast = idToForecast.get(allocation.getForecastId());
                    if (forecast != null) {
                        ExpansionRow expansionRow = createForecastCustomerGroup(supply, allocation, forecast);
                        expansionRows.add(expansionRow);
                    }
                }
            }
        }
        return expansionRows;
    }

    private List<Forecast> fetchForecastsFromAllocations(TenantContext tenantContext, List<Supply> supplies) {
        List<String> forecastIds = supplies.stream()
                .filter(supply -> supply.getAllocations() != null)
                .flatMap(supply1 -> supply1.getAllocations().stream())
                .map(Allocation::getForecastId)
                .distinct()
                .collect(Collectors.toList());
        return forecastService.findBatch(tenantContext, forecastIds);
    }


    private ExpansionRow createForecastCustomerGroup(Supply supply, Allocation allocation, Forecast forecast) {
        ForecastDetails forecastDetails = forecast.getDetails();
        CustomerUnit customerUnit = CustomerUnit.builder()
                .customerKey(forecastDetails.getCustomerKey())
                .name(forecastDetails.getCustomerName())
                .alias(forecastDetails.getCustomerAlias())
                .build();
        List<Booked> bookedList = Collections.emptyList();
        if (allocation.getBookings() != null) {
            bookedList = allocation.getBookings().stream()
                    .filter(AllocationBooking::isConfirmed)
                    .map(allocationBooking -> Booked.builder()
                            .ffRef(allocationBooking.getFFReferenceNumber())
                            .teu(allocationBooking.getBookedTeu())
                            .build())
                    .collect(Collectors.toList());
        }
        return ExpansionRow.builder()
                .derivedFrom(ExpansionRow.DerivedFrom.FORECAST)
                .supplyId(supply.getUniqueId())
                .forecastId(forecast.getUniqueId())
                .allocationId(allocation.getAllocationId())
                .customer(customerUnit)
                .portOfLoad(forecastDetails.getPortOfLoad())
                .portOfDischarge(forecastDetails.getPortOfDischarge())
                .fulfilledTeu(allocation.getQuantity())
                .bookedTeu(allocation.getBookedTeu())
                .bookings(bookedList)
                .supplyBy(supply.getDetails().getSupplyBy())
                .supplyPortOfLoad(supply.getPort())
                .build();
    }
}
