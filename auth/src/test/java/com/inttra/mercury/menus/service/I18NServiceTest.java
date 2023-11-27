package com.inttra.mercury.menus.service;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

public class I18NServiceTest {

    private I18nService i18nService;

    @Before
    public void setUp(){
         i18nService = new I18nService();
    }

    @Test
    public void test(){
        Assert.assertEquals("Plan", i18nService.getBundles(i18nService.toStandardLang("1")).get("header.label.plan"));
        Assert.assertEquals("Plan", i18nService.getBundles(i18nService.toStandardLang("en")).get("header.label.plan"));
        Assert.assertEquals("计划", i18nService.getBundles(i18nService.toStandardLang("zh-cn")).get("header.label.plan"));
        Assert.assertEquals("计划", i18nService.getBundles(i18nService.toStandardLang("4")).get("header.label.plan"));
    }

    @Test
    public void testLanguageCodes() {
        Assert.assertEquals("tr", i18nService.toLanguageCode("tr_TR"));
        Assert.assertEquals("zh-cn", i18nService.toLanguageCode("zh_CN"));
        Assert.assertEquals("fr", i18nService.toLanguageCode("fr_FR"));
        Assert.assertEquals("zh-hk", i18nService.toLanguageCode("zh_TW"));
        Assert.assertEquals("ja", i18nService.toLanguageCode("ja_JP"));
        Assert.assertEquals("zh_CN", i18nService.toLanguageCode("zh-cn"));
        Assert.assertEquals("zh_TW", i18nService.toLanguageCode("zh-hk"));
    }
}