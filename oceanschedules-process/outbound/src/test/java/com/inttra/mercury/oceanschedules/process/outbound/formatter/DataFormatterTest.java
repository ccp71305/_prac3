package com.inttra.mercury.oceanschedules.process.outbound.formatter;


import com.inttra.mercury.oceanschedules.process.outbound.preference.model.CustomAdapters;
import org.junit.Assert;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

public class DataFormatterTest {

    @Test
    public void testValidCustomAdapter() {
        Map<String, String> preferencesMap = new HashMap<>();
        preferencesMap.put("OS_Outbound_Custom_Adapter", "one_file_export");
        CustomAdapters customAdapter = DataFormatter.extractCustomAdapter(preferencesMap, "OS_Outbound_Custom_Adapter");
        Assert.assertEquals(CustomAdapters.one_file_export, customAdapter);

    }

    @Test
    public void testInvalidCustomAdapter() {
        Map<String, String> preferencesMap = new HashMap<>();
        preferencesMap.put("OS_Outbound_Custom_Adapter", "test");
        CustomAdapters customAdapters = DataFormatter.extractCustomAdapter(preferencesMap, "OS_Outbound_Custom_Adapter");
        Assert.assertNull(customAdapters);

    }

    @Test
    public void testEmptyCustomAdapterValue() {
        Map<String, String> preferencesMap = new HashMap<>();
        preferencesMap.put("OS_Outbound_Custom_Adapter", "");
        CustomAdapters customAdapters = DataFormatter.extractCustomAdapter(preferencesMap, "OS_Outbound_Custom_Adapter");
        Assert.assertNull(customAdapters);

    }

    @Test
    public void testNullCustomAdapterValue() {
        Map<String, String> preferencesMap = new HashMap<>();
        preferencesMap.put("OS_Outbound_Custom_Adapter", null);
        CustomAdapters customAdapters = DataFormatter.extractCustomAdapter(preferencesMap, "OS_Outbound_Custom_Adapter");
        Assert.assertNull(customAdapters);

    }

    @Test
    public void testNoKeyCustomAdapterValue() {
        Map<String, String> preferencesMap = new HashMap<>();
        CustomAdapters customAdapters = DataFormatter.extractCustomAdapter(preferencesMap, "OS_Outbound_Custom_Adapter");
        Assert.assertNull(customAdapters);

    }
}