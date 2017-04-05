package com.inttra.mercury.persistence.impl;

import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.TypeLiteral;
import com.google.inject.multibindings.MapBinder;
import com.inttra.mercury.connectors.db.ITransact;
import com.inttra.mercury.connectors.db.aurora.builder.IMyBatisJDBCTransact;
import com.inttra.mercury.connectors.db.aurora.client.IAuroraDBClient;
import com.inttra.mercury.connectors.db.aurora.client.LocalAuroraDBClient;
import com.inttra.mercury.connectors.db.aurora.transact.Transact;
import com.inttra.mercury.connectors.db.aurora.transact.TransactJavaImpl;
import com.inttra.mercury.model.aurora.builder.integrationprofile.IntegrationProfileFormatJDBCTransact;
import com.inttra.mercury.model.aurora.builder.integrationprofile.IntegrationProfileJDBCTransact;
import com.inttra.mercury.model.integrationprofile.IntegrationProfile;
import com.inttra.mercury.model.integrationprofile.IntegrationProfileFormat;
import com.inttra.mercury.model.integrationprofile.IntegrationProfileFormatAttribute;
import com.inttra.mercury.persistence.IIntegrationProfileDao;
import com.inttra.mercury.persistence.IIntegrationProfileFormatDao;
import com.inttra.mercury.resources.IIntegrationProfileFormatResource;
import com.inttra.mercury.resources.IIntegrationProfileResource;
import com.inttra.mercury.resources.impl.IntegrationProfileFormatResource;
import com.inttra.mercury.resources.impl.IntegrationProfileResource;
import org.junit.BeforeClass;
import org.junit.Test;
import org.mockito.Mock;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Created by rnd001 on 3/28/2017.
 */
public class IntegrationProfileFormatDaoImplTest {

    @Mock
    private static ITransact<IntegrationProfileFormat> transact = (Transact<IntegrationProfileFormat>) mock(Transact.class);
    private static IIntegrationProfileFormatDao persistenceLayer;

    private static IntegrationProfileFormat expectedIntegrationProfileFormatResult = null;
    private static IntegrationProfileFormat expectedUpdateIntegrationProfileFormatResult = null;
    private static List<IntegrationProfileFormat> expectedIntegrationProfileFormatList = null;


    @Test
    public void getIntegrationProfile() throws Exception {
    }

