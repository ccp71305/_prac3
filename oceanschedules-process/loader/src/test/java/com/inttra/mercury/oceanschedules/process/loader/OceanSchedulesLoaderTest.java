package com.inttra.mercury.oceanschedules.process.loader;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.CreationException;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.Module;
import com.inttra.mercury.oceanschedules.process.common.config.BaseAWSConfig;
import com.inttra.mercury.oceanschedules.process.common.listener.SQSListener;
import com.inttra.mercury.oceanschedules.process.loader.config.OceanSchedulesLoaderConfig;
import com.inttra.mercury.oceanschedules.process.loader.module.OceanSchedulesLoaderModule;
import mockit.Mock;
import mockit.MockUp;
import mockit.Mocked;
import mockit.Verifications;
import mockit.Expectations;
import org.junit.Ignore;
import org.junit.Test;

import javax.validation.Validation;
import javax.validation.ValidationException;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.Arrays;

import static org.junit.Assert.assertTrue;

public class OceanSchedulesLoaderTest {
    @Mocked
    private Injector injector;

    /**
     * main - Null input array
     */
    @Test(expected = IllegalArgumentException.class)
    public void nullInput() throws Exception {
        OceanSchedulesLoader.main(null);
    }

    /**
     * main - Empty input array
     */
    @Test(expected = IllegalArgumentException.class)
    public void emptyInput()  throws Exception {
        OceanSchedulesLoader.main(new String[] {});
    }

    /**
     * main - Non-null array, with empty element
     */
    @Test(expected = IllegalArgumentException.class)
    public void emptyInputArgument()  throws Exception {
        OceanSchedulesLoader.main(new String[] {""});
    }

    /**
     * main - Non-null array, with null element
     */
    @Test(expected = IllegalArgumentException.class)
    public void  nullInputArgument()  throws Exception {
        OceanSchedulesLoader.main(new String[] {null});
    }

    /**
     * main - Too many arguments
     */
    @Test(expected = IllegalArgumentException.class)
    public void  tooManyArguments()  throws Exception {
        OceanSchedulesLoader.main(new String[] {"a","b"});
    }

    /**
     * loadConfig - File does not exist
     */
    @Test(expected = FileNotFoundException.class)
    public void missingFile() throws Exception {
        new MockUp<Files>() {
            @Mock
            boolean exists(Path path, LinkOption... options) {
                return false;
            }
        };
        OceanSchedulesLoader.main(new String[] {"arg1"});
    }

    /**
     * loadConfig - File read error
     */
    @Test(expected = IOException.class)
    public void fileReadError(@Mocked ObjectMapper mapper) throws Exception {
        new MockUp<Files>() {
            @Mock
            boolean exists(Path path,LinkOption... options) {
                return true;
            }
        };
        new Expectations() {{
            mapper.readValue((File)any, (Class)any);
            result = new IOException("Mock file read error");
            }
        };
        OceanSchedulesLoader.main(new String[] {"arg1"});
    }

    /**
     * loadConfig - JSON Parse error
     */
    @Test(expected = JsonParseException.class)
    public void fileParsingError(@Mocked ObjectMapper mapper) throws Exception {
        new MockUp<Files>() {
            @Mock
            boolean exists(Path path,LinkOption... options) {
                return true;
            }
        };
        new Expectations() {{
            mapper.readValue((File)any, (Class)any);
            result = new JsonParseException("Mocked parse failure",null);
        }};

        OceanSchedulesLoader.main(new String[] {"arg1"});
    }

    /**
     * main - Guice failure
     */
    @Ignore
    @Test(expected = CreationException.class)
    public void guiceFailure(@Mocked ObjectMapper mapper,
                             @Mocked OceanSchedulesLoaderConfig config,
                             @Mocked Validation validation,
                             @Mocked ValidatorFactory factory,
                             @Mocked Validator validator) throws Exception {
        new MockUp<Files>() {
            @Mock
            boolean exists(Path path,LinkOption... options) {
                return true;
            }
        };
        new MockUp<Guice>() {
            @Mock
            Injector createInjector(Module... modules) {
                throw new CreationException(Arrays.asList(new com.google.inject.spi.Message("this is an error")));
            }
        };
        new Expectations() {{
            mapper.readValue((File)any, (Class)any);
            result = config;
        }};

        OceanSchedulesLoader.main(new String[] {"arg1"});
    }


