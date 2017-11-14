package com.inttra.mercury.cam.forecast.resources;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.core.validation.ValidYearAndWeek;
import com.inttra.mercury.cam.core.validation.ValidationException;
import com.inttra.mercury.cam.excel.ExcelWorkbook;
import com.inttra.mercury.cam.excel.ImportResult;
import com.inttra.mercury.cam.excel.forecast.ExcelRowsThresholdExceeded;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.model.MultiForecast;
import com.inttra.mercury.cam.forecast.service.ForecastImportService;
import com.inttra.mercury.cam.forecast.service.ForecastService;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.security.RolesAllowed;
import javax.inject.Inject;
import javax.validation.Valid;
import javax.ws.rs.BadRequestException;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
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
public class ForecastResource {

    private static final int UNPROCESSABLE_ENTITY_STATUS = 422;

    private final ForecastService forecastService;
    private final ForecastImportService forecastImportService;

    @Inject
    public ForecastResource(ForecastService forecastService,
                            ForecastImportService forecastImportService) {
        this.forecastService = forecastService;
        this.forecastImportService = forecastImportService;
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
    public List<Forecast> saveForecasts(@Context SecurityContext securityContext, @Valid MultiForecast multiForecast) throws NetworkParticipantNotFoundException {
        final User user = (User) securityContext.getUserPrincipal();
        try {
            return forecastService.save(user, multiForecast.toSingleWeekForecasts());
        } catch (NetworkParticipantNotFoundException e) {
            throw new WebApplicationException(e, Response.Status.BAD_REQUEST);
        } catch (ValidationException e) {
            throw new WebApplicationException(e.getMessage(),Response.Status.BAD_REQUEST);
        }
    }

    @PUT
    @Path("/{uniqueId}")
    @Timed
    @RolesAllowed({"FORECAST_EDIT", "FORECAST_SUPER"})
    public Forecast updateForecast(@Context SecurityContext securityContext,
                                   @PathParam("uniqueId") String uniqueId,
                                   @Valid Forecast forecast) throws NetworkParticipantNotFoundException {
        final User user = (User) securityContext.getUserPrincipal();
        try {
            forecast.setUniqueId(uniqueId);
            return forecastService.save(user, forecast);
        } catch (NetworkParticipantNotFoundException e) {
            throw new WebApplicationException(e, Response.Status.BAD_REQUEST);
        } catch (ValidationException e) {
            throw new WebApplicationException(e.getMessage(),Response.Status.BAD_REQUEST);
        }
    }

    @POST
    @Path("/import")
    @RolesAllowed({"FORECAST_EDIT"})
    public Response importForecasts(@Context SecurityContext securityContext,
                                    @Valid ExcelWorkbook workbook) {
        final User user = (User) securityContext.getUserPrincipal();
        try {
            ImportResult importResult = forecastImportService.importForecasts(workbook, user);
            if (importResult.getValidationErrors().isEmpty()) {
                return Response.status(Response.Status.OK).entity(importResult).build();
            }
            return Response.status(UNPROCESSABLE_ENTITY_STATUS).entity(importResult).build();

        } catch (NetworkParticipantNotFoundException|ExcelRowsThresholdExceeded e) {
            throw new BadRequestException(e.getMessage(), e);
        }
    }
}
