package com.inttra.mercury.oceanschedules.process.osInitialLoad;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.google.common.base.Strings;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.config.ParameterStoreLookup;
import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;
import com.inttra.mercury.oceanschedules.process.osInitialLoad.config.OceanSchedulesInitialLoadConfig;
import com.inttra.mercury.oceanschedules.process.osInitialLoad.module.OceanSchedulesInitialLoadModule;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;

@Slf4j
public class OceanSchedulesInitialLoadApplication {
    private static OceanSchedulesInitialLoadConfig oceanSchedulesInitialLoadConfig;

    public static void main(String[] args) {
        if (args == null || args.length != 1 || Strings.isNullOrEmpty(args[0])) {
            throw new IllegalArgumentException("Must provide at most one configuration file");
        }
        try {
            oceanSchedulesInitialLoadConfig = loadConfig(args[0]);
            setAuthClientIdAndAuthClientSecret(oceanSchedulesInitialLoadConfig);
            final Injector injector = Guice.createInjector(new OceanSchedulesInitialLoadModule(oceanSchedulesInitialLoadConfig));
            OceanSchedulesInitialLoadProcess oceanSchedulesInitialLoadProcess = injector.getInstance(OceanSchedulesInitialLoadProcess.class);
            oceanSchedulesInitialLoadProcess.loadOsData();
        } catch (Exception e) {
            log.error("PROCESS FAILED", e);
            System.exit(-1);
        }
        log.info("PROCESS COMPLETED SUCCESSFULLY");
    }

    private static OceanSchedulesInitialLoadConfig loadConfig(String env) throws IOException {
        String configPath = "/conf/" + env + "/config.yaml";
        InputStream in = OceanSchedulesInitialLoadApplication.class.getResourceAsStream(configPath);
        File file = new File("config.yaml");
        FileUtils.copyInputStreamToFile(in, file);
        log.info("Mapping YAML to Config Object");
        if (file.exists()) {
            final ObjectMapper mapper = new ObjectMapper(new YAMLFactory());
            return mapper.readValue(file, OceanSchedulesInitialLoadConfig.class);
        } else {
            throw new FileNotFoundException("Could not find file :" + configPath);
        }
    }

    private static void setAuthClientIdAndAuthClientSecret(OceanSchedulesInitialLoadConfig oceanSchedulesInitialLoadConfig) {
        ParameterStoreLookup parameterStoreLookup = new ParameterStoreLookup();
        String authClientId = parameterStoreLookup.lookup(oceanSchedulesInitialLoadConfig.getServiceDefinitions().get(0).getClientId());
        String authClientSecret = parameterStoreLookup.lookup(oceanSchedulesInitialLoadConfig.getServiceDefinitions().get(0).getClientSecret());
        oceanSchedulesInitialLoadConfig.getServiceDefinitions().get(0).setClientId(authClientId);
        oceanSchedulesInitialLoadConfig.getServiceDefinitions().get(0).setClientSecret(authClientSecret);
    }

}
