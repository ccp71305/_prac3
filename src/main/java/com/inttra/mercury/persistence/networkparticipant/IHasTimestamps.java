package com.inttra.mercury.persistence.networkparticipant;

import java.util.Date;
import javax.validation.constraints.Size;


interface IHasTimestamps {

  Date getCreatedDateUtc();

  @Size(max = 35)
  String getCreatedBy();

  Date getLastModifiedDateUtc();

  @Size(max = 35)
  String getLastModifiedBy();
}
