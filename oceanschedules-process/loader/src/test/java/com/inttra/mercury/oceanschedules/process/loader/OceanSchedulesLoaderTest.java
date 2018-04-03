package com.inttra.mercury.oceanschedules.process.loader;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.oceanschedules.process.loader.config.OceanSchedulesLoaderConfig;
import mockit.Mock;
import mockit.MockUp;
import org.junit.Test;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;

public class OceanSchedulesLoaderTest {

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
                throw new JsonParseException(null, "Mocked parse failure");
            }
        };

        OceanSchedulesLoader.main(new String[] {"arg1"});
    }

    /**
     * Test object mapping error
     */
    @Test(expected = JsonMappingException.class)
    public void objectMappingError() throws Exception {
        new MockUp<System>() {
            @Mock
            void exit(int i) {
                throw new RuntimeException("value = " + i);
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
            <T> T readValue(File src, Class<T> valueType)
                    throws IOException,
                    JsonParseException,
                    JsonMappingException {
                throw new JsonMappingException(null, "Mocked mapping failure");
            }
        };

        OceanSchedulesLoader.main(new String[] {"arg1"});
    }

    /**
     * Test valid input
     */
    @Test
    public void validMain()  throws Exception {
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
                return (T) new OceanSchedulesLoaderConfig();
            }
        };

        OceanSchedulesLoader.main(new String[] {"arg1"});

    }

    /**
     * Test new class
     */
    @Test
    public void newClass()  throws Exception {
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
                return (T) new OceanSchedulesLoaderConfig();
            }
        };
        OceanSchedulesLoader osl = new OceanSchedulesLoader();

        osl.main(new String[] {"arg1"});

    }
}