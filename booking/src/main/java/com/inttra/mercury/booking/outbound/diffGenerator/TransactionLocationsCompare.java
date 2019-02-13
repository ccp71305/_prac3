package com.inttra.mercury.booking.outbound.diffGenerator;

import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import org.javers.core.Javers;

import javax.inject.Inject;
import java.util.Collections;
import java.util.List;

public class TransactionLocationsCompare {
    private Javers javers;

    @Inject
    public TransactionLocationsCompare(Javers javers) {
        this.javers = javers;
    }

    //compare Header Locations List and produces differences list of strings
    private List<String> compareTransactionLocations(List<Location> previousLocations, List<Location> presentLocations) {
        //TODO
        return Collections.emptyList();
    }

}
