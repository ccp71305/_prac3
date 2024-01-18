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

import static com.inttra.mercury.subscriptions.model.Constant.COMPANY;
import static com.inttra.mercury.subscriptions.model.Constant.EDI_ID;
import static com.inttra.mercury.subscriptions.model.Constant.FTP_ID;
import static com.inttra.mercury.subscriptions.model.Constant.EMPTY_STRING;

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

    @Column(index = 6, header = "Preferences", columnWidth = 40)
    private String preferences;


    @JsonIgnore
    public static SubscriptionDetailBuilder buildWithSubscription(Subscription subscription) {
        return SubscriptionDetail.builder()
                .type(getType(subscription))
                .identifierType(getIdentifierType(subscription))
                .identifierValue(getIdentifierValue(subscription))
                .subscriptionName(subscription.getName())
                .active(getActive(subscription))
                .preferences(getPreferences(subscription))
                .priority(String.valueOf(subscription.getPriority()));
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
        String preference = subscription.getPreferences().keySet().stream()
                .map(key -> key + ": " + subscription.getPreferences().get(key))
                .collect(Collectors.joining(", \n"));
        System.out.println("preference == " + preference);
        return preference;
    }

    @JsonIgnore
    public static List<Condition> getCondition(Subscription subscription, TargetType targetType) {
        return Collections.emptyList();
    }

    @JsonIgnore
    public static List<Action> getAction(Subscription subscription, ActionType actionType) {
        return Collections.emptyList();
    }

}
