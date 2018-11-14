package com.inttra.mercury.oceanschedules.process.inbound;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.google.common.base.Strings;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.config.ParameterStoreLookup;
import com.inttra.mercury.oceanschedules.process.common.listener.Listener;
import com.inttra.mercury.oceanschedules.process.common.networkservices.auth.AuthUtil;
import com.inttra.mercury.oceanschedules.process.inbound.config.OceanSchedulesInboundProcessorConfiguration;
import com.inttra.mercury.oceanschedules.process.inbound.module.OceanSchedulesInboundProcessInjector;
import lombok.extern.slf4j.Slf4j;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.ValidationException;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Set;

@Slf4j
public class OceanSchedulesInboundProcessorApplication {

    private static OceanSchedulesInboundProcessorConfiguration loadConfig(String configPath) throws IOException {
        log.info("Mapping YAML to Config Object");
        if (Files.exists(Paths.get(configPath))) {
            final ObjectMapper mapper = new ObjectMapper(new YAMLFactory());
            return mapper.readValue(new File(configPath), OceanSchedulesInboundProcessorConfiguration.class);
        } else {
            throw new FileNotFoundException("Could not find file :" + configPath);
        }
    }

    private static void validateConfig(OceanSchedulesInboundProcessorConfiguration osLoaderConfig, String configFile) {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        Validator validator = factory.getValidator();
        Set<ConstraintViolation<OceanSchedulesInboundProcessorConfiguration>> allViolations = validator.validate(osLoaderConfig);
        if (allViolations.size() != 0) {
            StringBuilder errorMessages = new StringBuilder();
            for (ConstraintViolation<OceanSchedulesInboundProcessorConfiguration> violation : allViolations) {
                errorMessages.append(violation.getPropertyPath().toString());
                errorMessages.append(" -> ");
                errorMessages.append(violation.getMessage());
                errorMessages.append("\n");
            }
            errorMessages.setLength(errorMessages.length()-1);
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
        String configFile = args[0];
        OceanSchedulesInboundProcessorConfiguration osInboundConfig = loadConfig(configFile);
        validateConfig(osInboundConfig, configFile);
        AuthUtil.setClientIdAndClientSecret(osInboundConfig.getServiceDefinitions(), AuthUtil.DEFAULT_AUTH_SERVICE_NAME);
        Listener sqsListener = null;
        try {
            final Injector injector = Guice.createInjector(new OceanSchedulesInboundProcessInjector(osInboundConfig));
            sqsListener  = injector.getInstance(Listener.class);
            sqsListener.startup();
        } finally {
            if (sqsListener != null ) {
                sqsListener.shutdown();
            }
        }
        log.info("Exiting OS Inbound Process");
    }

}
