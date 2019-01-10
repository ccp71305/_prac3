package com.inttra.mercury.oceanschedules.process.outbound;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.google.common.base.Strings;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.config.ParameterStoreLookup;
import com.inttra.mercury.oceanschedules.process.common.listener.Listener;
import com.inttra.mercury.oceanschedules.process.common.networkservices.auth.AuthUtil;
import com.inttra.mercury.oceanschedules.process.outbound.config.OceanSchedulesOutboundProcessorConfiguration;
import com.inttra.mercury.oceanschedules.process.outbound.module.OceanSchedulesOutboundProcessModule;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.apache.log4j.PropertyConfigurator;

@Slf4j
public class OceanSchedulesOutboundProcessorApplication {

    private static OceanSchedulesOutboundProcessorConfiguration oceanSchedulesOutboundProcessorConfiguration;

    private static void setLogging() {
        try {
            PropertyConfigurator.configure(OceanSchedulesOutboundProcessorApplication.class.getClass().getClassLoader().getResource("log4j.properties"));
        } catch (Exception e) {
            System.out.println("log4j.properties");
            e.printStackTrace();
            try {
                PropertyConfigurator.configure(OceanSchedulesOutboundProcessorApplication.class.getClass().getClassLoader().getResource("/log4j.properties"));
            } catch (Exception e1) {
                System.out.println("/log4j.properties");
                e1.printStackTrace();
                try {
                    PropertyConfigurator.configure(OceanSchedulesOutboundProcessorApplication.class.getClass().getClassLoader().getResource("./log4j.properties"));
                } catch (Exception e2) {
                    System.out.println("./log4j.properties");
                    e2.printStackTrace();
                }
            }
        }
    }
    public static void main(String[] args) {
        if (args == null || args.length != 1 || Strings.isNullOrEmpty(args[0])) {
            throw new IllegalArgumentException("Must provide environment label of configuration file");
        }
        try {
            setLogging();
            oceanSchedulesOutboundProcessorConfiguration = loadConfig(args[0]);
            AuthUtil.setClientIdAndClientSecret(oceanSchedulesOutboundProcessorConfiguration.getServiceDefinitions(), AuthUtil.DEFAULT_AUTH_SERVICE_NAME);
            final Injector injector = Guice.createInjector(new OceanSchedulesOutboundProcessModule(oceanSchedulesOutboundProcessorConfiguration));
            Listener sqsListener = injector.getInstance(Listener.class);
            sqsListener.startup();
        } catch (Exception e) {
            log.error("PROCESS FAILED", e);
            System.exit(-1);
        }
        log.info("PROCESS COMPLETED SUCCESSFULLY");
    }

    private static OceanSchedulesOutboundProcessorConfiguration loadConfig(String env) throws IOException {
        String configPath = "/conf/" + env + "/config.yaml";
        InputStream in = OceanSchedulesOutboundProcessorApplication.class.getResourceAsStream(configPath);
        if (in == null) {
            throw new NullPointerException("Could not find resource file: " + configPath);
        }
        File file = new File("config.yaml");
        FileUtils.copyInputStreamToFile(in, file);
        log.info("Mapping YAML to Config Object");
        if (file.exists()) {
            final ObjectMapper mapper = new ObjectMapper(new YAMLFactory());
            return mapper.readValue(file, OceanSchedulesOutboundProcessorConfiguration.class);
        } else {
            throw new FileNotFoundException("Could not find file: " + configPath);
        }
    }

}
