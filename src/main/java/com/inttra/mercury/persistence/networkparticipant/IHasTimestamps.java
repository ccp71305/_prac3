package com.inttra.mercury.persistence.networkparticipant;

import java.util.Date;
import javax.validation.constraints.Size;


public interface IHasTimestamps {

  Date getCreatedDateUtc();

  @Size(max = 35)
  String getCreatedBy();

  Date lastModifiedDateUtc();

  @Size(max = 35)
  String lastModifiedBy();
}
