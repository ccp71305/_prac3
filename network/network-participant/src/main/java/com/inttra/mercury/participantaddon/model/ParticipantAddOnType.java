package com.inttra.mercury.participantaddon.model;

import java.util.Date;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ParticipantAddOnType {
    private Integer id;
    private String addOnType;
    private String displayName;
    private String description;
    private Boolean isActive;
    private Date createdDate;
    private String createdBy;
    private Date lastModifiedDate;
    private String lastModifiedBy;
}
