package com.inttra.mercury.oceanschedules.process.reporter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.inttra.mercury.oceanschedules.process.osInitialLoad.config.OceanSchedulesReporterConfig;
import com.inttra.mercury.oceanschedules.process.osInitialLoad.module.OceanSchedulesReporterModule;
import com.inttra.mercury.oceanschedules.process.reporter.service.ReporterService;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;

@Slf4j
public class OceanSchedulesProcessReporterApplication {

    private static OceanSchedulesReporterConfig oceanSchedulesReporterConfig;

    public static void main(String[] args) {
        if (args == null || args.length != 1 || StringUtils.isBlank(args[0])) {
            throw new IllegalArgumentException("Must provide at most one configuration file");
        }
        try {
            oceanSchedulesReporterConfig = loadConfig(args[0]);
            final Injector injector = Guice.createInjector(new OceanSchedulesReporterModule(oceanSchedulesReporterConfig));
            ReporterService reporterService = injector.getInstance(ReporterService.class);
            reporterService.generateInboundReport();
        } catch (IOException e) {
            log.error("PROCESS FAILED", e);
            System.exit(-1);
        }
        log.info("PROCESS COMPLETED SUCCESSFULLY");
    }

    private static OceanSchedulesReporterConfig loadConfig(String configPath) throws IOException {
        log.info("Mapping YAML to Config Object");
        if (Files.exists(Paths.get(configPath))) {
            final ObjectMapper mapper = new ObjectMapper(new YAMLFactory());
            return mapper.readValue(new File(configPath), OceanSchedulesReporterConfig.class);
        } else {
            throw new FileNotFoundException("Could not find file :" + configPath);
        }
    }
}
