package com.inttra.mercury.packagetype.persistence;

import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.packagetype.persistence.mapper.aurora.PackageTypeMapper;
import com.inttra.mercury.db.migration.ServiceName;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.util.Collections;

import static org.junit.Assert.*;

@Category(IntegrationTest.class)
public class PackageTypeDaoTest {

    private static PackageTypeDao persistenceLayer;

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Collections.singleton(PackageTypeMapper.class),
            Collections.emptyList(),
            ServiceName.REFERENCE_DATA
    );

    @BeforeClass
    public static void before() {
        persistenceLayer = databaseRule.getInstance(PackageTypeDao.class);
    }

    @Test
    public void getAllPackageTypes() throws Exception {
        int packageTypeCount = persistenceLayer.getPackageTypes(null, null, null, null, null, null).size();
        assertEquals(472, packageTypeCount);
    }

}