package com.inttra.mercury.cam.forecast.resources;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.core.exceptions.StaleDataException;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.core.tenant.TenantContextFactory;
import com.inttra.mercury.cam.core.validation.ValidYearAndWeek;
import com.inttra.mercury.cam.core.validation.ValidationException;
import com.inttra.mercury.cam.forecast.exception.CannotEditForecastException;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.model.ForecastHeader;
import com.inttra.mercury.cam.forecast.model.MultiForecast;
import com.inttra.mercury.cam.forecast.service.ForecastHeaderSearchService;
import com.inttra.mercury.cam.forecast.service.ForecastSaveService;
import com.inttra.mercury.cam.forecast.service.ForecastService;
import com.inttra.mercury.cam.forecast.service.ForecastUpdater;
import com.inttra.mercury.cam.forecast.service.MultiForecastSaveResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.security.RolesAllowed;
import javax.inject.Inject;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.NotAuthorizedException;
import javax.ws.rs.NotFoundException;
import javax.ws.rs.POST;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import java.util.List;

@Path("/forecasts")
@Slf4j
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Api(value = "Forecast API")
public class ForecastResource {
    private final ForecastService forecastService;
    private final ForecastUpdater forecastUpdater;
    private final ForecastSaveService forecastSaveService;
    private final TenantContextFactory tenantContextFactory;
    private final ForecastHeaderSearchService forecastHeaderSearchService;

    @Inject
    public ForecastResource(ForecastService forecastService,
                            ForecastUpdater forecastUpdater,
                            ForecastSaveService forecastSaveService,
                            TenantContextFactory tenantContextFactory,
                            ForecastHeaderSearchService forecastHeaderSearchService) {
        this.forecastService = forecastService;
        this.forecastUpdater = forecastUpdater;
        this.forecastSaveService = forecastSaveService;
        this.tenantContextFactory = tenantContextFactory;
        this.forecastHeaderSearchService = forecastHeaderSearchService;
    }

    @GET
    @Timed
    @RolesAllowed({"FORECAST_VIEW"})
    public List<Forecast> getForecasts(@Context SecurityContext securityContext,
                                       @ValidYearAndWeek @QueryParam("from") Integer from,
                                       @ValidYearAndWeek @QueryParam("to") Integer to) throws NetworkParticipantNotFoundException {
        if (from > to) {
            throw new WebApplicationException("Range bounds are invalid, from is greater then to.", Response.Status.BAD_REQUEST);
        }
        final User user = (User) securityContext.getUserPrincipal();
        try {
            return forecastService.find(user.getCompanyId(), YearAndWeek.valueOf(from), YearAndWeek.valueOf(to));
        } catch (NetworkParticipantNotFoundException e) {
            throw new WebApplicationException(e, Response.Status.BAD_REQUEST);
        }
    }

    @POST
    @Timed
    @RolesAllowed({"FORECAST_EDIT"})
    public MultiForecastSaveResult saveForecasts(@Context SecurityContext securityContext, @Valid MultiForecast multiForecast) throws NetworkParticipantNotFoundException {
        TenantContext tenantContext = tenantContextFactory.from(securityContext.getUserPrincipal());
        try {
            return forecastSaveService.saveOrUpdateQuantity(tenantContext, multiForecast);
        } catch (NetworkParticipantNotFoundException e) {
            throw new WebApplicationException(e, Response.Status.BAD_REQUEST);
        } catch (ValidationException e) {
            throw new WebApplicationException(e.getMessage(), Response.Status.BAD_REQUEST);
        }
    }

    @PUT
    @Path("/{uniqueId}")
    @Timed
    @RolesAllowed({"FORECAST_EDIT", "FORECAST_SUPER"})
    public Forecast updateForecast(@Context SecurityContext securityContext,
                                   @PathParam("uniqueId") String uniqueId,
                                   @Valid Forecast forecast) throws NetworkParticipantNotFoundException {
        TenantContext tenantContext = tenantContextFactory.from(securityContext.getUserPrincipal());
        try {
            forecast.setUniqueId(uniqueId);
            return forecastUpdater.update(tenantContext, forecast);
        } catch (NetworkParticipantNotFoundException | CannotEditForecastException ex) {
            throw new WebApplicationException(ex, Response.Status.BAD_REQUEST);
        } catch (ValidationException e) {
            if (e.getErrors() != null && e.getErrors().size() == 1) {
                throw new WebApplicationException(e.getErrors().get(0), Response.Status.BAD_REQUEST);
            }
            throw new WebApplicationException(e.getMessage(), Response.Status.BAD_REQUEST);
        } catch (StaleDataException e) {
            throw new WebApplicationException(e.getMessage(), Response.Status.CONFLICT);
        }
    }

    @DELETE
    @Path("/{uniqueId}")
    @Timed
    @RolesAllowed({"FORECAST_EDIT"})
    public void deleteForecasts(@Context SecurityContext securityContext,
                                @PathParam("uniqueId") String uniqueId) {
        TenantContext tenantContext = tenantContextFactory.from(securityContext.getUserPrincipal());
        try {
            forecastService.delete(tenantContext, uniqueId);
        } catch (NotAuthorizedException e) {
            throw new WebApplicationException(e, Response.Status.UNAUTHORIZED);
        } catch (NotFoundException e) {
            throw new WebApplicationException(e, Response.Status.NOT_FOUND);
        }
    }

    @POST
    @Path("/equivalent")
    @RolesAllowed({"FORECAST_VIEW"})
    @ApiOperation("Returns equivalent forecasts by given header and week range")
    public List<Forecast> bulkLoadEquivalentForecasts(@Context SecurityContext securityContext,
                                                      @NotNull @Valid ForecastHeader forecastHeader,
                                                      @ValidYearAndWeek @QueryParam("from") Integer from,
                                                      @ValidYearAndWeek @QueryParam("to") Integer to) {
        TenantContext tenantContext = tenantContextFactory.from(securityContext.getUserPrincipal());
        if (from > to) {
            throw new WebApplicationException("Range bounds are invalid, from is greater then to.", Response.Status.BAD_REQUEST);
        }
        return forecastHeaderSearchService.findForecasts(tenantContext, forecastHeader,
                YearAndWeek.valueOf(from), YearAndWeek.valueOf(to));
    }
}
