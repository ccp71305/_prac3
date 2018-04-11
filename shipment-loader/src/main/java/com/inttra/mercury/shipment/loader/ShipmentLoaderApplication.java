package com.inttra.mercury.shipment.loader;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import lombok.extern.slf4j.Slf4j;
import com.inttra.mercury.shipment.loader.config.ShipmentLoaderConfig;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

@Slf4j
public class ShipmentLoaderApplication {
    private static ShipmentLoaderConfig shipmentLoaderConfig;

    public static void main(String[] args) {
        if (args == null || args.length != 1 || args[0].isEmpty()) {
            log.error("Missing input. Must provide configuration file");
            System.exit(-1);
        }
        try {
            shipmentLoaderConfig = loadConfig(args[0]);
            ShipmentLoaderMain shipmentLoaderMain = new ShipmentLoaderMain(shipmentLoaderConfig);
            shipmentLoaderMain.loadShipmentData();
        } catch (Exception e) {
            log.error("PROCESS FAILED", e);
            System.exit(-1);
        }
        log.info("PROCESS COMPLETED SUCCESSFULLY");
    }

    private static ShipmentLoaderConfig loadConfig(String configPath) throws IOException {
        log.info("Mapping YAML to Config Object");
        if (Files.exists(Paths.get(configPath))) {
            final ObjectMapper mapper = new ObjectMapper(new YAMLFactory());
            return mapper.readValue(new File(configPath), ShipmentLoaderConfig.class);
        } else {
            throw new FileNotFoundException("Could not find file :" + configPath);
        }
    }
}
