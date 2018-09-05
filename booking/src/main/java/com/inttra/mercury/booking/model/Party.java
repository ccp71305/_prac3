package com.inttra.mercury.booking.model;

import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;

public interface Party {

	public PartyRole calcPartyRole();
	
    public String getPartyId();

    public String getPartyAlias();

    public String getPartyName();
    
    public String getPartyScac();
}
