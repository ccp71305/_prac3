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
public class Document {
    private String documentNumber;
    private DocumentType documentType;
    private Date createdDateTime;
    private IndicatorType ratedIndicator;
    private IndicatorType copyIndicator;
    private IndicatorType stockRequiredIndicator;
}
