package com.inttra.mercury.booking.networkservices.subscription;

import com.inttra.mercury.booking.networkservices.subscription.model.ActionType;

public class SubscriptionHelper {

    public static String getFormatFromActionType(ActionType actionType) {
        switch (actionType) {
            case EDI:
                return "IntegrationProfileFormat";
            case EMAIL:
                return ""; // Todo: to be changed.
            default:
                throw new IllegalArgumentException("Invalid ActionType");
        }
    }
}
