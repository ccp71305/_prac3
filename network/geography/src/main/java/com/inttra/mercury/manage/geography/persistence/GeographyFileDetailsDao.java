package com.inttra.mercury.manage.geography.persistence;

import com.inttra.mercury.manage.geography.model.GeographyFileDetails;
import com.inttra.mercury.manage.geography.persistence.mapper.GeographyFileDetailsMapper;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import java.util.List;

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
}
