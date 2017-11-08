package com.inttra.mercury.booking;

import java.io.File;
import java.util.List;

import javax.validation.Validator;
import javax.ws.rs.client.Client;

import org.testng.annotations.AfterGroups;
import org.testng.annotations.BeforeGroups;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.Module;
import com.inttra.mercury.InttraServer;
import com.inttra.mercury.booking.config.BookingApplicationInjector;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.module.ApplicationConfigurationInjector;
import com.inttra.mercury.module.JerseyClientModule;
import com.inttra.mercury.util.CollectionSupport;

import io.dropwizard.configuration.ConfigurationFactory;
import io.dropwizard.servlets.tasks.LogConfigurationTask;
import io.dropwizard.setup.Bootstrap;
import io.dropwizard.setup.Environment;

/**
 * Base class for tests that initializes DynamoDB and Mercury clients via Guice
 * and a Dropwizard config file.
 */
public class AbstractIntegrationTest {
	
	private static Injector injector;

	protected static <T> T getInstance(Class<T> clazz) {
		return injector.getInstance(clazz);
	}
	
	static void configureInjector(BookingConfig bookingConfig, Environment environment) {

		List<Module> guiceModules = CollectionSupport.list(
				new JerseyClientModule(bookingConfig, environment),
				new ApplicationConfigurationInjector<>(bookingConfig, BookingConfig.class),
				new BookingApplicationInjector(bookingConfig));

        injector = Guice.createInjector(guiceModules);
		
	}
	
	static void registerJerseyClient(Environment environment) {
        environment.jersey().register(injector.getInstance(Client.class));
	}
	
	@BeforeGroups(groups = { "integration" })
	public static void initClient() throws Exception {
		String filename = System.getProperty("config");
		if (filename != null) {
			InttraServer<BookingConfig> server = BookingApplication.newServer();
			Bootstrap<BookingConfig> bootstrap = new Bootstrap<>(server);
			bootstrap.registerMetrics();
			Validator validator = bootstrap.getValidatorFactory().getValidator();
			ObjectMapper objectMapper = bootstrap.getObjectMapper();
			ConfigurationFactory<BookingConfig> configurationFactory = bootstrap.getConfigurationFactoryFactory().create(BookingConfig.class, validator, objectMapper, "");
			BookingConfig bookingConfig = configurationFactory.build(new File(filename));
			Environment environment = new Environment(AbstractIntegrationTest.class.getSimpleName(), objectMapper, validator, bootstrap.getMetricRegistry(), bootstrap.getClassLoader());
			environment.admin().addTask(new LogConfigurationTask());
			configureInjector(bookingConfig, environment);
			registerJerseyClient(environment);
		}
		else {
			throw new IllegalArgumentException("No config specified!");
		}
	}
	
	@AfterGroups(groups = { "integration" })
	public static void destroyClient() throws Exception {
		injector.getInstance(AmazonDynamoDB.class).shutdown();
	}

}
