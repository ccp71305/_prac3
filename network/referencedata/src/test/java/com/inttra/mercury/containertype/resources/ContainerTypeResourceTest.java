package com.inttra.mercury.containertype.resources;

import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.containertype.persistence.ContainerTypeDao;
import com.inttra.mercury.containertype.persistence.mapper.aurora.ContainerTypeMapper;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.model.Status;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.util.Collections;

import static org.junit.Assert.*;

@Category(IntegrationTest.class)
public class ContainerTypeResourceTest {

    private static ContainerTypeResource instance;

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Collections.singleton(ContainerTypeMapper.class),
            Collections.emptyList(),
            ServiceName.REFERENCE_DATA
    );

    @BeforeClass
    public static void before() {
        instance = databaseRule.getInstance(ContainerTypeResource.class);
    }

    @Test
    public void GetContainerTypeByTypeCode() throws Exception {
        assertEquals(1, instance.getContainerTypes("20A0", null, null, null, false, null).size());
    }

    @Test
    public void GetContainerTypeByGroupCode() throws Exception {
        assertEquals(2, instance.getContainerTypes(null, "20AS", null, null, false, null).size());
    }

    @Test
    public void GetContainerTypeByTypeCategory() throws Exception {
        assertEquals(2297, instance.getContainerTypes(null, null, "Not Controlled", null, false, null).size());
    }

    @Test
    public void GetContainerTypeByDescription() throws Exception {
        assertEquals(49, instance.getContainerTypes(null, null, null, "Air/Surface Container", false, null).size());
    }

    @Test
    public void GetContainerTypeByDisplayFlag() throws Exception {
        assertEquals(48, instance.getContainerTypes(null, null, null, null, true, null).size());
    }

    @Test
    public void GetContainerTypeByStatus() throws Exception {
        assertEquals(3010, instance.getContainerTypes(null, null, null, null, false, Status.active).size());
    }

}