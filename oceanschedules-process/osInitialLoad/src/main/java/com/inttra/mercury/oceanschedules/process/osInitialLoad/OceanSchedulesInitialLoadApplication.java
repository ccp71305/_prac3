package com.inttra.mercury.oceanschedules.process.osInitialLoad;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.inttra.mercury.oceanschedules.process.osInitialLoad.config.OceanSchedulesInitialLoadConfig;
import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

@Slf4j
public class OceanSchedulesInitialLoadApplication {
    private static OceanSchedulesInitialLoadConfig oceanSchedulesInitialLoadConfig;

    public static void main(String[] args) {
        try {
            oceanSchedulesInitialLoadConfig = loadConfig(args[0]);
            OceanSchedulesInitialLoadProcess oceanSchedulesInitialLoadProcess = new OceanSchedulesInitialLoadProcess(oceanSchedulesInitialLoadConfig);
            oceanSchedulesInitialLoadProcess.loadOsData();
        } catch (Exception e) {
            log.error("PROCESS FAILED", e);
            System.exit(-1);
        }
        log.info("PROCESS COMPLETED SUCCESSFULLY");
    }

    private static OceanSchedulesInitialLoadConfig loadConfig(String configPath) throws IOException {
        log.info("Mapping YAML to Config Object");
        if (Files.exists(Paths.get(configPath))) {
            final ObjectMapper mapper = new ObjectMapper(new YAMLFactory());
            return mapper.readValue(new File(configPath), OceanSchedulesInitialLoadConfig.class);
        } else {
            throw new FileNotFoundException("Could not find file :" + configPath);
        }
    }
}
