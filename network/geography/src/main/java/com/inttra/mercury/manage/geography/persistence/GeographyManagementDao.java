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

    public List<CountryDetail> getAllCountryToExport() {
        return readOnlyMapper.selectAllCountryToExport();
    }

    public List<LocationDetail> getAllLocationsToExportWithLimit(int limit, int offset) {
        return readOnlyMapper.getAllLocationsToExportWithLimit(limit, offset);
    }

    public List<SubdivisionDetail> getAllSubDivisionToExport() {
        return readOnlyMapper.selectAllSubDivisionToExport();
    }
}
