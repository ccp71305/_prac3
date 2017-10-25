package com.inttra.mercury.oceanschedulesloader;

import com.google.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.configuration.ConfigurationException;
import org.codehaus.jettison.json.JSONException;
import com.inttra.mercury.oceanschedulesloader.config.OceanSchedulesLoaderConfig;
import com.inttra.mercury.oceanschedulesloader.tasks.OceanSchedulesElasticAdminTask;
import com.inttra.mercury.oceanschedulesloader.tasks.OceanSchedulesLoaderTask;
import com.inttra.mercury.oceanschedulesloader.tasks.OceanSchedulesS3FileGrabberTask;

import java.io.IOException;
import java.net.URISyntaxException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.List;

/**
 * This class is responsible for executing the tasks required for loading OS data into Elastic Search
 * The current tasks/steps are:
 * 1. Copy OS data file from S3 to destination folder, which is defined in config file
 * 2. Create a backup copy of S3 object
 * 3. Create new Elastic Search Index
 * 4. Upload OS data into ES index
 * 5. Remove ES indexes older than 2 days
 *  {@link OceanSchedulesLoader}
 */
@Slf4j
public class OceanSchedulesLoader {

    @Inject
    private OceanSchedulesLoaderConfig oceanSchedulesLoaderConfig;

    @Inject
    private OceanSchedulesElasticAdminTask oceanSchedulesElasticAdminTask;

    @Inject
    private OceanSchedulesS3FileGrabberTask oceanSchedulesS3FileGrabberTask;

    @Inject
    private OceanSchedulesLoaderTask oceanSchedulesLoaderTask;

    /**
     * Ensure all required objects are not null
     * and their required fields are "valid" (not null or empty)
     * @throws ConfigurationException - Thrown when required object or field is null or empty
     */
    public void checkForRequiredConfigurations() throws ConfigurationException {
        log.info("Checking for required configuration values");
        if (oceanSchedulesLoaderConfig == null) {
            throw new ConfigurationException("Missing configuration object OceanSchedulesLoaderConfig - Is YAML file missing?");
        } else if (oceanSchedulesLoaderConfig.getElasticSearchConfig() == null) {
            throw new ConfigurationException("Missing Elastic Search configuration is null - check YAML file");
        } else if (oceanSchedulesLoaderConfig.getElasticSearchConfig().isInvalid()) {
            throw new ConfigurationException("Elastic Search configuration is missing a value for one of it's fields - check YAML file");
        } else if (oceanSchedulesLoaderConfig.getS3Config() == null) {
            throw new ConfigurationException("Missing S3 configuration is null - check YAML file");
        } else if (oceanSchedulesLoaderConfig.getS3Config().isInvalid()) {
            throw new ConfigurationException("S3 configuration is missing a value for one of it's fields - check YAML file");
        }
        log.info("Checking for required configuration values - passed");
    }

    /**
     * Initialize tasks
     * - Create S3 client for OceanSchedulesS3FileGrabberTask
     * - Set default values for OceanSchedulesElasticAdminTask
     * @throws ConfigurationException
     */
    public void initializeTasks() throws ConfigurationException {
        oceanSchedulesS3FileGrabberTask.initialize();
        oceanSchedulesElasticAdminTask.setDefaultValues();
    }

    /**
     * This method is responsible for managing the OS Loader execution steps
     * - Copy OS data file from S3 to destination folder, which is defined in config file
     * - Create a backup copy of S3 object
     * - Create new Elastic Search Index
     * - Upload OS data into ES index
     * - Reassign alias to current (most recently created) ES index
     * - Remove ES indexes older than 2 days
     */
    public void loadOceanSchedulesData() throws IOException, InvalidKeyException, NoSuchAlgorithmException, JSONException {

        log.info("OS Load Process started");
        oceanSchedulesS3FileGrabberTask.downloadAndBackupCarrierData(oceanSchedulesLoaderConfig.getS3Config());
        List<String> indicesWithAlias = oceanSchedulesElasticAdminTask.getIndicesWithAlias();
        if (indicesWithAlias == null || indicesWithAlias.size() == 0) {
            log.warn("No indices found with alias {}!", oceanSchedulesLoaderConfig.getElasticSearchConfig().getEs_index_alias());
        }
        // Create index for today's date
        String indexWithCurrentDate = oceanSchedulesElasticAdminTask.createIndexWithCurrentDate();
        oceanSchedulesLoaderTask.loadOceanSchedulesData(indexWithCurrentDate, oceanSchedulesS3FileGrabberTask);
        oceanSchedulesElasticAdminTask.reassignAliasToIndex(indexWithCurrentDate, indicesWithAlias);
        oceanSchedulesElasticAdminTask.deleteIndexOlderThan2Days(indexWithCurrentDate.replace("\\\\", ""));
    }
}
