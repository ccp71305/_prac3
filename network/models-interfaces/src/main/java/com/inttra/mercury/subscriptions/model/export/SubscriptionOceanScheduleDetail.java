package com.inttra.mercury.subscriptions.model.export;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.excel.impl.Column;
import com.inttra.mercury.subscriptions.model.Subscription;
import com.inttra.mercury.subscriptions.model.TargetType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SubscriptionOceanScheduleDetail {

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

    @Column(index = 6, header = "Group Name", columnWidth = 10)
    private String groupName;

    @Column(index = 7, header = "Condition Operator", columnWidth = 20)
    private String conditionOperator;

    @Column(index = 8, header = "Condition-Context Code", columnWidth = 40)
    private String conditionContextCode;

    @Column(index = 9, header = "Condition-Requester", columnWidth = 40)
    private String conditionRequester;

    @Column(index = 10, header = "Condition-PLOR", columnWidth = 40)
    private String conditionPLOR;

    @Column(index = 11, header = "Condition-POL", columnWidth = 40)
    private String conditionPOL;

    @Column(index = 12, header = "Condition-Notify Party", columnWidth = 40)
    private String conditionNotifyParty;

    @Column(index = 13, header = "Condition-Port Pair Combination", columnWidth = 40)
    private String conditionPortPairCombination;

    @Column(index = 14, header = "Condition-Transaction Party", columnWidth = 40)
    private String conditionTransactionParty;

    @Column(index = 15, header = "Condition-Transaction Party WO 4F", columnWidth = 40)
    private String conditionTransactionPartyWO4F;

    @Column(index = 16, header = "Condition-Carrier", columnWidth = 40)
    private String conditionCarrier;

    @Column(index = 17, header = "Condition-Company Location", columnWidth = 40)
    private String conditionCompanyLocation;

    @Column(index = 18, header = "Condition-Webhook", columnWidth = 40)
    private String conditionWebhook;

    @Column(index = 19, header = "Condition-Watermill", columnWidth = 40)
    private String conditionWatermill;

    @Column(index = 20, header = "Condition-Aperak Watermill", columnWidth = 40)
    private String conditionAperakWatermill;

    @Column(index = 21, header = "Email", columnWidth = 40)
    private String email;

    @Column(index = 22, header = "Error Email", columnWidth = 40)
    private String errorEmail;

    @Column(index = 23, header = "EDI(IPFID)", columnWidth = 40)
    private String edi;

    @Column(index = 24, header = "Aperak(IPFID)", columnWidth = 40)
    private String aperakEdi;

    @Column(index = 25, header = "Customization", columnWidth = 40)
    private String customization;

    @Column(index = 26, header = "Preferences", columnWidth = 40)
    private String preferences;

    @JsonIgnore
    public static SubscriptionOceanScheduleDetailBuilder buildWithSubscription(Subscription subscription) {
        return SubscriptionOceanScheduleDetail.builder()
                .type(SubscriptionHelper.getType(subscription))
                .identifierType(SubscriptionHelper.getIdentifierType(subscription))
                .identifierValue(SubscriptionHelper.getIdentifierValue(subscription))
                .subscriptionName(subscription.getName())
                .active(SubscriptionHelper.getActive(subscription))
                .priority(String.valueOf(subscription.getPriority()))
                .groupName(subscription.getGroupName())
                .conditionOperator(subscription.getConditionOperator().name())
                .conditionContextCode(SubscriptionHelper.getCondition(subscription, TargetType.CONTEXT_CODE))
                .conditionRequester(SubscriptionHelper.getCondition(subscription, TargetType.REQUESTER))
                .conditionPLOR(SubscriptionHelper.getCondition(subscription, TargetType.PLACE_OF_RECEIPT))
                .conditionPOL(SubscriptionHelper.getCondition(subscription, TargetType.PORT_OF_LOAD))
                .conditionNotifyParty(SubscriptionHelper.getCondition(subscription, TargetType.NOTIFY_PARTY))
                .conditionPortPairCombination(SubscriptionHelper.getCondition(subscription, TargetType.PORT_PAIR_COMBINATION))
                .conditionTransactionParty(SubscriptionHelper.getCondition(subscription, TargetType.TRANSACTION_PARTY))
                .conditionTransactionPartyWO4F(SubscriptionHelper.getCondition(subscription, TargetType.TRANSACTION_PARTY_WO_4F))
                .conditionCarrier(SubscriptionHelper.getCondition(subscription, TargetType.CARRIER))
                .conditionCompanyLocation(SubscriptionHelper.getCondition(subscription, TargetType.COMPANY_LOCATION))
                .conditionWebhook(SubscriptionHelper.getWebhook(subscription))
                .conditionWatermill(SubscriptionHelper.getWatermill(subscription))
                .conditionAperakWatermill(SubscriptionHelper.getAperakWatermill(subscription))
                .email(SubscriptionHelper.joiningWithComma(subscription.getEmails()))
                .errorEmail(SubscriptionHelper.joiningWithComma(subscription.getErrorEmail()))
                .edi(SubscriptionHelper.joiningWithComma(subscription.getEdiIdDescription()))
                .aperakEdi(SubscriptionHelper.joiningWithComma(subscription.getAperakEdiIdDescription()))
                .customization(SubscriptionHelper.getCustomization(subscription))
                .preferences(SubscriptionHelper.getPreferences(subscription));
    }
}
