package com.inttra.mercury.oceanschedules.process.loader;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.ConfigurationException;
import com.google.inject.CreationException;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.Module;
import com.google.inject.ProvisionException;
import com.inttra.mercury.InttraServer;
import com.inttra.mercury.oceanschedules.process.common.listener.Listener;
import com.inttra.mercury.oceanschedules.process.common.listener.support.ListenerManager;
import com.inttra.mercury.oceanschedules.process.loader.config.OceanSchedulesLoaderConfig;
import com.inttra.mercury.oceanschedules.process.loader.module.OceanSchedulesLoaderModule;
import com.inttra.mercury.oceanschedules.process.loader.tasks.StagedPortPairProcessor;
import io.dropwizard.setup.Environment;
import mockit.Deencapsulation;
import mockit.Mock;
import mockit.MockUp;
import mockit.Mocked;
import com.google.inject.spi.Message;
import org.junit.Test;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.Arrays;

import static org.junit.Assert.assertEquals;

public class OceanSchedulesLoaderTest {
    @Mocked
    OceanSchedulesLoaderModule oceanSchedulesLoaderModule;

    @Mocked
    OceanSchedulesLoaderConfig config;

    /**
     * Test valid newServer
     */
    @Test
    public void newServerMothod(@Mocked InttraServer<OceanSchedulesLoaderConfig> server) throws Exception {
        new MockUp<InttraServer>() {
            @Mock
            InttraServer build() {
                return server;
            }
        };
        InttraServer<OceanSchedulesLoaderConfig> inttraServer =
                Deencapsulation.invoke(OceanSchedulesLoader.class,
                        "newServer");

        assertEquals(server, inttraServer);
    }


    /**
     * Test failure for startListener
     */
    @Test
    public void failedStartListenerMethod(@Mocked OceanSchedulesLoaderConfig config,
                                          @Mocked Environment environment,
                                          @Mocked Injector injector) throws Exception {
        String failure = "This failed";
        new MockUp<ListenerManager>() {
            @Mock
            public void start() throws Exception {
                throw new Exception(failure);
            }
        };
        try {
            Deencapsulation.invoke(OceanSchedulesLoader.class,
                    "startListener",
                    config, environment, injector);
        } catch (Exception e) {
            assertEquals(failure, e.getMessage());
        }
    }

    /**
     * Test valid startListener
     */
    @Test
    public void passedStartListenerMethod(@Mocked OceanSchedulesLoaderConfig config,
                                          @Mocked Environment environment,
                                          @Mocked Listener listener) throws Exception {
        Injector injector = new MockUp<Injector>() {
            @Mock
            public <T> T getInstance(Class<T> type) throws ConfigurationException, ProvisionException {
                return (T)listener;
            }
        }.getMockInstance();

        new MockUp<ListenerManager>() {
            @Mock
            public void $init(Listener sqsListener) {
                assertEquals(listener, sqsListener);
            }
            @Mock
            public void start() throws Exception {
                return;
            }
        };

        Deencapsulation.invoke(OceanSchedulesLoader.class,
                "startListener",
                config, environment, injector);

    }

    /**
     * Test null array
     */
    @Test(expected = NoClassDefFoundError.class)
    public void nullInput() throws Exception {
        OceanSchedulesLoader.main(null);
    }

    /**
     * Test empty array
     */
    @Test(expected = NoClassDefFoundError.class)
    public void emptyInput()  throws Exception {
        OceanSchedulesLoader.main(new String[] {});
    }

    /**
     * Test empty argument
     */
    @Test(expected = NoClassDefFoundError.class)
    public void emptyInputArgument()  throws Exception {
        OceanSchedulesLoader.main(new String[] {""});
    }

    /**
     * Test null argument
     */
    @Test(expected = NoClassDefFoundError.class)
    public void  nullInputArgument()  throws Exception {
        OceanSchedulesLoader.main(new String[] {null});
    }


    /**
     * Test valid input
     */
    @Test
    public void validMain(@Mocked InttraServer<OceanSchedulesLoaderConfig> server,
                          @Mocked OceanSchedulesLoaderConfig config,
                          @Mocked Environment environment,
                          @Mocked Listener listener) throws Exception {
        String[] expectedArgs = new String[] {"arg1"};
        new MockUp<InttraServer>() {
            @Mock
            InttraServer build() {
                return server;
            }
            void run(String[] args) {
                assertEquals(expectedArgs, args);
                return;
            }
        };
        new MockUp<Injector>() {
            @Mock
            public <T> T getInstance(Class<T> type) throws ConfigurationException, ProvisionException {
                return (T)listener;
            }
        }.getMockInstance();

        new MockUp<ListenerManager>() {
            @Mock
            public void $init(Listener sqsListener) {
                assertEquals(listener, sqsListener);
            }
            @Mock
            public void start() throws Exception {
                return;
            }
        };
        OceanSchedulesLoader.main(expectedArgs);

    }

}