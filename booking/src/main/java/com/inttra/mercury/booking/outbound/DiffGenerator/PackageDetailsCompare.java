package com.inttra.mercury.booking.outbound.DiffGenerator;

import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import org.javers.core.Javers;

import javax.inject.Inject;
import java.util.Collections;
import java.util.List;

public class PackageDetailsCompare {

    private Javers javers;

    @Inject
    public PackageDetailsCompare(Javers javers) {
        this.javers = javers;
    }

    //compare cargo List and produces differences list of strings
    public List<String> comparePackageDetails(List<PackageDetails> previousPackages, List<PackageDetails> presentPackages) {
        //TODO
        return Collections.emptyList();
    }
}
