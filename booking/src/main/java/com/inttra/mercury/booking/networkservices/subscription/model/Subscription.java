package com.inttra.mercury.booking.networkservices.subscription.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.condition.ConditionOperator;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.inttra.mercury.booking.networkservices.subscription.model.SubscriptionPreferences.CONCATENATE_HDR_PARTYNAMES;
import static com.inttra.mercury.booking.networkservices.subscription.model.SubscriptionPreferences.CONVERTCONTAINERCODES;
import static com.inttra.mercury.booking.networkservices.subscription.model.SubscriptionPreferences.INCLUDEHTMLATTACHMENT;
import static com.inttra.mercury.booking.networkservices.subscription.model.SubscriptionPreferences.REMOVEACCENTCHARACTERS;
import static com.inttra.mercury.booking.networkservices.subscription.model.SubscriptionPreferences.REMOVENEWLINECHARACTERS;


@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Subscription {
    private String hashKey;
    private Integer inttraCompanyId;
    private String ediId;
    private String moduleType;
    private String name;
    private String groupName;
    private Integer priority;
    private List<Condition> conditions;
    private ConditionOperator conditionOperator;
    private List<Action> actions;
    private Map<String, String> preferences;
    private Boolean activeFlag;
    private List<Customization> customizations;

    public List<Action> getEDIActions(){
        return actions.stream()
                .filter(action -> action.getActionType().equals(ActionType.EDI))
                .collect(Collectors.toList());
    }

    public List<Action> getEDIAndSQSActions(){
        return actions.stream()
                .filter(action -> (action.getActionType().equals(ActionType.EDI) ||action.getActionType().equals(ActionType.EDI_WEBHOOK) ||action.getActionType().equals(ActionType.SQS)))
                .collect(Collectors.toList());
    }

    public List<Action> getEmailActions(){
        return  actions.stream()
                .filter(action -> action.getActionType().equals(ActionType.EMAIL))
                .collect(Collectors.toList());
    }

    public List<Action> getErrorEmailActions(){
        return  actions.stream()
                .filter(action -> action.getActionType().equals(ActionType.ERROR_EMAIL))
                .collect(Collectors.toList());
    }

    public boolean isConvertContainerCodes() {
        boolean result = false;
        try {
            String convertContainerCodes = preferences.get(CONVERTCONTAINERCODES.getCode());
            if (convertContainerCodes != null) {
                result = Boolean.valueOf(convertContainerCodes);
            }
        } catch (Exception ex){
            result = false;
        }
        return result;
    }

    public List<Action> getAperakActions(){
        return actions.stream()
                .filter(action -> action.getActionType().equals(ActionType.APERAK_EDI))
                .collect(Collectors.toList());
    }

    public boolean hasWatermillAperak() {

        return actions.stream().anyMatch(action->action.getActionType()==ActionType.APERAK_WATERMILL);
    }

    public List<Action> getWatermillAperakActions() {

        return actions.stream().filter(action->action.getActionType()==ActionType.APERAK_WATERMILL)
                .collect(Collectors.toList());

    }

    public ConditionOperator getConditionOperator() {
        return conditionOperator == null ? ConditionOperator.AND : conditionOperator;
    }

    public Boolean getActiveFlag() {
        return activeFlag == null ? true : activeFlag;
    }

    public List<Action> getWebHookActions() {
        return actions.stream()
                .filter(action -> action.getActionType().equals(ActionType.WEBHOOK))
                .collect(Collectors.toList());
    }

    public boolean concatenateHeaderPartyNames() {
        boolean result = false;
        try {
            String concatenateHdrPartyName = preferences.get(CONCATENATE_HDR_PARTYNAMES.getCode());
            if (concatenateHdrPartyName != null) {
                result = Boolean.valueOf(concatenateHdrPartyName);
            }
        } catch (Exception ex){
            result = false;
        }
        return result;
    }

    public boolean isIncludeHTMLAttachment() {
        boolean result = false;
        try {
            String includeHTMLAttachment = preferences.get(INCLUDEHTMLATTACHMENT.getCode());
            if (includeHTMLAttachment != null) {
                result = Boolean.valueOf(includeHTMLAttachment);
            }
        } catch (Exception ex){
            result = false;
        }
        return result;
    }

    public boolean isRemoveAccentCharacters() {
        boolean result = false;
        try {
            String removeAccentCharacters = preferences.get(REMOVEACCENTCHARACTERS.getCode());
            if (removeAccentCharacters != null) {
                result = Boolean.valueOf(removeAccentCharacters);
            }
        } catch (Exception ex){
            result = false;
        }
        return result;
    }

    public boolean isRemoveNewLineCharacters() {
        boolean result = false;
        try {
            String removeNewLineCharacters = preferences.get(REMOVENEWLINECHARACTERS.getCode());
            if (removeNewLineCharacters != null) {
                result = Boolean.valueOf(removeNewLineCharacters);
            }
        } catch (Exception ex){
            result = false;
        }
        return result;
    }
    
    public boolean isPreferenceEnabled(SubscriptionPreferences subscriptionPreferences) {
        if (preferences != null && !preferences.isEmpty() && subscriptionPreferences != null) {
            return preferences.get(subscriptionPreferences.getCode()) != null ?
                Boolean.valueOf(preferences.get(subscriptionPreferences.getCode())) : false;
        } else 
            return false;
    }

    public boolean isPreferred(SubscriptionPreferences preference){
        boolean result = false;
        try {
            String preferenceValue = preferences.get(preference.getCode());
            if (preferenceValue != null) {
                result = Boolean.valueOf(preferenceValue);
            }
        } catch (Exception ex){
            result = false;
        }
        return result;
    }
    public List<Condition> getConditions()  {
        return  this.conditions == null  ? Collections.emptyList() : this.conditions;
    }
    public List<String> getPreferenceMultiSelectValues(SubscriptionPreferences subscriptionPreference) {
        if (preferences != null && !preferences.isEmpty() && subscriptionPreference != null) {
            return preferences.get(subscriptionPreference.getCode()) != null ?
                    List.of(preferences.get(subscriptionPreference.getCode()).split(",")): Collections.emptyList();
        } else
            return Collections.emptyList();
    }
}
