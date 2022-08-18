package com.inttra.mercury.visibility.inbound.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.inttra.mercury.visibility.common.networkservices.integrationprofile.model.IntegrationProfile;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.model.IntegrationProfileFormat;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Action;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Subscription;
import com.inttra.mercury.visibility.inbound.model.core.CoreContainerEventSubscription;
import com.inttra.mercury.visibility.inbound.model.core.NetworkServicesPreferenceToCoreServiceAttribute;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonPropertyOrder({
        "coreContainerEventSubscription",
        "coreContainerEventPreferences",
        "integrationProfileId",
        "integrationProfileFormatId",
        "subscriptionHashKey",
        "subscriptionActions",
        "subscriptionPreferences",
        "migrationStatusDescription",
        "successFulMigrationStatus"})
public class ContainerEventMigrationDetail {

    private CoreContainerEventSubscription coreContainerEventSubscription;
    private Map<NetworkServicesPreferenceToCoreServiceAttribute, List<String>>  coreContainerEventPreferences;
    @JsonIgnore
    private IntegrationProfile integrationProfile;
    @JsonIgnore
    private IntegrationProfileFormat integrationProfileFormat;
    @JsonIgnore
    private Subscription subscription;
    private String detailMigrationStatusDescription;
    private Boolean detailSuccessFulMigrationStatus;

    public Integer getIntegrationProfileId() {
        return (integrationProfile != null)
                ? integrationProfile.getIntegrationProfileId()
                : null;
    }

    public Integer getIntegrationProfileFormatId() {
        return (integrationProfileFormat != null)
                ? integrationProfileFormat.getIntegrationProfileFormatId()
                : null;
    }

    public String getSubscriptionHashKey() {
        return (subscription != null)
                ? subscription.getHashKey()
                : null;
    }

    public List<Action> getSubscriptionActions() {
        return (subscription != null)
                ? subscription.getEDIActions()
                : null;
    }

    public Map<String, String> getSubscriptionPreferences() {
        return (subscription != null)
                ? subscription.getPreferences()
                : null;
    }

}
