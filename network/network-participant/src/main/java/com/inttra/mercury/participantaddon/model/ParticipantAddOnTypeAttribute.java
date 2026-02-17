package com.inttra.mercury.participantaddon.model;

import java.time.LocalDateTime;
import java.util.Date;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ParticipantAddOnTypeAttribute {
    private Integer id;
    private Integer addOnTypeId;
    private String addOnTypeAttribute;
    private String value;
    private Date createdDate;
    private String createdBy;
    private Date lastModifiedDate;
    private String lastModifiedBy;

}