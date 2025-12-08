package com.inttra.mercury.cargo.visibility.grpc;

import com.amazonaws.services.simplesystemsmanagement.AWSSimpleSystemsManagement;
import com.amazonaws.services.simplesystemsmanagement.AWSSimpleSystemsManagementClientBuilder;
import com.amazonaws.services.simplesystemsmanagement.model.GetParametersRequest;
import com.amazonaws.services.simplesystemsmanagement.model.GetParametersResult;
import com.amazonaws.services.simplesystemsmanagement.model.Parameter;
import com.inttra.mercury.cargo.visibility.config.WatermillServiceConfig;
import io.grpc.CallCredentials;
import io.grpc.Metadata;
import io.grpc.Status;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.MockitoAnnotations;

import java.util.Collections;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuthCredentialsTest {

    @Mock
    private WatermillServiceConfig watermillServiceConfig;

    @Mock
    private CallCredentials.RequestInfo requestInfo;

    @Mock
    private CallCredentials.MetadataApplier metadataApplier;

    @Mock
    private AWSSimpleSystemsManagement ssmClient;

    private AutoCloseable closeable;

    @BeforeEach
    void setUp() {
        closeable = MockitoAnnotations.openMocks(this);
    }

    private AuthCredentials createAuthCredentials(String userName, String password, String tenant) {
        when(watermillServiceConfig.getUserIdKey()).thenReturn("/test/userId");
        when(watermillServiceConfig.getPasswordKey()).thenReturn("/test/password");
        when(watermillServiceConfig.getTenant()).thenReturn(tenant);

        // Mock the SSM responses
        Parameter userParam = new Parameter().withValue(userName);
        Parameter passParam = new Parameter().withValue(password);

        GetParametersResult userResult = new GetParametersResult()
                .withParameters(Collections.singletonList(userParam))
                .withInvalidParameters(Collections.emptyList());

        GetParametersResult passResult = new GetParametersResult()
                .withParameters(Collections.singletonList(passParam))
                .withInvalidParameters(Collections.emptyList());

        when(ssmClient.getParameters(any(GetParametersRequest.class)))
                .thenReturn(userResult, passResult);

        try (MockedStatic<AWSSimpleSystemsManagementClientBuilder> mockedBuilder =
                     mockStatic(AWSSimpleSystemsManagementClientBuilder.class)) {
            mockedBuilder.when(AWSSimpleSystemsManagementClientBuilder::defaultClient)
                    .thenReturn(ssmClient);

            return new AuthCredentials(watermillServiceConfig);
        }
    }

    @Test
    void shouldCreateAuthCredentialsWithValidConfig() {
        // Act
        AuthCredentials credentials = createAuthCredentials("testUser", "testPassword", "test-tenant");

        // Assert
        assertThat(credentials).isNotNull();
        verify(watermillServiceConfig).getUserIdKey();
        verify(watermillServiceConfig).getPasswordKey();
        verify(watermillServiceConfig).getTenant();
    }

    @Test
    void shouldApplyRequestMetadataWithCorrectHeaders() {
        // Arrange
        String expectedUserName = "prodUser";
        String expectedPassword = "prodPassword";
        String tenant = "production-tenant";

        AuthCredentials credentials = createAuthCredentials(expectedUserName, expectedPassword, tenant);

        ArgumentCaptor<Metadata> metadataCaptor = ArgumentCaptor.forClass(Metadata.class);
        AtomicBoolean executorCalled = new AtomicBoolean(false);

        Executor directExecutor = command -> {
            executorCalled.set(true);
            command.run();
        };

        // Act
        credentials.applyRequestMetadata(requestInfo, directExecutor, metadataApplier);

        // Assert
        assertThat(executorCalled.get()).isTrue();
        verify(metadataApplier).apply(metadataCaptor.capture());
        verify(metadataApplier, never()).fail(any(Status.class));

        Metadata capturedMetadata = metadataCaptor.getValue();
        assertThat(capturedMetadata).isNotNull();
        assertThat(capturedMetadata.get(AuthCredentials.USERNAME_METADATA_KEY)).isEqualTo(expectedUserName);
        assertThat(capturedMetadata.get(AuthCredentials.PASSWORD_METADATA_KEY)).isEqualTo(expectedPassword);
        assertThat(capturedMetadata.get(AuthCredentials.TENANT_METADATA_KEY)).isEqualTo(tenant);
    }

    @Test
    void shouldHandleExceptionInApplyRequestMetadata() {
        // Arrange
        AuthCredentials credentials = createAuthCredentials("errorUser", "errorPassword", "error-tenant");

        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        AtomicBoolean executorCalled = new AtomicBoolean(false);
        RuntimeException testException = new RuntimeException("Test exception");

        Executor directExecutor = command -> {
            executorCalled.set(true);
            command.run();
        };

        // Mock metadataApplier to throw exception
        doThrow(testException).when(metadataApplier).apply(any(Metadata.class));

        // Act
        credentials.applyRequestMetadata(requestInfo, directExecutor, metadataApplier);

        // Assert
        assertThat(executorCalled.get()).isTrue();
        verify(metadataApplier).fail(statusCaptor.capture());
        verify(metadataApplier).apply(any(Metadata.class));

        Status capturedStatus = statusCaptor.getValue();
        assertThat(capturedStatus).isNotNull();
        assertThat(capturedStatus.getCode()).isEqualTo(Status.Code.UNAUTHENTICATED);
        assertThat(capturedStatus.getCause()).isEqualTo(testException);
    }

    @Test
    void shouldCallThisUsesUnstableApiWithoutErrors() {
        // Arrange
        AuthCredentials credentials = createAuthCredentials("user", "pass", "test-tenant");

        // Act - this method is a no-op but should not throw
        credentials.thisUsesUnstableApi();

        // Assert - no exception thrown
        assertThat(credentials).isNotNull();
    }

    @Test
    void shouldHandleNullTenant() {
        // Arrange
        AuthCredentials credentials = createAuthCredentials("username", "password", null);

        // Act
        Executor directExecutor = Runnable::run;
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);

        credentials.applyRequestMetadata(requestInfo, directExecutor, metadataApplier);

        // Assert
        verify(metadataApplier).fail(statusCaptor.capture());
        verify(metadataApplier, never()).apply(any(Metadata.class));

        Status capturedStatus = statusCaptor.getValue();
        assertThat(capturedStatus).isNotNull();
        assertThat(capturedStatus.getCode()).isEqualTo(Status.Code.UNAUTHENTICATED);
        assertThat(capturedStatus.getCause()).isInstanceOf(NullPointerException.class);
    }

    @Test
    void shouldHandleEmptyTenant() {
        // Arrange
        AuthCredentials credentials = createAuthCredentials("username", "password", "");

        // Act
        Executor directExecutor = Runnable::run;
        ArgumentCaptor<Metadata> metadataCaptor = ArgumentCaptor.forClass(Metadata.class);

        credentials.applyRequestMetadata(requestInfo, directExecutor, metadataApplier);

        // Assert
        verify(metadataApplier).apply(metadataCaptor.capture());
        verify(metadataApplier, never()).fail(any(Status.class));

        Metadata capturedMetadata = metadataCaptor.getValue();
        assertThat(capturedMetadata.get(AuthCredentials.TENANT_METADATA_KEY)).isEmpty();
    }

    @Test
    void shouldVerifyMetadataKeysAreCorrectlyDefined() {
        // Assert
        assertThat(AuthCredentials.USERNAME_METADATA_KEY).isNotNull();
        assertThat(AuthCredentials.USERNAME_METADATA_KEY.name()).isEqualTo("username");

        assertThat(AuthCredentials.PASSWORD_METADATA_KEY).isNotNull();
        assertThat(AuthCredentials.PASSWORD_METADATA_KEY.name()).isEqualTo("password");

        assertThat(AuthCredentials.TENANT_METADATA_KEY).isNotNull();
        assertThat(AuthCredentials.TENANT_METADATA_KEY.name()).isEqualTo("tenant");
    }

    @Test
    void shouldHandleExecutorThatDelaysExecution() throws InterruptedException {
        // Arrange
        AuthCredentials credentials = createAuthCredentials("user", "pass", "test-tenant");

        AtomicBoolean executed = new AtomicBoolean(false);
        Executor delayedExecutor = command -> new Thread(() -> {
            try {
                Thread.sleep(100);
                command.run();
                executed.set(true);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }).start();

        // Act
        credentials.applyRequestMetadata(requestInfo, delayedExecutor, metadataApplier);

        // Give some time for the executor to complete
        Thread.sleep(200);

        // Assert
        assertThat(executed.get()).isTrue();
        verify(metadataApplier).apply(any(Metadata.class));
    }

    @Test
    void shouldHandleErrorInMetadataCreation() {
        // Arrange
        AuthCredentials credentials = createAuthCredentials("user", "pass", "test-tenant");

        Executor directExecutor = Runnable::run;
        Error testError = new OutOfMemoryError("Test error");

        // Mock to throw Error
        doThrow(testError).when(metadataApplier).apply(any(Metadata.class));

        // Act
        credentials.applyRequestMetadata(requestInfo, directExecutor, metadataApplier);

        // Assert
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(metadataApplier).fail(statusCaptor.capture());

        Status capturedStatus = statusCaptor.getValue();
        assertThat(capturedStatus.getCode()).isEqualTo(Status.Code.UNAUTHENTICATED);
        assertThat(capturedStatus.getCause()).isEqualTo(testError);
    }

    @Test
    void shouldVerifyAuthCredentialsExtendsCallCredentials() {
        // Arrange & Act
        AuthCredentials credentials = createAuthCredentials("user", "pass", "test-tenant");

        // Assert
        assertThat(credentials).isInstanceOf(CallCredentials.class);
    }

    @Test
    void shouldApplyMetadataWithDifferentExecutor() {
        // Arrange
        AuthCredentials credentials = createAuthCredentials("user1", "pass1", "tenant1");

        AtomicBoolean executed = new AtomicBoolean(false);
        Executor testExecutor = command -> {
            executed.set(true);
            command.run();
        };

        // Act
        credentials.applyRequestMetadata(requestInfo, testExecutor, metadataApplier);

        // Assert
        assertThat(executed.get()).isTrue();
        verify(metadataApplier).apply(any(Metadata.class));
    }

    @Test
    void shouldHandleMultipleApplyRequestMetadataCalls() {
        // Arrange
        AuthCredentials credentials = createAuthCredentials("user", "pass", "tenant");
        Executor directExecutor = Runnable::run;

        // Act
        credentials.applyRequestMetadata(requestInfo, directExecutor, metadataApplier);
        credentials.applyRequestMetadata(requestInfo, directExecutor, metadataApplier);

        // Assert
        verify(metadataApplier, times(2)).apply(any(Metadata.class));
    }

    @Test
    void shouldVerifyMetadataContainsAllThreeHeaders() {
        // Arrange
        String user = "testUser123";
        String pass = "testPass456";
        String tenant = "testTenant789";

        AuthCredentials credentials = createAuthCredentials(user, pass, tenant);
        Executor directExecutor = Runnable::run;
        ArgumentCaptor<Metadata> metadataCaptor = ArgumentCaptor.forClass(Metadata.class);

        // Act
        credentials.applyRequestMetadata(requestInfo, directExecutor, metadataApplier);

        // Assert
        verify(metadataApplier).apply(metadataCaptor.capture());
        Metadata metadata = metadataCaptor.getValue();

        assertThat(metadata.get(AuthCredentials.USERNAME_METADATA_KEY)).isEqualTo(user);
        assertThat(metadata.get(AuthCredentials.PASSWORD_METADATA_KEY)).isEqualTo(pass);
        assertThat(metadata.get(AuthCredentials.TENANT_METADATA_KEY)).isEqualTo(tenant);
    }
}

