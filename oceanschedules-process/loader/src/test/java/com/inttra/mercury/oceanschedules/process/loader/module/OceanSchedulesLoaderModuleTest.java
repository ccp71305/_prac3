package com.inttra.mercury.oceanschedules.process.loader.module;

import com.aliyun.oss.ClientConfiguration;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.ConfigurationException;
import com.google.inject.CreationException;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.Module;
import com.google.inject.ProvisionException;
import com.inttra.mercury.oceanschedules.process.loader.config.ElasticSearchConfig;
import com.inttra.mercury.oceanschedules.process.loader.config.OceanSchedulesLoaderConfig;
import mockit.Invocation;
import mockit.Mock;
import mockit.MockUp;
import mockit.Mocked;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

public class OceanSchedulesLoaderModuleTest {

    @Mocked
    OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig;

    @Mocked
    ElasticSearchConfig elasticSearchConfig;

    @Mocked
    ClientConfiguration clientConfiguration;

    @Mocked
    AmazonS3 amazonS3;

    @Mocked
    AmazonS3ClientBuilder amazonS3ClientBuilder;

    /**
     * Test new instance
     */
    @Test
    public void newInstance() throws  Exception {
        OceanSchedulesLoaderModule oceanSchedulesLoaderModule = new OceanSchedulesLoaderModule(oceanSchedulesLoaderConfig);
        assertNotNull(oceanSchedulesLoaderModule);
    }

    /**
     * Test configure method
     */
    @Test
    public void configure() {
        String esNode = "ES_NODE";
        new MockUp<ElasticSearchConfig>() {
            @Mock
            public String getEsNode() {
                return esNode;
            }
        };

        final Injector injector =  Guice.createInjector(new OceanSchedulesLoaderModule(oceanSchedulesLoaderConfig));
        OceanSchedulesLoaderConfig config = injector.getBinding(OceanSchedulesLoaderConfig.class).getProvider().get();
        assertNotNull(config);
        assertEquals(esNode, config.getEsConfig().getEsNode());

    }
}