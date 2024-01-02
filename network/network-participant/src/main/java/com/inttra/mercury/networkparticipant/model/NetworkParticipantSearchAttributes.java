package com.inttra.mercury.networkparticipant.model;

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
public class NetworkParticipantSearchAttributes {
    private Integer inttraCompanyId;
    private String carrierId;
    private String scacCode;
    private String globalId;
    private String name;
    private String status;
    private List<NetworkFunction> networkFunctions;
    private Integer globalParentId;
    private boolean includeInactive;
    private boolean matchExactName;
    private String city;
    private String country;
    private Integer batchSize;
    private Integer offSet;
    private List<String> sortFieldNames;
    private String sortOrder;

    // Additional filter for access
    private List<Integer> networkParticipantIdsWithAccess;
    private boolean isInttraLogin;
}
