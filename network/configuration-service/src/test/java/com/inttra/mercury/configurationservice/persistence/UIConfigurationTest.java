package com.inttra.mercury.configurationservice.persistence;

import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.configurationservice.domain.UIConfigurationEntry;
import com.inttra.mercury.configurationservice.persistence.aurora.UIConfigurationMapper;
import com.inttra.mercury.db.migration.ServiceName;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.util.Collections;
import java.util.List;

import static junit.framework.TestCase.assertTrue;

@Category(IntegrationTest.class)
public class UIConfigurationTest {

    private static UIConfigurationMapper persistenceLayer;

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Collections.singleton(UIConfigurationMapper.class),
            Collections.emptyList(),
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
        assert (uiConfigurations.contains(new UIConfigurationEntry("integrationProfileEnabled", "false")));
    }

}