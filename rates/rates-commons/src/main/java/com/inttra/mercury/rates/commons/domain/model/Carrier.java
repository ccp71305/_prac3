package com.inttra.mercury.rates.commons.domain.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.inttra.atlantida.network.participant.NetworkParticipant;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@DynamoDBDocument
@ApiModel(value = "Carrier")
public class Carrier {
    @ApiModelProperty(value = "Inttra-specific carrier identifier")
    private int id;

    @ApiModelProperty(example = "MSC")
    private String name;

    @ApiModelProperty(value = "Inttra specific company identifier")
    private Integer inttraCompanyId;

    @ApiModelProperty(value = "Rates supplier specific alias for the carrier")
    private String alias;

    @ApiModelProperty(value = "Standard Carrier Alpha Code", example = "MSCU")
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
