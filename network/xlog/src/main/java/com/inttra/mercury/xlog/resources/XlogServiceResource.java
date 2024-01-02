package com.inttra.mercury.xlog.resources;

import com.google.inject.Inject;
import com.inttra.mercury.xlog.model.XlogDetail;
import com.inttra.mercury.xlog.service.XlogService;
import lombok.extern.slf4j.Slf4j;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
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
    public XlogDetail getXlogDetail(@PathParam("xlogid")BigDecimal xlogId) {
        return xlogService.getXlogDetail(xlogId);
    }


    @POST
    @Path("/create")
    public XlogDetail createNewXlogDetail(XlogDetail xlogDetail) {
        BigDecimal xlogId = xlogService.createXLOG(xlogDetail);
        return xlogService.getXlogDetail(xlogId);
    }

    @POST
    @Path("/update")
    public XlogDetail updateXlogDetail(XlogDetail xlogDetail) {
        xlogService.updateXLOG(xlogDetail);
        return xlogService.getXlogDetail(xlogDetail.getXlog().getId());
    }
}
