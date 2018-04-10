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
import com.inttra.mercury.oceanschedules.process.loader.config.OceanSchedulesLoaderConfig;
import com.inttra.mercury.oceanschedules.process.loader.module.OceanSchedulesLoaderModule;
import com.inttra.mercury.oceanschedules.process.loader.tasks.StagedPortPairProcessor;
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

public class OceanSchedulesLoaderTest {
    @Mocked OceanSchedulesLoaderModule oceanSchedulesLoaderModule;
    @Mocked Guice guice;
    @Mocked Injector injector;
    @Mocked OceanSchedulesLoaderConfig config;

    /**
     * Test null array
     */
    @Test(expected = IllegalArgumentException.class)
    public void nullInput() throws Exception {
        OceanSchedulesLoader.main(null);
    }

    /**
     * Test empty array
     */
    @Test(expected = IllegalArgumentException.class)
    public void emptyInput()  throws Exception {
        OceanSchedulesLoader.main(new String[] {});
    }

    /**
     * Test empty argument
     */
    @Test(expected = IllegalArgumentException.class)
    public void emptyInputArgument()  throws Exception {
        OceanSchedulesLoader.main(new String[] {""});
    }

    /**
     * Test null argument
     */
    @Test(expected = IllegalArgumentException.class)
    public void  nullInputArgument()  throws Exception {
        OceanSchedulesLoader.main(new String[] {null});
    }

    /**
     * Test too many arguments
     */
    @Test(expected = IllegalArgumentException.class)
    public void  tooManyArguments()  throws Exception {
        OceanSchedulesLoader.main(new String[] {"a","b"});
    }

    /**
     * Test missing config file
     */
    @Test(expected = FileNotFoundException.class)
    public void missingFile() throws Exception {
        new MockUp<Files>() {
            @Mock
            boolean exists(Path path,LinkOption... options) {
                return false;
            }
        };
        OceanSchedulesLoader.main(new String[] {"arg1"});
    }

    /**
     * Test read file error
     */
    @Test(expected = IOException.class)
    public void fileReadError() throws Exception {
        new MockUp<Files>() {
            @Mock
            boolean exists(Path path,LinkOption... options) {
                return true;
            }
        };

        new MockUp<ObjectMapper>() {
            @Mock
            <T> T readValue(File src, Class<T> valueType)
                    throws IOException,
                    JsonParseException,
                    JsonMappingException {
                throw new IOException("Mock file read error");
            }
        };
        OceanSchedulesLoader.main(new String[] {"arg1"});
    }

    /**
     * Test file parsing error
     */
    @Test(expected = JsonParseException.class)
    public void fileParsingError() throws Exception {

        new MockUp<Files>() {
            @Mock
            boolean exists(Path path,LinkOption... options) {
                return true;
            }
        };

        new MockUp<ObjectMapper>() {
            @Mock
            <T> T readValue(File src, Class<T> valueType)
                    throws IOException,
                    JsonParseException,
                    JsonMappingException {
                throw new JsonParseException("Mocked parse failure",null);
            }
        };

        OceanSchedulesLoader.main(new String[] {"arg1"});
    }

    /**
     * Test object mapping error
     */
    @Test(expected = JsonMappingException.class)
    public void objectMappingError() throws Exception {
        new MockUp<Files>() {
            @Mock
            boolean exists(Path path,LinkOption... options) {
                return true;
            }
        };

        new MockUp<ObjectMapper>() {
            @Mock
            <T> T readValue(File src, Class<T> valueType)
                    throws IOException,
                    JsonParseException,
                    JsonMappingException {
                throw new JsonMappingException("Mocked mapping failure");
            }
        };

        OceanSchedulesLoader.main(new String[] {"arg1"});
    }

