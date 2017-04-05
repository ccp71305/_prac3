package com.inttra.mercury.model.aurora.builder.integrationprofile;

import com.google.inject.*;
import com.google.inject.multibindings.MapBinder;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.connectors.db.ITransact;
import com.inttra.mercury.connectors.db.aurora.builder.IMyBatisJDBCTransact;
import com.inttra.mercury.connectors.db.aurora.client.IAuroraDBClient;
import com.inttra.mercury.connectors.db.aurora.client.LocalAuroraDBClient;
import com.inttra.mercury.connectors.db.aurora.transact.Transact;
import com.inttra.mercury.connectors.db.aurora.transact.TransactJavaImpl;
import com.inttra.mercury.model.integrationprofile.IntegrationProfile;
import com.inttra.mercury.model.integrationprofile.IntegrationProfileFormat;
import com.inttra.mercury.model.integrationprofile.IntegrationProfileFormatAttribute;
import com.inttra.mercury.persistence.IIntegrationProfileFormatDao;
import com.inttra.mercury.persistence.impl.IntegrationProfileFormatDaoImpl;
import com.inttra.mercury.resources.IIntegrationProfileFormatResource;
import com.inttra.mercury.resources.impl.IntegrationProfileFormatResource;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Created by rnd001 on 3/24/2017.
 */
@Category(IntegrationTest.class)
public class IntegrationProfileFormatJDBCTransactTest {

    private static IntegrationProfileFormatJDBCTransact transact = null;

    private static IntegrationProfileFormat expectedIntegrationProfileFormatResult = null;
    private static IntegrationProfileFormat expectedUpdateIntegrationProfileFormatResult = null;
    private static List<IntegrationProfileFormat> expectedIntegrationProfileFormatList = null;

    @BeforeClass
    public static void setUp() throws Exception {
        final Injector injector = Guice.createInjector(new IntegrationProfileFormatJDBCTransactTest.MyModule());
        transact = new IntegrationProfileFormatJDBCTransact(new LocalAuroraDBClient());

        expectedIntegrationProfileFormatResult = new IntegrationProfileFormat();
//        expectedIntegrationProfileFormatResult.setIntegrationProfileFormatId(4);
        expectedIntegrationProfileFormatResult.setIntegrationProfileId(1);
        expectedIntegrationProfileFormatResult.setFormatId(1);
        expectedIntegrationProfileFormatResult.setTransformer("APISimple");
        expectedIntegrationProfileFormatResult.setActive(true);
        expectedIntegrationProfileFormatResult.setCreatedDateUtc(new Date());
        expectedIntegrationProfileFormatResult.setCreatedBy("100");
        expectedIntegrationProfileFormatResult.setLastModifiedByDateUtc(new Date());
        expectedIntegrationProfileFormatResult.setLastModifiedBy("100");

        IntegrationProfileFormatAttribute integrationProfileFormatAttribute = new IntegrationProfileFormatAttribute();
        integrationProfileFormatAttribute.setCode("FTP_ID");
        integrationProfileFormatAttribute.setValue("TestInsert");
        integrationProfileFormatAttribute.setCreatedDateUtc(new Date());
        integrationProfileFormatAttribute.setCreatedBy("100");
        integrationProfileFormatAttribute.setLastModifiedByDateUtc(new Date());
        integrationProfileFormatAttribute.setLastModifiedBy("100");

        List<IntegrationProfileFormatAttribute> integrationProfileFormatAttributes = new ArrayList<>();
        integrationProfileFormatAttributes.add(integrationProfileFormatAttribute);

        expectedIntegrationProfileFormatResult.setIntegrationProfileFormatAttributes(integrationProfileFormatAttributes);

        expectedUpdateIntegrationProfileFormatResult = new IntegrationProfileFormat();
//        expectedUpdateIntegrationProfileFormatResult.setIntegrationProfileFormatId(10);
        expectedUpdateIntegrationProfileFormatResult.setIntegrationProfileId(1);
        expectedUpdateIntegrationProfileFormatResult.setFormatId(1);
        expectedUpdateIntegrationProfileFormatResult.setTransformer("APISimpleUpdate");
        expectedUpdateIntegrationProfileFormatResult.setActive(true);
        expectedUpdateIntegrationProfileFormatResult.setCreatedDateUtc(new Date());
        expectedUpdateIntegrationProfileFormatResult.setCreatedBy("100");
        expectedUpdateIntegrationProfileFormatResult.setLastModifiedByDateUtc(new Date());
        expectedUpdateIntegrationProfileFormatResult.setLastModifiedBy("100");

        IntegrationProfileFormatAttribute integrationProfileFormatAttribute1 = new IntegrationProfileFormatAttribute();
        integrationProfileFormatAttribute1.setCode("FTP_ID");
        integrationProfileFormatAttribute1.setValue("TestAdditionalInsert");
        integrationProfileFormatAttribute1.setCreatedDateUtc(new Date());
        integrationProfileFormatAttribute1.setCreatedBy("100");
        integrationProfileFormatAttribute1.setLastModifiedByDateUtc(new Date());
        integrationProfileFormatAttribute1.setLastModifiedBy("100");

        IntegrationProfileFormatAttribute integrationProfileFormatAttribute2 = new IntegrationProfileFormatAttribute();
//        integrationProfileFormatAttribute2.setIntegrationProfileFormatAttributeId(7);
        integrationProfileFormatAttribute2.setCode("FTP_ID");
        integrationProfileFormatAttribute2.setValue("TestInsertUpdate");
        integrationProfileFormatAttribute2.setCreatedDateUtc(new Date());
        integrationProfileFormatAttribute2.setCreatedBy("100");
        integrationProfileFormatAttribute2.setLastModifiedByDateUtc(new Date());
        integrationProfileFormatAttribute2.setLastModifiedBy("100");

        List<IntegrationProfileFormatAttribute> integrationProfileFormatAttributes1 = new ArrayList<>();
        integrationProfileFormatAttributes1.add(integrationProfileFormatAttribute1);
        integrationProfileFormatAttributes1.add(integrationProfileFormatAttribute2);

        expectedUpdateIntegrationProfileFormatResult.setIntegrationProfileFormatAttributes(integrationProfileFormatAttributes1);

        expectedIntegrationProfileFormatList = new ArrayList<>();
        expectedIntegrationProfileFormatList.add(expectedIntegrationProfileFormatResult);
        expectedIntegrationProfileFormatList.add(expectedUpdateIntegrationProfileFormatResult);
    }

