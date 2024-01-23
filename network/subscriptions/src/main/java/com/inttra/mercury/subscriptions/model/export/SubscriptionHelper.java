package com.inttra.mercury.subscriptions.model.export;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.google.common.base.Strings;
import com.inttra.mercury.subscriptions.model.Action;
import com.inttra.mercury.subscriptions.model.ActionType;
import com.inttra.mercury.subscriptions.model.Condition;
import com.inttra.mercury.subscriptions.model.ModuleType;
import com.inttra.mercury.subscriptions.model.Subscription;
import com.inttra.mercury.subscriptions.model.TargetType;

import java.util.List;
import java.util.stream.Collectors;

import static com.inttra.mercury.subscriptions.model.Constant.CLOSE_BRACKET;
import static com.inttra.mercury.subscriptions.model.Constant.COLON_STRING;
import static com.inttra.mercury.subscriptions.model.Constant.COMA_STRING;
import static com.inttra.mercury.subscriptions.model.Constant.COMPANY;
import static com.inttra.mercury.subscriptions.model.Constant.EDI_ID;
import static com.inttra.mercury.subscriptions.model.Constant.FOR_CARRIER;
import static com.inttra.mercury.subscriptions.model.Constant.FTP_ID;
import static com.inttra.mercury.subscriptions.model.Constant.EMPTY_STRING;
import static com.inttra.mercury.subscriptions.model.Constant.NEW_LINE;
import static com.inttra.mercury.subscriptions.model.Constant.NEW_LINE_TAB;
import static com.inttra.mercury.subscriptions.model.Constant.OPEN_BRACKET;
import static com.inttra.mercury.subscriptions.model.Constant.SPACE_STRING;

public class SubscriptionHelper {

    public static Object getSubscriptionDetail(Subscription subscription, String ediInformation, String aperakEDIInformation) {
        switch (subscription.getModuleType()) {
            case BillOfLading:
                return SubscriptionBillOfLadingDetail.buildWithSubscription(subscription, ediInformation, aperakEDIInformation).build();
            case Booking:
                return SubscriptionBookingDetail.buildWithSubscription(subscription, ediInformation, aperakEDIInformation).build();
            case ContainerEvent:
                return SubscriptionContainerEventDetail.buildWithSubscription(subscription, ediInformation, aperakEDIInformation).build();
            case OceanSchedule:
                return SubscriptionOceanScheduleDetail.buildWithSubscription(subscription, ediInformation, aperakEDIInformation).build();
            case ShippingInstruction:
                return SubscriptionShippingInstructionDetail.buildWithSubscription(subscription, ediInformation, aperakEDIInformation).build();
            case Network:
                return SubscriptionNetworkDetail.buildWithSubscription(subscription, ediInformation, aperakEDIInformation).build();
            case InternalSystems:
                return SubscriptionInternalSystemsDetail.buildWithSubscription(subscription, ediInformation, aperakEDIInformation).build();
            default:
                throw new IllegalArgumentException("Invalid module type " + subscription.getModuleType());
        }
    }


    public static Class<?> getSubscriptionDetailClass(ModuleType moduleType) {
        switch (moduleType) {
            case BillOfLading:
                return SubscriptionBillOfLadingDetail.class;
            case Booking:
                return SubscriptionBookingDetail.class;
            case ContainerEvent:
                return SubscriptionContainerEventDetail.class;
            case OceanSchedule:
                return SubscriptionOceanScheduleDetail.class;
            case ShippingInstruction:
                return SubscriptionShippingInstructionDetail.class;
            case Network:
                return SubscriptionNetworkDetail.class;
            case InternalSystems:
                return SubscriptionInternalSystemsDetail.class;
            default:
                throw new IllegalArgumentException("Invalid module type " + moduleType);
        }
    }

    @JsonIgnore
    public static String getType(Subscription subscription) {
        return (Strings.isNullOrEmpty(subscription.getGroupName())) ? "ACER" : "AER";
    }

    @JsonIgnore
    public static String getIdentifierType(Subscription subscription) {
        if (subscription.getInttraCompanyId() != null && subscription.getInttraCompanyId() > 0) {
            return COMPANY;
        } else if (!Strings.isNullOrEmpty(subscription.getEdiId())) {
            return EDI_ID;
        } else if (!Strings.isNullOrEmpty(subscription.getFtpId())) {
            return FTP_ID;
        }
        return EMPTY_STRING;
    }

    @JsonIgnore
    public static String getIdentifierValue(Subscription subscription) {
        if (subscription.getInttraCompanyId() != null && subscription.getInttraCompanyId() > 0) {
            return String.valueOf(subscription.getInttraCompanyId());
        } else if (!Strings.isNullOrEmpty(subscription.getEdiId())) {
            return subscription.getEdiId();
        } else if (!Strings.isNullOrEmpty(subscription.getFtpId())) {
            return subscription.getFtpId();
        }
        return EMPTY_STRING;
    }

    @JsonIgnore
    public static String getActive(Subscription subscription) {
        return subscription.getActiveFlag() ? "Yes" : "No";
    }

    @JsonIgnore
    public static String getPreferences(Subscription subscription) {
        if (null == subscription.getPreferences() || subscription.getPreferences().isEmpty()) {
            return EMPTY_STRING;
        }

        return subscription.getPreferences().keySet().stream()
                .map(key -> key + COLON_STRING + subscription.getPreferences().get(key))
                .collect(Collectors.joining(COMA_STRING + NEW_LINE_TAB));
    }


    @JsonIgnore
    public static String getCondition(Subscription subscription, TargetType targetType) {
        if (null == subscription.getConditions() || subscription.getConditions().isEmpty()) {
            return EMPTY_STRING;
        }

        List<Condition> conditionList = subscription.getConditions().stream()
                .filter(item -> item.getTargetType().equals(targetType))
                .collect(Collectors.toList());
        return conditionList.stream()
                .map(item -> item.getValueType().name()
                            + SPACE_STRING
                            + item.getOperator().name()
                            + OPEN_BRACKET
                            + item.getValues().stream()
                                .map(String::valueOf)
                                .collect(Collectors.joining(COMA_STRING))
                            + CLOSE_BRACKET)
                .collect(Collectors.joining(COMA_STRING + NEW_LINE));
    }

    @JsonIgnore
    public static String getAction(Subscription subscription, ActionType actionType) {
        if (null == subscription.getActions() || subscription.getActions().isEmpty()) {
            return EMPTY_STRING;
        }
        List<Action> actionList = subscription.getActions().stream()
                                    .filter(item -> item.getActionType().equals(actionType))
                                    .collect(Collectors.toList());
        return actionList.stream().map(Action::getRefId).collect(Collectors.joining(COMA_STRING + NEW_LINE));
    }

    public static String getCustomization(Subscription subscription) {
        if (null == subscription.getCustomizations() || subscription.getCustomizations().isEmpty()) {
            return EMPTY_STRING;
        }

        return subscription.getCustomizations().stream()
                .map(item -> {
                    String carrierSCAC = item.getCarrierSCACs().stream().collect(Collectors.joining(COMA_STRING));
                    return carrierSCAC.isEmpty() ? item.getName()
                                                 : item.getName() + FOR_CARRIER + OPEN_BRACKET + carrierSCAC + CLOSE_BRACKET;
                })
                .collect(Collectors.joining(COMA_STRING + NEW_LINE));
    }
}
