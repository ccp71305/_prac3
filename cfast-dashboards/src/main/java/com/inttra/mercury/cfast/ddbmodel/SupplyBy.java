package com.inttra.mercury.cfast.ddbmodel;

public enum SupplyBy {
    SERVICE(2), PORT(1);

    private final int order;

    SupplyBy(int order) {
        this.order = order;
    }

    public int getOrder() {
        return order;
    }
}
