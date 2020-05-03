package com.inttra.mercury.shippinginstruction.model.Common.Artifacts;

import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.PartyRole;

public interface Party {

    public PartyRole calcPartyRole();

    public String getPartyId();

    public String getPartyAlias();

    public String getPartyName();

    public String getPartyScac();
}
