package com.inttra.mercury.resources.impl;

import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.model.integrationprofile.IntegrationProfileFormat;
import com.inttra.mercury.persistence.IIntegrationProfileFormatDao;
import com.inttra.mercury.resources.IIntegrationProfileFormatResource;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;

import static org.junit.Assert.assertEquals;

/**
 * Test for Network Participant Resource
 */
public class IntegrationProfileFormatResourceTest {
    private IIntegrationProfileFormatResource instance;

    @Before
    public void setUp() throws Exception {
        Injector injector = Guice.createInjector(new MyModule());
        instance = injector.getInstance(IIntegrationProfileFormatResource.class);
    }

    @Test
    public void testGetIntegrationProfileFormatById() throws Exception {
        IntegrationProfileFormat integrationProfile = instance
              .getIntegrationProfileFormatById(1);
        assertEquals("My Awesome Status", integrationProfile.getFormat());
    }

    private static class MyModule extends AbstractModule {
        protected void configure() {
            bind(IIntegrationProfileFormatDao.class).to(FakeDao.class);
            bind(IIntegrationProfileFormatResource.class).to(IntegrationProfileFormatResource.class);
        }
    }

    private static class FakeDao implements IIntegrationProfileFormatDao {
        @Override
        public IntegrationProfileFormat getIntegrationProfileFormatById(int id) throws IOException {
            IntegrationProfileFormat integrationProfile = new IntegrationProfileFormat();
            integrationProfile.setFormat("My Awesome Status");
            return integrationProfile;
        }

        @Override
        public IntegrationProfileFormat getIntegrationProfileFormat(IntegrationProfileFormat integrationProfileFormat) {
            return null;
        }

        @Override
        public IntegrationProfileFormat addIntegrationProfileFormat(IntegrationProfileFormat integrationProfileFormat) {
            return null;
        }
    }
}