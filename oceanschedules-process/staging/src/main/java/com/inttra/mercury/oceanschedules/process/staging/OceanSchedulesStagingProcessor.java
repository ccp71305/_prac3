package com.inttra.mercury.oceanschedules.process.staging;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.google.common.base.Strings;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.oceanschedules.process.common.listener.Listener;
import com.inttra.mercury.oceanschedules.process.common.networkservices.auth.AuthUtil;
import com.inttra.mercury.oceanschedules.process.staging.config.OceanSchedulesStagingConfig;
import com.inttra.mercury.oceanschedules.process.staging.module.OceanSchedulesStagingProcessorModule;
import lombok.extern.slf4j.Slf4j;
import org.apache.log4j.LogManager;
import org.apache.log4j.PropertyConfigurator;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.ValidationException;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Set;

/**
 * This application will listen to an SQS listener for inbound messages
 * A message represents a carrier to be processed.
 * When a message is read off of the SQS the following tasks will be performed
 * 1. Process staged port-pairs
 * 2. Save current port pair
 * 3. Create and save delta port pairs
 * 4. Send SQS Message to generate transshipments and upload to Elaticsearch
 */
@Slf4j
public class OceanSchedulesStagingProcessor {

    private static OceanSchedulesStagingConfig loadConfig(String configPath) throws IOException {
        log.info("Mapping YAML to Config Object");
        if (Files.exists(Paths.get(configPath))) {
            final ObjectMapper mapper = new ObjectMapper(new YAMLFactory());
            return mapper.readValue(new File(configPath), OceanSchedulesStagingConfig.class);
        } else {
            throw new FileNotFoundException("Could not find file :" + configPath);
        }
    }

    private static void validateConfig(OceanSchedulesStagingConfig osLoaderConfig, String configFile) {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        Validator validator = factory.getValidator();
        Set<ConstraintViolation<OceanSchedulesStagingConfig>> allViolations = validator.validate(osLoaderConfig);
        if (allViolations.size() != 0) {
            StringBuilder errorMessages = new StringBuilder();
            for (ConstraintViolation<OceanSchedulesStagingConfig> violation : allViolations) {
                errorMessages.append(violation.getPropertyPath().toString());
                errorMessages.append(" -> ");
                errorMessages.append(violation.getMessage());
                errorMessages.append("\n");
            }
            errorMessages.setLength(errorMessages.length() - 1);
            throw new ValidationException(String.format("Config file %s has %d errors:\n%s", configFile, allViolations.size(), errorMessages.toString()));
        }
    }

    public static void main(final String[] args) throws Exception {
        // Ensure the cache for DNS Name Lookups for this JVM is
        // refreshed periodically to prevent errors when the IP changes for AWS resources.
        java.security.Security.setProperty("networkaddress.cache.ttl" , "30");

        if (args == null || args.length != 1 || Strings.isNullOrEmpty(args[0])) {
            throw new IllegalArgumentException("Must provide at most one configuration file");
        }
        //loadLog4jProperties();
        String configFile = args[0];
        OceanSchedulesStagingConfig osLoaderConfig = loadConfig(configFile);
        validateConfig(osLoaderConfig, configFile);
        AuthUtil.setClientIdAndClientSecret(osLoaderConfig.getServiceDefinitions(), AuthUtil.DEFAULT_AUTH_SERVICE_NAME);
        Listener sqsListener = null;
        try {
            final Injector injector = Guice.createInjector(new OceanSchedulesStagingProcessorModule(osLoaderConfig));
            sqsListener = injector.getInstance(Listener.class);
            sqsListener.startup();
        } finally {
            if (sqsListener != null) {
                sqsListener.shutdown();
            }
        }

    }

    private static void loadLog4jProperties() {
        LogManager.resetConfiguration();
        PropertyConfigurator.configure(OceanSchedulesStagingProcessor.class.getClassLoader().getResource("log4j.properties"));
    }
}
