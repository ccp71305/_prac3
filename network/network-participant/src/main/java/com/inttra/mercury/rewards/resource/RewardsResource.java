package com.inttra.mercury.rewards.resource;

import com.google.inject.Inject;
import com.inttra.mercury.rewards.persistence.model.Reward;
import com.inttra.mercury.rewards.service.RewardsService;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Singleton;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;

@Singleton
@Path("/rewards")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class RewardsResource {
    private RewardsService rewardsService;

    @Inject
    public RewardsResource(RewardsService rewardsService) {
        this.rewardsService = rewardsService;
    }

    @GET
    @Path("/{inttraCompanyId}")
    public Reward getRewardsForCompany(@PathParam("inttraCompanyId") String inttraCompanyId) {
        return rewardsService.getRewardsForCompany(inttraCompanyId);
    }
}
