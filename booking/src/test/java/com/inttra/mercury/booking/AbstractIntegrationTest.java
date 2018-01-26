package com.inttra.mercury.booking;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.inject.Injector;
import com.inttra.mercury.InttraServer;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.config.ConfigProcessingServerCommand;
import io.dropwizard.cli.CheckCommand;
import io.dropwizard.configuration.ConfigurationFactory;
import io.dropwizard.servlets.tasks.LogConfigurationTask;
import io.dropwizard.setup.Bootstrap;
import io.dropwizard.setup.Environment;
import java.io.File;
import javax.validation.Validator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.SkipException;
import org.testng.annotations.AfterGroups;
import org.testng.annotations.BeforeGroups;

/**
 * Base class for tests that initializes DynamoDB and Mercury clients via Guice and a Dropwizard
 * config file.
 */
public class AbstractIntegrationTest {

    private static final Logger logger = LoggerFactory.getLogger(AbstractIntegrationTest.class);

    private static Injector injector;

    protected static <T> T getInstance(Class<T> clazz) {
        return injector.getInstance(clazz);
    }

    @BeforeGroups(groups = {"integration"})
    public static void initClient() throws Exception {

        String filename = System.getProperty("bookingConfig");

        if (filename == null || "".equals(filename)) {
            logger.info("Skipping integration tests");
            throw new SkipException("Skipping integration tests");
        }

        logger.info(String.format("Reading properties from %s", filename));

        InttraServer<BookingConfig> server = BookingApplication.newServer();

        Bootstrap<BookingConfig> bootstrap = new Bootstrap<>(server);
        server.initialize(bootstrap);
        bootstrap.registerMetrics();

        Validator validator = bootstrap.getValidatorFactory().getValidator();
        ObjectMapper objectMapper = bootstrap.getObjectMapper();

        Environment environment =
            new Environment(
                AbstractIntegrationTest.class.getSimpleName(),
                objectMapper,
                validator,
                bootstrap.getMetricRegistry(),
                bootstrap.getClassLoader());
        environment.admin().addTask(new LogConfigurationTask());

        ConfigurationFactory<BookingConfig> configurationFactory =
            bootstrap
                .getConfigurationFactoryFactory()
                .create(BookingConfig.class, validator, objectMapper, "");
        BookingConfig bookingConfig = configurationFactory.build(new File(filename));

        bookingConfig
            .getLoggingFactory()
            .configure(bootstrap.getMetricRegistry(), bootstrap.getApplication().getName());

        server.run(bookingConfig, environment);

        injector = server.getInjector();
    }

    @AfterGroups(groups = {"integration"})
    public static void destroyClient() throws Exception {
        injector.getInstance(AmazonDynamoDB.class).shutdown();
    }
}
