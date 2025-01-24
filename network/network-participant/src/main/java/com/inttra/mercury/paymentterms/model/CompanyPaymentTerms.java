package com.inttra.mercury.paymentterms.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.OptBoolean;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompanyPaymentTerms {

    private int id;
    private String inttraCompanyId;
    private int networkParticipantId;
    private boolean paymentTermsAccepted;
    private String status;
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "UTC",lenient = OptBoolean.FALSE)
    private Date enrolledDate;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC",lenient = OptBoolean.FALSE)
    private Date acceptedDate;
    private String enrollmentStatus;
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "UTC")
    private Date deadlineDate;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date createdDate;
    private String createdBy;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date lastModifiedDate;
    private String lastModifiedBy;
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    List<UserPaymentTerms> userPaymentTermsList;
}
