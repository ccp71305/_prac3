package com.inttra.mercury.booking.model.Common.Artifacts;

import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.TransportLocation;
import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportStageType;

public interface TransportLeg {

	public TransportStageType getStage();
    
    public String getVesselName();
    
    public String getConveyanceNumber();

    public String getSequenceNumber();
    
    public TransportLocation getStartLocation();
    
    public TransportLocation getEndLocation();

}
