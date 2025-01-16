package com.inttra.mercury.paymentterms.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentTerms {
    private int companyPaymentTermsId;
    private int userPaymentTermsId;
    private boolean companyTermsAccepted;
    private boolean userTermsAccepted;
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "UTC")
    private Date enrolledDate;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private String enrollmentStatus;
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "UTC")
    private Date deadlineDate;

}
