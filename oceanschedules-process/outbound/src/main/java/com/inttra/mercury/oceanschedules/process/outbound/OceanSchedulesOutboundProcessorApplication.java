package com.inttra.mercury.oceanschedules.process.outbound;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.google.common.base.Strings;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.config.ParameterStoreLookup;
import com.inttra.mercury.oceanschedules.process.common.listener.Listener;
import com.inttra.mercury.oceanschedules.process.outbound.config.OceanSchedulesOutboundProcessorConfiguration;
import com.inttra.mercury.oceanschedules.process.outbound.module.OceanSchedulesOutboundProcessModule;
import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import org.apache.commons.io.FileUtils;

@Slf4j
public class OceanSchedulesOutboundProcessorApplication {

    private static OceanSchedulesOutboundProcessorConfiguration oceanSchedulesOutboundProcessorConfiguration;

    public static void main(String[] args) {
        if (args == null || args.length != 1 || Strings.isNullOrEmpty(args[0])) {
            throw new IllegalArgumentException("Must provide at most one configuration file");
        }
        Listener sqsListener = null;
        try {
            oceanSchedulesOutboundProcessorConfiguration = loadConfig(args[0]);
            setAuthClientIdAndAuthClientSecret(oceanSchedulesOutboundProcessorConfiguration);
            final Injector injector = Guice.createInjector(new OceanSchedulesOutboundProcessModule(oceanSchedulesOutboundProcessorConfiguration));
            sqsListener = injector.getInstance(Listener.class);
            sqsListener.startup();
        } catch (Exception e) {
            log.error("PROCESS FAILED", e);
            System.exit(-1);
        }
        finally {
            if (sqsListener != null) {
                sqsListener.shutdown();
            }
        }
        log.info("PROCESS COMPLETED SUCCESSFULLY");
    }

    private static OceanSchedulesOutboundProcessorConfiguration loadConfig(String env) throws IOException {
        String configPath = "/conf/" + env + "/config.yaml";
        InputStream in = OceanSchedulesOutboundProcessorApplication.class.getResourceAsStream(configPath);
        File file = new File("config.yaml");
        FileUtils.copyInputStreamToFile(in, file);
        log.info("Mapping YAML to Config Object");
        if (file.exists()) {
            final ObjectMapper mapper = new ObjectMapper(new YAMLFactory());
            return mapper.readValue(file, OceanSchedulesOutboundProcessorConfiguration.class);
        } else {
            throw new FileNotFoundException("Could not find file :" + configPath);
        }
    }

    private static void setAuthClientIdAndAuthClientSecret(OceanSchedulesOutboundProcessorConfiguration oceanSchedulesOutboundProcessorConfiguration) {
        ParameterStoreLookup parameterStoreLookup = new ParameterStoreLookup();
        String authClientId = parameterStoreLookup.lookup(oceanSchedulesOutboundProcessorConfiguration.getServiceDefinitions().get(0).getClientId());
        String authClientSecret = parameterStoreLookup.lookup(oceanSchedulesOutboundProcessorConfiguration.getServiceDefinitions().get(0).getClientSecret());
        oceanSchedulesOutboundProcessorConfiguration.getServiceDefinitions().get(0).setClientId(authClientId);
        oceanSchedulesOutboundProcessorConfiguration.getServiceDefinitions().get(0).setClientSecret(authClientSecret);
    }
}
