package com.inttra.mercury.subscriptions.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.google.common.base.Strings;
import com.inttra.mercury.excel.impl.Column;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import static com.inttra.mercury.subscriptions.model.Constant.CLOSE_BRACKET;
import static com.inttra.mercury.subscriptions.model.Constant.COLON_STRING;
import static com.inttra.mercury.subscriptions.model.Constant.COMA_STRING;
import static com.inttra.mercury.subscriptions.model.Constant.COMPANY;
import static com.inttra.mercury.subscriptions.model.Constant.EDI_ID;
import static com.inttra.mercury.subscriptions.model.Constant.FTP_ID;
import static com.inttra.mercury.subscriptions.model.Constant.EMPTY_STRING;
import static com.inttra.mercury.subscriptions.model.Constant.NEW_LINE;
import static com.inttra.mercury.subscriptions.model.Constant.NEW_LINE_TAB;
import static com.inttra.mercury.subscriptions.model.Constant.OPEN_BRACKET;
import static com.inttra.mercury.subscriptions.model.Constant.SPACE_STRING;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SubscriptionDetail {

    @Column(index = 0, header = "Type (ACER/AER)", columnWidth = 15)
    private String type;

    @Column(index = 1, header = "Identifier Type", columnWidth = 15)
    private String identifierType;

    @Column(index = 2, header = "Identifier Value", columnWidth = 15)
    private String identifierValue;

    @Column(index = 3, header = "Subscription Name", columnWidth = 30)
    private String subscriptionName;

    @Column(index = 4, header = "Active", columnWidth = 10)
    private String active;

    @Column(index = 5, header = "Priority", columnWidth = 10)
    private String priority;

    @Column(index = 6, header = "Condition Operator", columnWidth = 20)
    private String conditionOperator;

    @Column(index = 7, header = "Condition-Context Code", columnWidth = 40)
    private String conditionContextCode;

    @Column(index = 8, header = "Condition-Requester", columnWidth = 40)
    private String conditionRequester;

    @Column(index = 9, header = "Condition-PLOR", columnWidth = 40)
    private String conditionPLOR;

    @Column(index = 10, header = "Condition-POL", columnWidth = 40)
    private String conditionPOL;

    @Column(index = 11, header = "Condition-Booker", columnWidth = 40)
    private String conditionBooker;

    @Column(index = 12, header = "Condition-BookerLocation", columnWidth = 40)
    private String conditionBookerLocation;

    @Column(index = 13, header = "Condition-BookingOffice", columnWidth = 40)
    private String conditionBookingOffice;

    @Column(index = 14, header = "Email", columnWidth = 40)
    private String email;

    @Column(index = 15, header = "Error Email", columnWidth = 40)
    private String errorEmail;

    @Column(index = 16, header = "EDI(IPFID)", columnWidth = 40)
    private String edi;

    @Column(index = 17, header = "Aperak(IPFID)", columnWidth = 40)
    private String aperakEdi;

    @Column(index = 18, header = "Preferences", columnWidth = 40)
    private String preferences;


    @JsonIgnore
    public static SubscriptionDetailBuilder buildWithSubscription(Subscription subscription) {
        return SubscriptionDetail.builder()
                .type(getType(subscription))
                .identifierType(getIdentifierType(subscription))
                .identifierValue(getIdentifierValue(subscription))
                .subscriptionName(subscription.getName())
                .active(getActive(subscription))
                .priority(String.valueOf(subscription.getPriority()))
                .conditionOperator(subscription.getConditionOperator().name())
                .conditionContextCode(getCondition(subscription, TargetType.CONTEXT_CODE))
                .conditionRequester(getCondition(subscription, TargetType.REQUESTER))
                .conditionPLOR(getCondition(subscription, TargetType.PLACE_OF_RECEIPT))
                .conditionPOL(getCondition(subscription, TargetType.PORT_OF_LOAD))
                .conditionBooker(getCondition(subscription, TargetType.BOOKER))
                .conditionBookerLocation(getCondition(subscription, TargetType.BOOKERS_LOCATION))
                .conditionBookingOffice(getCondition(subscription, TargetType.BOOKING_OFFICE))
                .email(getAction(subscription, ActionType.EMAIL))
                .errorEmail(getAction(subscription, ActionType.ERROR_EMAIL))
                .edi(getAction(subscription, ActionType.EDI))
                .aperakEdi(getAction(subscription, ActionType.APERAK_EDI))
                .preferences(getPreferences(subscription));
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

        String preference = subscription.getPreferences().keySet().stream()
                .map(key -> key + COLON_STRING + subscription.getPreferences().get(key))
                .collect(Collectors.joining(COMA_STRING + NEW_LINE_TAB));
        return preference;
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
        return actionList.stream().map(item -> item.getRefId()).collect(Collectors.joining(COMA_STRING + NEW_LINE));
    }

}
