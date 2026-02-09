package com.inttra.mercury.registration.common;

import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.Key;
import com.google.inject.name.Names;
import com.inttra.mercury.registration.config.RegistrationConfig;
import com.inttra.mercury.registration.config.RegistrationEmailConfig;
import io.dropwizard.core.setup.Environment;
import io.dropwizard.jersey.setup.JerseyEnvironment;
import io.dropwizard.lifecycle.setup.ExecutorServiceBuilder;
import io.dropwizard.lifecycle.setup.LifecycleEnvironment;
import io.dropwizard.util.Duration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.Queue;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.RejectedExecutionHandler;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("ApplicationModule - Unit Tests")
class ApplicationModuleUnitTest {

    @Mock
    private Environment environment;

    @Mock
    private RegistrationConfig registrationConfig;

    @Mock
    private JerseyEnvironment jerseyEnvironment;

    @Mock
    private LifecycleEnvironment lifecycleEnvironment;

    @Mock
    private ExecutorServiceBuilder executorServiceBuilder;

    @Mock
    private ExecutorService executorService;

    @Mock
    private RegistrationEmailConfig registrationEmailConfig;

    private ApplicationModule applicationModule;

    @BeforeEach
    void setUp() {
        // Setup common mock behaviors
        when(environment.jersey()).thenReturn(jerseyEnvironment);
        when(environment.lifecycle()).thenReturn(lifecycleEnvironment);
        when(registrationConfig.getEmailSenderConfig()).thenReturn(registrationEmailConfig);

        // Setup executor service builder chain
        when(lifecycleEnvironment.executorService(ApplicationModule.NAME)).thenReturn(executorServiceBuilder);
        when(executorServiceBuilder.minThreads(anyInt())).thenReturn(executorServiceBuilder);
        when(executorServiceBuilder.maxThreads(anyInt())).thenReturn(executorServiceBuilder);
        when(executorServiceBuilder.keepAliveTime(any(Duration.class))).thenReturn(executorServiceBuilder);
        when(executorServiceBuilder.workQueue(any(BlockingQueue.class))).thenReturn(executorServiceBuilder);
        when(executorServiceBuilder.shutdownTime(any(Duration.class))).thenReturn(executorServiceBuilder);
        when(executorServiceBuilder.rejectedExecutionHandler(any(RejectedExecutionHandler.class)))
                .thenReturn(executorServiceBuilder);
        when(executorServiceBuilder.build()).thenReturn(executorService);
    }

    @Test
    @DisplayName("constructor - with valid config and environment - should create instance")
    void constructor_withValidConfigAndEnvironment_shouldCreateInstance() {
        // When
        ApplicationModule module = assertDoesNotThrow(() -> 
            new ApplicationModule(registrationConfig, environment)
        );

        // Then
        assertNotNull(module);
    }

    @Test
    @DisplayName("constructor - with null config - should not throw during instantiation")
    void constructor_withNullConfig_shouldNotThrowDuringInstantiation() {
        // When & Then
        assertDoesNotThrow(() -> new ApplicationModule(null, environment));
    }

    @Test
    @DisplayName("constructor - with null environment - should not throw during instantiation")
    void constructor_withNullEnvironment_shouldNotThrowDuringInstantiation() {
        // When & Then
        assertDoesNotThrow(() -> new ApplicationModule(registrationConfig, null));
    }

    @Test
    @DisplayName("NAME constant - should equal processor")
    void nameConstant_shouldEqualProcessor() {
        // Then
        assertEquals("processor", ApplicationModule.NAME);
    }

    @Test
    @DisplayName("module installation - with Guice injector - should install successfully")
    void moduleInstallation_withGuiceInjector_shouldInstallSuccessfully() {
        // Given
        applicationModule = new ApplicationModule(registrationConfig, environment);

        // When & Then
        assertDoesNotThrow(() -> {
            Injector injector = Guice.createInjector(applicationModule);
            assertNotNull(injector);
        });
    }

    @Test
    @DisplayName("module installation - should register XSS components with Jersey")
    void moduleInstallation_shouldRegisterXSSComponentsWithJersey() {
        // Given
        applicationModule = new ApplicationModule(registrationConfig, environment);

        // When
        assertDoesNotThrow(() -> Guice.createInjector(applicationModule));

        // Then
        verify(jerseyEnvironment, times(2)).register(any(Class.class));
    }

    @Test
    @DisplayName("module installation - should create executor service")
    void moduleInstallation_shouldCreateExecutorService() {
        // Given
        applicationModule = new ApplicationModule(registrationConfig, environment);

        // When
        assertDoesNotThrow(() -> Guice.createInjector(applicationModule));

        // Then
        verify(lifecycleEnvironment, times(1)).executorService(ApplicationModule.NAME);
        verify(executorServiceBuilder, times(1)).build();
    }

    @Test
    @DisplayName("module installation - should bind Queue with processor name")
    void moduleInstallation_shouldBindQueueWithProcessorName() {
        // Given
        applicationModule = new ApplicationModule(registrationConfig, environment);

        // When
        Injector injector = assertDoesNotThrow(() -> Guice.createInjector(applicationModule));

        // Then
        Queue queue = injector.getInstance(Key.get(Queue.class, Names.named(ApplicationModule.NAME)));
        assertNotNull(queue);
        assertTrue(queue instanceof ArrayBlockingQueue);
    }

