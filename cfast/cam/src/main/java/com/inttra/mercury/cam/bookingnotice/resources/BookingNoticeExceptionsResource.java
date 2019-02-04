package com.inttra.mercury.cam.bookingnotice.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.cam.bookingnotice.persistence.PaginatedResult;
import com.inttra.mercury.cam.bookingnotice.service.exception.BookingNoticeExceptionEntry;
import com.inttra.mercury.cam.bookingnotice.service.exception.BookingNoticeExceptionsService;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.core.tenant.TenantContextFactory;
import io.dropwizard.jersey.jsr310.LocalDateParam;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.DefaultValue;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import java.util.List;
import java.util.Optional;

@Path("/booking-notices/exceptions")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Slf4j
@Api(value = "Booking Notice Exceptions API")
public class BookingNoticeExceptionsResource {
    private final BookingNoticeExceptionsService bookingNoticeExceptionsService;
    private final TenantContextFactory tenantContextFactory;

    @Inject
    public BookingNoticeExceptionsResource(
            BookingNoticeExceptionsService bookingNoticeExceptionsService,
            TenantContextFactory tenantContextFactory) {
        this.bookingNoticeExceptionsService = bookingNoticeExceptionsService;
        this.tenantContextFactory = tenantContextFactory;
    }

    @GET
    @Timed
    public PaginatedResult<List<BookingNoticeExceptionEntry>> bookingNoticeExceptions(
            @NotNull @Context SecurityContext securityContext,
            @QueryParam("from") LocalDateParam from,
            @QueryParam("to") LocalDateParam to,
            @QueryParam("size") @DefaultValue("30") @Min(1) @Max(100) Integer pageSize,
            @QueryParam("cursor") String pageCursor) {
        try {
            TenantContext tenantContext = tenantContextFactory.from(securityContext.getUserPrincipal());
            if (from.get().isAfter(to.get())) {
                throw new WebApplicationException("'from' cannot be after 'to'");
            }
            return bookingNoticeExceptionsService.bookingNoticeExceptions(
                    tenantContext, from.get(), to.get(),
                    Optional.ofNullable(pageSize), Optional.ofNullable(pageCursor));
        } catch (Exception ex) {
            log.error("bookingNoticeExceptions", ex);
            throw new WebApplicationException(ex, Response.Status.INTERNAL_SERVER_ERROR);
        }
    }
}
