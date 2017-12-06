package com.inttra.mercury.cam.readytobook;


import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.cam.allocation.service.ForecastToRichAllocationsMapper;
import com.inttra.mercury.cam.readytobook.model.RichAllocationToAllocationDetailsMapper;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.service.ForecastService;
import com.inttra.mercury.cam.readytobook.model.AllocationDetails;

import java.util.List;

import static java.util.stream.Collectors.toList;

@Singleton
public class ReadyToBookService {
    private final ForecastService forecastService;
    private final ForecastToRichAllocationsMapper toRichAllocationsMapper;
    private final RichAllocationToAllocationDetailsMapper richAllocationToAllocationDetailsMapper = new RichAllocationToAllocationDetailsMapper();

    @Inject
    public ReadyToBookService(ForecastService forecastService, ForecastToRichAllocationsMapper toRichAllocationsMapper) {
        this.forecastService = forecastService;
        this.toRichAllocationsMapper = toRichAllocationsMapper;
    }

    public List<AllocationDetails> getAllocationDetails(InttraPrincipal user, YearAndWeek yearAndWeekFrom, YearAndWeek yearAndWeekTo) {
        List<Forecast> forecasts = forecastService.findAllocated(user.getCompanyId(), yearAndWeekFrom, yearAndWeekTo);

        return forecasts.stream()
                .flatMap(toRichAllocationsMapper)
                .map(richAllocationToAllocationDetailsMapper)
                .collect(toList());
    }
}
