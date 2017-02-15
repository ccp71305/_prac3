package com.inttra.mercury.connectors.db.dynamodb;

import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Inject;
import com.google.inject.Injector;
import com.google.inject.name.Names;
import com.inttra.mercury.connectors.db.ITransact;
import com.inttra.mercury.model.DynamoItemBuilderFactory;
import com.inttra.mercury.model.IDynamoItemBuilder;
import com.inttra.mercury.model.networkparticipant.Address;
import com.inttra.mercury.model.networkparticipant.NetworkParticipant;
import com.inttra.mercury.model.networkparticipant.NetworkParticipantItemBuilder;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runners.MethodSorters;

import java.util.GregorianCalendar;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

/**
 * Created by rnd001 on 2/10/2017.
 */
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class TransactWithMapperTest extends AbstractTransactTest{

    @BeforeClass
    public static void setUp() throws Exception {
        final Injector injector = Guice.createInjector(new TransactWithMapperTest.MyModule());
        transact = injector.getInstance(ITransact.class);
    }

    @AfterClass
    public static void tearDown() throws Exception {

    }


    public static class MyModule extends AbstractModule {
        protected void configure() {
            bind(IAmazonDynamoDBClient.class).to(RemoteAmazonDynamoDBClient.class);
            bind(DynamoItemBuilderFactory.class);
            bind(com.inttra.mercury.connectors.db.ITransact.class).to(TransactWithMapper.class);
            bind(NetworkParticipantItemBuilder.class).annotatedWith(Names.named("NetworkParticipantItemBuilder")).to(NetworkParticipantItemBuilder.class);

        }
    }

}