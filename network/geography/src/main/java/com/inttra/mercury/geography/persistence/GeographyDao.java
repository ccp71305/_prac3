package com.inttra.mercury.geography.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.geography.model.Geography;
import com.inttra.mercury.geography.model.GeographyIdentifier;
import com.inttra.mercury.geography.model.LocationIdentifierAssociation;
import com.inttra.mercury.geography.model.LocationIdentifierType;
import com.inttra.mercury.geography.persistence.mapper.aurora.GeographyMapper;
import com.inttra.mercury.model.Aka;

import java.io.IOException;
import java.time.LocalDate;
import java.util.*;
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

        Map<Integer, List<LocationIdentifierAssociation>> geoLocIdentAssocMap =
              getAllLocationIdentifierAssociation().stream().collect(Collectors.groupingBy(geoLocIdentAssoc -> geoLocIdentAssoc.getParentId()));

        geographyList.stream().forEach(geography -> {
            if (geographyIdentifierMap.containsKey(geography.getLocationId())) {
                geography.setIdentifiers(geographyIdentifierMap.get(geography.getLocationId()));
            }
            if (geographyAKAMap.containsKey(geography.getLocationId())) {
                geography.setAka(geographyAKAMap.get(geography.getLocationId()));
            }
            if (geoLocIdentAssocMap.containsKey(geography.getLocationId())) {
                geography.setIdentifierAssociations(geoLocIdentAssocMap.get(geography.getLocationId()));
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

    public List<LocationIdentifierAssociation> getAllLocationIdentifierAssociation() throws IOException {
        return mapper.getAllLocationIdentifierAssociation();
    }

    public List<Geography> getByFunction(String function) {
        return mapper.selectByFunction(function);
    }

    public List<Geography> getByLocationCode(String locationCode, LocalDate effectiveDate) throws IOException {
        List<Geography> geoResult = mapper.selectByLocationCode(locationCode, effectiveDate);
        geoResult.forEach(geo -> updateUnLocode(geo));
        return filterGeoByMaxEffectiveFromDate(geoResult);
    }

    public List<Geography> getByLocationCodes(List<String> locationCodes) throws IOException {
        List<Geography> geoResult = mapper.selectByLocationCodes(locationCodes);
        geoResult.forEach(geo -> updateUnLocode(geo));

        Map<String, List<Geography>> geoResultMap = geoResult
                .stream().collect(Collectors.groupingBy(geo -> geo.getUnLocode()));
        geoResultMap.keySet().forEach(geoCode -> {
            List<Geography> filteredList = filterGeoByMaxEffectiveFromDate(geoResultMap.get(geoCode));
            geoResultMap.put(geoCode, filteredList);
        });
        List<Geography> geoResultList = new ArrayList<>();
        geoResultMap.values().stream().forEach(geoList -> geoResultList.addAll(geoList));

        return geoResultList;
    }

    private List<Geography> filterGeoByMaxEffectiveFromDate(List<Geography> geoResult) {
        Map<Date, List<Geography>> geoResultMap = geoResult
                .stream().collect(Collectors.groupingBy(geo -> getMaxEffectiveDate(geo)));
        System.out.println(geoResultMap.keySet());
        return geoResultMap.entrySet().stream().max(Map.Entry.comparingByKey()).get().getValue();
    }

    private void updateUnLocode(Geography geography) {
        final String unlocode = geography.getIdentifiers().stream()
                .filter(x -> x.getType() == LocationIdentifierType.UNLOCODE)
                .max(Comparator.comparing(GeographyIdentifier::getEffectiveFromUtc))
                .map(GeographyIdentifier::getValue)
                .orElse(null);
        System.out.println(unlocode + " " + geography.getIdentifiers());
        geography.setUnLocode(unlocode);
    }

    private Date getMaxEffectiveDate(Geography geography) {
        return geography.getIdentifiers().stream()
                .filter(x -> x.getType() == LocationIdentifierType.UNLOCODE)
                .max(Comparator.comparing(GeographyIdentifier::getEffectiveFromUtc))
                .map(GeographyIdentifier::getEffectiveFromUtc)
                .orElse(null);
    }


}