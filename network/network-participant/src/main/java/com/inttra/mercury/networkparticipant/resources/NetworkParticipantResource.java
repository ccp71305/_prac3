package com.inttra.mercury.networkparticipant.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import lombok.extern.java.Log;
import org.apache.commons.lang3.StringUtils;

import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.NotFoundException;
import javax.ws.rs.POST;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;


/**
 * {@inheritDoc}
 */
@Singleton
@Path("/reference/participants")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Log
public class NetworkParticipantResource {
    public static final String WILDCARD = "%";
    private final NetworkParticipantService networkParticipantService;

    @Inject
    public NetworkParticipantResource(NetworkParticipantService networkParticipantService) {
        this.networkParticipantService = networkParticipantService;
    }


    /**
     * {@inheritDoc}
     */
    @GET
    @Timed
    @Path("/{id}")
    public NetworkParticipant getNetworkParticipant(@PathParam("id") int id) {
        return networkParticipantService.getNetworkParticipantById(id);
    }

    /**
     * {@inheritDoc}
     */
    @GET
    @Timed
    public List<NetworkParticipant> getNetworkParticipant(@QueryParam("globalId") String globalId,
                                                          @QueryParam("name") String name,
                                                          @QueryParam("name1") String name1,
                                                          @QueryParam("name2") String name2,
                                                          @QueryParam("status") String status,
                                                          @QueryParam("inttraCompanyId") String inttraCompanyId,
                                                          @QueryParam("carrierId") String carrierId,
                                                          @QueryParam("scacCode") String scacCode,
                                                          @QueryParam("networkFunctionCode") String networkFunctionCode,
                                                          @QueryParam("globalParentId") Integer globalParentId) {
        boolean emptyStringParams = Stream.of(globalId, name, name1, name2, status, inttraCompanyId, carrierId, scacCode, networkFunctionCode)
                .allMatch(Strings::isNullOrEmpty);
        if (emptyStringParams && globalParentId == null) {
            // Note: Get All would filter Network Participants with "Active" status
            return networkParticipantService.getAllNetworkParticipants();
        } else {
            return networkParticipantService.searchNetworkParticipant(globalId, name, name1, name2, status, inttraCompanyId, carrierId, scacCode, networkFunctionCode, globalParentId);
        }
    }

    /**
     * {@inheritDoc}
     * <p>
     * {@see https://stormpath.com/blog/put-or-post}
     */
    @POST
    @Timed
    public NetworkParticipant addNetworkParticipant(NetworkParticipant networkParticipant) {
        return networkParticipantService.addNetworkParticipant(networkParticipant);
    }

    /**
     * {@inheritDoc}
     * <p>
     * {@see https://stormpath.com/blog/put-or-post}
     */
    @PUT
    @Path("/{id}")
    @Timed
    public NetworkParticipant updateNetworkParticipant(NetworkParticipant networkParticipant, @PathParam("id") int id) {
        if (id == networkParticipant.getId()) {
            return networkParticipantService.upsertNetworkParticipant(networkParticipant);
        } else {
            throw new WebApplicationException(Response.Status.NOT_FOUND);
        }

    }

    /**
     * {@inheritDoc}
     * <p>
     * {@see https://stormpath.com/blog/put-or-post}
     */
    @DELETE
    @Path("/{id}")
    @Timed
    public void deleteNetworkParticipant(@PathParam("id") int id) {
        networkParticipantService.deleteNetworkParticipant(id);
    }

    /**
     * Returns branches of the same tree where the logged-in participant is
     * @param securityContext
     * @param name - filtering by name, put % for wildcard
     * @return list of matching participants
     */
    @GET
    @Path("/branches")
    @Timed
    public List<NetworkParticipant> getParticipantsTree(@Context SecurityContext securityContext, @QueryParam("name") String name) {
        final User user = (User) securityContext.getUserPrincipal();
        final Integer inttraCompanyId = Optional.ofNullable(user)
                .map(User::getCompanyId)
                .orElseThrow(NotFoundException::new);

        Optional<NetworkParticipant> participantOptional = networkParticipantService.findNetworkParticipant(inttraCompanyId);
        final NetworkParticipant networkParticipant = participantOptional.orElseThrow(NotFoundException::new);
        final int globalParentId = NetworkParticipantService.getGlobalParentId(networkParticipant);
        String namePattern = null;
        if (StringUtils.isNotBlank(name)) {
            namePattern = name + WILDCARD;
        }
        return networkParticipantService.searchNetworkParticipant(null, namePattern, namePattern, namePattern, null, null, null, null, null, globalParentId);
    }
}
