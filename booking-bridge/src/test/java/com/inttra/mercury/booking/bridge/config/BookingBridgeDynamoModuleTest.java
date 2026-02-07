package com.inttra.mercury.booking.bridge.config;

import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.cloudsdk.database.config.BaseDynamoDbConfig;
import com.inttra.mercury.cloudsdk.database.config.DynamoDbClientConfig;

import io.dropwizard.core.setup.Environment;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;



class BookingBridgeDynamoModuleTest {

	static Stream<Object[]> nullParameterProvider() {
		BookingBridgeConfig config = new BookingBridgeConfig();
		Environment environment = mock(Environment.class);
		return Stream.of(
				new Object[] { null, environment, "config must not be null" },
				new Object[] { config, null, "environment must not be null" }
		);
	}

	@ParameterizedTest
	@MethodSource("nullParameterProvider")
	void shouldThrowIllegalArgumentException(BookingBridgeConfig config, Environment environment, String expectedMessage) {
		assertThatThrownBy(() -> new BookingBridgeDynamoModule(config, environment))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessageContaining(expectedMessage);
	}

	@Test
	void shouldInitializeConfigAndEnvironment() {
		BookingBridgeConfig config = new BookingBridgeConfig();
		Environment environment = mock(Environment.class);
		BookingBridgeDynamoModule module = new BookingBridgeDynamoModule(config, environment);
		assertThat(module).isNotNull();
	}

    @Test
	void shouldBindConfigAndEnvironment() {
		BookingBridgeConfig config = new BookingBridgeConfig();
		Environment environment = mock(Environment.class);
		Injector injector = Guice.createInjector(new BookingBridgeDynamoModule(config, environment));
		assertThat(injector.getInstance(BookingBridgeConfig.class)).isSameAs(config);
		assertThat(injector.getInstance(Environment.class)).isSameAs(environment);
	}

	@Test
	void shouldProvideDynamoDbClientConfig() {
		BookingBridgeConfig config = new BookingBridgeConfig();
		Environment environment = mock(Environment.class);

		BaseDynamoDbConfig baseConfig = mock(BaseDynamoDbConfig.class);
        config.setDynamoDbConfig(baseConfig);

		DynamoDbClientConfig.Builder builder = mock(DynamoDbClientConfig.Builder.class);
		DynamoDbClientConfig clientConfig = mock(DynamoDbClientConfig.class);
		
        when(baseConfig.toClientConfigBuilder()).thenReturn(builder);
        when(builder.consistentRead(false)).thenReturn(builder);
		when(builder.build()).thenReturn(clientConfig);		

        Injector injector = Guice.createInjector(new BookingBridgeDynamoModule(config, environment));
		DynamoDbClientConfig dynamoDbConfig = injector.getInstance(DynamoDbClientConfig.class);
		assertThat(dynamoDbConfig).isNotNull();
	}
}
