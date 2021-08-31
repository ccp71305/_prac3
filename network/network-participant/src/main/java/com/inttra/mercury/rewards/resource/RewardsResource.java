package com.inttra.mercury.rewards.resource;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.rewards.persistence.model.EnrollmentDetail;
import com.inttra.mercury.rewards.persistence.model.GTAEnrollmentExport;
import com.inttra.mercury.rewards.persistence.model.GTAEnrollmentRequest;
import com.inttra.mercury.rewards.persistence.model.Reward;
import com.inttra.mercury.rewards.persistence.model.RewardEnrollment;
import com.inttra.mercury.rewards.persistence.model.UploadResponse;
import com.inttra.mercury.rewards.service.RewardsService;
import lombok.extern.slf4j.Slf4j;
import org.glassfish.jersey.media.multipart.FormDataContentDisposition;
import org.glassfish.jersey.media.multipart.FormDataParam;

import javax.annotation.security.RolesAllowed;
import javax.inject.Singleton;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.SecurityContext;
import java.io.InputStream;
import java.util.List;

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
    @Path("/enrollment/gta/{inttraCompanyId}")
    public RewardEnrollment getGTAEnrollmentForCompany(@PathParam("inttraCompanyId") String inttraCompanyId) {
        return rewardsService.getGTAEnrollmentForCompany(inttraCompanyId);
    }

    @PUT
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN"})
    @Path("/enrollment/gta")
    public RewardEnrollment addGTAEnrollmentForCompany(@Context SecurityContext context, @Valid @NotNull GTAEnrollmentRequest enrollmentRequest) {
        InttraPrincipal loggedInUser = (InttraPrincipal) context.getUserPrincipal();
        return rewardsService.addGTAEnrollmentForCompany(loggedInUser, enrollmentRequest);
    }

    @POST
    @RolesAllowed({"NETWORK_ADMIN"})
    @Path("/enrollment/gta/{inttraCompanyId}")
    public RewardEnrollment updateGTAEnrollmentForCompany(@Context SecurityContext context, @PathParam("inttraCompanyId") String inttraCompanyId,
                                                          @NotNull @Valid EnrollmentDetail enrollmentDetailToUpdate) {
        InttraPrincipal loggedInUser = (InttraPrincipal) context.getUserPrincipal();
        return rewardsService.updateGTAEnrollment(loggedInUser, inttraCompanyId, enrollmentDetailToUpdate);
    }

    @GET
    @RolesAllowed({"NETWORK_ADMIN"})
    @Path("/enrollment/gta/export/all")
    public List<GTAEnrollmentExport> exportGTAEnrollments() {
        return rewardsService.exportAllGTAEnrollment();
    }

    @POST
    @RolesAllowed({"NETWORK_ADMIN"})
    @Path("/upload")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    public UploadResponse uploadRewards(@Context SecurityContext context, @FormDataParam("rewards") FormDataContentDisposition contentDisposition,
                                        @FormDataParam("rewards") InputStream inputStream) {
        InttraPrincipal loggedInUser = (InttraPrincipal) context.getUserPrincipal();
        return rewardsService.loadRewards(loggedInUser,contentDisposition,inputStream);
    }
}
