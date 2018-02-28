package com.inttra.mercury.packagetype.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.packagetype.model.PackageType;
import com.inttra.mercury.packagetype.persistence.PackageTypeDao;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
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
    public List<PackageType> getAllPackageTypes() {
        return packageTypeDao.getAllPackageTypes();
    }
}
