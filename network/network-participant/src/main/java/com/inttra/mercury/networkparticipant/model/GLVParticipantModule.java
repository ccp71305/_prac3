package com.inttra.mercury.networkparticipant.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * Model class for Storing data in GLVParticipant table
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GLVParticipantModule {
    private int id;
    private String inttraCompanyId;
    private String name;
    private boolean active;
    private Date lastModifiedDate;
    private String lastModifiedBy;
}
