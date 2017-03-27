package com.inttra.mercury.resources.impl;

import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.model.integrationprofile.IntegrationProfile;
import com.inttra.mercury.persistence.IIntegrationProfileDao;
import com.inttra.mercury.resources.IIntegrationProfileResource;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;

import static org.junit.Assert.assertEquals;

/**
 * Test for Network Participant Resource
 */
public class IntegrationProfileResourceTest {


    private IIntegrationProfileResource instance;

    @Before
    public void setUp() throws Exception {
        Injector injector = Guice.createInjector(new MyModule());
        instance = injector.getInstance(IIntegrationProfileResource.class);
    }

    @Test
    public void testGetIntegrationProfileById() throws Exception {
        IntegrationProfile integrationProfile = instance
              .getIntegrationProfileById(1);
        assertEquals("My Awesome Status", integrationProfile.getStatus());
    }

    private static class MyModule extends AbstractModule {
        protected void configure() {
            bind(IIntegrationProfileDao.class).to(FakeDao.class);
            bind(IIntegrationProfileResource.class).to(IntegrationProfileResource.class);
        }
    }

    private static class FakeDao implements IIntegrationProfileDao {
        @Override
        public IntegrationProfile getIntegrationProfileById(int id) throws IOException {
            IntegrationProfile integrationProfile = new IntegrationProfile();
            integrationProfile.setStatus("My Awesome Status");
            return integrationProfile;
        }

        @Override
        public IntegrationProfile getIntegrationProfile(IntegrationProfile integrationProfile) {
            return null;
        }

        @Override
        public IntegrationProfile addIntegrationProfile(IntegrationProfile integrationProfile) {
            return integrationProfile;
        }
    }
}