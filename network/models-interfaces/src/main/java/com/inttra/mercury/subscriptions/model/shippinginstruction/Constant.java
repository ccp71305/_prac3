package com.inttra.mercury.subscriptions.model.shippinginstruction;

import com.fasterxml.jackson.core.type.TypeReference;
import com.inttra.mercury.subscriptions.model.GroupedPreference;
import com.inttra.mercury.subscriptions.model.Preference;
import com.inttra.mercury.util.ResourceHelper;
import lombok.extern.slf4j.Slf4j;

import java.util.Arrays;
import java.util.List;

@Slf4j
public class Constant {

    private static final String PREF_IN_CARRIER_EDI_JSON = "subscriptions/shippinginstructions/preferences/grouped_in_carrier_edi.json";
    private static final String PREF_SUPPRESS_TO_FTX_JSON = "subscriptions/shippinginstructions/preferences/grouped_suppress_to_ftx.json";
    private static final String PREF_STANDARD_PREFERENCES_JSON = "subscriptions/shippinginstructions/preferences/standard_preferences.json";
    public static List<GroupedPreference> SHIPPING_INSTRUCTION_GROUPED_PREFERENCES;
    public static List<Preference> SHIPPING_INSTRUCTION_PREFERENCES;

    static {
        try {
            SHIPPING_INSTRUCTION_PREFERENCES = ResourceHelper.getJsonResource(PREF_STANDARD_PREFERENCES_JSON, new TypeReference<List<Preference>>() {});
            SHIPPING_INSTRUCTION_GROUPED_PREFERENCES  =  Arrays.asList(
                    GroupedPreference.builder()
                            .groupName("SI_PREFERENCE_INCLUDE_IN_CARRIER_EDI")
                            .groupDisplayName("SI_PREFERENCE_INCLUDE_IN_CARRIER_EDI")
                            .preferences(ResourceHelper.getJsonResource(PREF_IN_CARRIER_EDI_JSON, new TypeReference<List<Preference>>() {}))
                            .build(),
                    GroupedPreference.builder()
                            .groupName("SI_PREFERENCE_EDI_SUPPRESS_TO_FTX")
                            .groupDisplayName("SI_PREFERENCE_EDI_SUPPRESS_TO_FTX")
                            .preferences(ResourceHelper.getJsonResource(PREF_SUPPRESS_TO_FTX_JSON, new TypeReference<List<Preference>>() {}))
                            .build()
            );

        } catch (Exception e) {
            log.error("Error loading preferences", e);
            throw new RuntimeException(e);
        }
    }
}
