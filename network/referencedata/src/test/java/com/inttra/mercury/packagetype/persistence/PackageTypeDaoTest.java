package com.inttra.mercury.packagetype.persistence;

import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.packagetype.model.DGSPackageType;
import com.inttra.mercury.packagetype.persistence.mapper.aurora.DGSPackageTypeMapper;
import com.inttra.mercury.packagetype.persistence.mapper.aurora.PackageTypeMapper;
import org.assertj.core.api.Assertions;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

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
    public void getAllPackageTypes() {
        int packageTypeCount = persistenceLayer.getPackageTypes(null, null, null, null, null, null).size();
        Assertions.assertThat(packageTypeCount).isEqualTo(472);
    }

    @Test
    public void getAllOuterPackageTypes() {
        int packageTypeCount = persistenceLayer.geAllOuterPackageTypes().size();
        Assertions.assertThat(packageTypeCount).isEqualTo(102);
    }

    @Test
    public void getAllInnerPackageTypes() {
        int packageTypeCount = persistenceLayer.geAllInnerPackageTypes().size();
        Assertions.assertThat(packageTypeCount).isEqualTo(12);
    }

    @Test
    public void getDGSPackageTypes() {
        List<DGSPackageType> dgsPackageTypes = persistenceLayer.getDGSPackageTypes(null,null,null,null,null,null,null,
                null);
        Assertions.assertThat(dgsPackageTypes).isNotNull().hasSize(560);

        dgsPackageTypes = persistenceLayer.getDGSPackageTypes(null,null,null,"inner",null,null,null,
                null);
        Assertions.assertThat(dgsPackageTypes).isNotNull().hasSize(12);

        dgsPackageTypes = persistenceLayer.getDGSPackageTypes(null,null,"1A1",null,null,null,null,
                null);
        Assertions.assertThat(dgsPackageTypes).isNotNull().hasSize(1);

        dgsPackageTypes = persistenceLayer.getDGSPackageTypes(null,null,null,null,"AM",null,null,
                null);
        Assertions.assertThat(dgsPackageTypes).isNotNull().hasSize(1);

        dgsPackageTypes = persistenceLayer.getDGSPackageTypes(null,null,null,null,null,"SHW",null,
                null);
        Assertions.assertThat(dgsPackageTypes).isNotNull().hasSize(1);
    }
}