package com.inttra.mercury.xlog.resources;

import com.google.inject.Inject;
import com.inttra.mercury.xlog.model.XlogDetail;
import com.inttra.mercury.xlog.service.XlogService;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.GET;
import javax.ws.rs.POST;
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
