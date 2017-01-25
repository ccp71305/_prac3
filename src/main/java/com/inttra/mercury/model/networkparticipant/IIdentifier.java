package com.inttra.mercury.model.networkparticipant;

import java.util.Date;
import javax.validation.constraints.Size;

/**
 *
 */
public interface IIdentifier extends IHasTimestamps {

  @Size(max = 35)
  String getType();

  Date getEffectiveFromUtc();

  Date getEffectiveUntilUtc();

  @Size(max = 35)
  String getValue();
}
