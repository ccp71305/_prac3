package com.inttra.mercury.subscriptions.persistence;

import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.subscriptions.model.ContextCode;
import com.inttra.mercury.subscriptions.model.CustomizationConfiguration;
import com.inttra.mercury.subscriptions.model.ModuleType;
import com.inttra.mercury.subscriptions.model.SubscriptionIdentifierType;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Category(IntegrationTest.class)
public class CustomizationConfigurationDaoTest {

    private static CustomizationConfigurationDao dao;

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Arrays.asList(CustomizationConfigurationMapper.class),
            Collections.emptyList(),
            ServiceName.SUBSCRIPTIONS
    );

    @BeforeClass
    public static void setUp() throws Exception {
        dao = new CustomizationConfigurationDao(databaseRule.getInstance(CustomizationConfigurationMapper.class));
    }

    @Test
    public void findCustomizations() {
        List<CustomizationConfiguration> bookingCustomizations = dao.findCustomizations(SubscriptionIdentifierType.INTTRACompanyId.name(),
                ModuleType.Booking.name(), ContextCode.confirmBooking.name());
        Assert.assertNotNull(bookingCustomizations);
        Assert.assertFalse(bookingCustomizations.isEmpty());
        Assert.assertTrue(bookingCustomizations.stream().anyMatch(customizationConfig -> customizationConfig.getName().equalsIgnoreCase("heinekenCustomization")));
    }
}