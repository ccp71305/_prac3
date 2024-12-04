package com.inttra.mercury.visibility.inbound.config;

import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.config.ElasticSearchServiceConfig;
import org.elasticsearch.client.RestHighLevelClient;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.doReturn;

@ExtendWith(MockitoExtension.class)
class ElasticSearchClientModuleTest {

    @Mock
    ElasticSearchServiceConfig config;

    @Test
    void configure() {
        doReturn("http://elastic-search.com/").when(config).getEndpointUrl();
        ElasticSearchClientModule elasticSearchClientModule = new ElasticSearchClientModule(config);
        Injector injector = Guice.createInjector(elasticSearchClientModule);
        System.out.println(injector.getAllBindings());
        assertNotNull(injector.getInstance(RestHighLevelClient.class));
    }
}