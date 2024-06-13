package com.inttra.mercury.networkparticipant.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.networkparticipant.model.Address;
import com.inttra.mercury.networkparticipant.model.Contact;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantIdentifierType;
import com.inttra.mercury.networkparticipant.model.company.CompanyCreationRequest;
import com.inttra.mercury.networkparticipant.service.CompanyService;
import jakarta.validation.constraints.Positive;
import jakarta.ws.rs.DELETE;
import lombok.extern.slf4j.Slf4j;

import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;

import java.util.Map;

import static com.inttra.mercury.user.utils.Constants.COMPANY_USER_ADMIN_ROLE;
import static com.inttra.mercury.util.CommonConstants.NETWORK_ADMIN_ROLE;

@Singleton
@Path("/company")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class CompanyResource {

    private final CompanyService companyService;

    @Inject
    public CompanyResource(CompanyService companyService) {
        this.companyService = companyService;
    }

    @GET
    @Path("/generateinttracompanyId")
    @RolesAllowed({"NETWORK_ADMIN", "REGISTRATION_ADMIN"})
    public Long generateInttraCompanyId() {
        return companyService.getNextInttraCompanyId();
    }

    @POST
    @Path("/create")
    @Timed
    @RolesAllowed({"NETWORK_ADMIN", "REGISTRATION_ADMIN"})
    public void createCompany(@Context SecurityContext securityContext, @Valid @NotNull CompanyCreationRequest companyCreationRequest) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        companyService.createCompany(inttraPrincipal, companyCreationRequest);
    }

    @POST
    @Path("/nameandaddress")
    @Timed
    @RolesAllowed({NETWORK_ADMIN_ROLE, COMPANY_USER_ADMIN_ROLE})
    public NetworkParticipant updateNameAndAddress(@Context SecurityContext securityContext, @Valid @NotNull NetworkParticipant networkParticipantToUpdate,
                                    @DefaultValue("false") @QueryParam("ofacOverride") boolean ofacOverride) throws IllegalAccessException {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        return companyService.updateCompanyNameAndAddress(inttraPrincipal, networkParticipantToUpdate, ofacOverride);
    }

    @POST
    @Path("/notify/nameandaddress")
    @Timed
    @RolesAllowed({NETWORK_ADMIN_ROLE})
    public Map<String, Boolean> notifyNameAndAddressChange(@Context SecurityContext securityContext, @Positive(message = "NetworkParticipantId has to be greater than 0") @QueryParam("networkParticipantId") int networkParticipantId) throws IllegalAccessException {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        return companyService.notifyCompanyNameAndAddressChange(inttraPrincipal, networkParticipantId);
    }

    @POST
    @Timed
    @Path("/{networkparticipantid}/{status}")
    @RolesAllowed({"NETWORK_ADMIN"})
    public NetworkParticipant updateCompanyStatus(@Context SecurityContext securityContext, @PathParam("networkparticipantid") Integer networkParticipantId,
                                                  @PathParam("status") String status) {
        try {
            InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
            return companyService.updateCompanyStatus(networkParticipantId, inttraPrincipal, status);
        } catch (Exception ex) {
            throw new WebApplicationException(String.format("Error while updating Company Status for NetworkParticipant Id : %s ," +
                    " Error: %s", networkParticipantId, ex.getMessage()), ex, Response.Status.BAD_REQUEST);
        }
    }

    @PUT
    @Timed
    @Path("/companyname")
    @RolesAllowed({NETWORK_ADMIN_ROLE, COMPANY_USER_ADMIN_ROLE})
    @Deprecated
    public NetworkParticipant updateCompanyName(@Context SecurityContext context,
                                                @Valid @NotNull NetworkParticipant networkParticipant,
                                                @DefaultValue("false") @QueryParam("ofacOverride") boolean ofacOverride) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) context.getUserPrincipal();
        return companyService.updateCompanyName(networkParticipant, inttraPrincipal,ofacOverride);
    }

    @PUT
    @Timed
    @Path("/companyaddress/{networkparticipantid}")
    @RolesAllowed({NETWORK_ADMIN_ROLE, COMPANY_USER_ADMIN_ROLE})
    @Deprecated
    public Address updateCompanyAddress(@Context SecurityContext context,
                                        @Valid @NotNull Address address,
                                        @NotNull @PathParam("networkparticipantid") Integer networkParticipantId,
                                        @DefaultValue("false") @QueryParam("ofacOverride") boolean ofacOverride)  {

        InttraPrincipal inttraPrincipal = (InttraPrincipal) context.getUserPrincipal();
        return companyService.updateCompanyAddress(address, networkParticipantId, inttraPrincipal,ofacOverride);
    }

    @PUT
    @Timed
    @Path("/{networkparticipantid}/companyidentifier")
    @RolesAllowed({NETWORK_ADMIN_ROLE, COMPANY_USER_ADMIN_ROLE})
    public Identifier<NetworkParticipantIdentifierType> upsertNetworkIdentifier(@Context SecurityContext context, @NotNull Identifier<NetworkParticipantIdentifierType> identifier, @PathParam("networkparticipantid") Integer networkParticipantId) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) context.getUserPrincipal();
        return companyService.createOrUpdateNetworkIdentifier(inttraPrincipal,networkParticipantId, identifier);
    }

    @GET
    @Path("/parent/{networkParticipantId}")
    public NetworkParticipant getParent(@Context SecurityContext context, @Positive(message = "NetworkParticipantId has to be greater than 0") @NotNull @PathParam("networkParticipantId") int networkParticipantId) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) context.getUserPrincipal();
        return companyService.getParent(inttraPrincipal, networkParticipantId);
    }

    @PUT
    @Path("/parent/{networkParticipantId}")
    @Timed
    @RolesAllowed({NETWORK_ADMIN_ROLE})
    public NetworkParticipant updateParent(@Context SecurityContext securityContext, @Positive(message = "NetworkParticipantId has to be greater than 0") @NotNull @PathParam("networkParticipantId") int networkParticipantId,
                                           @Positive(message = "ParentNetworkParticipantId has to be greater than 0") @NotNull @QueryParam("parentNetworkParticipantId") int parentNetworkParticipantId) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        return companyService.updateParent(inttraPrincipal, networkParticipantId, parentNetworkParticipantId);
    }

    @DELETE
    @Timed
    @Path("/parent/{networkParticipantId}")
    @RolesAllowed({NETWORK_ADMIN_ROLE})
    public void removeParent(@Context SecurityContext securityContext, @Positive(message = "NetworkParticipantId has to be greater than 0") @NotNull @PathParam("networkParticipantId") int networkParticipantId) throws IllegalAccessException {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        companyService.removeParent(inttraPrincipal, networkParticipantId);
    }


    @POST
    @Timed
    @Path("/contact/{networkParticipantId}")
    @RolesAllowed({NETWORK_ADMIN_ROLE,COMPANY_USER_ADMIN_ROLE})
    public Contact updateContact(@Context SecurityContext context, @NotNull @Valid Contact contactToUpdate, @NotNull @PathParam("networkParticipantId") int networkParticipantId){
        InttraPrincipal inttraPrincipal = (InttraPrincipal) context.getUserPrincipal();
            return companyService.updateCompanyContact(inttraPrincipal,contactToUpdate,networkParticipantId);
    }

}
