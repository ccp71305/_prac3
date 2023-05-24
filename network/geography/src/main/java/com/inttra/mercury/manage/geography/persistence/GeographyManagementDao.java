package com.inttra.mercury.manage.geography.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.manage.geography.model.CountryDetail;
import com.inttra.mercury.manage.geography.model.LocationDetail;
import com.inttra.mercury.manage.geography.model.SubdivisionDetail;
import com.inttra.mercury.manage.geography.persistence.mapper.GeographyManagementReadOnlyMapper;

import java.util.List;

/**
 * {@inheritDoc}
 */
public class GeographyManagementDao {

    @Inject
    private GeographyManagementReadOnlyMapper readOnlyMapper;

    public List<CountryDetail> getAllCountry() {
        return readOnlyMapper.getAllCountry();
    }

    public List<LocationDetail> getBatchedLocations(int limit, int offset) {
        return readOnlyMapper.getBatchedLocations(limit, offset);
    }

    public List<SubdivisionDetail> getAllSubDivision() {
        return readOnlyMapper.getAllSubDivision();
    }
}
