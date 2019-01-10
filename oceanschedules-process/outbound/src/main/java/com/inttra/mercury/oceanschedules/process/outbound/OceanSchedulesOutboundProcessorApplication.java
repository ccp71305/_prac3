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
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Properties;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.apache.log4j.LogManager;
import org.apache.log4j.PropertyConfigurator;

@Slf4j
public class OceanSchedulesOutboundProcessorApplication {

    private static OceanSchedulesOutboundProcessorConfiguration oceanSchedulesOutboundProcessorConfiguration;

    private static boolean loadLogProp(String filename) {
        try {
            if (!Files.exists(Paths.get(filename))) {
                System.err.println(filename + "Doesn't exist");
                return false;
            }
            Properties properties = new Properties();
            properties.load(new FileInputStream(filename));
            LogManager.resetConfiguration();
            PropertyConfigurator.configure(properties);
        } catch (Exception e) {
            System.err.println(filename);
            e.printStackTrace();
            return false;
        }
        return true;
    }

    private static void getResource(String filename) {
        try {
            URL url = OceanSchedulesOutboundProcessorApplication.class.getClass().getClassLoader().getResource(filename);
            System.err.println("File = " + filename + " Url = " + url);
        } catch (Exception e) {
            System.err.println("Error with file = " + filename);
            e.printStackTrace();
        }
    }

    private static void setLogging() {
        getResource("resources/log4j.properties");
        getResource("/resources/log4j.properties");
        getResource("./resources/log4j.properties");
        getResource("log4j.properties");
        getResource("/log4j.properties");
        getResource("./log4j.properties");

        try {
            String userDir = System.getProperty("user.dir");
            System.err.println("user dir = " + userDir);
            URL location = OceanSchedulesOutboundProcessorApplication.class.getProtectionDomain().getCodeSource().getLocation();
            System.err.println("Url = " + location.getFile());

            File currentDirectory = new File(new File(".").getAbsolutePath());
            System.err.println(currentDirectory.getCanonicalPath());
            System.err.println(currentDirectory.getAbsolutePath());

        } catch (Exception e) {
            e.printStackTrace();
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
