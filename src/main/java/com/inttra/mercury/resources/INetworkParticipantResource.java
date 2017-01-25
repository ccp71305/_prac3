package com.inttra.mercury.resources;


import com.inttra.mercury.model.networkparticipant.INetworkParticipant;

public interface INetworkParticipantResource {
  INetworkParticipant getNetworkParticipant(String uuid);
}
