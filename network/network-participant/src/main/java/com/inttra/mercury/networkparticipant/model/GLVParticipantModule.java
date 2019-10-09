package com.inttra.mercury.networkparticipant.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GLVParticipantModule {
    private int id;
    private String inttraCompanyId;
    private boolean active;
    private Date lastModifiedDate;
    private String lastModifiedBy;
}
