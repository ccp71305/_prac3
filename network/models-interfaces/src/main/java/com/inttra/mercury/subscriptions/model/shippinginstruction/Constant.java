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
                        .build(),
                Preference.builder().attName("house_bill_indicator").attDisplayName("House Bill Indicator")
                        .preferenceName("SI_PREFERENCE_GRP_INCLUDE_FIELDS_HBL_INDICATOR")
                        .preferenceDisplayName("SI_PREFERENCE_GRP_INCLUDE_FIELDS_HBL_INDICATOR")
                        .build(),
                Preference.builder().attName("goods_delivered_to_eu_indicator").attDisplayName("Goods Delivered To EU Indicator")
                        .preferenceName("SI_PREFERENCE_GRP_INCLUDE_FIELDS_GOODS_DELIVERED_TO_EU_INDICATOR")
                        .preferenceDisplayName("SI_PREFERENCE_GRP_INCLUDE_FIELDS_GOODS_DELIVERED_TO_EU_INDICATOR")
                        .build(),
                Preference.builder().attName("structured_address_elements").attDisplayName("Structured Address Elements")
                        .preferenceName("SI_PREFERENCE_GRP_INCLUDE_FIELDS_STRUCTURED_ADDRESS_ELEMENTS")
                        .preferenceDisplayName("SI_PREFERENCE_GRP_INCLUDE_FIELDS_STRUCTURED_ADDRESS_ELEMENTS")
                        .build(),
                Preference.builder().attName("warehouse_keeper").attDisplayName("WareHouse Keeper")
                        .preferenceName("SI_PREFERENCE_GRP_INCLUDE_FIELDS_WAREHOUSE_KEEPER")
                        .preferenceDisplayName("SI_PREFERENCE_GRP_INCLUDE_FIELDS_WAREHOUSE_KEEPER")
                        .build(),
                Preference.builder().attName("actual_notify_party").attDisplayName("Actual Notify Party")
                        .preferenceName("SI_PREFERENCE_GRP_INCLUDE_FIELDS_ACTUAL_NOTIFY_PARTY")
                        .preferenceDisplayName("SI_PREFERENCE_GRP_INCLUDE_FIELDS_ACTUAL_NOTIFY_PARTY")
                        .build(),
                Preference.builder().attName("cargo_party_communications").attDisplayName("Cargo Party Communications")
                        .preferenceName("SI_PREFERENCE_GRP_INCLUDE_FIELDS_CARGO_PARTY_COMMUNICATIONS")
                        .preferenceDisplayName("SI_PREFERENCE_GRP_INCLUDE_FIELDS_CARGO_PARTY_COMMUNICATIONS")
                        .build()
        );

        SHIPPING_INSTRUCTION_GROUPED_PREFERENCES  =  Arrays.asList(
          GroupedPreference.builder()
                  .groupName("SI_PREFERENCE_INCLUDE_IN_CARRIER_EDI")
                  .groupDisplayName("SI_PREFERENCE_INCLUDE_IN_CARRIER_EDI")
                  .preferences(shippingInstructionPreferences)
                  .build()
        );
    }
}
