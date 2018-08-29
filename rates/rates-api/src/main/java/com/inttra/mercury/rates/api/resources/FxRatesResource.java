package com.inttra.mercury.rates.api.resources;

import com.inttra.mercury.rates.api.infrastructure.FxRatesProvider;
import com.inttra.mercury.rates.api.infrastructure.fxrates.FxRatesConfig;
import com.inttra.mercury.rates.commons.domain.model.Currency;
import io.swagger.annotations.Api;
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
@Api(value = "FX API")
public class FxRatesResource {
    private final FxRatesConfig fxRatesConfig;
    private final FxRatesProvider fxRatesProvider;

    @Inject
    public FxRatesResource(FxRatesConfig fxRatesConfig, FxRatesProvider fxRatesProvider) {
        this.fxRatesConfig = fxRatesConfig;
        this.fxRatesProvider = fxRatesProvider;
    }

    @GET
    public FxRatesConfig getFxRatesConfig() {
        return fxRatesConfig;
    }

    @GET
    @Path("/{currency}")
    public Optional<Double> getFxRatesConfig(@PathParam("currency") Currency currency) {
        return fxRatesProvider.getFxRate(currency);
    }
}
