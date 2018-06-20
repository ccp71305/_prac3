package com.inttra.mercury.cam.bookingnotice.resources;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.persistence.BookingNoticeService;
import com.inttra.mercury.cam.core.converter.LocalDateTimeConverters;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.core.tenant.TenantContextFactory;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.validator.constraints.NotEmpty;

import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Path("/booking-notices")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Slf4j
@Api(value = "Booking Search API")
public class BookingNoticeSearchResource {
    private final TenantContextFactory tenantContextFactory;
    private final BookingNoticeService bookingNoticeService;

    @Inject
    public BookingNoticeSearchResource(TenantContextFactory tenantContextFactory, BookingNoticeService bookingNoticeService) {
        this.tenantContextFactory = tenantContextFactory;
        this.bookingNoticeService = bookingNoticeService;
    }

    @GET
    @Path("/id/{id}")
    @Timed
    public Optional<BookingNotice> getBookingNoticeById(@Context SecurityContext securityContext,
                                                        @NotEmpty @PathParam("id") String uniqueId) {
        try {
            TenantContext tenantContext = tenantContextFactory.from(securityContext.getUserPrincipal());
            return bookingNoticeService.findById(tenantContext, uniqueId);
        } catch (NetworkParticipantNotFoundException e) {
            throw new WebApplicationException(e.getMessage(), Response.Status.BAD_REQUEST);
        }
    }

    @GET
    @Path("/track/{trackingId}")
    @Timed
    public List<BookingNotice> getBookingNoticesByTrackingId(@Context SecurityContext securityContext,
                                                             @NotEmpty @PathParam("trackingId") String trackingId) {
        try {
            TenantContext tenantContext = tenantContextFactory.from(securityContext.getUserPrincipal());
            List<BookingNotice> byTrackingId = bookingNoticeService.findByTrackingId(tenantContext, trackingId);
            byTrackingId.sort(Comparator.comparing(BookingNotice::getCreatedDateTimeUTC));
            return byTrackingId;
        } catch (NetworkParticipantNotFoundException e) {
            throw new WebApplicationException(e.getMessage(), Response.Status.BAD_REQUEST);
        }
    }

    @GET
    @Path("/ffref/{ffRef}")
    @Timed
    public List<BookingNotice> getBookingNoticesByFFRef(@Context SecurityContext securityContext,
                                                        @NotEmpty @PathParam("ffRef") String ffRef) {
        try {
            TenantContext tenantContext = tenantContextFactory.from(securityContext.getUserPrincipal());
            List<BookingNotice> byFreightForwarderRef = bookingNoticeService.findByFreightForwarderRef(tenantContext, ffRef);
            byFreightForwarderRef.sort(Comparator.comparing(BookingNotice::getFreightForwarderReference));
            return byFreightForwarderRef;
        } catch (NetworkParticipantNotFoundException e) {
            throw new WebApplicationException(e.getMessage(), Response.Status.BAD_REQUEST);
        }
    }

    @GET
    @Path("/date")
    @Timed
    public List<BookingNotice> getBookingNoticesByDate(@Context SecurityContext securityContext,
                                                       @ApiParam("Format 2018-04-09T10:15:29 or 2018-04-09")
                                                       @NotNull @QueryParam("from") String from,
                                                       @ApiParam("Format 2018-04-09T10:15:29 or 2018-04-09")
                                                       @NotNull @QueryParam("to") String to) {
        try {
            TenantContext tenantContext = tenantContextFactory.from(securityContext.getUserPrincipal());
            try {
                LocalDateTime dateFrom = LocalDateTime.parse(from, LocalDateTimeConverters.OPTIONAL_TIME_FORMATTER);
                LocalDateTime dateTo = LocalDateTime.parse(to, LocalDateTimeConverters.OPTIONAL_TIME_FORMATTER);
                if (dateFrom.isAfter(dateTo)) {
                    throw new WebApplicationException("Start date should be before or equal to end date", Response.Status.BAD_REQUEST);
                }
                return bookingNoticeService.findByDate(tenantContext, dateFrom, dateTo);
            } catch (DateTimeParseException e) {
                throw new WebApplicationException("Invalid date format. Example format: 2018-04-09T10:15:29 or 2018-04-09", Response.Status.BAD_REQUEST);
            }
        } catch (NetworkParticipantNotFoundException e) {
            throw new WebApplicationException(e.getMessage(), Response.Status.BAD_REQUEST);
        }
    }
}
