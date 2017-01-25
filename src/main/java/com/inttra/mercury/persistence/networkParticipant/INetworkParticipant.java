package com.inttra.mercury.persistence.networkParticipant;


import java.util.Date;
import java.util.UUID;
import javax.validation.constraints.Size;

public interface INetworkParticipant extends IHasTimestamps {

  UUID getId();

  @Size(max = 35)
  String getType();

  @Size(max = 35)
  String getGlobalId();

  @Size(max = 70)
  String getName();

  @Size(max = 35)
  String getName1();

  @Size(max = 35)
  String getName2();

  @Size(max = 35)
  String getStatus();

  Date getStatusDateUTC();

  Date getCreatedDateUTC();

  @Size(max = 35)
  String getCreatedBy();

  Date getLastModifiedDateUTC();

  @Size(max = 35)
  String getLastModifiedBy();

  IAddress getAddress();

  IIdentifier getIdentifier();
}
