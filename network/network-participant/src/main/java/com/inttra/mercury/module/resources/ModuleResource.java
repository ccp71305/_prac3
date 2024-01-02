package com.inttra.mercury.module.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.module.model.ModuleContext;
import com.inttra.mercury.module.service.ModuleService;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import lombok.extern.slf4j.Slf4j;

import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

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
