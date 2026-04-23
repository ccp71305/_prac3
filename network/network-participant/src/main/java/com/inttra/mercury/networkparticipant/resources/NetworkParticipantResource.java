package com.inttra.mercury.networkparticipant.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.common.base.Strings;
import com.google.gson.Gson;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.model.ParticipantIdentifier;
import com.inttra.mercury.model.ParticipantIdentifierType;
import com.inttra.mercury.networkparticipant.model.Entitlement;
import com.inttra.mercury.networkparticipant.model.GLVParticipantModule;
import com.inttra.mercury.networkparticipant.model.IdentifierType;
import com.inttra.mercury.networkparticipant.model.MigratedStatus;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import com.inttra.mercury.networkparticipant.model.NetworkFunction;
import com.inttra.mercury.networkparticipant.model.NetworkFunctionCodeType;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantAttribute;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantSearchAttributes;
import com.inttra.mercury.networkparticipant.model.NetworkParticipants;
import com.inttra.mercury.networkparticipant.model.ParticipantHierarchy;
import com.inttra.mercury.networkparticipant.model.ParticipantModule;
import com.inttra.mercury.networkparticipant.model.NetworkFunctionIdentifierUpdate;
import com.inttra.mercury.networkparticipant.model.Reward;
import com.inttra.mercury.networkparticipant.model.SubModuleEntitlement;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import jakarta.ws.rs.core.StreamingOutput;
import lombok.extern.java.Log;
import org.apache.commons.lang3.StringUtils;

import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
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

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;


@Singleton
@Path("/reference/participants")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Log
public class NetworkParticipantResource {
    public static final String WILDCARD = "%";
    public static final String NETWORK_PARTICIPANT_NOT_FOUND_ERROR_MSG = "Network Participant Not Found";
    public static final String REWARD_NOT_FOUND_ERROR_MSG = "Reward Not Found";
    public static final String INVALID_MIGRATED_STATUS = "Migration Status Not Found";
    private final NetworkParticipantService networkParticipantService;
    private static final int NETWORK_PARTICIPANT_SEARCH_DEFAULT_BATCH_SIZE = 1000;

    private static final String APPLICATION_EXCEL = "application/vnd.ms-excel";
    private static final String COMPANY_DATA_FILE_NAME = "CompanyExport-";
    private static final String COMPANY_DATA_FILE_EXTENSION = ".xlsx";

    @Inject
    public NetworkParticipantResource(NetworkParticipantService networkParticipantService) {
        this.networkParticipantService = networkParticipantService;
    }

    @GET
    @Timed
    @Path("/{id}")
    public NetworkParticipant getNetworkParticipant(@PathParam("id") int id) {
        return networkParticipantService.getNetworkParticipantById(id)
                .orElseThrow(() -> new WebApplicationException(NETWORK_PARTICIPANT_NOT_FOUND_ERROR_MSG, Response.Status.NOT_FOUND));
    }

