package com.inttra.mercury.booking.outbound.DiffGenerator;

import com.inttra.mercury.booking.model.Common.Artifacts.Leg;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import org.javers.core.Javers;

import javax.inject.Inject;
import java.util.Collections;
import java.util.List;

public class TransportLegCompare {

    private Javers javers;

    @Inject
    public TransportLegCompare(Javers javers) {
        this.javers = javers;
    }

    //compare Transport Legs List and produces differences list of strings
    private List<String> compareTransportLegs(List<Leg> previousLegs, List<Leg> presentLegs) {
        //TODO
        return Collections.emptyList();
    }
}
