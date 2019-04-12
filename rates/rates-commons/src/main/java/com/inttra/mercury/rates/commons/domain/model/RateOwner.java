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
@ApiModel(value = "RateOwner")
public class RateOwner {
    @ApiModelProperty(value = "Inttra-specific rate owner identifier (child)")
    private Integer id;

    @ApiModelProperty(value = "Inttra-specific rate owner parent identifier. Optional")
    private Integer globalParentId;

    @ApiModelProperty(value = "Rate owner company name")
    private String name;

    @ApiModelProperty(value = "Inttra-specific company id")
    private Integer inttraCompanyId;

    @ApiModelProperty(value = "Rate supplier specific alias. Optional")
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
