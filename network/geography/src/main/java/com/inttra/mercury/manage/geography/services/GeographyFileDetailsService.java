package com.inttra.mercury.manage.geography.services;

import com.google.inject.Inject;
import com.inttra.mercury.manage.geography.model.GeographyFileDetails;
import com.inttra.mercury.manage.geography.model.GeographyFileStatus;
import com.inttra.mercury.manage.geography.persistence.GeographyFileDetailsDao;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Optional;

@Slf4j
public class GeographyFileDetailsService {

    private final GeographyFileDetailsDao geographyFileDetailsDao;

    @Inject
    GeographyFileDetailsService(GeographyFileDetailsDao geographyFileDetailsDao) {
        this.geographyFileDetailsDao = geographyFileDetailsDao;
    }


    /**
     * To insert GeographyFileDetails
     *
     * @param fileDetails
     * @return Optional<GeographyFileDetails>
     * */
    public Optional<GeographyFileDetails> insertGeographyFileDetails(GeographyFileDetails fileDetails) {
        /*
        * insert GeographyFileDetails
        * get GeographyFileDetails by unique file name (due to we append timestamp in file name)
        * */
        return null;
    }


    /**
     * To update geography file status
     *
     * @param fileDetails
     * @return
     * */
    public void updateGeographyFileStatus(GeographyFileDetails fileDetails, GeographyFileStatus status) {
        /*
        * set status to file details
        * update GeographyFileDetails
        * */
    }


    /**
     * To get all geography file
     *
     * @return List<GeographyFileDetails>
     * */
    public List<GeographyFileDetails> getAllGeographyFiles() {
        // return geographyFileDetailsDao.getAllGeographyFiles();
        return null;
    }
}
