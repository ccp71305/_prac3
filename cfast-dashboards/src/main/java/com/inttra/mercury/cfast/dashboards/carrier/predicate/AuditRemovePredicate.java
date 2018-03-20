package com.inttra.mercury.cfast.dashboards.carrier.predicate;

import com.inttra.mercury.cfast.dashboards.core.allocation.LightAllocation;

import java.util.Objects;
import java.util.function.BiPredicate;

public class AuditRemovePredicate implements BiPredicate<LightAllocation, LightAllocation> {

    @Override
    public boolean test(LightAllocation oldItem, LightAllocation newItem) {
        return Objects.equals(oldItem.getLastModified(), newItem.getLastModified());
    }
}
