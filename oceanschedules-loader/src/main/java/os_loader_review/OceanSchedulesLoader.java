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
     * - Remove ES indexes older than 2 days
     */
    public void loadOceanSchedulesData() {
        if (getFileFromS3Bucket()) {
            try {
                List<String> indicesWithAlias = oceanSchedulesElasticAdminTask.getIndicesWithAlias();
                // Create index for today's date
                String indexName = createNewIndex();
                Boolean loadStatus = oceanSchedulesLoaderTask.loadOceanSchedulesData(indexName);
                if (loadStatus) {
                    reassignAliasToNewIndex(indexName, indicesWithAlias);
                    deleteIndex2DaysOld(indexName.replace("\\\\", ""));
                }
            } catch (IOException e) {
                //(exit if index exists or index creation failed - to avoid re run)
                log.error("Index Creation Failed: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    private boolean getFileFromS3Bucket() {
        return oceanSchedulesS3FileGrabberTask.downloadAndBackupS3ObjectToDisk(oceanSchedulesLoaderConfig);
    }

    private String createNewIndex() throws IOException {
        try {
            return oceanSchedulesElasticAdminTask.createIndex();
        } catch (IOException e) {
            log.error("Index Creation Failed: " + e.getMessage());
            throw e;
        }
    }

    private void reassignAliasToNewIndex(String indexName, List<String> indicesWithAlias) {
        try {
            oceanSchedulesElasticAdminTask.reassignAliasToIndex(indexName, indicesWithAlias);
            log.info("Index Reassign Complete for: " + indexName);
        } catch (IOException e) {
            log.error("Rename Index Failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void deleteIndex2DaysOld(String currentIndex) {
        try {
            oceanSchedulesElasticAdminTask.deleteOldIndex(currentIndex);
            log.info("Delete Old Index Complete");
        } catch (IOException e) {
            log.error("Delete Index Failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

}
