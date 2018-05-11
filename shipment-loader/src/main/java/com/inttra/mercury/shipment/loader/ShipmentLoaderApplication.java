package com.inttra.mercury.shipment.loader;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import lombok.extern.slf4j.Slf4j;
import com.inttra.mercury.shipment.loader.config.ShipmentLoaderConfig;
import org.apache.commons.io.FileUtils;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;

@Slf4j
public class ShipmentLoaderApplication {
    private static ShipmentLoaderConfig shipmentLoaderConfig;

    public static void main(String[] args) {
        try {
            shipmentLoaderConfig = loadConfig(args[0]);
            String date = args[1].split("_")[2];
            ShipmentLoaderMain shipmentLoaderMain = new ShipmentLoaderMain(shipmentLoaderConfig);
            shipmentLoaderMain.loadShipmentData(date);
            ShipmentLoaderMainSi shipmentLoaderMainSi = new ShipmentLoaderMainSi(shipmentLoaderConfig);
            shipmentLoaderMainSi.loadShipmentData(date);
        } catch (Exception e) {
            log.error("PROCESS FAILED", e);
            System.exit(-1);
        }
        log.info("PROCESS COMPLETED SUCCESSFULLY");
    }

    private static ShipmentLoaderConfig loadConfig(String env) throws IOException {
        String configPath = "/conf/" + env + "/config.yaml";
        InputStream in = ShipmentLoaderApplication.class.getResourceAsStream(configPath);
        File file = new File("config.yaml");
        FileUtils.copyInputStreamToFile(in, file);
        log.info("Mapping YAML to Config Object");
        if (file.exists()) {
            final ObjectMapper mapper = new ObjectMapper(new YAMLFactory());
            return mapper.readValue(file, ShipmentLoaderConfig.class);
        } else {
            throw new FileNotFoundException("Could not find file :" + configPath);
        }
    }
}
