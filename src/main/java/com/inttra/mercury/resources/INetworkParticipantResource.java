package com.inttra.mercury.resources;

import com.inttra.mercury.model.networkparticipant.NetworkParticipant;

/**
 * Represents a web service resource that operates on {@link NetworkParticipant} entity.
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
    NetworkParticipant addNetworkParticipant(NetworkParticipant networkParticipant);
}
