package com.inttra.mercury.manage.geography.persistence;

import com.inttra.mercury.manage.geography.model.CountryDetail;
import com.inttra.mercury.manage.geography.model.GeographyImportStatus;
import com.inttra.mercury.manage.geography.model.GeographyStagingDetail;
import com.inttra.mercury.manage.geography.model.GeographyStagingDetails;
import com.inttra.mercury.manage.geography.model.GeographyType;
import com.inttra.mercury.manage.geography.model.LocationDetail;
import com.inttra.mercury.manage.geography.model.SubdivisionDetail;
import com.inttra.mercury.manage.geography.persistence.mapper.GeographyStagingMapper;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import java.util.List;
import java.util.Optional;


@Slf4j
public class GeographyStagingDetailDao  {

    private GeographyStagingMapper mapper;

    @Inject
    public GeographyStagingDetailDao(GeographyStagingMapper mapper) {
        this.mapper = mapper;
    }

    public GeographyStagingDetails getGeographyStagingDetails(GeographyType type, String fileName, GeographyImportStatus importStatus, int limit, int offset) {
        List<GeographyStagingDetail> batchedResults =  mapper.getGeographyStagingDetails(type, fileName, importStatus, limit, offset);
        int totalCount = mapper.getGeographyStagingDetailsTotalCount(type, fileName, importStatus);
        return GeographyStagingDetails.builder()
                .totalCount(totalCount)
                .results(batchedResults)
                .resultsCount(batchedResults.size())
                .build();
    }

    public Optional<GeographyStagingDetail> getGeographyStagingDetail(int id) {
        return Optional.ofNullable(mapper.getGeographyStagingDetailById(id));
    }

    public void insertGeographyStagingDetail(GeographyStagingDetail geographyStagingDetail) {
        mapper.insertGeographyStagingDetail(geographyStagingDetail);
        if(geographyStagingDetail.getIdentifiers() != null && !geographyStagingDetail.getIdentifiers().isEmpty()) {
            mapper.insertGeographyStagingIdentifiers(geographyStagingDetail);
        }
        if(geographyStagingDetail.getFunctionCodes() != null && !geographyStagingDetail.getFunctionCodes().isEmpty()) {
            mapper.insertGeographyStagingFunctionCodes(geographyStagingDetail);
        }
        if(geographyStagingDetail.getAlternateNames() != null && !geographyStagingDetail.getAlternateNames().isEmpty()) {
            mapper.insertGeographyStagingAlternateNames(geographyStagingDetail);
        }

    }

    public Optional<GeographyStagingDetail> getLatestGeographyStagingDetail(GeographyType geographyType, String standardName) {
        return Optional.ofNullable(mapper.getLatestGeographyStagingDetail(geographyType, standardName));
    }

    public Optional<GeographyStagingDetail> getLatestGeographyStagingDetailByAttribute(GeographyType geographyType, String attributeType, String attributeValue) {
        return Optional.ofNullable(mapper.getLatestGeographyStagingDetailByAttribute(geographyType, attributeType, attributeValue));
    }

    public List<GeographyStagingDetail> getStagedGeographyStagingDetail(int batchSize) {
        return mapper.getStagedGeographyStagingDetails(batchSize);
    }

    public void updateValidationStatus(GeographyStagingDetail detail) {
        mapper.updateValidationStatus(detail);
    }

    public List<String> getDistinctFileName() {
        return mapper.getDistinctFileName();
    }

    public Optional<GeographyStagingDetail> getLatestGeographyStagingDetailByNameId(GeographyType geographyType, String standardName, int stagingId) {
        return Optional.ofNullable(mapper.getLatestGeographyStagingDetailByNameId(geographyType, standardName, stagingId));
    }


    public List<CountryDetail> getAllCountry(Integer fileId) {
        return mapper.getAllCountry(fileId);
    }

    public List<SubdivisionDetail> getAllSubDivision(Integer fileId) {
        return mapper.getAllSubDivision(fileId);
    }

    public List<LocationDetail> getAllLocation(Integer fileId) {
        return mapper.getAllLocation(fileId);
    }

    public boolean isAllRecodeSucceed(Integer fileId) {
        int count = mapper.countRecord(fileId, GeographyImportStatus.FAILED);
        return (count > 0) ? false : true;
    }

    public boolean hasAllRecordsImported(Integer fileId) {
        return  mapper.hasAllRecordsImported(fileId) > 0 ? false : true;
    }
}