    @BeforeClass
    public static void before() {
        final Injector injector = Guice.createInjector(new IntegrationProfileFormatDaoImplTest.MyModule());
        persistenceLayer = new IntegrationProfileFormatDaoImpl(transact);

        expectedIntegrationProfileFormatResult = new IntegrationProfileFormat();
        expectedIntegrationProfileFormatResult.setIntegrationProfileFormatId(4);
        expectedIntegrationProfileFormatResult.setIntegrationProfileId(6);
        expectedIntegrationProfileFormatResult.setFormatId(2);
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
        expectedUpdateIntegrationProfileFormatResult.setIntegrationProfileFormatId(10);
        expectedUpdateIntegrationProfileFormatResult.setIntegrationProfileId(6);
        expectedUpdateIntegrationProfileFormatResult.setFormatId(2);
        expectedUpdateIntegrationProfileFormatResult.setTransformer("APISimpleUpdate");
        expectedUpdateIntegrationProfileFormatResult.setActive(true);
        expectedUpdateIntegrationProfileFormatResult.setCreatedDateUtc(new Date());
        expectedUpdateIntegrationProfileFormatResult.setCreatedBy("100");
        expectedUpdateIntegrationProfileFormatResult.setLastModifiedByDateUtc(new Date());
        expectedUpdateIntegrationProfileFormatResult.setLastModifiedBy("100");

        IntegrationProfileFormatAttribute integrationProfileFormatAttribute1 = new IntegrationProfileFormatAttribute();
        integrationProfileFormatAttribute1.setCode("FTP_ID");
        integrationProfileFormatAttribute1.setValue("TestInsert");
        integrationProfileFormatAttribute1.setCreatedDateUtc(new Date());
        integrationProfileFormatAttribute1.setCreatedBy("100");
        integrationProfileFormatAttribute1.setLastModifiedByDateUtc(new Date());
        integrationProfileFormatAttribute1.setLastModifiedBy("100");

        IntegrationProfileFormatAttribute integrationProfileFormatAttribute2 = new IntegrationProfileFormatAttribute();
        integrationProfileFormatAttribute2.setIntegrationProfileFormatAttributeId(7);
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

    @Test
    public void getIntegrationProfileFormatById() throws Exception {
        IntegrationProfileFormat integrationProfileFormat = new IntegrationProfileFormat();
        integrationProfileFormat.setIntegrationProfileFormatId(4);

        when(transact.select(integrationProfileFormat)).thenReturn(expectedIntegrationProfileFormatResult);

        IntegrationProfileFormat integrationProfileFormat1 = persistenceLayer.getIntegrationProfileFormatById(4);
        assertEquals(expectedIntegrationProfileFormatResult.getIntegrationProfileId(), integrationProfileFormat1.getIntegrationProfileId());
        assertEquals(expectedIntegrationProfileFormatResult.isActive(), integrationProfileFormat1.isActive());
        assertNotNull(integrationProfileFormat1.getIntegrationProfileId());
    }

    @Test
    public void getIntegrationProfileFormat() throws Exception {
        //TODO: Implement this test
    }

    @Test
    public void getAllIntegrationProfileFormats() throws Exception {
        when(transact.select(new IntegrationProfileFormat(), null, null, null)).thenReturn(expectedIntegrationProfileFormatList);
        List<IntegrationProfileFormat> integrationProfileList = persistenceLayer.getAllIntegrationProfileFormats();
        assertEquals(expectedIntegrationProfileFormatList.size(), integrationProfileList.size());
    }

    @Test
    public void addIntegrationProfileFormat() throws Exception {
        when(transact.select(expectedIntegrationProfileFormatResult)).thenReturn(expectedIntegrationProfileFormatResult);

        IntegrationProfileFormat integrationProfile1 = persistenceLayer.addIntegrationProfileFormat(expectedIntegrationProfileFormatResult);

        assertEquals(expectedIntegrationProfileFormatResult.getIntegrationProfileId(), integrationProfile1.getIntegrationProfileId());
        assertEquals(expectedIntegrationProfileFormatResult.isActive(), integrationProfile1.isActive());
        assertNotNull(integrationProfile1.getIntegrationProfileFormatId());

    }

    @Test
    public void updateIntegrationProfileFormat() throws Exception {
        when(transact.select(expectedUpdateIntegrationProfileFormatResult)).thenReturn(expectedUpdateIntegrationProfileFormatResult);

        IntegrationProfileFormat integrationProfile1 = persistenceLayer.updateIntegrationProfileFormat(expectedUpdateIntegrationProfileFormatResult);

        assertEquals(expectedUpdateIntegrationProfileFormatResult.getIntegrationProfileId(), integrationProfile1.getIntegrationProfileId());
        assertEquals(expectedUpdateIntegrationProfileFormatResult.isActive(), integrationProfile1.isActive());
        assertEquals(expectedUpdateIntegrationProfileFormatResult.getTransformer(), integrationProfile1.getTransformer());
        assertNotNull(integrationProfile1.getIntegrationProfileFormatId());
        assertTrue(integrationProfile1.getIntegrationProfileFormatAttributes().size() == 2);
    }

    @Test
    public void deleteIntegrationProfileFormat() throws Exception {
        persistenceLayer.deleteIntegrationProfileFormat(21);
    }

    private static class MyModule extends AbstractModule {

        protected void configure() {
            bind(IAuroraDBClient.class).to(LocalAuroraDBClient.class);

            bind(new TypeLiteral<ITransact<IntegrationProfileFormat>>() {
            }).annotatedWith(TransactJavaImpl.class)
                  .to(new TypeLiteral<Transact<IntegrationProfileFormat>>() {
                  });

            bind(IIntegrationProfileFormatDao.class).to(IntegrationProfileFormatDaoImpl.class);
            bind(IIntegrationProfileFormatResource.class).to(IntegrationProfileFormatResource.class);

            MapBinder<Class, IMyBatisJDBCTransact> myBatisQueryBuilderMap = MapBinder.newMapBinder(binder(), Class.class, IMyBatisJDBCTransact.class);
            myBatisQueryBuilderMap.addBinding(IntegrationProfile.class).to(IntegrationProfileJDBCTransact.class);
            myBatisQueryBuilderMap.addBinding(IntegrationProfileFormat.class).to(IntegrationProfileFormatJDBCTransact.class);
        }
    }

}