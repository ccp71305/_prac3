package com.inttra.mercury.packagetype.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.model.Status;
import com.inttra.mercury.packagetype.model.PackageType;
import com.inttra.mercury.packagetype.persistence.PackageTypeDao;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/packagetype")
@Slf4j
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class PackageTypeResource {

    private PackageTypeDao packageTypeDao;

    @Inject
    private PackageTypeResource(PackageTypeDao PackageTypeDao) {
        this.packageTypeDao = PackageTypeDao;
    }

    @GET
    @Timed
    public List<PackageType> getPackageTypes(@QueryParam("standardName") String standardName,
                                             @QueryParam("shortName") String shortName,
                                             @QueryParam("edifactCode") String edifactCode,
                                             @QueryParam("x12Code") String x12Code,
                                             @QueryParam("xmlCode") String xmlCode,
                                             @QueryParam("statusCode") Status statusCode) {

        return packageTypeDao.getPackageTypes(standardName, shortName, edifactCode, x12Code, xmlCode, statusCode);
    }
}
