package com.inttra.mercury.visibility.inbound.config;

import io.dropwizard.core.setup.Bootstrap;
import net.sourceforge.argparse4j.inf.Namespace;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class CreateTablesTest {

    @Mock
    Bootstrap<VisibilityInboundApplicationConfig> bootstrap;

    @Mock
    Namespace namespace;

    @Mock
    VisibilityInboundApplicationConfig applicationConfig;

    @InjectMocks
    CreateTables createTables;

    @Test
    void testRun() throws InterruptedException {
        createTables = new CreateTables();
        createTables.run(bootstrap, namespace, applicationConfig);
        verify(applicationConfig, times(3)).getTableConfig(anyString());
    }
}