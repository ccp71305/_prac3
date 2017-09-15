package com.inttra.mercury.geography.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.geography.model.Geography;
import com.inttra.mercury.geography.model.GeographyIdentifier;
import com.inttra.mercury.geography.model.LocationIdentifierType;
import com.inttra.mercury.geography.persistence.mapper.aurora.GeographyMapper;
import com.inttra.mercury.model.Aka;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

public class GeographyDao {

    @Inject
    private GeographyMapper mapper;

    public List<Geography> getAll() throws IOException {
        return mapper.selectAll();
    }

    public List<GeographyIdentifier<LocationIdentifierType>> getAllDatedIdentifiers() throws IOException {
        return mapper.getAllDatedIdentifiers();
    }

    public List<Aka> getAllAKA() throws IOException {
        return mapper.getAllAka();
    }

    public List<Geography> getByFunction(String function) {
        return mapper.selectByFunction(function);
    }

    public List<Geography> getByLocationCode(String locationCode, LocalDate effectiveDate) throws IOException {
        return mapper.selectByLocationCode(locationCode, effectiveDate);
    }

    public List<Geography> getByLocationCodes(List<String> locationCodes) throws IOException {
        return mapper.selectByLocationCodes(locationCodes);
    }
}