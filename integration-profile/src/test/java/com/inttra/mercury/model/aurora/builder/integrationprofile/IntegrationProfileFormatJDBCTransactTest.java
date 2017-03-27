package com.inttra.mercury.model.aurora.builder.integrationprofile;

import com.google.inject.*;
import com.google.inject.multibindings.MapBinder;
import com.inttra.mercury.connectors.db.ITransact;
import com.inttra.mercury.connectors.db.aurora.builder.IMyBatisJDBCTransact;
import com.inttra.mercury.connectors.db.aurora.client.IAuroraDBClient;
import com.inttra.mercury.connectors.db.aurora.client.LocalAuroraDBClient;
import com.inttra.mercury.connectors.db.aurora.transact.Transact;
import com.inttra.mercury.connectors.db.aurora.transact.TransactJavaImpl;
import com.inttra.mercury.model.integrationprofile.IntegrationProfile;
import com.inttra.mercury.model.integrationprofile.IntegrationProfileAttribute;
import com.inttra.mercury.model.integrationprofile.IntegrationProfileFormat;
import com.inttra.mercury.model.integrationprofile.IntegrationProfileFormatAttribute;
import com.inttra.mercury.persistence.IIntegrationProfileDao;
import com.inttra.mercury.persistence.IIntegrationProfileFormatDao;
import com.inttra.mercury.persistence.impl.IntegrationProfileDaoImpl;
import com.inttra.mercury.persistence.impl.IntegrationProfileFormatDaoImpl;
import com.inttra.mercury.resources.IIntegrationProfileFormatResource;
import com.inttra.mercury.resources.IIntegrationProfileResource;
import com.inttra.mercury.resources.impl.IntegrationProfileFormatResource;
import com.inttra.mercury.resources.impl.IntegrationProfileResource;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

/**
 * Created by rnd001 on 3/24/2017.
 */
public class IntegrationProfileFormatJDBCTransactTest {

    private static ITransact<IntegrationProfileFormat> transact = null;

    @BeforeClass
    public static void setUp() throws Exception {
        final Injector injector = Guice.createInjector(new IntegrationProfileFormatJDBCTransactTest.MyModule());
        transact = injector.getInstance(Key.get(new TypeLiteral<ITransact<IntegrationProfileFormat>>() {
        }, TransactJavaImpl.class));
    }

    @AfterClass
    public static void tearDown() throws Exception {

    }

    @Test
    public void selectById() throws Exception {
        IntegrationProfileFormat integrationProfileFormat = new IntegrationProfileFormat();
        integrationProfileFormat.setIntegrationProfileId(7);
        transact.select(integrationProfileFormat);
    }

    @Test
    public void select() throws Exception {

    }

    @Test
    public void insert() throws Exception {

        IntegrationProfileFormat integrationProfileFormat = new IntegrationProfileFormat();
//        integrationProfileFormat.setIntegrationProfileFormatId(4);
        integrationProfileFormat.setIntegrationProfileId(6);
        integrationProfileFormat.setFormatId(2);
        integrationProfileFormat.setTransformer("APISimple");
        integrationProfileFormat.setActive(true);
        integrationProfileFormat.setCreatedDateUtc(new Date());
        integrationProfileFormat.setCreatedBy("100");
        integrationProfileFormat.setLastModifiedByDateUtc(new Date());
        integrationProfileFormat.setLastModifiedBy("100");

        IntegrationProfileFormatAttribute integrationProfileFormatAttribute = new IntegrationProfileFormatAttribute();
        integrationProfileFormatAttribute.setCode("FTP_ID");
        integrationProfileFormatAttribute.setValue("TestInsert");
        integrationProfileFormatAttribute.setCreatedDateUtc(new Date());
        integrationProfileFormatAttribute.setCreatedBy("100");
        integrationProfileFormatAttribute.setLastModifiedByDateUtc(new Date());
        integrationProfileFormatAttribute.setLastModifiedBy("100");

        List<IntegrationProfileFormatAttribute> integrationProfileFormatAttributes = new ArrayList<>();
        integrationProfileFormatAttributes.add(integrationProfileFormatAttribute);

        integrationProfileFormat.setIntegrationProfileFormatAttributes(integrationProfileFormatAttributes);

        transact.insert(integrationProfileFormat);

        IntegrationProfileFormat integrationProfileFormat1 = transact.select(integrationProfileFormat);

        assertEquals(integrationProfileFormat.getIntegrationProfileId(), integrationProfileFormat1.getIntegrationProfileId());
        assertEquals(integrationProfileFormat.isActive(), integrationProfileFormat1.isActive());
        assertNotNull(integrationProfileFormat1.getIntegrationProfileId());

    }

    @Test
    public void update() throws Exception {

    }

    @Test
    public void delete() throws Exception {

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