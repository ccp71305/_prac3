package com.inttra.mercury.alias.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class ESAlias {
    private String companyId;
    private String aliasType;
    private String aliasFor;
    private String alias;
    private String nameFlag;
    private String description;
    private String preferredFlag;
}