    @AfterClass
    public static void tearDown() throws Exception {

    }

    @Test
    public void selectById() throws Exception {
        transact.insert(expectedIntegrationProfileFormatResult);

        IntegrationProfileFormat integrationProfileFormat = new IntegrationProfileFormat();
        integrationProfileFormat.setIntegrationProfileFormatId(expectedIntegrationProfileFormatResult.getIntegrationProfileFormatId());
        IntegrationProfileFormat integrationProfileFormat1 = transact.selectById(integrationProfileFormat);

        assertEquals(expectedIntegrationProfileFormatResult.getIntegrationProfileId(), integrationProfileFormat1.getIntegrationProfileId());
        assertEquals(expectedIntegrationProfileFormatResult.isActive(), integrationProfileFormat1.isActive());
        assertNotNull(integrationProfileFormat1.getIntegrationProfileId());
    }

    @Test
    public void select() throws Exception {
        transact.insert(expectedIntegrationProfileFormatResult);
        transact.insert(expectedUpdateIntegrationProfileFormatResult);

        IntegrationProfileFormat integrationProfileFormat = new IntegrationProfileFormat();

        IntegrationProfileFormatAttribute integrationProfileFormatAttribute1 = new IntegrationProfileFormatAttribute();
        integrationProfileFormatAttribute1.setCode("FTP_ID");
        integrationProfileFormatAttribute1.setValue("TestAdditionalInsert");

        IntegrationProfileFormatAttribute integrationProfileFormatAttribute2 = new IntegrationProfileFormatAttribute();
        integrationProfileFormatAttribute2.setCode("FTP_ID");
        integrationProfileFormatAttribute2.setValue("TestInsertUpdate");

        List<IntegrationProfileFormatAttribute> integrationProfileFormatAttributes1 = new ArrayList<>();
        integrationProfileFormatAttributes1.add(integrationProfileFormatAttribute1);
        integrationProfileFormatAttributes1.add(integrationProfileFormatAttribute2);

        integrationProfileFormat.setIntegrationProfileFormatAttributes(integrationProfileFormatAttributes1);

        List<IntegrationProfileFormat> integrationProfileFormats = transact.select(integrationProfileFormat);
        assertEquals(expectedUpdateIntegrationProfileFormatResult.getIntegrationProfileId(), integrationProfileFormats.get(0).getIntegrationProfileId());
        assertEquals(expectedUpdateIntegrationProfileFormatResult.isActive(), integrationProfileFormats.get(0).isActive());
        assertNotNull(integrationProfileFormats.get(0).getIntegrationProfileId());
    }

