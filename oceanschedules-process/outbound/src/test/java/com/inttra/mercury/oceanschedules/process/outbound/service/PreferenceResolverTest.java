package com.inttra.mercury.oceanschedules.process.outbound.service;

import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.InformationLogger;
import com.inttra.mercury.oceanschedules.process.common.networkservices.subscription.model.Action;
import com.inttra.mercury.oceanschedules.process.common.networkservices.subscription.model.ActionType;
import com.inttra.mercury.oceanschedules.process.common.networkservices.subscription.model.Subscription;
import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;
import com.inttra.mercury.oceanschedules.process.outbound.preference.logger.ScheduleExportSummary;
import com.inttra.mercury.oceanschedules.process.outbound.preference.model.CustomAdapters;
import com.inttra.mercury.oceanschedules.process.outbound.service.adapters.DefaultExportAdapter;
import com.inttra.mercury.oceanschedules.process.outbound.service.adapters.ExportAdapterFactory;
import com.inttra.mercury.oceanschedules.process.outbound.service.adapters.ExportAdapterForAgility;
import com.inttra.mercury.oceanschedules.process.outbound.service.adapters.ExportAdapterForCng;
import mockit.MockUp;
import mockit.Mocked;
import mockit.integration.junit4.JMockit;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

@RunWith(JMockit.class)
public class PreferenceResolverTest {

    private PreferenceResolver preferenceResolver;

    @Mocked
    InformationLogger informationLogger;

    @Mocked
    DefaultExportAdapter defaultExportAdapter;

    @Mocked
    ExportAdapterForAgility exportAdapterForAgility;

    @Mocked
    ExportAdapterForCng exportAdapterForCng;

    ExportAdapterFactory exportAdapterFactory;

    @Before
    public void setUp() {
        exportAdapterFactory = new ExportAdapterFactory(defaultExportAdapter, exportAdapterForAgility, exportAdapterForCng);
        preferenceResolver = new PreferenceResolver(informationLogger, exportAdapterFactory);
    }

    @Test
    public void testBuildScheduleExportSummaryValidSummary() {
        Set<Subscription> subscriptions = new HashSet<>();
        Subscription subscription = createSubscription();
        subscriptions.add(subscription);
        Set<ScheduleExportSummary> scheduleExportSummaries = preferenceResolver.buildScheduleExportSummaries("CA25", subscriptions, "2018-12-12", "");
        assertEquals(1, scheduleExportSummaries.size());
    }

    @Test
    public void testBuildScheduleExportSummaryMissingPreference() {
        Set<Subscription> subscriptions = new HashSet<>();
        Subscription subscription = createSubscription();
        subscription.setPreferences(null);
        subscriptions.add(subscription);
        Set<ScheduleExportSummary> scheduleExportSummaries = preferenceResolver.buildScheduleExportSummaries("CA25", subscriptions, "2018-12-12", "");
        assertEquals(0, scheduleExportSummaries.size());
    }

    @Test
    public void testCustomAdapterNullValue() {
        Set<Subscription> subscriptions = new HashSet<>();
        Subscription subscription = createSubscription();
        subscription.getPreferences().remove("OS_Outbound_Custom_Adapter");
        subscriptions.add(subscription);
        Set<ScheduleExportSummary> scheduleExportSummaries = preferenceResolver.buildScheduleExportSummaries("CA25", subscriptions, "2018-12-12", "");
        assertNull(scheduleExportSummaries.iterator().next().getScheduleExportRequest().getCustomAdapter());
    }

    @Test
    public void testCustomAdapterEmptyValue() {
        Set<Subscription> subscriptions = new HashSet<>();
        Subscription subscription = createSubscription();
        subscription.getPreferences().put("OS_Outbound_Custom_Adapter", "");
        subscriptions.add(subscription);
        Set<ScheduleExportSummary> scheduleExportSummaries = preferenceResolver.buildScheduleExportSummaries("CA25", subscriptions, "2018-12-12", "");
        assertEquals(0, scheduleExportSummaries.size());
    }

    @Test
    public void testCustomAdapterInvalidValue() {
        Set<Subscription> subscriptions = new HashSet<>();
        Subscription subscription = createSubscription();
        subscription.getPreferences().put("OS_Outbound_Custom_Adapter", "test");
        subscriptions.add(subscription);
        Set<ScheduleExportSummary> scheduleExportSummaries = preferenceResolver.buildScheduleExportSummaries("CA25", subscriptions, "2018-12-12", "");
        assertEquals(0, scheduleExportSummaries.size());
    }

    @Test
    public void testCustomAdapterValidValue() {
        Set<Subscription> subscriptions = new HashSet<>();
        Subscription subscription = createSubscription();
        subscriptions.add(subscription);
        Set<ScheduleExportSummary> scheduleExportSummaries = preferenceResolver.buildScheduleExportSummaries("CA25", subscriptions, "2018-12-12", "");
        assertEquals("DefaultExportAdapter", scheduleExportSummaries.iterator().next().getScheduleExportRequest().getCustomAdapter());
    }

    private Subscription createSubscription() {
        Map<String, String> preferences = new HashMap<>();
        preferences.put("OS_Outbound_Accept_Shortened_Schedule_Id", "true");
        preferences.put("OS_Outbound_Receive_Delta_Schedule", "false");
        preferences.put("OS_Outbound_Transactions_Per_File", "2");
        preferences.put("OS_Outbound_Future_Arrival_Date", "true");
        preferences.put("OS_Outbound_Accept_Single_Voyage_Number_Only", "false");
        preferences.put("OS_Outbound_Export_Time_Table", "daily");
        preferences.put("OS_Outbound_Future_Departure_Date_Weeks_Out", "8");
        preferences.put("OS_Outbound_Future_Departure_Date", "false");
        preferences.put("OS_Outbound_Custom_Adapter", "DefaultExportAdapter");

        List<Action> actions = Arrays.asList(new Action(ActionType.EDI.name(), "101"));
        Subscription subscription = new Subscription();
        subscription.setHashKey("hashKey");
        subscription.setInttraCompanyId(802441);
        subscription.setActiveFlag(true);
        subscription.setActions(actions);
        subscription.setModuleType("OceanSchedule");
        subscription.setPreferences(preferences);
        return subscription;
    }

}