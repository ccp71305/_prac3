package com.inttra.mercury.cam.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;

import java.util.Date;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class Contract {
    private String carrierName;
    private Long contractNumber; //TODO : evaluate how long it could be
    private Date effectiveFrom;
    private Date effectiveUntil;
    private String comments;
    private List<Commitment> commitments;
}
