package com.inttra.mercury.sefeed.dao;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class StatusEventHeaderInfo {
    private String transactionId;
    private String carrierId;
    private String carrier;
    private String carrierReferenceNum;
    private boolean bk2_match_ind;
    private boolean si_match_ind;
    private boolean bl_match_ind;
    private boolean four_f_match_ind;
}
