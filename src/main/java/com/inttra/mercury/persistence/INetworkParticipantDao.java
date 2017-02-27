package com.inttra.mercury.persistence;

import com.inttra.mercury.model.networkparticipant.NetworkParticipant;

import java.io.IOException;
import java.text.ParseException;

/**
 * Interface for persisting Network Participant Object
 */
public interface INetworkParticipantDao {

    /**
     * Getting Network Participant by ID
     * @param id
     * @return NetworkParticipant
     */
    NetworkParticipant getNetworkParticipantById(String id) throws IOException, ParseException;

    /**
     * Adding network participant
     * @param networkParticipant
     * @return NetworkParticipant
     * @throws IOException
     */
    NetworkParticipant addNetworkParticipant(NetworkParticipant networkParticipant) throws IOException, ParseException;


    /**
     * Replacing network participant
     * @param networkParticipant
     * @return NetworkParticipant
     * @throws IOException
     */
    NetworkParticipant replaceNetworkParticipant(NetworkParticipant networkParticipant)
            throws IOException;
}
