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
import java.util.Map;
import java.util.stream.Collectors;

public class GeographyDao {

    @Inject
    private GeographyMapper mapper;

    public List<Geography> getAll() throws IOException {
        List<Geography> geographyList = mapper.selectAll();

        Map<Integer, List<GeographyIdentifier<LocationIdentifierType>>> geographyIdentifierMap =
              getAllIdentifiers().stream().collect(Collectors.groupingBy(geographyIdentifier -> geographyIdentifier.getParentId()));

        Map<Integer, List<Aka>> geographyAKAMap =
              getAllAKA().stream().collect(Collectors.groupingBy(geographyAKA -> geographyAKA.getParentId()));

        geographyList.stream().forEach(geography -> {
            if (geographyIdentifierMap.containsKey(geography.getLocationId())) {
                geography.setIdentifiers(geographyIdentifierMap.get(geography.getLocationId()));
            }
            if (geographyAKAMap.containsKey(geography.getLocationId())) {
                geography.setAka(geographyAKAMap.get(geography.getLocationId()));
            }
        });

        return geographyList;
    }

    public List<GeographyIdentifier<LocationIdentifierType>> getAllIdentifiers() throws IOException {
        return mapper.getAllIdentifiers();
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