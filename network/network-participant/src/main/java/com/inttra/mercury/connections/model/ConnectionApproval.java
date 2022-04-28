package com.inttra.mercury.connections.model;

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
public class ConnectionApproval {

    private String existingAlias;
    private String newAlias;
    private List<CustomerConnection> connections;
    private int declineReasonId;
    private Long loggedInUserId;
    private String loggedInUserName;
}
