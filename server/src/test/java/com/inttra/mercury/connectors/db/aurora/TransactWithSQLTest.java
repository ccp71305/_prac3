package com.inttra.mercury.connectors.db.aurora;

import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.connectors.db.ITransact;
import com.inttra.mercury.message.model.Format;
import com.inttra.mercury.resources.impl.AppInjectorTest;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Created by rnd001 on 3/1/2017.
 */
@Category(IntegrationTest.class)
public class TransactWithSQLTest {
    protected static ITransact<Format> transact;

    @BeforeClass
    public static void before() {
        //NOTE: Using generic Test AppInjector for Guice Configurations
        // If different injector config needed for tests - create different injector here...
        final Injector injector = Guice.createInjector(new AppInjectorTest());
        transact = injector.getInstance(ITransact.class);
    }

    @Test
    public void select() throws Exception {
        Format f = transact.select(Format.builder().id(1).build());
        assertNotNull(f);
        assertTrue(f.getId() == 1);
    }

}