package com.inttra.mercury.subscriptions.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class SubscriptionSearchAttributes {

    private ModuleType module;
    private Integer inttraCompanyId;
    private Boolean isChildIncluded;
    private Integer globalId;
    private String ftpId;
    private String ediId;
    private int limit;
    private int offset;
    private String sortField;
    private String sortOrder;

    // used for all related companyIds
    private List<Integer> relatedCompanyIds;
}
