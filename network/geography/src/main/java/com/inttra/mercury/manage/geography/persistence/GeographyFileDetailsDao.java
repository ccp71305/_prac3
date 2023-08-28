package com.inttra.mercury.manage.geography.persistence;

import com.inttra.mercury.manage.geography.model.GeographyFileDetail;
import com.inttra.mercury.manage.geography.model.GeographyFileDetails;
import com.inttra.mercury.manage.geography.model.GeographyFileStatus;
import com.inttra.mercury.manage.geography.model.GeographyStagingDetail;
import com.inttra.mercury.manage.geography.model.GeographyStagingDetails;
import com.inttra.mercury.manage.geography.persistence.mapper.GeographyFileDetailsMapper;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import java.util.List;
import java.util.Optional;

@Slf4j
public class GeographyFileDetailsDao {

    private GeographyFileDetailsMapper mapper;

    @Inject
    GeographyFileDetailsDao(GeographyFileDetailsMapper mapper) {
        this.mapper = mapper;
    }


    public GeographyFileDetail getAllGeographyFiles(int batchSize, int offset) {
        List<GeographyFileDetails> batchedResults =  mapper.getAllGeographyFiles(batchSize, offset);
        int totalCount = mapper.getGeographyFilesTotalCount();
        return GeographyFileDetail.builder()
                .totalCount(totalCount)
                .results(batchedResults)
                .resultsCount(batchedResults.size())
                .build();
    }


    public Optional<GeographyFileDetails> insertGeographyFileDetails(GeographyFileDetails importedFileDetails) {
        mapper.save(importedFileDetails);
        return Optional.ofNullable(this.getGeographyFileDetailsByName(importedFileDetails.getFileDisplayName()));
    }


    public GeographyFileDetails getGeographyFileDetailsByName(String fileDisplayName) {
        return mapper.getGeographyFileByName(fileDisplayName);
    }


    public GeographyFileDetails getGeographyFileDetailsById(Integer fileId) {
        return mapper.getGeographyFileById(fileId);
    }

    public void updateGeographyFileStatus(Integer fileId, GeographyFileStatus status) {
        mapper.updateGeographyFileStatus(fileId, status);
    }
}
