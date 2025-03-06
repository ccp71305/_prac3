package com.inttra.mercury.subscriptions.model;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.inttra.mercury.subscriptions.model.shippinginstruction.Constant.SHIPPING_INSTRUCTION_GROUPED_PREFERENCES;
import static com.inttra.mercury.subscriptions.model.shippinginstruction.Constant.SHIPPING_INSTRUCTION_PREFERENCES;

public class Constant {

    public static String COMPANY = "Company";
    public static String EDI_ID = "EDI Id";
    public static String FTP_ID = "FTP Id";
    public static String EMPTY_STRING = "";
    public static String COMA_STRING = ", ";
    public static String NEW_LINE = System.getProperty("line.separator");
    public static Map<ModuleType, List<GroupedPreference>> MODULE_GROUPED_PREFERENCES;
    public static Map<ModuleType, List<Preference>> MODULE_PREFERENCES;

    static {
        MODULE_GROUPED_PREFERENCES = new HashMap<>();
        MODULE_PREFERENCES = new HashMap<>();

        MODULE_GROUPED_PREFERENCES.put(ModuleType.ShippingInstruction, SHIPPING_INSTRUCTION_GROUPED_PREFERENCES);
        MODULE_PREFERENCES.put(ModuleType.ShippingInstruction, SHIPPING_INSTRUCTION_PREFERENCES);
    }
}
