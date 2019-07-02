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
public class EventLocationDetails {
    private String eventLocationIdentifierValue;
    private String eventLocationType;
    private String eventLocationName;
    private String eventLocationLiteral;
}
