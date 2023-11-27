package com.inttra.mercury.menus.service;

import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.math.NumberUtils;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Properties;

@SuppressWarnings({ "unchecked", "rawtypes" })
@Slf4j
public class I18nService {
    private static Properties prop_en = new Properties();
    private static Properties prop_en_US = new Properties();
    private static Properties prop_es = new Properties();
    private static Properties prop_fr_FR = new Properties();
    private static Properties prop_ja_JP = new Properties();
    private static Properties prop_pt = new Properties();
    private static Properties prop_tr_TR = new Properties();
    private static Properties prop_zh_CN = new Properties();
    private static Properties prop_zh_TW = new Properties();
    private static Properties langProp = new Properties();

    private static Map<String, String> resourceBundle_en;
    private static Map<String, String> resourceBundle_en_US;
    private static Map<String, String> resourceBundle_es;
    private static Map<String, String> resourceBundle_fr_FR;
    private static Map<String, String> resourceBundle_ja_JP;
    private static Map<String, String> resourceBundle_pt;
    private static Map<String, String> resourceBundle_tr_TR;
    private static Map<String, String> resourceBundle_zh_CN;
    private static Map<String, String> resourceBundle_zh_TW;

    private static Map<String, String> langMap = new HashMap<>();
    private static Map<String, Map<String, String>> resourceBundleMap = new HashMap<>();

    public I18nService() {
        try {
            prop_en.load(getClass().getClassLoader().getResourceAsStream("com/inttra/mercury/menus/service/resourcebundles/common_en.properties"));
            prop_en_US.load(getClass().getClassLoader().getResourceAsStream("com/inttra/mercury/menus/service/resourcebundles/common_en_US.properties"));
            prop_es.load(getClass().getClassLoader().getResourceAsStream("com/inttra/mercury/menus/service/resourcebundles/common_es.properties"));
            prop_fr_FR.load(getClass().getClassLoader().getResourceAsStream("com/inttra/mercury/menus/service/resourcebundles/common_fr_FR.properties"));
            prop_ja_JP.load(getClass().getClassLoader().getResourceAsStream("com/inttra/mercury/menus/service/resourcebundles/common_ja_JP.properties"));
            prop_pt.load(getClass().getClassLoader().getResourceAsStream("com/inttra/mercury/menus/service/resourcebundles/common_pt.properties"));
            prop_tr_TR.load(getClass().getClassLoader().getResourceAsStream("com/inttra/mercury/menus/service/resourcebundles/common_tr_TR.properties"));
            prop_zh_CN.load(getClass().getClassLoader().getResourceAsStream("com/inttra/mercury/menus/service/resourcebundles/common_zh_CN.properties"));
            prop_zh_TW.load(getClass().getClassLoader().getResourceAsStream("com/inttra/mercury/menus/service/resourcebundles/common_zh_TW.properties"));
            langProp.load(getClass().getClassLoader().getResourceAsStream("com/inttra/mercury/menus/service/resourcebundles/lang_map.properties"));

            resourceBundle_en = new HashMap(prop_en);
            resourceBundle_en_US = new HashMap(prop_en_US);
            resourceBundle_es = new HashMap(prop_es);
            resourceBundle_fr_FR = new HashMap(prop_fr_FR);
            resourceBundle_ja_JP = new HashMap(prop_ja_JP);
            resourceBundle_pt = new HashMap(prop_pt);
            resourceBundle_tr_TR = new HashMap(prop_tr_TR);
            resourceBundle_zh_CN = new HashMap(prop_zh_CN);
            resourceBundle_zh_TW = new HashMap(prop_zh_TW);
            langMap = new HashMap(langProp);

            resourceBundleMap.put("en", resourceBundle_en);
            resourceBundleMap.put("en_US", resourceBundle_en_US);
            resourceBundleMap.put("es", resourceBundle_es);
            resourceBundleMap.put("fr_FR", resourceBundle_fr_FR);
            resourceBundleMap.put("ja_JP", resourceBundle_ja_JP);
            resourceBundleMap.put("pt", resourceBundle_pt);
            resourceBundleMap.put("tr_TR", resourceBundle_tr_TR);
            resourceBundleMap.put("zh_CN", resourceBundle_zh_CN);
            resourceBundleMap.put("zh_TW", resourceBundle_zh_TW);

        } catch (IOException e) {
            log.error("Language Template Load Failed");
        }
}

    public Map<String, String> getBundles(String languageCode) {
        if (!Strings.isNullOrEmpty(languageCode)) {
            Map<String, String> langBundle = resourceBundleMap.get(languageCode);
            if (langBundle != null) {
                return langBundle;
            }
        }

        return resourceBundle_en;
    }

    public String toStandardLang(String languageCode) {
        return langMap.get(languageCode);
    }

    public String toLanguageCode(String standardLang) {
        return langMap.entrySet()
                .stream()
                .filter(Objects::nonNull)
                .filter(entry -> entry.getValue().equals(standardLang))
                .map(entry -> entry.getKey())
                .filter(code -> !NumberUtils.isDigits(code)) // return language codes only
                .findFirst().orElse("en");
    }

    public String langXref(String languageCode) {
        return langMap.get(languageCode);
    }

}
