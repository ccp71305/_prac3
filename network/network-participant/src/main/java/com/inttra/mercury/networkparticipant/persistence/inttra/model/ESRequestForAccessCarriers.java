package com.inttra.mercury.networkparticipant.persistence.inttra.model;

import lombok.Builder;
import lombok.Data;
import org.hibernate.validator.constraints.NotEmpty;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Date;

@Data
@Builder
public class ESRequestForAccessCarriers {

    @NotNull
    private Long requestAccessId;

    @NotNull
    private Long carrierId;

    @NotEmpty
    @Size(max = 80)
    private String carrierName;

    @NotNull
    private Integer memberFlag;

    @Size(max = 80)
    private String creatorUserName;

    private Long createdByCompanyId;
    private Date createdDate;
    private Long creatorUserId;
}
