package com.inttra.mercury.booking.networkservices.participant.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ParticipantHierarchy {

    Integer parentInttraCompanyId;

    Integer childInttraCompanyId;

    Integer companyLevel;
}
