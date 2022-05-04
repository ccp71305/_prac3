package com.inttra.mercury.sharedAlias.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SharedAlias {

    private String id;
    private String companyId;
    private String carrierId;
    private String alias;
    private Boolean defaultFlag;
    private int active;
}
