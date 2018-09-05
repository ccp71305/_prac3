package com.inttra.mercury.booking.model.Common.Artifacts;

import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportStageType;

public interface TransportLeg {

	public TransportStageType getStage();
    
    public String getVesselName();
    
    public String getConveyanceNumber();

    public String getSequenceNumber();
    
    public Location getStartLocation();
    
    public Location getEndLocation();

    public Country getVesselFlagCountry();

}
