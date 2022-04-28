package com.inttra.mercury.module.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.module.model.ModuleContext;
import com.inttra.mercury.module.service.ModuleService;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import lombok.extern.slf4j.Slf4j;

import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;

@Singleton
@Path("/module")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class ModuleResource {

    private ModuleService moduleService;

    @Inject
    public ModuleResource(ModuleService moduleService) {
        this.moduleService = moduleService;
    }

    @GET
    @Timed
    @Path("/context")
    public ModuleContext getModuleContext(@NotNull @QueryParam("moduleType") ModuleType moduleType) {
        return moduleService.getModuleContext(moduleType);
    }
}
