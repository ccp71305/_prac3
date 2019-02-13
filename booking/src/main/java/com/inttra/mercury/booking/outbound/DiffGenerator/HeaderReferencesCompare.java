package com.inttra.mercury.booking.outbound.DiffGenerator;

import org.javers.core.Javers;

import javax.inject.Inject;
import java.util.Collections;
import java.util.List;

public class HeaderReferencesCompare {
    private Javers javers;

    @Inject
    public HeaderReferencesCompare(Javers javers) {
        this.javers = javers;
    }

    //compare reference List and produces differences list of strings
    private List<String> compareHeaderReferences() {
        return Collections.emptyList();
    }
}
