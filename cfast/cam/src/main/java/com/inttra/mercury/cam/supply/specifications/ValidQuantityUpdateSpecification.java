package com.inttra.mercury.cam.supply.specifications;

import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.supply.model.Supply;

public final class ValidQuantityUpdateSpecification {
    public static final String INVALID_QUANTITY_ERROR = "Cannot reduce containerQuantity below total allocated containerQuantity";

    public boolean isInvalid(Supply newSupply, Supply oldSupply) {
        if (oldSupply.getAllocations() == null) {
            return false;
        }
        int allocatedQuantity = oldSupply.getAllocations().stream()
                .mapToInt(Allocation::getQuantity).sum();
        return newSupply.getTeuQuantity() < allocatedQuantity;
    }
}
