package com.inttra.mercury.booking.model.INTTRACommon.Artifacts;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.inttra.mercury.booking.model.INTTRACommon.Types.ChargePartyRoleType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@JsonPropertyOrder({"role"})
public class ChargeParty extends BaseParty {

    private ChargePartyRoleType role;

    @Override
    @JsonIgnore
    public PartyRole getPartyRole() {
        return this.role.getValue();
    }
}
