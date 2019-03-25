package com.inttra.mercury.rates.api.resources;

import com.inttra.mercury.rates.api.infrastructure.FxRatesProvider;
import com.inttra.mercury.rates.api.infrastructure.fxrates.FxRatesConfig;
import com.inttra.mercury.rates.commons.domain.model.Currency;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import java.util.Optional;

@Path("/fx")
@Slf4j
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class FxRatesResource {
    private final FxRatesProvider fxRatesProvider;

    @Inject
    public FxRatesResource(FxRatesProvider fxRatesProvider) {
        this.fxRatesProvider = fxRatesProvider;
    }

    @GET
    public Optional<FxRatesConfig> getFxRatesConfig() {
        return fxRatesProvider.getFxRatesConfig();
    }

    @GET
    @Path("/{currency}")
    public Optional<Double> getFxRatesConfig(@ApiParam(value = "Currency code e.g. EUR") @PathParam("currency") Currency currency) {
        return fxRatesProvider.getFxRatesConfig()
                .flatMap(fxRatesConfig -> fxRatesConfig.getFxRate(currency));
    }
}
