package com.inttra.mercury.manage.geography.persistence;

import com.inttra.mercury.manage.geography.model.GeographyFileDetails;
import com.inttra.mercury.manage.geography.model.GeographyFileStatus;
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


    public List<GeographyFileDetails> getAllGeographyFiles() {
        return mapper.getAllGeographyFiles();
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
