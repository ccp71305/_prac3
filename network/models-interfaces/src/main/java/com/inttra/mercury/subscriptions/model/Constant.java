package com.inttra.mercury.subscriptions.model;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Constant {

    public static String COMPANY = "Company";
    public static String EDI_ID = "EDI Id";
    public static String FTP_ID = "FTP Id";
    public static String EMPTY_STRING = "";
    public static String COMA_STRING = ", ";
    public static String NEW_LINE = System.getProperty("line.separator");
    public static Map<ModuleType, List<PayloadField>> MODULE_PAYLOAD_FIELD_INCLUSION_MAP;

    static {
        MODULE_PAYLOAD_FIELD_INCLUSION_MAP = new HashMap<>();
        MODULE_PAYLOAD_FIELD_INCLUSION_MAP.put(ModuleType.ShippingInstruction, Arrays.asList(
                PayloadField.builder().name("buyer").displayName("Buyer").build(),
                PayloadField.builder().name("seller").displayName("Seller").build(),
                PayloadField.builder().name("ics2_ens_filer").displayName("ICS2 ENS Filer").build(),
                PayloadField.builder().name("house_bill_number").displayName("House Bill Number").build(),
                PayloadField.builder().name("supplementary_declarant_eori").displayName("Supplementary Declarant EORI").build()
        ));
    }
}
