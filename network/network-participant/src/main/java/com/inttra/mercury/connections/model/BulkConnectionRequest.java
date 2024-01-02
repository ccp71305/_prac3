package com.inttra.mercury.connections.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class BulkConnectionRequest {

    private String existingAlias;
    private String newAlias;

    @NotEmpty(message = "At least one connection should be present")
    private List<CustomerConnection> connections;
    private int declineReasonId;
    private Long loggedInUserId;
    private String loggedInUserName;
}
