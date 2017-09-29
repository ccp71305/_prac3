package com.inttra.mercury.oceanschedules.resources;

import io.paradoxical.dropwizard.swagger.DefaultSwaggerResourcesLocator;
import io.swagger.jaxrs.config.BeanConfig;
import io.swagger.models.Swagger;
import javax.ws.rs.Path;

/**
 * This class overrides the default location of the swagger2 api
 *
 */
@Path("/oceanschedules/apidocs")
public class Swagger2ResourceLocator extends DefaultSwaggerResourcesLocator {

    public Swagger2ResourceLocator(BeanConfig bc, Swagger swgr) {
        super(bc, swgr);
    }

}
