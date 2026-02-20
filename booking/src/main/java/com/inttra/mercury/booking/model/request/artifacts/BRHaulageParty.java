package com.inttra.mercury.booking.model.request.artifacts;


import com.inttra.mercury.booking.model.request.types.BRHaulagePartyType;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.BaseParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class BRHaulageParty extends BaseParty {

    private BRHaulagePartyType role;

    @Override
    public PartyRole getPartyRole() {
        return this.role.getValue();
    }
    
}
