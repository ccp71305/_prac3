package com.inttra.mercury.booking.resources;

import java.util.Optional;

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
		Optional<BookingView> bv = bookingService.getBooking(sc.getUserPrincipal(), bookingId);
		if (bv.isPresent()) {
			return Response.ok(bv.get()).build();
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
	public Response confirm(@Context SecurityContext sc, @NotNull @NotEmpty @PathParam("bookingId") String bookingId, Input i) throws Exception {
		i.setAction(BookingAction.CONFIRM);
		i.setBookingId(Optional.of(bookingId));
		return Response.ok(bookingService.handle(sc.getUserPrincipal(), i)).build();
	}
	
	@Timed
	@POST
	@Path("/{bookingId}/amend")
	public Response amend(@Context SecurityContext sc, @NotNull @NotEmpty @PathParam("bookingId") String bookingId, Input i) throws Exception {
		i.setAction(BookingAction.AMEND);
		i.setBookingId(Optional.of(bookingId));
		return Response.ok(bookingService.handle(sc.getUserPrincipal(), i)).build();
	}
	
	@Timed
	@POST
	@Path("/{bookingId}/cancel")
	public Response cancel(@Context SecurityContext sc, @NotNull @NotEmpty @PathParam("bookingId") String bookingId, Input i) throws Exception {
		i.setAction(BookingAction.CANCEL);
		i.setBookingId(Optional.of(bookingId));
		return Response.ok(bookingService.handle(sc.getUserPrincipal(), i)).build();
	}
	
	@Timed
	@POST
	@Path("/{bookingId}/decline")
	public Response decline(@Context SecurityContext sc, @NotNull @NotEmpty @PathParam("bookingId") String bookingId, Input i) throws Exception {
		i.setAction(BookingAction.DECLINE);
		i.setBookingId(Optional.of(bookingId));
		return Response.ok(bookingService.handle(sc.getUserPrincipal(), i)).build();
	}

	@Timed
	@POST
	@Path("/{bookingId}/replace")
	public Response replace(@Context SecurityContext sc, @NotNull @NotEmpty @PathParam("bookingId") String bookingId, Input i) throws Exception {
		i.setAction(BookingAction.REPLACE);
		i.setBookingId(Optional.of(bookingId));
		return Response.ok(bookingService.handle(sc.getUserPrincipal(), i)).build();
	}

	@Timed
	@POST
	@Path("/{bookingId}/acknowledge")
	public Response acknowledge(@Context SecurityContext sc, @NotNull @NotEmpty @PathParam("bookingId") String bookingId, Input i) throws Exception {
		i.setAction(BookingAction.ACKNOWLEDGE);
		i.setBookingId(Optional.of(bookingId));
		return Response.ok(bookingService.handle(sc.getUserPrincipal(), i)).build();
	}

}
