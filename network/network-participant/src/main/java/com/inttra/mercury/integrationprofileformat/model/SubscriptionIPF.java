package com.inttra.mercury.integrationprofileformat.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubscriptionIPF {
    private int networkParticipantId;
    private int integrationProfileFormatId;
    private int integrationProfileId;
    private String ediId;
    private String mftId;
    private int formatId;
    private String formatCode;
    private String formatDescription;
    private boolean active;
    private String createdBy;
    private boolean isParent;
    private String actionType;
    private String refId;
    private String envelope;
    private String transformerName;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date createdDateUtc;

    private String lastModifiedBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date lastModifiedByDateUtc;
}
