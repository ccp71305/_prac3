package com.inttra.mercury.message.resources;


import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.message.model.Format;
import com.inttra.mercury.message.persistence.FormatDao;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.io.IOException;

/**
 * Web Resource that provides CRUD operations on Message Formats IFTMBF, IFTMBC, XMLBR, etc.
 */
@Singleton
@Path("/network/message/format")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class FormatResource {

    private final FormatDao formatDao;

    @Inject
    public FormatResource(FormatDao formatDao) {
        this.formatDao = formatDao;
    }

    @GET
    @Path("/{id}")
    public Format getFormatById(@PathParam("id") String id) {
        try {
            Format format = formatDao.getFormatById(Integer.parseInt(id));
            if (format == null) {
                throw new WebApplicationException(Response.Status.NOT_FOUND);
            }
            return format;
        } catch (NumberFormatException e) {
            throw new WebApplicationException(Response.Status.NOT_FOUND);
        }
    }
}
