package com.inttra.mercury.connectors.db.dynamodb;

import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.name.Names;
import com.inttra.mercury.connectors.db.ITransact;
import com.inttra.mercury.model.DynamoItemBuilderFactory;
import com.inttra.mercury.model.networkparticipant.NetworkParticipantItemBuilder;
import org.junit.BeforeClass;
import org.junit.FixMethodOrder;
import org.junit.runners.MethodSorters;

/**
 * Created by rnd001 on 2/10/2017.
 */
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class TransactWithDocumentTest extends AbstractTransactTest{

    @BeforeClass
    public static void setUp() throws Exception {
        final Injector injector = Guice.createInjector(new TransactWithDocumentTest.MyModule());
        transact = injector.getInstance(ITransact.class);
    }

    @Override
    public void t3_update() throws Exception {
        //TODO: when implementing update
    }

    @Override
    public void t4_update_SkipNulls() throws Exception {
        //TODO: when implementing update
    }

    @Override
    public void t7_delete() throws Exception {
        //TODO: when implementing delete
    }

    private static class MyModule extends AbstractModule {
        protected void configure() {
            bind(IAmazonDynamoDBClient.class).to(RemoteAmazonDynamoDBClient.class);
            bind(DynamoItemBuilderFactory.class);
            bind(ITransact.class).to(TransactWithDocument.class);
            bind(NetworkParticipantItemBuilder.class).annotatedWith(Names.named("NetworkParticipantItemBuilder")).to(NetworkParticipantItemBuilder.class);

        }
    }

}