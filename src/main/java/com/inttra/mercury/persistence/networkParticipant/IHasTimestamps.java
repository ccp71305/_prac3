package com.inttra.mercury.persistence.networkParticipant;

import java.util.Date;
import javax.validation.constraints.Size;

/**
 * Created by jge001 on 1/25/2017.
 */
public interface IHasTimestamps {

  public Date getCreatedDateUTC();

  @Size(max = 35)
  public String getCreatedBy();

  public Date lastModifiedDateUTC();

  @Size(max = 35)
  public String lastModifiedBy();
}
