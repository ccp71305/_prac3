package com.inttra.mercury.shippinginstruction.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.shippinginstruction.model.Common.SIDraftRequest;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SIDraftResponse {
    private String siDraftID;
    private SIDraftRequest siDraft;
}
