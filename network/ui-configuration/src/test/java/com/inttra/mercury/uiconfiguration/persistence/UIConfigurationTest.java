package com.inttra.mercury.uiconfiguration.persistence;

import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.uiconfiguration.domain.UIConfigurationEntry;
import com.inttra.mercury.uiconfiguration.persistence.aurora.UIConfigurationMapper;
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
            Collections.emptyList()
    );

    @BeforeClass
    public static void before() {
        persistenceLayer = databaseRule.getInstance(UIConfigurationMapper.class);
    }

    @Test
    public void selectAll() throws Exception {
        List<UIConfigurationEntry> locationSearches = persistenceLayer.selectAll();
        assert (!locationSearches.isEmpty());
    }

}