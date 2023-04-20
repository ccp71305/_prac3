package com.inttra.mercury.bl.resources.dto.wavebl;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class UniqueDocumentLimitedActionsDto {
    private boolean canSendPossession;	// If true the user has possession, the possession can be sent
    private boolean surrenderable;	// Can this document be surrendered
    private boolean amendmentable;	// Can this document be requested to be canceled
    private boolean endorsable;	// Can this document be endorsed
}
