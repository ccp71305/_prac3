package com.inttra.mercury.oceanschedulesloader;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.inttra.mercury.oceanschedulesloader.config.OceanSchedulesLoaderConfig;
import com.inttra.mercury.oceanschedulesloader.tasks.OceanSchedulesElasticAdminTask;
import com.inttra.mercury.oceanschedulesloader.tasks.OceanSchedulesLoaderTask;
import com.inttra.mercury.oceanschedulesloader.tasks.OceanSchedulesS3FileGrabberTask;
import lombok.extern.slf4j.Slf4j;

import java.io.FileReader;
import java.io.IOException;

/**
 * {@link OceanSchedulesLoader}
 */
@Slf4j
public class OceanSchedulesLoader {

    private static OceanSchedulesLoaderConfig loadConfig(String configPath) throws IOException{
        final ObjectMapper mapper = new ObjectMapper(new YAMLFactory());
        return mapper.readValue(new FileReader(configPath), OceanSchedulesLoaderConfig.class);
    }

    public static void main(String[] args) {
        try {
            // Load Configuration files
            OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig = loadConfig(args[0]);

            // Create index for today's date (crash if index exists - to avoid re run)
            OceanSchedulesElasticAdminTask oceanSchedulesElasticAdminTask = new OceanSchedulesElasticAdminTask();
            String indexName = oceanSchedulesElasticAdminTask.createIndex(oceanSchedulesLoaderConfig);

            //Grab the Ocean Schedules data file from S3
            new OceanSchedulesS3FileGrabberTask(oceanSchedulesLoaderConfig).writeFileToDisk();

            // Load to Elastic using Spark

            int loadStatus = 0;

            try {
                new OceanSchedulesLoaderTask(oceanSchedulesLoaderConfig, indexName).loadOceanSchedulesData();
            } catch (Exception e) {
                log.error(e.getMessage());
            }

            if (loadStatus > 0) {
                // Swap the Alias Name from Old Index to New Index (only if the load is successful)
                oceanSchedulesElasticAdminTask.reassignAliasToIndex(oceanSchedulesLoaderConfig, indexName);

                // Delete the index that's 2 days old
                oceanSchedulesElasticAdminTask.deleteOldIndex(oceanSchedulesLoaderConfig);
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
