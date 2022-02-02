package com.inttra.mercury.booking.networkservices.partnerships.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Partnership {
    Integer sourceNetworkParticipantId;
    Integer targetNetworkParticipantId;
    String lastModifiedBy;
    Date lastModifiedDateUtc;
}
