package com.inttra.mercury.vas.model.inttra.constants;

import java.util.HashMap;
import java.util.Map;

public enum Locale {
    EN("en"),
    ES("es"),
    FR("fr"),
    PT("pt"),
    ZH_DASH_CN("zh-cn"),
    ZH_DASH_HK("zh-hk"),
    ZH_DASH_TW("zh-tw"),
    ZH_UNDERSCORE_CN("zh_cn"),
    ZH_UNDERSCORE_HK("zh_hk"),
    ZH_UNDERSCORE_TW("zh_tw");

    private static final Map<String, Locale> LOCALE_BY_VALUE = new HashMap<>();
    static {
        for (Locale locale : values()) {
            LOCALE_BY_VALUE.put(locale.value, locale);
        }
    }

    private final String value;

    Locale(String value) {
        this.value = value;
    }

    public static Locale getByValue(String value) {
        return LOCALE_BY_VALUE.get(value);
    }

}
