package com.inttra.mercury.webbl.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Control {
    private String senderId;
    private DocumentStatus status;
    private String sequenceNumber;
    private String pdfFileName;
    private String hyperlinkAddress;
}
