package com.inttra.mercury.booking.resources;

import javax.inject.Inject;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.booking.dao.BookingDetailDao;

@Path("/")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class BookingResource {

	private BookingDetailDao bdd;
	
	@Inject
	public BookingResource(BookingDetailDao bdd) {
		this.bdd = bdd;
	}
	
	@Timed
	@GET
	@Path("/hello")
	public Response hello(@Context SecurityContext sc) throws Exception {
		return Response.ok().build();
	}

}
