package com.inttra.mercury.oceanschedulesloader;

import com.google.inject.Inject;
import com.inttra.mercury.oceanschedulesloader.config.OceanSchedulesLoaderConfig;
import com.inttra.mercury.oceanschedulesloader.tasks.OceanSchedulesElasticAdminTask;
import com.inttra.mercury.oceanschedulesloader.tasks.OceanSchedulesLoaderTask;
import com.inttra.mercury.oceanschedulesloader.tasks.OceanSchedulesS3FileGrabberTask;
import java.io.IOException;
import java.util.List;
import lombok.extern.slf4j.Slf4j;

/**
 * {@link OceanSchedulesLoader}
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

    private Boolean getFileFromS3Bucket() {
        try {
            oceanSchedulesS3FileGrabberTask.writeFileToDisk(oceanSchedulesLoaderConfig);
            return true;
        } catch (IOException ie) {
            log.error("S3 File Get failed: " + ie.getMessage());
            return false;
        }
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
