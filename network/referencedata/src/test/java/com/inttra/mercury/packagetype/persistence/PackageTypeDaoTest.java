package com.inttra.mercury.packagetype.persistence;

import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.packagetype.model.DGSPackageType;
import com.inttra.mercury.packagetype.persistence.mapper.aurora.DGSPackageTypeMapper;
import com.inttra.mercury.packagetype.persistence.mapper.aurora.PackageTypeMapper;
import com.inttra.mercury.db.migration.ServiceName;
import org.apache.commons.lang3.StringUtils;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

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

    @Test
    public void getDGSPackageTypes() throws Exception {
        List<DGSPackageType> dgsPackageTypes = persistenceLayer.getDGSPackageTypes(null,null,null,null,null,null,null,
                null);
        assertEquals(529,dgsPackageTypes.size());

        dgsPackageTypes = persistenceLayer.getDGSPackageTypes(null,null,null,"inner",null,null,null,
                null);
        assertEquals(7,dgsPackageTypes.size());

        dgsPackageTypes = persistenceLayer.getDGSPackageTypes(null,null,"1A1",null,null,null,null,
                null);
        assertEquals(1,dgsPackageTypes.size());

        dgsPackageTypes = persistenceLayer.getDGSPackageTypes(null,null,null,null,"AM",null,null,
                null);
        assertEquals(1,dgsPackageTypes.size());

        dgsPackageTypes = persistenceLayer.getDGSPackageTypes(null,null,null,null,null,"SHW",null,
                null);
        assertEquals(1,dgsPackageTypes.size());
    }
}