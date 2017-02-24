package com.inttra.mercury.resources;

import com.inttra.mercury.model.networkparticipant.NetworkParticipant;

import javax.ws.rs.POST;

/**
 * Represents a web service resource that operates on {@link NetworkParticipant} entity.
 * Is bound to the path "/network-participant/{id}", where id is the Id of the desired resource
 */
public interface INetworkParticipantResource {

    /**
     * Fetches the {@link NetworkParticipant} entity that corresponds to the specified
     * uuid parameter.
     *
     * @param id the uuid of the desired network participant.
     * @return the {@link NetworkParticipant} if found, or null otherwise.
     */
    NetworkParticipant getNetworkParticipant(String id);


    /**
     * Replace {@link NetworkParticipant} for the matching Id
     * @param networkParticipant
     * @return {@link NetworkParticipant}
     */
    NetworkParticipant replaceNetworkParticipant(NetworkParticipant networkParticipant);

    /**
     * Add a new {@link NetworkParticipant}
     * @param networkParticipant
     * @return {@link NetworkParticipant}
     */
    @POST
    NetworkParticipant addNetworkParticipant(NetworkParticipant networkParticipant);
}
