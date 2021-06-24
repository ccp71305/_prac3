package com.inttra.mercury.rewards.resource;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.rewards.persistence.model.EnrolledEmailAddress;
import com.inttra.mercury.rewards.persistence.model.GTATrainingEnrollment;
import com.inttra.mercury.rewards.persistence.model.Reward;
import com.inttra.mercury.rewards.persistence.model.RewardEnrollment;
import com.inttra.mercury.rewards.service.RewardsService;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.security.RolesAllowed;
import javax.inject.Singleton;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import java.util.HashSet;
import java.util.Set;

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

    @GET
    @Path("/gtaenrollment/{inttraCompanyId}")
    public RewardEnrollment getGTAEnrollmentForCompany(@PathParam("inttraCompanyId") String inttraCompanyId) {
        Reward reward = rewardsService.getRewardsForCompany(inttraCompanyId);
        if(reward == null){
            throw new WebApplicationException("No Rewards found for given Company", Response.Status.NOT_FOUND);
        }
        return rewardsService.getGTAEnrollmentForCompany(reward);
    }

    @PUT
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN"})
    @Path("/gtaenrollment/{inttraCompanyId}/{emailAddress}")
    public RewardEnrollment addGTAEnrollmentForCompany(@Context SecurityContext context, @PathParam("inttraCompanyId") String inttraCompanyId, @PathParam("emailAddress") String emailAddress) {
        Reward reward = rewardsService.getRewardsForCompany(inttraCompanyId);
        if(reward == null){
            throw new WebApplicationException("No Rewards found for given Company", Response.Status.NOT_FOUND);
        }
        InttraPrincipal loggedInUser = (InttraPrincipal) context.getUserPrincipal();
        return rewardsService.addGTAEnrollmentForCompany(reward,emailAddress,loggedInUser.calcFullName());
    }

    @POST
    @RolesAllowed({"NETWORK_ADMIN"})
    @Path("/gtaenrollment/{inttraCompanyId}")
    public RewardEnrollment updateGTAEnrollmentForCompany(@Context SecurityContext context, @PathParam("inttraCompanyId") String inttraCompanyId,RewardEnrollment rewardEnrollment) {
        Reward reward = rewardsService.getRewardsForCompany(inttraCompanyId);
        if(reward == null){
            throw new WebApplicationException("No Rewards found for given Company", Response.Status.NOT_FOUND);
        }
        InttraPrincipal loggedInUser = (InttraPrincipal) context.getUserPrincipal();
        return rewardsService.updateGTAEnrollmentForCompany(reward,rewardEnrollment,loggedInUser.calcFullName());
    }
}
