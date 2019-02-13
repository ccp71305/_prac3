package com.inttra.mercury.booking.outbound.DiffGenerator;

import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import org.javers.core.Javers;
import org.javers.core.diff.Diff;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class HeaderPartiesCompare {
    private Javers javers;

    @Inject
    public HeaderPartiesCompare(Javers javers) {
        this.javers = javers;
    }

    //compare party List and produces differences list of strings
    private List<String> compareParties(List<TransactionParty> previousParties, List<TransactionParty> presentParties) {

        Diff diff = this.javers.compareCollections(previousParties, presentParties, TransactionParty.class);
        if (diff.getChanges().size() > 0) {
            List<String> changes = new ArrayList<>();

            Util.returnDeletedChanges(diff).forEach(removed -> {
                if ((removed.getAffectedGlobalId()).getTypeName().equals("com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty")) {
                    if (removed.getAffectedObject().isPresent()) {
                        changes.add(((TransactionParty) removed.getAffectedObject().get()).getPartyRole() + " Removed");
                    }

                }
            });

            Util.returnNewObjects(diff).forEach(added -> {
                if ((added.getAffectedGlobalId()).getTypeName().equals("com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty")) {
                    if (added.getAffectedObject().isPresent()) {
                        changes.add(((TransactionParty) added.getAffectedObject().get()).getPartyRole() + " Added");
                    }
                }
            });
            return changes;
        }

        return Collections.emptyList();
    }
}
