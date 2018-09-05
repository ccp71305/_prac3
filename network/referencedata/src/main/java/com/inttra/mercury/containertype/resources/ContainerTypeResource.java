package com.inttra.mercury.containertype.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.containertype.model.ContainerType;
import com.inttra.mercury.containertype.persistence.ContainerTypeDao;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/containertype")
@Slf4j
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class ContainerTypeResource {

    private ContainerTypeDao containerTypeDao;

    @Inject
    private ContainerTypeResource(ContainerTypeDao containerTypeDao) {
        this.containerTypeDao = containerTypeDao;
    }

    @GET
    @Timed
    @Path("/all")
    @Deprecated
    public List<com.inttra.mercury.containertype.ContainerType> getContainerTypes() {
        //TODO: refactor to use the DB container types based on Analysis and reconcillation with CFAST data set
        return com.inttra.mercury.containertype.ContainerType.ALL;
    }

    @GET
    @Timed
    public List<ContainerType> getContainerTypes(@QueryParam("typeCode") String typeCode,
                                                 @QueryParam("groupCode") String groupCode,
                                                 @QueryParam("typeCategory") String typeCategory,
                                                 @QueryParam("description") String description,
                                                 @QueryParam("displayFlag") boolean displayFlag) {
        return containerTypeDao.getContainerTypes(typeCode, groupCode, typeCategory, description, displayFlag);
    }
}
