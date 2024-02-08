package com.inttra.mercury.configurationservice.domain;

import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.configurationservice.model.UIConfigurationEntry;
import com.inttra.mercury.configurationservice.persistence.aurora.UIConfigurationMapper;
import com.inttra.mercury.db.migration.ServiceName;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.util.Collections;
import java.util.List;

@Category(IntegrationTest.class)
public class UIConfigurationTest {

    private static UIConfigurationMapper persistenceLayer;

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Collections.singleton(UIConfigurationMapper.class),
            Collections.emptyList(),
            ServiceName.GEOGRAPHY,
            ServiceName.NETWORK_PARTICIPANT,
            ServiceName.CONFIG_SERVICE
    );

    @BeforeClass
    public static void before() {
        persistenceLayer = databaseRule.getInstance(UIConfigurationMapper.class);
    }

    @Test
    public void selectAll() throws Exception {
        List<UIConfigurationEntry> uiConfigurations = persistenceLayer.selectAll();
        assert (!uiConfigurations.isEmpty());
        assert (uiConfigurations.contains(new UIConfigurationEntry("oceanScheduleEnabled", "false")));
        assert (uiConfigurations.contains(new UIConfigurationEntry("blueHeaderBarEnabled", "false")));
        assert (uiConfigurations.contains(new UIConfigurationEntry("vesselAPIEnabled", "false")));
        assert (uiConfigurations.contains(new UIConfigurationEntry("geographyEnabled", "false")));
        assert (uiConfigurations.contains(new UIConfigurationEntry("enableOdex", "false")));
        assert (uiConfigurations.contains(new UIConfigurationEntry("integrationProfileEnabled",
                "false")));
        assert (uiConfigurations.contains(new UIConfigurationEntry("carrierConnectionsV2Enabled",
                "false")));
    }

}