    @GET
    @Timed
    public List<NetworkParticipant> getNetworkParticipant(@QueryParam("globalId") String globalId,
                                                          @QueryParam("name") String name,
                                                          @QueryParam("inttraCompanyId") String inttraCompanyId,
                                                          @QueryParam("carrierId") String carrierId,
                                                          @QueryParam("scacCode") String scacCode,
                                                          @QueryParam("networkFunctionCode") String networkFunctionCode,
                                                          @QueryParam("globalParentId") Integer globalParentId,
                                                          @QueryParam("includeInactive") boolean includeInactive,
                                                          @QueryParam("matchExactName") Boolean matchExactName,
                                                          @QueryParam("city") String city,
                                                          @QueryParam("country") String country,
                                                          @QueryParam("batchSize") Integer batchSize,
                                                          @QueryParam("offSet") Integer offSet) {
        boolean emptyStringParams = Stream.of(globalId, name, inttraCompanyId, carrierId, scacCode, networkFunctionCode, city, country)
                .allMatch(Strings::isNullOrEmpty);
        if (emptyStringParams && globalParentId == null) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        } else {
            NetworkFunction nFunction = null;
            Integer inttraCompanyIdValue = null;
            try {
                if(!Strings.isNullOrEmpty(networkFunctionCode)) {
                    nFunction = NetworkFunction.builder()
                            .functionCode(NetworkFunctionCodeType.valueOf(networkFunctionCode))
                            .build();
                }

                if(!Strings.isNullOrEmpty(inttraCompanyId)) {
                    inttraCompanyIdValue = Integer.parseInt(inttraCompanyId);
                }

                if(!Strings.isNullOrEmpty(globalId)) {
                    // validate globalId
                    Integer.parseInt(globalId);
                }
            }
            catch (Exception ex) {
                throw new WebApplicationException("Invalid parameter", Response.Status.BAD_REQUEST);
            }

            NetworkParticipantSearchAttributes networkParticipantSearchAttributes = NetworkParticipantSearchAttributes.builder()
                    .globalId(globalId)
                    .name(name)
                    .inttraCompanyId(inttraCompanyIdValue)
                    .carrierId(carrierId)
                    .scacCode(scacCode)
                    .networkFunctions(nFunction != null ? Collections.singletonList(nFunction) : Collections.emptyList())
                    .globalParentId(globalParentId)
                    .includeInactive(includeInactive)
                    .matchExactName(matchExactName == null ? false : matchExactName.booleanValue())
                    .city(city)
                    .country(country)
                    .batchSize(batchSize)
                    .offSet(offSet)
                    .build();
            return networkParticipantService.searchNetworkParticipant(networkParticipantSearchAttributes);
        }
    }

    @GET
    @Timed
    @Path("/search")
    public NetworkParticipants searchNetworkParticipants(@Context SecurityContext context,
                                                     @QueryParam("globalId") String globalId,
                                                     @QueryParam("name") String name,
                                                     @QueryParam("inttraCompanyId") String inttraCompanyId,
                                                     @QueryParam("carrierId") String carrierId,
                                                     @QueryParam("scacCode") String scacCode,
                                                     @QueryParam("networkFunctionCode") String networkFunctionCode,
                                                     @QueryParam("globalParentId") Integer globalParentId,
                                                     @QueryParam("includeInactive") boolean includeInactive,
                                                     @QueryParam("matchExactName") Boolean matchExactName,
                                                     @QueryParam("city") String city,
                                                     @QueryParam("country") String country,
                                                     @QueryParam("batchSize") Integer batchSize,
                                                     @QueryParam("offSet") Integer offSet,
                                                     @QueryParam("sortField") String sortField,
                                                     @QueryParam("sortOrder") String sortOrder) {
        boolean emptyStringParams = Stream.of(globalId, name, inttraCompanyId, carrierId, scacCode, networkFunctionCode, city, country)
                .allMatch(Strings::isNullOrEmpty);
        if (emptyStringParams && globalParentId == null) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        } else {
            NetworkFunction nFunction = null;
            Integer inttraCompanyIdValue = null;
            StringBuilder invalidParams = new StringBuilder();
            try {
                if(!Strings.isNullOrEmpty(networkFunctionCode)) {
                    try{
                        nFunction = NetworkFunction.builder()
                                .functionCode(NetworkFunctionCodeType.valueOf(networkFunctionCode))
                                .build();
                    }
                    catch(IllegalArgumentException ex) {
                        invalidParams.append("Function Code");
                    }
                }

                if(!Strings.isNullOrEmpty(inttraCompanyId)) {
                    try{
                        inttraCompanyIdValue = Integer.parseInt(inttraCompanyId);
                    }
                    catch(NumberFormatException ex) {
                        invalidParams.append("Company ID");
                    }
                }

                if(!Strings.isNullOrEmpty(globalId)) {
                    // validate globalId
                    try{
                        Integer.parseInt(globalId);
                    }
                    catch(NumberFormatException ex) {
                        invalidParams.append("Global ID");
                    }
                }

                batchSize = (batchSize == null || batchSize > NETWORK_PARTICIPANT_SEARCH_DEFAULT_BATCH_SIZE) ?
                        NETWORK_PARTICIPANT_SEARCH_DEFAULT_BATCH_SIZE : batchSize;
            }
            catch (Exception ex) {
                throw new WebApplicationException("Invalid parameter", Response.Status.BAD_REQUEST);
            }
            if(!invalidParams.isEmpty()) {
                throw new WebApplicationException("Invalid " + invalidParams.toString(), Response.Status.BAD_REQUEST);
            }

            NetworkParticipantSearchAttributes networkParticipantSearchAttributes = NetworkParticipantSearchAttributes.builder()
                    .globalId(globalId)
                    .name(name)
                    .inttraCompanyId(inttraCompanyIdValue)
                    .carrierId(carrierId)
                    .scacCode(scacCode)
                    .networkFunctions(nFunction != null ? Collections.singletonList(nFunction) : Collections.emptyList())
                    .globalParentId(globalParentId)
                    .includeInactive(includeInactive)
                    .matchExactName(matchExactName == null ? false : matchExactName.booleanValue())
                    .city(city)
                    .country(country)
                    .batchSize(batchSize)
                    .offSet(offSet)
                    .sortFieldNames(!Strings.isNullOrEmpty(sortField) ? Collections.singletonList(sortField) : null)
                    .sortOrder(sortOrder)
                    .build();
            return networkParticipantService.searchNetworkParticipants((InttraPrincipal) context.getUserPrincipal(), networkParticipantSearchAttributes);
        }
    }

    @POST
    @Timed
    public NetworkParticipant addNetworkParticipant(@Context SecurityContext context, NetworkParticipant networkParticipant) {
        if ( (networkParticipant.isRegistered()) && (!(context.isUserInRole("NETWORK_ADMIN"))) ) {
            throw new WebApplicationException(Response.Status.FORBIDDEN);
        }

        InttraPrincipal inttraPrincipal = (InttraPrincipal) context.getUserPrincipal();
        networkParticipant.setCreatedBy(inttraPrincipal.getId());
        networkParticipant.setCreatedDateUtc(new Date());
        networkParticipant.setLastModifiedDateUtc(new Date());
        networkParticipant.setLastModifiedBy(inttraPrincipal.getId());

        return networkParticipantService.addNetworkParticipant(networkParticipant);
    }

    @PUT
    @Timed
    @Path("/{id}")
    public NetworkParticipant updateNetworkParticipant(@Context SecurityContext context, NetworkParticipant networkParticipant, @PathParam("id") int id) {
        if (id == networkParticipant.getId()) {
            if ( (networkParticipant.isRegistered()) && (!(context.isUserInRole("NETWORK_ADMIN"))) ) {
                throw new WebApplicationException(Response.Status.FORBIDDEN);
            }

            InttraPrincipal inttraPrincipal = (InttraPrincipal) context.getUserPrincipal();
            networkParticipant.setLastModifiedDateUtc(new Date());
            networkParticipant.setLastModifiedBy(inttraPrincipal.getId());

            return networkParticipantService.upsertNetworkParticipant(networkParticipant);
        } else {
            throw new WebApplicationException(Response.Status.NOT_FOUND);
        }
    }

    @DELETE
    @Timed
    @Path("/{id}")
    @RolesAllowed({"NETWORK_ADMIN"})
    public void deleteNetworkParticipant(@PathParam("id") int id) {
        networkParticipantService.deleteNetworkParticipant(id);
    }

    /**
     * Returns branches of the same tree where the logged-in participant is
     *
     * @param securityContext
     * @param name            - filtering by name, put % for wildcard
     * @return list of matching participants
     */
    @GET
    @Timed
    @Path("/branches")
    public List<NetworkParticipant> getParticipantsTree(@Context SecurityContext securityContext,
                                                        @QueryParam("name") String name,
                                                        @QueryParam("inttraCompanyId") Integer companyId) {
        final Integer inttraCompanyId;

        if (companyId != null && !companyId.equals(0)) {
            inttraCompanyId = companyId;
        } else {
            final User user = (User) securityContext.getUserPrincipal();
            inttraCompanyId = Optional.ofNullable(user)
                    .map(User::getCompanyId)
                    .orElseThrow(() -> new WebApplicationException(Response.Status.NOT_FOUND));
        }

        Optional<NetworkParticipant> participantOptional = networkParticipantService.findNetworkParticipant(inttraCompanyId);
        final NetworkParticipant networkParticipant = participantOptional.orElseThrow(() -> new WebApplicationException(Response.Status.NOT_FOUND));
        final int globalParentId = NetworkParticipantService.getGlobalParentId(networkParticipant);
        String namePattern = null;
        if (StringUtils.isNotBlank(name)) {
            namePattern = name + WILDCARD;
        }
        NetworkParticipantSearchAttributes networkParticipantSearchAttributes = NetworkParticipantSearchAttributes.builder()
                .name(namePattern)
                .globalParentId(globalParentId)
                .matchExactName(false)
                .includeInactive(false)
                .build();
        return networkParticipantService.searchNetworkParticipant(networkParticipantSearchAttributes);
    }

    /**
     * Returns All companies related to the the logged-in participant
     *
     * @param securityContext
     * @return list of matching participants
     */
    @GET
    @Timed
    @Path("/all")
    public List<NetworkParticipant> getAllRelatedParticipants(@Context SecurityContext securityContext,
                                                              @QueryParam("inttraCompanyId") Integer companyId) {
        final User user = (User) securityContext.getUserPrincipal();
        final Integer inttraCompanyId;

        if (companyId != null && !companyId.equals(0) && user.getCompanyId().equals(1000)) {
            inttraCompanyId = companyId;
        } else {
            inttraCompanyId = Optional.ofNullable(user)
                    .map(User::getCompanyId)
                    .orElseThrow(() -> new WebApplicationException(Response.Status.NOT_FOUND));
        }

        Optional<NetworkParticipant> participantOptional = networkParticipantService.findNetworkParticipant(inttraCompanyId);
        final NetworkParticipant networkParticipant = participantOptional.orElseThrow(() -> new WebApplicationException(Response.Status.NOT_FOUND));
        final int globalParentId = NetworkParticipantService.getGlobalParentId(networkParticipant);

        List<NetworkParticipant> allRelatedParticipants = networkParticipantService.searchNetworkParticipant(NetworkParticipantSearchAttributes.builder()
                .globalParentId(globalParentId)
                .matchExactName(false)
                .includeInactive(false)
                .build());

        if (globalParentId != 0) {
            Optional<NetworkParticipant> globalParent = networkParticipantService.getNetworkParticipantById(globalParentId);
            if (globalParent.isPresent()) {
                allRelatedParticipants.add(globalParent.get());
            }
        }

        return allRelatedParticipants;
    }

    @GET
    @Timed
    @Path("/entitlements")
    public List<Entitlement> getEntitlements(@QueryParam("networkParticipantId") int networkParticipantId) {
        if (networkParticipantId == 0) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }
        return networkParticipantService.getEntitlements(networkParticipantId);
    }

    @GET
    @Timed
    @Path("/entitlements/all")
    @RolesAllowed({"NETWORK_ADMIN"})
    public List<Entitlement> getAllAvailableEntitlements() {
        return networkParticipantService.getAllAvailableEntitlements();
    }

    @GET
    @Timed
    @Path("/entitlementsbyidentifier")
    public List<Entitlement> getEntitlementsByIdentifier(@NotNull @QueryParam("identifierType") IdentifierType identifierType, @QueryParam("identifiervalue") String identifierValue) {
        IdentifierType.validateIdentifierValue(identifierType, identifierValue);
        switch (identifierType) {
            case NetworkParticipantId:
                return networkParticipantService.getEntitlementsByNetworkParticipantId(Integer.valueOf(identifierValue));
            case InttraCompanyId:
                return networkParticipantService.getEntitlements(identifierValue);
            case GlobalId:
                return networkParticipantService.getEntitlementsByGlobalId(Integer.valueOf(identifierValue));
            case EdiId:
                return networkParticipantService.getEntitlementsByEdiId(identifierValue);
            case FtpId:
                return networkParticipantService.getEntitlementsByFtpId(identifierValue);
            default:
                throw new IllegalArgumentException("Invalid Identifier Type");
        }
    }

    @POST
    @Timed
    @Path("/entitlements")
    @RolesAllowed({"NETWORK_ADMIN"})
    public void addEntitlement(@NotNull @Valid Entitlement entitlement) {
        getNetworkParticipant(entitlement.getNetworkParticipantId());
        networkParticipantService.addEntitlement(entitlement);
    }

    @POST
    @Timed
    @Path("/{module}/submoduleentitlement")
    @RolesAllowed({"NETWORK_ADMIN"})
    public SubModuleEntitlement addSubModuleEntitlement(@Context SecurityContext securityContext,
                                        @NotNull @Valid @PathParam("module") ModuleType moduleType,
                                        @NotNull @Valid SubModuleEntitlement subModuleEntitlement) {
        final InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        return networkParticipantService.addSubModuleEntitlement(inttraPrincipal, moduleType, subModuleEntitlement);
    }

    @GET
    @Timed
    @Path("/{module}/submoduleentitlement")
    public List<SubModuleEntitlement> getSubModuleEntitlement(@NotNull @Valid @PathParam("module") ModuleType moduleType,
                                                              @QueryParam("networkParticipantId") int networkParticipantId,
                                                              @QueryParam("inttraCompanyId") String inttraCompanyId,
                                                              @QueryParam("fromParent") boolean fromParent) {
        ParticipantIdentifier participantIdentifier = null;
        if(networkParticipantId > 0) {
            participantIdentifier = ParticipantIdentifier.builder()
                    .networkParticipantId(networkParticipantId)
                    .type(ParticipantIdentifierType.NetworkParticipantId)
                    .build();
        }
        else if(!Strings.isNullOrEmpty(inttraCompanyId)) {
            participantIdentifier = ParticipantIdentifier.builder()
                    .inttraCompanyId(inttraCompanyId)
                    .type(ParticipantIdentifierType.INTTRACompanyId)
                    .build();
        }
        else {
            throw new IllegalArgumentException("Invalid NetworkParticipant Identifier. Either NetworkParticipantID or InttraCompanyId must be provided");
        }

        return networkParticipantService.getSubModuleEntitlements(moduleType, participantIdentifier, fromParent);
    }

    @GET
    @Timed
    @Path("/{module}/submoduleentitlement/{subModuleEntitlementId}")
    @RolesAllowed({"NETWORK_ADMIN"})
    public SubModuleEntitlement getSubModuleEntitlementById(@Context SecurityContext securityContext,
                                                              @NotNull @Valid @PathParam("module") ModuleType moduleType,
                                                              @Positive @Valid @PathParam("subModuleEntitlementId") int subModuleEntitlementId) {
        final InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        return networkParticipantService.getSubModuleEntitlementById(subModuleEntitlementId)
                .orElseThrow(() -> new NotFoundException("No SubModule Entitlement was found"));
    }

    @DELETE
    @Timed
    @Path("/{module}/submoduleentitlement/{subModuleEntitlementId}")
    @RolesAllowed({"NETWORK_ADMIN"})
    public void deleteSubModuleEntitlement(@Context SecurityContext securityContext,
                                           @NotNull @Valid @PathParam("module") ModuleType moduleType,
                                           @Positive @Valid @PathParam("subModuleEntitlementId") int subModuleEntitlementId) {
        final InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        networkParticipantService.deleteSubModuleEntitlement(inttraPrincipal, moduleType, subModuleEntitlementId);
    }

    @POST
    @Timed
    @Path("/{id}/module/migrate")
    @RolesAllowed({"NETWORK_ADMIN"})
    public NetworkParticipant migrateModule(@PathParam("id") int id, ParticipantModule module) {
        networkParticipantService.getNetworkParticipantById(id)
                .orElseThrow(() -> new WebApplicationException(NETWORK_PARTICIPANT_NOT_FOUND_ERROR_MSG, Response.Status.NOT_FOUND));

        try {
            ModuleType.valueOf(module.getModule());
            if (Arrays.stream(MigratedStatus.values()).noneMatch( m -> m.migrationValue == module.getMigrated())) {
                throw new WebApplicationException(INVALID_MIGRATED_STATUS, Response.Status.BAD_REQUEST);
            }

            if (module.getMigratedDate() == null) {
                module.setMigratedDate(new Date());
            }
            networkParticipantService.migrateModule(ParticipantModule.builder()
                    .networkParticipantId(id)
                    .module(module.getModule())
                    .migrated(module.getMigrated())
                    .migratedDate(module.getMigratedDate())
                    .build());
        } catch (IllegalArgumentException iae) {
            throw new WebApplicationException(iae.getMessage(), Response.Status.BAD_REQUEST);
        }

        return networkParticipantService.getNetworkParticipantById(id).get();
    }

    @POST
    @Timed
    @Path("/{id}/module/unmigrate")
    @RolesAllowed({"NETWORK_ADMIN"})
    public NetworkParticipant unmigrateModule(@PathParam("id") int id, ParticipantModule module) {
        networkParticipantService.getNetworkParticipantById(id)
                .orElseThrow(() -> new WebApplicationException(NETWORK_PARTICIPANT_NOT_FOUND_ERROR_MSG, Response.Status.NOT_FOUND));

        try {
            ModuleType.valueOf(module.getModule());
            networkParticipantService.unmigrateModule(id, module.getModule());
        } catch (IllegalArgumentException iae) {
            throw new WebApplicationException(iae.getMessage(), Response.Status.BAD_REQUEST);
        }

        return networkParticipantService.getNetworkParticipantById(id).get();
    }

    @GET
    @Timed
    @Path("/glv")
    public List<GLVParticipantModule> getAllActiveGLVParticipants() {
        return networkParticipantService.getAllActiveGLVParticipants();
    }

    @PUT
    @Timed
    @Path("/glv/{inttraCompanyId}")
    @RolesAllowed({"NETWORK_ADMIN"})
    public void addToGLVParticipant(@Context SecurityContext context,  @PathParam("inttraCompanyId") String inttraCompanyId) {
        try {
            InttraPrincipal inttraPrincipal = (InttraPrincipal) context.getUserPrincipal();
            networkParticipantService.addToGlvParticipant(inttraCompanyId, inttraPrincipal.getId());
        } catch (Exception ex) {
            throw new WebApplicationException(String.format("Error while adding GLVParticipant for inttraCompanyId : %s ," +
                    " Error: %s", inttraCompanyId, ex.getMessage()), ex, Response.Status.BAD_REQUEST);
        }

    }

    /**
     * Update NetworkFunctions for a given networkParticipantId
     * Replaces all existing network functions with the provided list
     */
    @PUT
    @Timed
    @Path("/{networkParticipantId}/networkfunction")
    @RolesAllowed({"NETWORK_ADMIN"})
    @Produces({ APPLICATION_EXCEL, MediaType.APPLICATION_JSON})
    public List<NetworkFunctionIdentifierUpdate> updateNetworkFunction(
        @Context SecurityContext context,
        @NotNull @Valid @PathParam("networkParticipantId") Integer networkParticipantId,
        @NotNull @Valid List<NetworkFunctionIdentifierUpdate> networkFunctions)

    {
        try {
            InttraPrincipal inttraPrincipal = (InttraPrincipal) context.getUserPrincipal();
            List<NetworkFunctionIdentifierUpdate> result = networkParticipantService.updateNetworkFunction(networkParticipantId, inttraPrincipal, networkFunctions);
            return result;
        } catch (Exception ex) {
            throw new WebApplicationException(String.format("Error while updating for networkParticipantId : %s ," +
                " Error: %s", networkParticipantId, ex.getMessage()), ex, Response.Status.BAD_REQUEST);
        }
    }

    /**
     * insert NetworkFunction for a given networkParticipantId
     */
    @POST
    @Timed
    @Path("/{networkParticipantId}/networkfunction")
    @RolesAllowed({"NETWORK_ADMIN"})
    @Produces({ APPLICATION_EXCEL, MediaType.APPLICATION_JSON})
    public Response insertNetworkFunction(@Context SecurityContext context,
                                                       @PathParam("networkParticipantId") int networkParticipantId,
                                                       @Valid @NotNull NetworkFunctionIdentifierUpdate networkFunction) {
        try {
            InttraPrincipal inttraPrincipal = (InttraPrincipal) context.getUserPrincipal();
            networkParticipantService.insertNetworkFunction(networkParticipantId, inttraPrincipal, networkFunction);
            return Response.ok().build();
        } catch (Exception ex) {
            throw new WebApplicationException(String.format("Error while adding for networkParticipantId : %s ," +
                " Error: %s", networkParticipantId, ex.getMessage()), ex, Response.Status.BAD_REQUEST);
        }
    }

    @POST
    @Timed
    @Path("/glv/{inttraCompanyId}/{status}")
    @RolesAllowed({"NETWORK_ADMIN"})
    public void updateGLVParticipant(@Context SecurityContext context,  @PathParam("inttraCompanyId") String inttraCompanyId,
                                    @PathParam("status") boolean status){
        try {
            InttraPrincipal inttraPrincipal = (InttraPrincipal) context.getUserPrincipal();
            networkParticipantService.updateGLVStatus(inttraCompanyId, status, inttraPrincipal.getId());
        } catch (Exception ex) {
            throw new WebApplicationException(String.format("Error while updating GLVParticipant for inttraCompanyId : %s ," +
                    " Error: %s", inttraCompanyId, ex.getMessage()), ex, Response.Status.BAD_REQUEST);
        }

    }

    @DELETE
    @Timed
    @Path("/glv/{inttraCompanyId}")
    @RolesAllowed({"NETWORK_ADMIN"})
    public void deleteGLVParticipant(@PathParam("inttraCompanyId") String inttraCompanyId){
        networkParticipantService.deleteGLVParticipant(inttraCompanyId);
    }

    @DELETE
    @Timed
    @Path("/{networkParticipantId}/networkfunction/{functionCode}")
    @RolesAllowed({"NETWORK_ADMIN"})
    public Response deleteNetworkFunction(@PathParam("networkParticipantId") Integer networkParticipantId,
                                          @PathParam("functionCode") String functionCode) {
        try {

            networkParticipantService.deleteNetworkFunction(networkParticipantId,functionCode);
            return Response.ok().build();
        } catch (Exception ex) {
            return Response.status(Response.Status.BAD_REQUEST)
                .entity(ex.getMessage())
                .build();
        }
    }

    @GET
    @Timed
    @Deprecated
    @Path("/{inttraCompanyId}/children")
    public List<ParticipantHierarchy> getChildren(@PathParam("inttraCompanyId") Integer inttraCompanyId) {
        return networkParticipantService.getAllChildren(inttraCompanyId);
    }

    @GET
    @Timed
    @Path("/{parentNetworkParticipantId}/v2/children")
    public List<NetworkParticipant> getNetworkParticipantChildren(@PathParam("parentNetworkParticipantId") Integer parentNetworkParticipantId) {
        return networkParticipantService.getActiveNetworkParticipantChildren(parentNetworkParticipantId);
    }

    @GET
    @Timed
    @Path("/reward/{inttraCompanyId}")
    public Reward getRewards(@PathParam("inttraCompanyId") String inttraCompanyId) {
        return networkParticipantService.getReward(inttraCompanyId);
    }

    @GET
    @Timed
    @Path("/attributes/{networkParticipantId}")
    public List<NetworkParticipantAttribute> getParticipantAttributeByCompany(@PathParam("networkParticipantId") int networkParticipantId) {
        return networkParticipantService.getParticipantAttributesByNetworkParticipantId(networkParticipantId);
    }

    @POST
    @Timed
    @Path("/attributes")
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN"})
    public NetworkParticipantAttribute addOrUpdateParticipantAttribute(@Context SecurityContext securityContext, @Valid @NotNull NetworkParticipantAttribute participantAttribute) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        if(participantAttribute.getId() <= 0) {
            return networkParticipantService.addParticipantAttribute(inttraPrincipal, participantAttribute);
        }
        else {
            return networkParticipantService.updateParticipantAttribute(inttraPrincipal, participantAttribute);
        }
    }

    @DELETE
    @Timed
    @Path("/attributes/{participantAttributeId}")
    @RolesAllowed({"NETWORK_ADMIN", "COMPANY_USER_ADMIN"})
    public void deleteParticipantAttribute(@Context SecurityContext securityContext, @PathParam("participantAttributeId") int participantAttributeId) {
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        networkParticipantService.deleteParticipantAttribute(inttraPrincipal, participantAttributeId);
    }


    /**
     * To get export file of company based on search param.
     *
     * @param name
     * @param inttraCompanyId
     * @param city
     * @param country
     * @return Response
     * */
    @GET
    @Timed
    @Path("/export")
    @Produces({ APPLICATION_EXCEL, MediaType.APPLICATION_JSON})
    public Response exportCompany(@Context SecurityContext context,
                                  @QueryParam("name") String name,
                                  @QueryParam("inttraCompanyId") String inttraCompanyId,
                                  @QueryParam("city") String city,
                                  @QueryParam("country") String country,
                                  @QueryParam("includeInactive") boolean includeInactive) {
        boolean emptyStringParams = Stream.of(name, inttraCompanyId, city, country)
                .allMatch(Strings::isNullOrEmpty);
        if (emptyStringParams) {
            Map<String, String> data = new HashMap<>();
            data.put("error", "At least required one param of company name, inttra company id, city, country");
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(new Gson().toJson(data))
                    .build();
        } else {
            Integer inttraCompanyIdValue = null;
            try {
                if(!Strings.isNullOrEmpty(inttraCompanyId)) {
                    inttraCompanyIdValue = Integer.parseInt(inttraCompanyId);
                }
            } catch (Exception ex) {
                Map<String, String> data = new HashMap<>();
                data.put("error", "Invalid parameter inttra company id");
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(new Gson().toJson(data))
                        .build();
            }

            try {
                NetworkParticipantSearchAttributes searchAttribute = NetworkParticipantSearchAttributes.builder()
                        .name(name)
                        .inttraCompanyId(inttraCompanyIdValue)
                        .city(city)
                        .country(country)
                        .includeInactive(includeInactive)
                        .build();
                StreamingOutput streamingOutput = networkParticipantService.exportFile((InttraPrincipal) context.getUserPrincipal(), searchAttribute);
                String fileName = COMPANY_DATA_FILE_NAME +
                        LocalDateTime.now(ZoneOffset.UTC).format(DateTimeFormatter.ofPattern("YYYYMMddHHmmss")) +
                        COMPANY_DATA_FILE_EXTENSION;
                return Response.ok(streamingOutput)
                        .header("Content-Type", APPLICATION_EXCEL)
                        .header("Content-Disposition", "attachment; filename=" + fileName)
                        .build();
            } catch (Exception ex) {
                Map<String, String> data = new HashMap<>();
                data.put("error", ex.getMessage());
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(new Gson().toJson(data))
                        .build();
            }
        }
    }
}
