package com.inttra.mercury.cam.dashboards.supply;

import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.dashboards.supply.model.ExpansionRow;
import com.inttra.mercury.cam.dashboards.supply.model.SupplyDashboardExpansion;
import com.inttra.mercury.cam.supply.api.SupplyFinder;
import com.inttra.mercury.cam.supply.model.Supply;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Singleton
public class SupplyDashboardExpansionService {
    private final SupplyFinder supplyService;
    private final BookingNoticesExpansionRowsResolver bookingNoticesExpansionRowsResolver;
    private final ForecastExpansionRowsResolver forecastExpansionRowsResolver;
    private final PortsOfEquivalenceEnricher portsOfEquivalenceEnricher;

    @Inject
    public SupplyDashboardExpansionService(SupplyFinder supplyService,
                                           BookingNoticesExpansionRowsResolver bookingNoticesExpansionRowsResolver,
                                           ForecastExpansionRowsResolver forecastExpansionRowsResolver,
                                           PortsOfEquivalenceEnricher portsOfEquivalenceEnricher) {
        this.supplyService = supplyService;
        this.bookingNoticesExpansionRowsResolver = bookingNoticesExpansionRowsResolver;
        this.forecastExpansionRowsResolver = forecastExpansionRowsResolver;
        this.portsOfEquivalenceEnricher = portsOfEquivalenceEnricher;
    }

    SupplyDashboardExpansion getExpansion(TenantContext tenantContext,
                                          YearAndWeek yearAndWeek, SupplyDashboardFilter predicate) {
        List<Supply> supplies = supplyService.findRange(tenantContext, yearAndWeek, yearAndWeek);
        List<Supply> filteredSupplies = supplies.stream()
                .filter(predicate)
                .collect(Collectors.toList());

        List<ExpansionRow> forecastExpansionRows = forecastExpansionRowsResolver.getExpansionRows(tenantContext, filteredSupplies);
        List<ExpansionRow> bookingExpansionRows = bookingNoticesExpansionRowsResolver.getExpansionRows(tenantContext, filteredSupplies);

        List<ExpansionRow> expansionRows = new ArrayList<>(forecastExpansionRows);
        expansionRows.addAll(bookingExpansionRows);

        portsOfEquivalenceEnricher.enrich(expansionRows);

        expansionRows.sort(new ExpansionRowsSortingComparator());

        return SupplyDashboardExpansion.builder()
                .expansionRows(expansionRows)
                .build();
    }

}
