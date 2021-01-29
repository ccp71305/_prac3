package com.inttra.mercury.networkparticipant.persistence.inttra.model;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ESApproveProcess {
    private Long requestAccessId;
    private Long sessionUserId;
    private String updateStatus;
    private Long globalCompanyId;
    private String activityType;
    private String clientHost;
    private String responseMessage;
    private Long companyId;
    private Long userId;
    private Long contactId;
}
