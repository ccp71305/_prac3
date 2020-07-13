package com.inttra.mercury.containertype.persistence;

import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.containertype.model.ContainerType;
import com.inttra.mercury.containertype.persistence.mapper.aurora.ContainerTypeMapper;
import com.inttra.mercury.db.migration.ServiceName;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@Category(IntegrationTest.class)
public class ContainerTypeDaoTest {

    private static ContainerTypeDao persistenceLayer;

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Collections.singleton(ContainerTypeMapper.class),
            Collections.emptyList(),
            ServiceName.REFERENCE_DATA
    );

    @BeforeClass
    public static void before() {
        persistenceLayer = databaseRule.getInstance(ContainerTypeDao.class);
    }

    @Test
    public void getAllContainerTypes() throws Exception {
        Assert.assertEquals(3015, persistenceLayer.getContainerTypes(null, null, null, null, false).size());
    }

    @Test
    public void shouldReturnContainerTypeWithCalculatedTeu() {
        //given
        final String containerTypeCode = "L9P3";

        //when
        List<ContainerType> containerTypes = persistenceLayer.getContainerTypes(containerTypeCode, null, null, null, false);

        //then
        assertThat(containerTypes).hasSize(1);
        assertThat(containerTypes.get(0).getLength()).isEqualTo(45d);
        assertThat(containerTypes.get(0).getTeu()).isEqualTo(2.25);
    }

}
