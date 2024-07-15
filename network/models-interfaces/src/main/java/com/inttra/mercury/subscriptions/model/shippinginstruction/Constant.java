package com.inttra.mercury.subscriptions.model.shippinginstruction;

import com.inttra.mercury.subscriptions.model.GroupedPreference;
import com.inttra.mercury.subscriptions.model.Preference;

import java.util.Arrays;
import java.util.List;

public class Constant {
    public static List<GroupedPreference> SHIPPING_INSTRUCTION_GROUPED_PREFERENCES;

    static {
        List<Preference> shippingInstructionPreferences  = Arrays.asList(
                Preference.builder().attName("buyer").attDisplayName("Buyer")
                        .preferenceName("SI_PREFERENCE_GRP_INCLUDE_FIELDS_BUYER")
                        .preferenceDisplayName("SI_PREFERENCE_GRP_INCLUDE_FIELDS_BUYER")
                        .build(),
                Preference.builder().attName("seller").attDisplayName("Seller")
                        .preferenceName("SI_PREFERENCE_GRP_INCLUDE_FIELDS_SELLER")
                        .preferenceDisplayName("SI_PREFERENCE_GRP_INCLUDE_FIELDS_SELLER")
                        .build(),
                Preference.builder().attName("ics2_ens_filer").attDisplayName("ICS2 ENS Filer")
                        .preferenceName("SI_PREFERENCE_GRP_INCLUDE_FIELDS_ICS2_ENS_FILER")
                        .preferenceDisplayName("SI_PREFERENCE_GRP_INCLUDE_FIELDS_ICS2_ENS_FILER")
                        .build(),
                Preference.builder().attName("house_bill_number").attDisplayName("House Bill Number")
                        .preferenceName("SI_PREFERENCE_GRP_INCLUDE_FIELDS_HOUSE_BILL_NUMBER")
                        .preferenceDisplayName("SI_PREFERENCE_GRP_INCLUDE_FIELDS_HOUSE_BILL_NUMBER")
                        .build(),
                Preference.builder().attName("supplementary_declarant_eori").attDisplayName("Supplementary Declarant EORI")
                        .preferenceName("SI_PREFERENCE_GRP_INCLUDE_FIELDS_SUPP_DECLARANT_EORI")
                        .preferenceDisplayName("SI_PREFERENCE_GRP_INCLUDE_FIELDS_SUPP_DECLARANT_EORI")
                        .build()
        );

        SHIPPING_INSTRUCTION_GROUPED_PREFERENCES  =  Arrays.asList(
          GroupedPreference.builder()
                  .groupName("SI_PREFERENCE_ICS2_FIELDS_TO_CARRIER")
                  .groupDisplayName("SI_PREFERENCE_ICS2_FIELDS_TO_CARRIER")
                  .preferences(shippingInstructionPreferences)
                  .build()
        );
    }
}
