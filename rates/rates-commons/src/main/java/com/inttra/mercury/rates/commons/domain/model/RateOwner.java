package com.inttra.mercury.rates.commons.domain.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.inttra.mercury.rates.commons.infrastructure.external.networkparticipant.NetworkParticipant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@DynamoDBDocument
public class RateOwner {
    private Integer id;
    private Integer globalParentId;
    private String name;
    private Integer inttraCompanyId;
    private String alias;

    public static RateOwner fromParticipant(NetworkParticipant participant) {
        return RateOwner.builder()
                .id(participant.getId())
                .globalParentId(participant.getGlobalParentId() == null ? participant.getId() : participant.getGlobalParentId())
                .name(participant.getName())
                .inttraCompanyId(participant.getInttraCompanyId())
                .build();
    }
}
