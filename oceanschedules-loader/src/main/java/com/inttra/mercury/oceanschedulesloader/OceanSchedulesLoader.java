package com.inttra.mercury.oceanschedulesloader;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.google.common.base.Strings;
import com.inttra.mercury.oceanschedulesloader.config.OceanSchedulesLoaderConfig;
import com.inttra.mercury.oceanschedulesloader.tasks.OceanSchedulesLoaderTask;
import com.inttra.mercury.oceanschedulesloader.tasks.OceanSchedulesS3FileGrabber;

import java.io.FileReader;
import java.io.IOException;
import java.util.Properties;

/**
 * {@link OceanSchedulesLoader}
 */
public class OceanSchedulesLoader {

    private static OceanSchedulesLoaderConfig loadConfig(String configPath) throws IOException{
        final ObjectMapper mapper = new ObjectMapper(new YAMLFactory());
        return mapper.readValue(new FileReader(configPath), OceanSchedulesLoaderConfig.class);
    }

    public static void main(String[] args) {
        try {
            OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig = loadConfig(args[0]);
            new OceanSchedulesS3FileGrabber(oceanSchedulesLoaderConfig).writeFileToDisk();
            new OceanSchedulesLoaderTask(oceanSchedulesLoaderConfig).loadOceanSchedulesData();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
