package com.inttra.mercury.networkparticipant.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.networkparticipant.model.NetworkFunction;
import com.inttra.mercury.networkparticipant.model.NetworkFunctionCodeType;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantIdentifierType;
import com.inttra.mercury.networkparticipant.persistence.NetworkParticipantDao;
import lombok.extern.java.Log;

import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.List;


/**
 * {@inheritDoc}
 */
@Singleton
@Path("/reference/participants")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Log
public class NetworkParticipantResource {

    private final NetworkParticipantDao persistenceLayer;

    @Inject
    public NetworkParticipantResource(NetworkParticipantDao persistenceLayer) {
        this.persistenceLayer = persistenceLayer;
    }


    /**
     * {@inheritDoc}
     */
    @GET
    @Timed
    @Path("/{id}")
    public NetworkParticipant getNetworkParticipant(@PathParam("id") int id) {
        return persistenceLayer.getNetworkParticipantById(id);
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

        if (Strings.isNullOrEmpty(globalId) && Strings.isNullOrEmpty(name) &&
              Strings.isNullOrEmpty(name1) && Strings.isNullOrEmpty(name2) && Strings.isNullOrEmpty(status) &&
              Strings.isNullOrEmpty(inttraCompanyId) && Strings.isNullOrEmpty(carrierId)
              && Strings.isNullOrEmpty(scacCode) && Strings.isNullOrEmpty(networkFunctionCode) && globalParentId == null) {
            return persistenceLayer.getAllNetworkParticipants();
        } else {
            return persistenceLayer.getNetworkParticipant(buildNetworkParticipant(globalId, name, name1, name2, status, inttraCompanyId, carrierId, scacCode, networkFunctionCode, globalParentId));
        }
    }

    public NetworkParticipant buildNetworkParticipant(String globalId, String name, String name1, String name2,
                                                      String status, String inttraCompanyId, String carrierId,
                                                      String scacCode, String networkFunctionCode, Integer globalParentId) {

        List<Identifier<NetworkParticipantIdentifierType>> identifiers = new ArrayList<>();

        if (!Strings.isNullOrEmpty(inttraCompanyId)) {
            Identifier<NetworkParticipantIdentifierType> identifier1 = new Identifier<>();
            identifier1.setType(NetworkParticipantIdentifierType.inttraCompanyId);
            identifier1.setValue(inttraCompanyId);
            identifiers.add(identifier1);
        }

        if (!Strings.isNullOrEmpty(carrierId)) {
            Identifier<NetworkParticipantIdentifierType> identifier2 = new Identifier<>();
            identifier2.setType(NetworkParticipantIdentifierType.carrierId);
            identifier2.setValue(carrierId);
            identifiers.add(identifier2);
        }

        if (!Strings.isNullOrEmpty(scacCode)) {
            Identifier<NetworkParticipantIdentifierType> identifier3 = new Identifier<>();
            identifier3.setType(NetworkParticipantIdentifierType.scacCode);
            identifier3.setValue(scacCode);
            identifiers.add(identifier3);
        }

        List<NetworkFunction> networkFunctions = new ArrayList<>();

        if (!Strings.isNullOrEmpty(networkFunctionCode)) {
            try {
                NetworkFunction networkFunction = NetworkFunction.builder().functionCode(NetworkFunctionCodeType.valueOf(networkFunctionCode)).build();
                networkFunctions.add(networkFunction);
            } catch (IllegalArgumentException e) {
                throw new WebApplicationException(Response.Status.BAD_REQUEST);
            }
        }


        NetworkParticipant networkParticipant = new NetworkParticipant();
        networkParticipant.setGlobalId(globalId);
        networkParticipant.setGlobalParentId(globalParentId);
        networkParticipant.setName(name);
        networkParticipant.setName1(name1);
        networkParticipant.setName2(name2);
        networkParticipant.setStatus(status);
        networkParticipant.setIdentifier(identifiers);
        networkParticipant.setNetworkFunction(networkFunctions);

        return networkParticipant;
    }

    /**
     * {@inheritDoc}
     * <p>
     * {@see https://stormpath.com/blog/put-or-post}
     */
    @POST
    @Timed
    public NetworkParticipant addNetworkParticipant(NetworkParticipant networkParticipant) {
        return persistenceLayer.addNetworkParticipant(networkParticipant);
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
            return persistenceLayer.upsertNetworkParticipant(networkParticipant);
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
         persistenceLayer.deleteNetworkParticipant(id);
    }
}