    @Test
    @DisplayName("module installation - should bind ExecutorService with processor name")
    void moduleInstallation_shouldBindExecutorServiceWithProcessorName() {
        // Given
        applicationModule = new ApplicationModule(registrationConfig, environment);

        // When
        Injector injector = assertDoesNotThrow(() -> Guice.createInjector(applicationModule));

        // Then
        ExecutorService service = injector.getInstance(
            Key.get(ExecutorService.class, Names.named(ApplicationModule.NAME))
        );
        assertNotNull(service);
    }

    @Test
    @DisplayName("module installation - should bind RegistrationEmailConfig")
    void moduleInstallation_shouldBindRegistrationEmailConfig() {
        // Given
        applicationModule = new ApplicationModule(registrationConfig, environment);

        // When
        Injector injector = assertDoesNotThrow(() -> Guice.createInjector(applicationModule));

        // Then
        RegistrationEmailConfig config = injector.getInstance(RegistrationEmailConfig.class);
        assertNotNull(config);
        assertEquals(registrationEmailConfig, config);
    }

    @Test
    @DisplayName("module installation - should access jersey environment")
    void moduleInstallation_shouldAccessJerseyEnvironment() {
        // Given
        applicationModule = new ApplicationModule(registrationConfig, environment);

        // When
        assertDoesNotThrow(() -> Guice.createInjector(applicationModule));

        // Then
        verify(environment, times(2)).jersey(); // Called twice for XSSInterceptor and XSSFilter
    }

    @Test
    @DisplayName("module installation - should access lifecycle environment")
    void moduleInstallation_shouldAccessLifecycleEnvironment() {
        // Given
        applicationModule = new ApplicationModule(registrationConfig, environment);

        // When
        assertDoesNotThrow(() -> Guice.createInjector(applicationModule));

        // Then
        verify(environment, times(1)).lifecycle();
    }

    @Test
    @DisplayName("module installation - should configure executor service with min threads")
    void moduleInstallation_shouldConfigureExecutorServiceWithMinThreads() {
        // Given
        applicationModule = new ApplicationModule(registrationConfig, environment);

        // When
        assertDoesNotThrow(() -> Guice.createInjector(applicationModule));

        // Then
        verify(executorServiceBuilder, times(1)).minThreads(15);
    }

    @Test
    @DisplayName("module installation - should configure executor service with max threads")
    void moduleInstallation_shouldConfigureExecutorServiceWithMaxThreads() {
        // Given
        applicationModule = new ApplicationModule(registrationConfig, environment);

        // When
        assertDoesNotThrow(() -> Guice.createInjector(applicationModule));

        // Then
        verify(executorServiceBuilder, times(1)).maxThreads(30);
    }

    @Test
    @DisplayName("module installation - should configure executor service with keep alive time")
    void moduleInstallation_shouldConfigureExecutorServiceWithKeepAliveTime() {
        // Given
        applicationModule = new ApplicationModule(registrationConfig, environment);

        // When
        assertDoesNotThrow(() -> Guice.createInjector(applicationModule));

        // Then
        verify(executorServiceBuilder, times(1)).keepAliveTime(any(Duration.class));
    }

    @Test
    @DisplayName("module installation - should configure executor service with shutdown time")
    void moduleInstallation_shouldConfigureExecutorServiceWithShutdownTime() {
        // Given
        applicationModule = new ApplicationModule(registrationConfig, environment);

        // When
        assertDoesNotThrow(() -> Guice.createInjector(applicationModule));

        // Then
        verify(executorServiceBuilder, times(1)).shutdownTime(any(Duration.class));
    }

    @Test
    @DisplayName("module installation - should configure executor service with work queue")
    void moduleInstallation_shouldConfigureExecutorServiceWithWorkQueue() {
        // Given
        applicationModule = new ApplicationModule(registrationConfig, environment);

        // When
        assertDoesNotThrow(() -> Guice.createInjector(applicationModule));

        // Then
        verify(executorServiceBuilder, times(1)).workQueue(any(BlockingQueue.class));
    }

    @Test
    @DisplayName("module installation - should configure executor service with rejected execution handler")
    void moduleInstallation_shouldConfigureExecutorServiceWithRejectedExecutionHandler() {
        // Given
        applicationModule = new ApplicationModule(registrationConfig, environment);

        // When
        assertDoesNotThrow(() -> Guice.createInjector(applicationModule));

        // Then
        verify(executorServiceBuilder, times(1)).rejectedExecutionHandler(any(RejectedExecutionHandler.class));
    }

    @Test
    @DisplayName("module installation - should access email sender config from registration config")
    void moduleInstallation_shouldAccessEmailSenderConfigFromRegistrationConfig() {
        // Given
        applicationModule = new ApplicationModule(registrationConfig, environment);

        // When
        assertDoesNotThrow(() -> Guice.createInjector(applicationModule));

        // Then
        verify(registrationConfig, times(1)).getEmailSenderConfig();
    }

    @Test
    @DisplayName("module installation - bound queue should have capacity of 75")
    void moduleInstallation_boundQueueShouldHaveCapacityOf75() {
        // Given
        applicationModule = new ApplicationModule(registrationConfig, environment);

        // When
        Injector injector = assertDoesNotThrow(() -> Guice.createInjector(applicationModule));

        // Then
        Queue queue = injector.getInstance(Key.get(Queue.class, Names.named(ApplicationModule.NAME)));
        if (queue instanceof ArrayBlockingQueue) {
            ArrayBlockingQueue<?> blockingQueue = (ArrayBlockingQueue<?>) queue;
            assertEquals(75, blockingQueue.remainingCapacity());
        }
    }
}

