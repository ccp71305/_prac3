package com.inttra.mercury.booking.resources;

import javax.inject.Inject;
import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.Response.Status;
import javax.ws.rs.core.SecurityContext;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.booking.model.BookingAction;
import com.inttra.mercury.booking.model.Input;
import com.inttra.mercury.booking.service.BookingService;

@Path("/")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class BookingResource {

	private BookingService bs;
	
	@Inject
	public BookingResource(BookingService bs) {
		this.bs = bs;
	}
	
	@Timed
	@POST
	@Path("/request")
	public Response request(@Context SecurityContext sc, Input i) throws Exception {
		return Response.serverError().status(Status.NOT_IMPLEMENTED).build();
	}
	

	@Timed
	@POST
	@Path("/confirm")
	public Response confirm(@Context SecurityContext sc) throws Exception {
		return Response.serverError().status(Status.NOT_IMPLEMENTED).build();
	}
	
	@Timed
	@POST
	@Path("/amend")
	public Response amend(@Context SecurityContext sc) throws Exception {
		return Response.serverError().status(Status.NOT_IMPLEMENTED).build();
	}
	
	@Timed
	@POST
	@Path("/cancel")
	public Response cancel(@Context SecurityContext sc) throws Exception {
		return Response.serverError().status(Status.NOT_IMPLEMENTED).build();
	}
	
	@Timed
	@POST
	@Path("/decline")
	public Response decline(@Context SecurityContext sc) throws Exception {
		return Response.serverError().status(Status.NOT_IMPLEMENTED).build();
	}

	@Timed
	@POST
	@Path("/replace")
	public Response replace(@Context SecurityContext sc) throws Exception {
		return Response.serverError().status(Status.NOT_IMPLEMENTED).build();
	}

	@Timed
	@POST
	@Path("/acknowledge")
	public Response acknowledge(@Context SecurityContext sc) throws Exception {
		return Response.serverError().status(Status.NOT_IMPLEMENTED).build();
	}

}