    /**
     * Test failed startStageProcessor ConfigurationException
     */
    @Test(expected = ConfigurationException.class)
    public void failedStartStageProcessorConfigurationException() throws Exception {
        Injector injector = new MockUp<Injector>() {
            @Mock
            public <T> T getInstance(Class<T> type) throws ConfigurationException, ProvisionException {
                throw new ConfigurationException(Arrays.asList(new Message("mocked error")));
            }
        }.getMockInstance();

        new MockUp<Guice>() {
            @Mock
            Injector createInjector(Module... modules) throws CreationException {
                return injector;
            }
        };

        new MockUp<Files>() {
            @Mock
            boolean exists(Path path,LinkOption... options) {
                return true;
            }
        };

        new MockUp<ObjectMapper>() {
            @Mock
            public <T> T readValue(File src,
                                   Class<T> valueType)
                    throws IOException,
                    JsonParseException,
                    JsonMappingException {
                return (T)config;
            }
        };

        OceanSchedulesLoader.main(new String[] {"arg1"});
    }

    /**
     * Test failed start processes
     */
    @Test(expected = Exception.class)
    public void failedStartStageProcessor() throws Exception {
        StagedPortPairProcessor processor = new MockUp<StagedPortPairProcessor>() {
            @Mock
            public void start () throws Exception {
                throw new Exception("Mocked Exception");
            }
        }.getMockInstance();

        Injector injector = new MockUp<Injector>() {
            @Mock
            public <T> T getInstance(Class<T> type) throws ConfigurationException, ProvisionException {
                return (T)processor;
            }
        }.getMockInstance();

        new MockUp<Guice>() {
            @Mock
            Injector createInjector(Module... modules) throws CreationException {
                return injector;
            }
        };

        new MockUp<OceanSchedulesLoader>() {
            @Mock
            private OceanSchedulesLoaderConfig loadConfigFile(String configPath) throws IOException {
                return config;
            }
        };

        OceanSchedulesLoader.main(new String[] {"arg1"});

    }

    /**
     * Test valid input
     */
    @Test
    public void validMain() throws Exception {
        new MockUp<Files>() {
            @Mock
            boolean exists(Path path,LinkOption... options) {
                return true;
            }
        };

        new MockUp<ObjectMapper>() {
            @Mock
            public <T> T readValue(File src,
                                   Class<T> valueType)
                    throws IOException,
                    JsonParseException,
                    JsonMappingException {
                return (T)config;
            }
        };

        StagedPortPairProcessor processor = new MockUp<StagedPortPairProcessor>() {
            @Mock
            public void start () throws IOException {
                return;
            }
        }.getMockInstance();

        Injector injector = new MockUp<Injector>() {
            @Mock
            public <T> T getInstance(Class<T> type) throws ConfigurationException, ProvisionException {
                return (T)processor;
            }
        }.getMockInstance();

        new MockUp<Guice>() {
            @Mock
            Injector createInjector(Module... modules) throws CreationException {
                return injector;
            }
        };

        OceanSchedulesLoader.main(new String[] {"arg1"});

    }

    /**
     * Test new class
     */
    @Test
    public void newClass() throws Exception {
        new MockUp<Files>() {
            @Mock
            boolean exists(Path path,LinkOption... options) {
                return true;
            }
        };

        new MockUp<ObjectMapper>() {
            @Mock
            public <T> T readValue(File src,
                                   Class<T> valueType)
                    throws IOException,
                    JsonParseException,
                    JsonMappingException {
                return (T)config;
            }
        };

        StagedPortPairProcessor processor = new MockUp<StagedPortPairProcessor>() {
            @Mock
            public void start () throws IOException {
                return;
            }
        }.getMockInstance();

        Injector injector = new MockUp<Injector>() {
            @Mock
            public <T> T getInstance(Class<T> type) throws ConfigurationException, ProvisionException {
                return (T)processor;
            }
        }.getMockInstance();

        new MockUp<Guice>() {
            @Mock
            Injector createInjector(Module... modules) throws CreationException {
                return injector;
            }
        };

        OceanSchedulesLoader osl = new OceanSchedulesLoader();

        osl.main(new String[] {"arg1"});
    }

}