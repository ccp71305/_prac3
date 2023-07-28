package com.inttra.mercury.manage.geography.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.manage.geography.model.CountryDetail;
import com.inttra.mercury.manage.geography.model.LocationDetail;
import com.inttra.mercury.manage.geography.model.SubdivisionDetail;
import com.inttra.mercury.manage.geography.persistence.mapper.GeographyManagementMapper;

import java.util.List;

public class GeographyManagementDao {

    @Inject
    private GeographyManagementMapper readOnlyMapper;

    public List<CountryDetail> getAllCountry() {
        return readOnlyMapper.getAllCountryExceptEmbargoedCountry();
    }

    public List<CountryDetail> getAllCountryEmbargoed() {
        return readOnlyMapper.getAllCountryExceptEmbargoedCountry();
    }

    public List<LocationDetail> getBatchedLocations(int limit, int offset) {
        return readOnlyMapper.getBatchedLocations(limit, offset);
    }

    public List<SubdivisionDetail> getAllSubDivision() {
        return readOnlyMapper.getAllSubDivision();
    }

    public List<SubdivisionDetail> getAllSubDivisionEmbargoed() {
        return readOnlyMapper.getAllSubDivisionExceptEmbargoedCountry();
    }
}
