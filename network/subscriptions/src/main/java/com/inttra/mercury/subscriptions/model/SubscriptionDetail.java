package com.inttra.mercury.subscriptions.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.google.common.base.Strings;
import com.inttra.mercury.excel.impl.Column;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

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

    @Column(index = 3, header = "Subscription Name", columnWidth = 15)
    private String subscriptionName;

    @Column(index = 4, header = "Priority", columnWidth = 15)
    private String priority;

    @Column(index = 5, header = "Active", columnWidth = 15)
    private String active;

    @Column(index = 6, header = "Preferences", columnWidth = 15)
    private String preferences;


    @JsonIgnore
    public static SubscriptionDetailBuilder buildWithSubscription(Subscription subscription) {
        //.type(this.getType(subscription))
        return SubscriptionDetail.builder()
                .type("ACER")
                .subscriptionName(subscription.getName())
                .active(subscription.getActiveFlag().toString())
                .identifierType("Company")
                .identifierValue(String.valueOf(subscription.getInttraCompanyId()))
                .preferences("preference")
                .priority(String.valueOf(subscription.getPriority()));
    }

    @JsonIgnore
    public String getType(Subscription subscription) {
        return (Strings.isNullOrEmpty(subscription.getGroupName())) ? "ACER" : "AER";
    }
}
