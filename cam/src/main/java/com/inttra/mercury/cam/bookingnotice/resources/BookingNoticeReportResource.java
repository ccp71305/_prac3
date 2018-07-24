package com.inttra.mercury.cam.bookingnotice.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.cam.bookingnotice.report.BookingNoticeReportService;
import com.inttra.mercury.cam.core.converter.LocalDateTimeConverters;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.core.tenant.TenantContextFactory;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;

import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

@Path("/booking-notices/report")
@Consumes(MediaType.APPLICATION_JSON)
@Produces({MediaType.APPLICATION_OCTET_STREAM, MediaType.APPLICATION_JSON})
@Slf4j
@Api(value = "Booking Notice Report API")
public class BookingNoticeReportResource {
    private static final String FILE_NAME_FOR_DATE = "dd_mm_yyyy";
    private final TenantContextFactory tenantContextFactory;
    private final BookingNoticeReportService bookingNoticeReportService;

    @Inject
    public BookingNoticeReportResource(TenantContextFactory tenantContextFactory, BookingNoticeReportService bookingNoticeReportService) {
        this.tenantContextFactory = tenantContextFactory;
        this.bookingNoticeReportService = bookingNoticeReportService;
    }

    @GET
    @Path("/excel")
    @Timed
    public Response getExcelDailyReport(@Context SecurityContext securityContext,
                                        @NotNull @QueryParam("from") String from) {
        try {
            TenantContext tenantContext = tenantContextFactory.from(securityContext.getUserPrincipal());
            LocalDateTime dateFrom = LocalDateTime.parse(from,
                    LocalDateTimeConverters.OPTIONAL_TIME_FORMATTER.withResolverStyle(ResolverStyle.STRICT));

            InputStream fileStream = bookingNoticeReportService.createDailyReport(tenantContext, dateFrom);
            String fileName = DateTimeFormatter.ofPattern(FILE_NAME_FOR_DATE).format(dateFrom);

            return Response.ok(fileStream, MediaType.APPLICATION_OCTET_STREAM)
                    .header("Content-Disposition", "attachment;filename=report_" + fileName + ".xlsx")
                    .build();

        } catch (DateTimeParseException e) {
            throw new WebApplicationException("Invalid date format. Example format: 2018-04-09T10:15:29 or 2018-04-09", Response.Status.BAD_REQUEST);
        } catch (NetworkParticipantNotFoundException e) {
            throw new WebApplicationException(e.getMessage(), Response.Status.BAD_REQUEST);
        }
    }
}
