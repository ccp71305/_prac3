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
public class Carrier {
    private int id;
    private String name;
    private Integer inttraCompanyId;
    private String alias;
    private String scac;

    public static Carrier fromParticipant(NetworkParticipant participant) {
        return Carrier.builder()
                .id(participant.getId())
                .inttraCompanyId(participant.getInttraCompanyId())
                .name(participant.getName())
                .scac(participant.getScacCode())
                .build();
    }
}
