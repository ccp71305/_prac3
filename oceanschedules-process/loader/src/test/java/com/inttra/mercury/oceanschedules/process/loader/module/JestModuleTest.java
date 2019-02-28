package com.inttra.mercury.oceanschedules.process.loader.module;

import com.amazonaws.auth.AWSCredentialsProvider;
import com.amazonaws.regions.AwsRegionProvider;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.config.ElasticSearchServiceConfig;
import com.inttra.mercury.oceanschedules.process.loader.config.ElasticSearchConfig;
import com.inttra.mercury.oceanschedules.process.loader.config.OceanSchedulesLoaderConfig;
import io.searchbox.client.JestClient;
import io.searchbox.client.JestClientFactory;
import io.searchbox.client.config.HttpClientConfig;
import mockit.Deencapsulation;
import mockit.Mock;
import mockit.MockUp;
import mockit.Mocked;
import mockit.integration.junit4.JMockit;
import org.apache.http.client.HttpRequestRetryHandler;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import vc.inreach.aws.request.AWSSigner;
import vc.inreach.aws.request.AWSSigningRequestInterceptor;

import static org.junit.Assert.*;

@RunWith(JMockit.class)
public class JestModuleTest {
    private OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig;
    private ElasticSearchConfig elasticSearchConfig;

    @Mocked
    private AWSCredentialsProvider awsCredentialsProvider;

    @Mocked
    private AwsRegionProvider awsRegionProvider;

    @Mocked
    private AWSSigner awsSigner;

    @Mocked
    private AWSSigningRequestInterceptor awsSigningRequestInterceptor;

    @Mocked
    private HttpClientConfig httpClientConfig;

    @Mocked
    private JestClientFactory jestClientFactory;

    @Mocked
    private JestClient jestClient;

    @Before
    public void setup() {
        elasticSearchConfig = new ElasticSearchConfig();
        elasticSearchConfig.setEndpointUrl("https://search-inttra-int-es-osng-hexrya7ovva6z5prjhy5e5cp6e.us-east-1.es.amazonaws.com");
        elasticSearchConfig.setRegion("us-east-1");
        oceanSchedulesLoaderConfig = new OceanSchedulesLoaderConfig();
        oceanSchedulesLoaderConfig.setEsConfig(elasticSearchConfig);
    }

    @Test
    public void testConfigure() {
        JestClient newClient = new MockUp<JestClient>() {
            @Mock
            public String toString() {
                return elasticSearchConfig.getEndpointUrl();
            }
        }.getMockInstance();

        new MockUp<JestClientFactory>() {
            @Mock
            public JestClient getObject() {
                return newClient;
            }
        };

        final Injector injector = Guice.createInjector(new JestModule(oceanSchedulesLoaderConfig.getEsConfig()));
        JestClient client = injector.getBinding(JestClient.class).getProvider().get();
        assertEquals(newClient, client);
    }

    @Test
    public void testNewClient() {
        JestClient newClient = new MockUp<JestClient>() {
            @Mock
            public String toString() {
                return elasticSearchConfig.getEndpointUrl();
            }
        }.getMockInstance();

        new MockUp<JestClientFactory>() {
            @Mock
            public JestClient getObject() {
                return newClient;
            }
        };

        JestModule mod = new JestModule(oceanSchedulesLoaderConfig.getEsConfig());
        JestClient client = mod.newClient(oceanSchedulesLoaderConfig.getEsConfig());
        assertEquals(newClient, client);
    }

    @Test
    public void testNewAwsSigningClient() {
        JestClient newClient = new MockUp<JestClient>() {
            @Mock
            public String toString() {
                return elasticSearchConfig.getEndpointUrl();
            }
        }.getMockInstance();

        new MockUp<JestClientFactory>() {
            @Mock
            public JestClient getObject() {
                return newClient;
            }
        };

        JestModule mod = new JestModule(oceanSchedulesLoaderConfig.getEsConfig());
        JestClient client = Deencapsulation.invoke(mod, "newAwsSigningClient"
                , "endpointUrl", "region", "service", 3, 3, HttpRequestRetryHandler.class);
        assertEquals(newClient, client);
    }

}