package com.inttra.mercury.networkparticipant.Utils;

import com.inttra.mercury.networkparticipant.model.ModuleType;

import java.util.Arrays;
import java.util.List;

public class NetworkParticipantConstants {

        public static final List<ModuleType> DEFAULT_VISIBLE_ENTITLEMENTS = List.of(
                        ModuleType.Network,
                        ModuleType.Rates,
                        ModuleType.BillOfLading,
                        ModuleType.OceanSchedule,
                        ModuleType.Booking,
                        ModuleType.ShippingInstruction,
                        ModuleType.ContainerEvent,
                        ModuleType.VAS);

    public static final String TEMPLATE_NAME_NETWORK_PARTICIPANT_CARRIER_NOTIFICATION_EMAIL = "NetworkParticipant_CarrierNotificationEmail";
    public static final String TEMPLATE_NAME_NETWORK_PARTICIPANT_CUSTOMER_NOTIFICATION_EMAIL = "NetworkParticipant_CustomerNotificationEmail";

    public static final List<String> NETWORK_PARTICIPANT_NOTIFICATION_TEMPLATE_LIST = Arrays.asList("NetworkParticipant_CarrierNotificationEmail.json",
            "NetworkParticipant_CustomerNotificationEmail.json");

    public static final String EMAIL_PARAM_KEY_CUSTOMER_COMPANY_NAME = "customerCompanyName";
    public static final String EMAIL_PARAM_KEY_CUSTOMER_INTTRA_COMPANY_ID = "customerInttraCompanyId";
    public static final String EMAIL_PARAM_KEY_CUSTOMER_COUNTRY = "customerCountry";
    public static final String EMAIL_PARAM_KEY_CARRIER_COMPANY_NAME = "carrierCompanyName";
    public static final String EMAIL_PARAM_KEY_CUSTOMER_PRIMARY_ADDRESS = "customerPrimaryAddress";
    public static final String EMAIL_PARAM_KEY_CUSTOMER_EMAIL_ADDRESS_PROVIDED = "customerEmailAddressProvided";
    public static final String EMAIL_PARAM_KEY_CUSTOMER_EMAIL_ADDRESS = "customerEmailAddress";
    public static final String EMAIL_PARAM_KEY_CARRIER_OWNED_CUSTOMER_ALIAS = "carrierOwnedCustomerAlias";
    public static final String EMAIL_PARAM_KEY_CUSTOMER_OWNED_CUSTOMER_ALIAS = "customerOwnedCustomerAlias";
    public static final String EMAIL_PARAM_KEY_CARRIERS_NOTIFIED = "carriersNotified";

    public static final String NETWORK_PARTICIPANT_COMPANY_NOTIFICATION_ENABLED = "networkParticipantCompanyNotificationEnabled";

}
