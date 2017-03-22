package com.inttra.mercury.resources.impl;

import static org.junit.Assert.assertEquals;

import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.model.integrationprofile.IntegrationProfileFormat;
import com.inttra.mercury.persistence.IIntegrationProfileFormatDao;
import com.inttra.mercury.resources.IIntegrationProfileFormatResource;
import java.io.IOException;
import org.junit.Before;
import org.junit.Test;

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
              .getIntegrationProfileFormatById("7a6786a9-3e83-4c60-84f9-3ea0b234a15c");
        assertEquals("My Awesome Status", integrationProfile.getStatus());
    }

    private static class MyModule extends AbstractModule {
        protected void configure() {
            bind(IIntegrationProfileFormatDao.class).to(FakeDao.class);
            bind(IIntegrationProfileFormatResource.class).to(IntegrationProfileFormatResource.class);
        }
    }

    private static class FakeDao implements IIntegrationProfileFormatDao {
        @Override
        public IntegrationProfileFormat getIntegrationProfileFormatById(String id) throws IOException {
            IntegrationProfileFormat integrationProfile = new IntegrationProfileFormat();
            integrationProfile.setStatus("My Awesome Status");
            return integrationProfile;
        }
    }
}