package com.inttra.mercury.booking.resources;

import javax.inject.Inject;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.NotFoundException;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;

import org.hibernate.validator.constraints.NotEmpty;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.booking.model.BookingAction;
import com.inttra.mercury.booking.model.Input;
import com.inttra.mercury.booking.service.BookingService;

@Path("/")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class BookingResource {

	private BookingService bookingService;
	
	@Inject
	public BookingResource(BookingService bookingService) {
		this.bookingService = bookingService;
	}
	
	@Timed
	@GET
	@Path("/{bookingId}")
	public Response getBooking(@Context SecurityContext sc, @NotNull @NotEmpty @PathParam("bookingId") String bookingId) throws Exception {
		BookingView bv = bookingService.getBooking(sc.getUserPrincipal(), bookingId);
		if (bv != null) {
			return Response.ok(bv).build();
		}
		else {
			throw new NotFoundException();
		}
	}
	
	@Timed
	@POST
	@Path("/")
	public Response handle(@Context SecurityContext sc, @Valid Input i) throws Exception {
		return Response.ok(bookingService.handle(sc.getUserPrincipal(), i)).build();
	}	
	
	@Timed
	@POST
	@Path("/request")
	public Response request(@Context SecurityContext sc, Input i) throws Exception {
		i.setAction(BookingAction.REQUEST);
		return Response.ok(bookingService.handle(sc.getUserPrincipal(), i)).build();
	}
	

	@Timed
	@POST
	@Path("/{bookingId}/confirm")
	public Response confirm(@Context SecurityContext sc, @NotNull @NotEmpty @PathParam("bookingId") String bookingId, Input input) throws Exception {
		input.setAction(BookingAction.CONFIRM);
		input.setBookingId(bookingId);
		return Response.ok(bookingService.handle(sc.getUserPrincipal(), input)).build();
	}
	
	@Timed
	@POST
	@Path("/{bookingId}/amend")
	public Response amend(@Context SecurityContext sc, @NotNull @NotEmpty @PathParam("bookingId") String bookingId, Input input) throws Exception {
		input.setAction(BookingAction.AMEND);
		input.setBookingId(bookingId);
		return Response.ok(bookingService.handle(sc.getUserPrincipal(), input)).build();
	}
	
	@Timed
	@POST
	@Path("/{bookingId}/cancel")
	public Response cancel(@Context SecurityContext sc, @NotNull @NotEmpty @PathParam("bookingId") String bookingId, Input input) throws Exception {
		input.setAction(BookingAction.CANCEL);
		input.setBookingId(bookingId);
		return Response.ok(bookingService.handle(sc.getUserPrincipal(), input)).build();
	}
	
	@Timed
	@POST
	@Path("/{bookingId}/decline")
	public Response decline(@Context SecurityContext sc, @NotNull @NotEmpty @PathParam("bookingId") String bookingId, Input input) throws Exception {
		input.setAction(BookingAction.DECLINE);
		input.setBookingId(bookingId);
		return Response.ok(bookingService.handle(sc.getUserPrincipal(), input)).build();
	}

	@Timed
	@POST
	@Path("/{bookingId}/replace")
	public Response replace(@Context SecurityContext sc, @NotNull @NotEmpty @PathParam("bookingId") String bookingId, Input input) throws Exception {
		input.setAction(BookingAction.REPLACE);
		input.setBookingId(bookingId);
		return Response.ok(bookingService.handle(sc.getUserPrincipal(), input)).build();
	}

	@Timed
	@POST
	@Path("/{bookingId}/acknowledge")
	public Response acknowledge(@Context SecurityContext sc, @NotNull @NotEmpty @PathParam("bookingId") String bookingId, Input input) throws Exception {
		input.setAction(BookingAction.ACKNOWLEDGE);
		input.setBookingId(bookingId);
		return Response.ok(bookingService.handle(sc.getUserPrincipal(), input)).build();
	}

}
