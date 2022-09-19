package com.inttra.mercury.packagetype.persistence;

import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.packagetype.persistence.mapper.aurora.DGSPackageTypeMapper;
import com.inttra.mercury.packagetype.persistence.mapper.aurora.PackageTypeMapper;
import com.inttra.mercury.db.migration.ServiceName;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.*;

@Category(IntegrationTest.class)
public class PackageTypeDaoTest {

    private static PackageTypeDao persistenceLayer;

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Arrays.asList(PackageTypeMapper.class, DGSPackageTypeMapper.class),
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

    @Test
    public void getAllOuterPackageTypes() throws Exception {
        int packageTypeCount = persistenceLayer.geAllOuterPackageTypes().size();
        assertEquals(57, packageTypeCount);
    }

    @Test
    public void getAllInnerPackageTypes() throws Exception {
        int packageTypeCount = persistenceLayer.geAllInnerPackageTypes().size();
        assertEquals(7, packageTypeCount);
    }
}