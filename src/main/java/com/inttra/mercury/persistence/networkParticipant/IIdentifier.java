package com.inttra.mercury.persistence.networkParticipant;

import java.util.Date;
import javax.validation.constraints.Size;

public interface IIdentifier extends IHasTimestamps {

  @Size(max = 35)
  String getType();

  Date getEffectiveFromUTC();

  Date getEffectiveUntilUTC();

  @Size(max = 35)
  String getValue();
}
