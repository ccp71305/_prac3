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
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class GeographyDao {

    @Inject
    private GeographyMapper mapper;

    public List<Geography> getAll() throws IOException {
        List<Geography> geographyList = mapper.selectAll();
        return joinToIdentifiers(geographyList);
    }

    public Optional<Geography> getById(int locationId) {
        Optional<Geography> geographyOptional = Optional.ofNullable(mapper.selectById(locationId));
        geographyOptional.ifPresent(geography -> {
            geography.setFunctions(mapper.getLocationFunctions(geography.getLocationId()));
            geography.setIdentifiers(mapper.getIdentifier(geography.getLocationId()));
            geography.setAka(mapper.getAka(geography.getLocationId()));

            List<LocationIdentifierAssociation> locationIdentifierAssociation = mapper.getLocationIdentifierAssociation(geography.getLocationId());
            locationIdentifierAssociation.forEach(association -> {
                if (association.getType() == LocationIdentifierType.UNLOCODE) {
                    List<Geography> byLocationCode = getByLocationCode(association.getValue(), null);
                    enrichWithGeography(association, byLocationCode);
                }
            });
            geography.setIdentifierAssociations(locationIdentifierAssociation);
        });
        return geographyOptional;
    }

    public List<Geography> getAllByFunction(String function) {
        List<Geography> geoResult = mapper.selectAllByFunction(function);
        return joinToIdentifiers(geoResult);
    }

    public List<Geography> getByLocationCode(String locationCode, LocalDate effectiveDate) {
        List<Geography> geoResult = mapper.selectByLocationCode(locationCode, effectiveDate);
        return geoResult.stream()
                .filter(geo -> geo.getUnLocode().equals(getUnlocOfMaxEffectiveDate(geo.getIdentifiers())))
                .collect(Collectors.toList());
    }

    public List<Geography> getByLocationCodes(List<String> locationCodes) throws IOException {
        List<Geography> geoResult = mapper.selectByLocationCodes(locationCodes);
        return geoResult.stream()
                .filter(geo -> geo.getUnLocode().equals(getUnlocOfMaxEffectiveDate(geo.getIdentifiers())))
                .collect(Collectors.toList());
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
                mapper.getAllIdentifiers().stream().collect(Collectors.groupingBy(GeographyIdentifier::getParentId));

        Map<Integer, List<Aka>> geographyAKAMap =
                mapper.getAllAka().stream().collect(Collectors.groupingBy(Aka::getParentId));

        geographyList.forEach(geography -> {
            if (geographyIdentifierMap.containsKey(geography.getLocationId())) {
                geography.setIdentifiers(geographyIdentifierMap.get(geography.getLocationId()));
            }
            if (geographyAKAMap.containsKey(geography.getLocationId())) {
                geography.setAka(geographyAKAMap.get(geography.getLocationId()));
            }
        });
    }

    public void enrichWithIdentifierAssociations(List<Geography> geographyList) {
        List<LocationIdentifierAssociation> allLocationIdentifierAssociation = mapper.getAllLocationIdentifierAssociation();
        enrichAssociationsWithGeoData(geographyList, allLocationIdentifierAssociation);

        Map<Integer, List<LocationIdentifierAssociation>> geoLocIdentAssocMap =
                allLocationIdentifierAssociation.stream()
                        .collect(Collectors.groupingBy(LocationIdentifierAssociation::getParentId));

        geographyList.forEach(geography -> {
            if (geoLocIdentAssocMap.containsKey(geography.getLocationId())) {
                geography.setIdentifierAssociations(geoLocIdentAssocMap.get(geography.getLocationId()));
            }
        });
    }

    private void enrichAssociationsWithGeoData(List<Geography> geographyList, List<LocationIdentifierAssociation> allLocationIdentifierAssociation) {
        Map<String, List<Geography>> unlocToGeo = geographyList.stream().collect(Collectors.groupingBy(Geography::getUnLocode));
        allLocationIdentifierAssociation.forEach(association -> {
            if (LocationIdentifierType.UNLOCODE == association.getType()) {
                List<Geography> associatedGeo = unlocToGeo.get(association.getValue());
                enrichWithGeography(association, associatedGeo);
            }
        });
    }

    private void enrichWithGeography(LocationIdentifierAssociation association, List<Geography> associatedGeo) {
        if (associatedGeo != null && !associatedGeo.isEmpty()) {
            Geography geography = associatedGeo.get(0);
            association.setLocationId(geography.getLocationId());
            association.setCountryName(geography.getCountryName());
            association.setSubdivisionName(geography.getSubdivisionName());
            association.setLocationName(geography.getLocationName());
            association.setUnLocode(geography.getUnLocode());
        }
    }

    private List<Geography> joinToIdentifiers(List<Geography> geographyList) {
        enrichGeoWithIdentifiers(geographyList);
        List<Geography> geographies = geographyList.stream()
                .filter(geo -> geo.getUnLocode().equals(getUnlocOfMaxEffectiveDate(geo.getIdentifiers())))
                .collect(Collectors.toList());
        enrichWithIdentifierAssociations(geographies);
        return geographies;
    }
}