    @Test
    public void selectAll() throws Exception {
        transact.insert(expectedIntegrationProfileFormatResult);
        transact.insert(expectedUpdateIntegrationProfileFormatResult);

        IntegrationProfileFormat integrationProfileFormat = new IntegrationProfileFormat();

        List<IntegrationProfileFormat> integrationProfileFormats = transact.select(integrationProfileFormat);
        assertTrue(integrationProfileFormats.size() == 2);
    }

    @Test
    public void insert() throws Exception {

        transact.insert(expectedIntegrationProfileFormatResult);

        IntegrationProfileFormat integrationProfileFormat1 = transact.selectById(expectedIntegrationProfileFormatResult);

        assertEquals(expectedIntegrationProfileFormatResult.getIntegrationProfileId(), integrationProfileFormat1.getIntegrationProfileId());
        assertEquals(expectedIntegrationProfileFormatResult.isActive(), integrationProfileFormat1.isActive());
        assertNotNull(integrationProfileFormat1.getIntegrationProfileId());

    }

    @Test
    public void update() throws Exception {
        transact.insert(expectedIntegrationProfileFormatResult);

        expectedUpdateIntegrationProfileFormatResult.setIntegrationProfileFormatId(expectedIntegrationProfileFormatResult.getIntegrationProfileFormatId());
        expectedUpdateIntegrationProfileFormatResult.getIntegrationProfileFormatAttributes().get(0)
              .setIntegrationProfileFormatAttributeId((expectedIntegrationProfileFormatResult.getIntegrationProfileFormatAttributes().get(0).getIntegrationProfileFormatAttributeId()));

        expectedUpdateIntegrationProfileFormatResult.getIntegrationProfileFormatAttributes().get(0)
              .setIntegrationProfileFormatId((expectedIntegrationProfileFormatResult.getIntegrationProfileFormatId()));
        expectedUpdateIntegrationProfileFormatResult.getIntegrationProfileFormatAttributes().get(1)
              .setIntegrationProfileFormatId((expectedIntegrationProfileFormatResult.getIntegrationProfileFormatId()));

        transact.upsert(expectedUpdateIntegrationProfileFormatResult);

        IntegrationProfileFormat integrationProfileFormat1 = transact.selectById(expectedUpdateIntegrationProfileFormatResult);

        assertEquals(expectedUpdateIntegrationProfileFormatResult.getIntegrationProfileId(), integrationProfileFormat1.getIntegrationProfileId());
        assertEquals(expectedUpdateIntegrationProfileFormatResult.isActive(), integrationProfileFormat1.isActive());
        assertEquals(expectedUpdateIntegrationProfileFormatResult.getTransformer(), integrationProfileFormat1.getTransformer());
        assertNotNull(integrationProfileFormat1.getIntegrationProfileFormatId());
        assertTrue(integrationProfileFormat1.getIntegrationProfileFormatAttributes().size() == 2);
    }

    @Test
    public void delete() throws Exception {
        transact.insert(expectedIntegrationProfileFormatResult);
        IntegrationProfileFormat integrationProfileFormat = new IntegrationProfileFormat();
        integrationProfileFormat.setIntegrationProfileFormatId(expectedIntegrationProfileFormatResult.getIntegrationProfileFormatId());
        transact.delete(integrationProfileFormat);
        assertTrue(transact.select(integrationProfileFormat).size() == 0);
    }

    private static class MyModule extends AbstractModule {

        protected void configure() {
            bind(new TypeLiteral<ITransact<IntegrationProfileFormat>>() {
            }).annotatedWith(TransactJavaImpl.class)
                  .to(new TypeLiteral<Transact<IntegrationProfileFormat>>() {
                  });

            bind(IAuroraDBClient.class).to(LocalAuroraDBClient.class);

            bind(IIntegrationProfileFormatDao.class).to(IntegrationProfileFormatDaoImpl.class);
            bind(IIntegrationProfileFormatResource.class).to(IntegrationProfileFormatResource.class);

            MapBinder<Class, IMyBatisJDBCTransact> jdbcTransactMap = MapBinder.newMapBinder(binder(), Class.class, IMyBatisJDBCTransact.class);
            jdbcTransactMap.addBinding(IntegrationProfile.class).to(IntegrationProfileJDBCTransact.class);
            jdbcTransactMap.addBinding(IntegrationProfileFormat.class).to(IntegrationProfileFormatJDBCTransact.class);
        }
    }

}