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
public class SubscriptionBookingDetail {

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

    @Column(index = 12, header = "Condition-Booker", columnWidth = 40)
    private String conditionBooker;

    @Column(index = 13, header = "Condition-Booker Location", columnWidth = 40)
    private String conditionBookerLocation;

    @Column(index = 14, header = "Condition-Booking Office", columnWidth = 40)
    private String conditionBookingOffice;

    @Column(index = 15, header = "Condition-Booking State", columnWidth = 40)
    private String conditionBookingState;

    @Column(index = 16, header = "Condition-Is DGS Booking", columnWidth = 40)
    private String conditionIsDGSBooking;

    @Column(index = 17, header = "Condition-Booking Source", columnWidth = 40)
    private String conditionBookingSource;

    @Column(index = 18, header = "Condition-Booking Originated Channel", columnWidth = 40)
    private String conditionBookingOriginatedChannel;

    @Column(index = 19, header = "Condition-IDP Provider", columnWidth = 40)
    private String conditionIDPProvider;

    @Column(index = 20, header = "Condition-Cargo Type", columnWidth = 40)
    private String conditionCargoType;

    @Column(index = 21, header = "Condition-Shipper", columnWidth = 40)
    private String conditionShipper;

    @Column(index = 22, header = "Condition-Notify Party", columnWidth = 40)
    private String conditionNotifyParty;

    @Column(index = 23, header = "Condition-Transaction Party", columnWidth = 40)
    private String conditionTransactionParty;

    @Column(index = 24, header = "Condition-Transaction Party WO 4F", columnWidth = 40)
    private String conditionTransactionPartyWO4F;

    @Column(index = 25, header = "Condition-Carrier", columnWidth = 40)
    private String conditionCarrier;

    @Column(index = 26, header = "Condition-Company Location", columnWidth = 40)
    private String conditionCompanyLocation;

    @Column(index = 27, header = "Condition-Webhook", columnWidth = 40)
    private String conditionWebhook;

    @Column(index = 28, header = "Condition-Watermill", columnWidth = 40)
    private String conditionWatermill;

    @Column(index = 29, header = "Condition-Aperak Watermill", columnWidth = 40)
    private String conditionAperakWatermill;

    @Column(index = 30, header = "Email", columnWidth = 40)
    private String email;

    @Column(index = 31, header = "Error Email", columnWidth = 40)
    private String errorEmail;

    @Column(index = 32, header = "EDI(IPFID)", columnWidth = 40)
    private String edi;

    @Column(index = 33, header = "Aperak(IPFID)", columnWidth = 40)
    private String aperakEdi;

    @Column(index = 34, header = "Customization", columnWidth = 40)
    private String customization;

    @Column(index = 35, header = "Preferences", columnWidth = 40)
    private String preferences;

    @JsonIgnore
    public static SubscriptionBookingDetailBuilder buildWithSubscription(Subscription subscription) {
        return SubscriptionBookingDetail.builder()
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
                .conditionBooker(SubscriptionHelper.getCondition(subscription, TargetType.BOOKER))
                .conditionBookerLocation(SubscriptionHelper.getCondition(subscription, TargetType.BOOKERS_LOCATION))
                .conditionBookingOffice(SubscriptionHelper.getCondition(subscription, TargetType.BOOKING_OFFICE))
                .conditionBookingState(SubscriptionHelper.getCondition(subscription, TargetType.BOOKING_STATE))
                .conditionIsDGSBooking(SubscriptionHelper.getCondition(subscription, TargetType.IS_DGS_BOOKING))
                .conditionBookingSource(SubscriptionHelper.getCondition(subscription, TargetType.BOOKING_SOURCE))
                .conditionBookingOriginatedChannel(SubscriptionHelper.getCondition(subscription, TargetType.BOOKING_ORIGINATED_CHANNEL))
                .conditionIDPProvider(SubscriptionHelper.getCondition(subscription, TargetType.IDP_PROVIDER))
                .conditionCargoType(SubscriptionHelper.getCondition(subscription, TargetType.CARGO_TYPE))
                .conditionShipper(SubscriptionHelper.getCondition(subscription, TargetType.SHIPPER))
                .conditionNotifyParty(SubscriptionHelper.getCondition(subscription, TargetType.NOTIFY_PARTY))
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
