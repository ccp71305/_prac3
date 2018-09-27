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
}