package com.inttra.mercury.booking.networkservices.participantaddon.model;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ParticipantAddOn {
    private Integer id;
    private Integer addOnTypeId;
    private String addOnType;
    private Integer networkParticipantId;
    private String status;
    private boolean effectiveStatus;
    private List<ParticipantAddOnAttribute> attributes;
   @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date createdDate;
    private String createdBy;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date lastModifiedDate;
    private String lastModifiedBy;
}
