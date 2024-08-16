package com.inttra.mercury.visibility.common.model.containerEvent;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@JsonIgnoreProperties(ignoreUnknown=true)
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TransactionParty {
    private String partyINTTRACompanyId;
    private String partyName;
    private String partyAlias;
    private String partyRole;
}