    /**
     * validateConfig - Test int value
     */
    @Test
    public void testMissingIntValue(@Mocked ObjectMapper mapper) throws Exception {
        BaseAWSConfig awsConfig = new BaseAWSConfig();

        OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig = new OceanSchedulesLoaderConfig();
        oceanSchedulesLoaderConfig.setAwsConfig(awsConfig);
        new MockUp<Files>() {
            @Mock
            boolean exists(Path path,LinkOption... options) {
                return true;
            }
        };
        new Expectations() {{
            mapper.readValue((File)any, (Class)any);
            result = oceanSchedulesLoaderConfig;
        }};
        try {
            OceanSchedulesLoader.main(new String[] {"arg1"});
        } catch (ValidationException e) {
            assertTrue(e.getMessage().contains("awsConfig.maxNumberOfMessages -> must be greater than or equal to 1"));
        }
    }

    /**
     * validateConfig - Test not null value
     */
    @Test
    public void testMissingStringValue(@Mocked ObjectMapper mapper) throws Exception {
        BaseAWSConfig awsConfig = new BaseAWSConfig();
        awsConfig.setMaxNumberOfMessages(1);
        awsConfig.setWaitTimeSeconds(1);

        OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig = new OceanSchedulesLoaderConfig();
        oceanSchedulesLoaderConfig.setAwsConfig(awsConfig);
        new MockUp<Files>() {
            @Mock
            boolean exists(Path path,LinkOption... options) {
                return true;
            }
        };
        new Expectations() {{
            mapper.readValue((File)any, (Class)any);
            result = oceanSchedulesLoaderConfig;
        }};

        try {
            OceanSchedulesLoader.main(new String[] {"arg1"});
        } catch (ValidationException e) {
            assertTrue(e.getMessage().contains("awsConfig.inQueueUrl -> must not be null"));
        }
    }

    /**
     * validateConfig - Test empty value
     */
    @Test
    public void testEmptyStringValue(@Mocked ObjectMapper mapper) throws Exception {
        BaseAWSConfig awsConfig = new BaseAWSConfig();
        awsConfig.setMaxNumberOfMessages(1);
        awsConfig.setWaitTimeSeconds(1);
        awsConfig.setInQueueUrl("");

        OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig = new OceanSchedulesLoaderConfig();
        oceanSchedulesLoaderConfig.setAwsConfig(awsConfig);
        new MockUp<Files>() {
            @Mock
            boolean exists(Path path,LinkOption... options) {
                return true;
            }
        };
        new Expectations() {{
            mapper.readValue((File)any, (Class)any);
            result = oceanSchedulesLoaderConfig;
        }};

        try {
            OceanSchedulesLoader.main(new String[] {"arg1"});
        } catch (ValidationException e) {
            assertTrue(e.getMessage().contains("awsConfig.inQueueUrl -> size must be between 1 and 2147483647"));
        }
    }

    /**
     * main - Valid
     */
    @Ignore
    public void validMain(@Mocked ObjectMapper mapper,
                          @Mocked OceanSchedulesLoaderModule module,
                          @Mocked SQSListener listener,
                          @Mocked OceanSchedulesLoaderConfig config,
                          @Mocked Validation validation,
                          @Mocked ValidatorFactory factory,
                          @Mocked Validator validator) throws Exception {
        new MockUp<Files>() {
            @Mock
            boolean exists(Path path,LinkOption... options) {
                return true;
            }
        };
        new MockUp<Guice>() {
            @Mock
            Injector createInjector(Module... modules) {
                return injector;
            }
        };

        new Expectations() {{
            mapper.readValue((File)any, (Class)any);
            result = config;
        }};

        OceanSchedulesLoader.main(new String[] {"arg1"});
        new Verifications() {{
            validator.validate(config); times = 1;
            listener.startup(); times = 1;
        }};

    }

}