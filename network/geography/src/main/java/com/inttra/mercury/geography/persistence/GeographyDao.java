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
        enrichGeoWithIdentifiers(geographyList);
        return geographyList.stream()
                .filter(geo -> geo.getUnLocode().equals(getUnlocOfMaxEffectiveDate(geo.getIdentifiers())))
                .collect(Collectors.toList());
    }

    public List<Geography> getAllByFunction(String function) {
        List<Geography> geoResult =  mapper.selectAllByFunction(function);
        enrichGeoWithIdentifiers(geoResult);
        return geoResult.stream()
                .filter(geo -> geo.getUnLocode().equals(getUnlocOfMaxEffectiveDate(geo.getIdentifiers())))
                .collect(Collectors.toList());
    }

    public List<Geography> getByLocationCode(String locationCode, LocalDate effectiveDate) throws IOException {
        List<Geography> geoResult = mapper.selectByLocationCode(locationCode, effectiveDate);
        geoResult.forEach(geo -> geo.setUnLocode(getUnlocOfMaxEffectiveDate(geo.getIdentifiers())));
        return geoResult.size() > 0 ? filterGeoByMaxEffectiveFromDate(geoResult) : geoResult;
    }

    public List<Geography> getByLocationCodes(List<String> locationCodes) throws IOException {
        List<Geography> geoResult = mapper.selectByLocationCodes(locationCodes);

        if (geoResult.size() > 0) {
            geoResult.forEach(geo -> geo.setUnLocode(getUnlocOfMaxEffectiveDate(geo.getIdentifiers())));

            Map<String, List<Geography>> geoResultMap = geoResult.stream().collect(Collectors.groupingBy(geo -> geo.getUnLocode()));
            geoResultMap.keySet().forEach(geoCode -> geoResultMap.put(geoCode, filterGeoByMaxEffectiveFromDate(geoResultMap.get(geoCode))));

            List<Geography> geoResultList = new ArrayList<>();
            geoResultMap.values().stream().forEach(geoList -> geoResultList.addAll(geoList));

            return geoResultList;
        } else {
            return geoResult;
        }
    }

    private List<Geography> filterGeoByMaxEffectiveFromDate(List<Geography> geoResult) {
        Map<Date, List<Geography>> geoResultMap = geoResult.stream().collect(Collectors.groupingBy(geo -> getMaxEffectiveDate(geo)));
        return geoResultMap.entrySet().stream().max(Map.Entry.comparingByKey()).get().getValue();
    }

    private Date getMaxEffectiveDate(Geography geography) {
        return geography.getIdentifiers().stream()
                .filter(x -> x.getType() == LocationIdentifierType.UNLOCODE)
                .max(Comparator.comparing(GeographyIdentifier::getEffectiveFromUtc))
                .map(GeographyIdentifier::getEffectiveFromUtc)
                .orElse(null);
    }

    private String getUnlocOfMaxEffectiveDate(List<GeographyIdentifier<LocationIdentifierType>> identifiers) {
        return identifiers.stream()
                .filter(x -> x.getType() == LocationIdentifierType.UNLOCODE)
                .max(Comparator.comparing(GeographyIdentifier::getEffectiveFromUtc))
                .map(GeographyIdentifier::getValue)
                .orElse(null);
    }

    private void enrichGeoWithIdentifiers(List<Geography> geographyList) {
        Map<Integer, List<GeographyIdentifier<LocationIdentifierType>>> geographyIdentifierMap =
                mapper.getAllIdentifiers().stream().collect(Collectors.groupingBy(geographyIdentifier -> geographyIdentifier.getParentId()));

        Map<Integer, List<Aka>> geographyAKAMap =
                mapper.getAllAka().stream().collect(Collectors.groupingBy(geographyAKA -> geographyAKA.getParentId()));

        Map<Integer, List<LocationIdentifierAssociation>> geoLocIdentAssocMap =
                mapper.getAllLocationIdentifierAssociation().stream().collect(Collectors.groupingBy(geoLocIdentAssoc -> geoLocIdentAssoc.getParentId()));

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
    }

}