package com.inttra.inttra.xlog.resources;

import com.google.inject.Inject;
import com.inttra.inttra.xlog.model.Xlog;
import com.inttra.inttra.xlog.service.XlogService;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import java.math.BigDecimal;

@Path("/xlog")
@Produces(MediaType.APPLICATION_JSON)
@Slf4j
public class XlogServiceResource {

    private XlogService xlogService;

    @Inject
    public XlogServiceResource(XlogService xlogService) {
        this.xlogService = xlogService;
    }


    @GET
    @Path("/{xlogid}")
    public Xlog getXlog(@PathParam("xlogid")BigDecimal xlogId) {
        return xlogService.getXlog(xlogId);
    }
}
