package com.inttra.mercury.booking.outbound.diffGenerator;

import org.javers.core.Javers;

import javax.inject.Inject;
import java.util.Collections;
import java.util.List;

public class OtherAttributesCompare {

    private Javers javers;

    @Inject
    public OtherAttributesCompare(Javers javers) {
        this.javers = javers;
    }

    public List<String> compareCustomerChangeSummery() {
        return Collections.emptyList();
    }
}
