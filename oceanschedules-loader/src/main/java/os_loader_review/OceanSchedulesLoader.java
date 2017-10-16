package os_loader_review;

import com.google.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import os_loader_review.config.OceanSchedulesLoaderConfig;
import os_loader_review.tasks.OceanSchedulesElasticAdminTask;
import os_loader_review.tasks.OceanSchedulesLoaderTask;
import os_loader_review.tasks.OceanSchedulesS3FileGrabberTask;

import java.io.IOException;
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
     * This method is responsible for managing the OS Loader execution steps
     * - Copy OS data file from S3 to destination folder, which is defined in config file
     * - Create a backup copy of S3 object
     * - Create new Elastic Search Index
     * - Upload OS data into ES index
     * - Reassign alias to current (most recently created) ES index
     * - Remove ES indexes older than 2 days
     */
    public void loadOceanSchedulesData() {
        if (getFileFromS3Bucket()) {
            List<String> indicesWithAlias = oceanSchedulesElasticAdminTask.getIndicesWithAlias();
            if (indicesWithAlias == null) {
                log.error("Error occurred while retrieving ES indices. Stopped processing");
                return;
            }
            // Create index for today's date
            String indexWithCurrentDate = createIndexWithCurrentDate();
            if (indexWithCurrentDate == null) {
                log.error("Error occurred while creating new index. Stopped processing");
                return;
            }
            boolean loadPassed = oceanSchedulesLoaderTask.loadOceanSchedulesData(indexWithCurrentDate);
            if (loadPassed) {
                reassignAliasToNewIndex(indexWithCurrentDate, indicesWithAlias);
                deleteIndexOlderThan2Days(indexWithCurrentDate.replace("\\\\", ""));
            } else {
                log.error("Did not load OS data to Elasticsearch. Stopped processing");
            }
        }
    }

    private boolean getFileFromS3Bucket() {
        return oceanSchedulesS3FileGrabberTask.downloadAndBackupS3ObjectToDisk(oceanSchedulesLoaderConfig.getS3Config());
    }

    private String createIndexWithCurrentDate() {
        return oceanSchedulesElasticAdminTask.createIndexWithCurrentDate();
    }

    private void reassignAliasToNewIndex(String indexWithCurrentDate, List<String> indicesWithAlias) {
        oceanSchedulesElasticAdminTask.reassignAliasToIndex(indexWithCurrentDate, indicesWithAlias);
    }

    private void deleteIndexOlderThan2Days(String currentIndex) {
        oceanSchedulesElasticAdminTask.deleteIndexOlderThan2Days(currentIndex);
    }

}
