package com.inttra.mercury.subscriptions.model.export;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.google.common.base.Strings;
import com.inttra.mercury.subscriptions.model.Condition;
import com.inttra.mercury.subscriptions.model.ModuleType;
import com.inttra.mercury.subscriptions.model.Subscription;
import com.inttra.mercury.subscriptions.model.TargetType;

import java.util.List;
import java.util.stream.Collectors;

import static com.inttra.mercury.subscriptions.model.Constant.COMA_STRING;
import static com.inttra.mercury.subscriptions.model.Constant.COMPANY;
import static com.inttra.mercury.subscriptions.model.Constant.EDI_ID;
import static com.inttra.mercury.subscriptions.model.Constant.FTP_ID;
import static com.inttra.mercury.subscriptions.model.Constant.EMPTY_STRING;
import static com.inttra.mercury.subscriptions.model.Constant.NEW_LINE;

public class SubscriptionHelper {

    public static Object getSubscriptionDetail(Subscription subscription) {
        switch (subscription.getModuleType()) {
            case BillOfLading:
                return SubscriptionBillOfLadingDetail.buildWithSubscription(subscription).build();
            case Booking:
                return SubscriptionBookingDetail.buildWithSubscription(subscription).build();
            case ContainerEvent:
                return SubscriptionContainerEventDetail.buildWithSubscription(subscription).build();
            case OceanSchedule:
                return SubscriptionOceanScheduleDetail.buildWithSubscription(subscription).build();
            case ShippingInstruction:
                return SubscriptionShippingInstructionDetail.buildWithSubscription(subscription).build();
            case Network:
                return SubscriptionNetworkDetail.buildWithSubscription(subscription).build();
            case InternalSystems:
                return SubscriptionInternalSystemsDetail.buildWithSubscription(subscription).build();
            case WebBL:
                return SubscriptionWebBLDetail.buildWithSubscription(subscription).build();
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
            case WebBL:
                return  SubscriptionWebBLDetail.class;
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
                .map(key -> String.format("%s: %s", key, subscription.getPreferences().get(key)))
                .collect(Collectors.joining(COMA_STRING + NEW_LINE));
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
                .map(item -> String.format("%s %s (%s)" , item.getValueType().name(), item.getOperator().name(),
                            item.getValues().stream().map(String::valueOf).collect(Collectors.joining(COMA_STRING))))
                .collect(Collectors.joining(COMA_STRING + NEW_LINE));
    }

    public static String getCustomization(Subscription subscription) {
        if (null == subscription.getCustomizations() || subscription.getCustomizations().isEmpty()) {
            return EMPTY_STRING;
        }

        return subscription.getCustomizations().stream()
                .map(item -> {
                    String carrierSCAC = item.getCarrierSCACs().stream().collect(Collectors.joining(COMA_STRING));
                    return carrierSCAC.isEmpty() ? item.getName()
                                                 : String.format("%s for (%s)", item.getName(), carrierSCAC);
                })
                .collect(Collectors.joining(COMA_STRING + NEW_LINE));
    }

    public static String getIPFAction(String ipfId, String mftId, String ediId, String formatDescription, String map) {
        return String.format("IPF ID(%s) MFT ID(%s) EDI ID(%s) Format Description(%s) MAP(%s)",
                ipfId, mftId, ediId, formatDescription, map);
    }
    public static String getSIAction(String ediId, String envelope) {
        return String.format("EDI ID(%s) Envelope(%s)", ediId, envelope);
    }

    public static String joiningWithComma(List<String> values) {
        return values.stream().collect(Collectors.joining(COMA_STRING + NEW_LINE));
    }

    public static String getWebhook(Subscription subscription) {
        return subscription.getWebhookActions().stream()
                .map(item -> getWebhookAction(item.getRefId(), item.getHeaders(), item.getParameters()))
                .collect(Collectors.joining(COMA_STRING + NEW_LINE));
    }

    private static String getWebhookAction(String refId, List<String> headers, List<String> parameters) {
        String result = refId;

        if (!headers.isEmpty()) {
            result = result + String.format(" (Headers: %s)", headers.stream().collect(Collectors.joining(COMA_STRING)));
        }

        if (!parameters.isEmpty()) {
            result = result + String.format(" (Parameters: %s) ", parameters.stream().collect(Collectors.joining(COMA_STRING)));
        }

        return result;
    }

    public static String getWatermill(Subscription subscription) {
        return subscription.getWatermillActions().stream()
                .map(item -> getWebhookAction(item.getRefId(), item.getHeaders(), item.getParameters()))
                .collect(Collectors.joining(COMA_STRING + NEW_LINE));
    }

    public static String getAperakWatermill(Subscription subscription) {
        return subscription.getAperakWatermillActions().stream()
                .map(item -> getWebhookAction(item.getRefId(), item.getHeaders(), item.getParameters()))
                .collect(Collectors.joining(COMA_STRING + NEW_LINE));
    }
}

