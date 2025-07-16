package com.inttra.mercury.webbl.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class BLDocumentDetails {
    private String blStatus;
    private String blDocumentStatus;
    private String blNumber;
    private String sequenceNumber;
    private String ratedStatus;
    private String copyStatus;
    private String stockRequired;
    private java.util.Date blCreationDate;
    private String url;
}
