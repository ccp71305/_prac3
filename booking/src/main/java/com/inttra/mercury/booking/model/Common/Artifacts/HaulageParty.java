package com.inttra.mercury.booking.model.Common.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.BaseParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.Arrays;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@DynamoDBDocument
public class HaulageParty extends BaseParty {

    private String partRole;

    @JsonIgnore
    public PartyRole getPartyRole() {
        return Arrays.stream(PartyRole.values())
                .filter(value -> value.toString().equalsIgnoreCase(this.partRole))
                .findFirst()
                .orElse(null);
    }
}
