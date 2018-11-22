package com.inttra.mercury.cfast.dashboards.carrier.predicate;

import com.inttra.mercury.cfast.dashboards.core.allocation.LightAllocation;

import java.util.function.BiPredicate;

public class AuditUpdatePredicate implements BiPredicate<LightAllocation, LightAllocation> {

    @Override
    public boolean test(LightAllocation oldItem, LightAllocation newItem) {
        return oldItem.getLastModified() != null &&
                oldItem.getLastModified() != null &&
                oldItem.getLastModified()
                        .isBefore(newItem.getLastModified());
    }
}
