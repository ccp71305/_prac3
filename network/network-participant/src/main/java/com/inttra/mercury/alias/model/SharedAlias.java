package com.inttra.mercury.alias.model;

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
    private String aliasForCompanyId;
    private String alias;
    private Boolean defaultFlag;
    private int active;
}
