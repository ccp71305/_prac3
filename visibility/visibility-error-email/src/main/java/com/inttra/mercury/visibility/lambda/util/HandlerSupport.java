package com.inttra.mercury.visibility.lambda.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.google.common.base.Strings;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.visibility.common.processor.exception.ProcessingException;
import com.inttra.mercury.visibility.lambda.VisibilityErrorEmail;
import com.inttra.mercury.visibility.lambda.model.VisibilityErrorEmailConfig;
import com.inttra.mercury.visibility.lambda.module.VisibilityErrorEmailModule;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

public class HandlerSupport {
    private static final Logger log = LoggerFactory.getLogger(HandlerSupport.class);
    public static final String ENVIRONMENT = "env";

    public static String getEnvironment() {
        return getenv(ENVIRONMENT, x -> x);
    }

    public static <T> T getenv(String key, Function<String, T> convert) {
        String value = System.getenv(key);
        if (value != null && value.trim().length() > 0) {
            try {
                return convert.apply(value);
            } catch (Exception e) {
                throw new IllegalArgumentException(String.format("Environment setting for '%s' could not be retrieved", key), e);
            }
        } else {
            throw new IllegalArgumentException(String.format("Environment setting for '%s' is missing", key));
        }
    }

    public static VisibilityErrorEmailConfig loadConfig(String env) throws ProcessingException {
        try {
            Path resourceLocation = getResource(env);
            ObjectMapper yamlMapper = new ObjectMapper(new YAMLFactory());
            try(InputStream inputStream = Files.newInputStream(resourceLocation)) {
                log.info("input stream = {}", inputStream);
                return yamlMapper.readValue(inputStream, VisibilityErrorEmailConfig.class);
            } catch (Exception e) {
                log.error("Failed to load resource file {}", resourceLocation);
                throw new ProcessingException(e);
            }
        } catch (URISyntaxException uriSyntaxException) {
            log.error("Failed to load resource file for env {}", env);
            throw new ProcessingException(uriSyntaxException);
        }
    }

    private static Path getResource(String env) throws URISyntaxException {
        String resourceFilename = "config.yaml";
        String resourceFilePath = "conf/" + env + "/" + resourceFilename;
        try {
            URL root =  HandlerSupport.class.getResource("/");
            if (root == null) {
                throw new ProcessingException("Could not find root resource '/'");
            }
            Path sourcePath = Paths.get(root.toURI());
            Path resource = sourcePath.resolve(resourceFilePath);
            log.info("resource = {}", resource.toFile().getAbsolutePath());
            if (resource.toFile().exists()) {
                log.info("file exists - {}", resource.toFile().getAbsolutePath());
                return resource;
            }

            resource = sourcePath.resolve(resourceFilename);
            log.info("resource = {}", resource.toFile().getAbsolutePath());
            if (resource.toFile().exists()) {
                log.info("file exists - {}", resource.toFile().getAbsolutePath());
                return resource;
            }

            try (InputStream is = HandlerSupport.class.getClassLoader().getResourceAsStream(resourceFilePath)) {
                if (is != null) {
                    log.info("resource stream {} found", resourceFilePath);
                } else {
                    log.info("resource stream {} NOT FOUND", resourceFilePath);
                }
            } catch (IOException io) {
                throw new ProcessingException("Could not find resource " + resourceFilePath);
            }

        } catch(ProcessingException processingException) {
            throw processingException;
        }
        return null;
    }

    private static void setClientIdAndClientSecret(List<ServiceDefinition> serviceDefinitions) throws IllegalArgumentException {
        String authServiceName = "auth";
        if (serviceDefinitions == null || serviceDefinitions.isEmpty()) {
            throw new IllegalArgumentException("Service Definition List cannot be null or empty");
        }
        if (Strings.isNullOrEmpty(authServiceName)) {
            throw new IllegalArgumentException("Auth Service Name must be provided");
        }
        Optional<ServiceDefinition> optionalAuthService = serviceDefinitions.stream()
                .filter(serviceDefinition -> authServiceName.equalsIgnoreCase(serviceDefinition.getName()))
                .findFirst();
        if (optionalAuthService.isEmpty()) {
            throw new IllegalArgumentException(String.format("Could not find auth service %s in list of services", authServiceName));
        }
        ServiceDefinition authService = optionalAuthService.get();
        ParameterStoreResolver parameterStoreLookup = new ParameterStoreResolver();
        String authClientSecret = parameterStoreLookup.lookup(authService.getClientSecret());
        authService.setClientSecret(authClientSecret);
    }

    public static Injector createInjector(String env) throws ProcessingException {
        VisibilityErrorEmailConfig config = loadConfig(env);
        setClientIdAndClientSecret(config.getServiceDefinitions());
        return Guice.createInjector(new VisibilityErrorEmailModule(config));
    }

}
