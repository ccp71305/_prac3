package com.inttra.mercury.geography.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.geography.model.Continent;
import com.inttra.mercury.carrierservice.model.CountryToContinent;
import com.inttra.mercury.carrierservice.persistence.CountryToContinentMapper;
import com.inttra.mercury.geography.model.Geography;
import com.inttra.mercury.geography.model.GeographyIdentifier;
import com.inttra.mercury.geography.model.LocationFunction;
import com.inttra.mercury.geography.model.LocationIdentifierAssociation;
import com.inttra.mercury.geography.model.LocationIdentifierType;
import com.inttra.mercury.geography.persistence.mapper.aurora.GeographyMapper;
import com.inttra.mercury.model.Aka;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.toList;
import static java.util.stream.Collectors.toMap;

public class GeographyDao {

    @Inject
    private GeographyMapper mapper;

    @Inject
    private CountryToContinentMapper countryToContinentMapper;

    public List<Geography> getAll() throws IOException {
        List<Geography> geographyList = mapper.selectAll();
        enrichGeoWithIdentifiers(geographyList);
        List<Geography> collect = geographyList.stream()
                .filter(geo -> geo.getUnLocode().equals(getUnlocOfMaxEffectiveDate(geo.getIdentifiers())))
                .collect(Collectors.toList());
        enrichGeoWithPortsOfEquivalence(collect);
        enrichWithContinent(collect);
        enrichWithLocationFunctions(collect);
        enrichLocationNameWithAKA(collect);
        return collect;
    }

    private void enrichGeoWithPortsOfEquivalence(List<Geography> geographyList) {
        Map<String, List<Geography>> unlocToGeography = geographyList.stream()
                .collect(groupingBy(Geography::getUnLocode));
        Function<String, List<Geography>> getGeographiesByUnloc = unlocToGeography::get;

        for (Geography geography : geographyList) {
            setPortsOfEquivalence(getGeographiesByUnloc, geography);
        }
    }

    private void setPortsOfEquivalence(Function<String, List<Geography>> getGeographiesByUnloc, Geography geography) {
        List<String> equivalenceUnlocs = collectEquivalenceUnlocs(geography);
        List<Geography> portsOfEquivalence = equivalenceUnlocs.stream()
                .distinct()
                .map(unloc -> Optional.ofNullable(getGeographiesByUnloc.apply(unloc)))
                .flatMap(geoOptional -> geoOptional.map(Collection::stream).orElseGet(Stream::empty))
                .map(realGeo ->
                        Geography.builder()
                                .locationId(realGeo.getLocationId())
                                .locationName(realGeo.getLocationName())
                                .countryId(realGeo.getCountryId())
                                .countryName(realGeo.getCountryName())
                                .subdivisionName(realGeo.getSubdivisionName())
                                .unLocode(realGeo.getUnLocode())
                                .build()
                )
                .collect(toList());

        geography.setPortsOfEquivalence(portsOfEquivalence);
    }

    private List<String> collectEquivalenceUnlocs(Geography geography) {
        List<String> identifierUnlocs = new ArrayList<>();
        if (geography.getIdentifiers() != null) {
            identifierUnlocs = geography.getIdentifiers().stream()
                    .filter(identifier -> identifier.getType() == LocationIdentifierType.UNLOCODE)
                    .map(GeographyIdentifier::getValue)
                    .filter(unloc -> !unloc.equals(geography.getUnLocode()))
                    .collect(toList());
        }

        if (geography.getIdentifierAssociations() != null) {
            List<String> associatedUnlocs = geography.getIdentifierAssociations().stream()
                    .filter(association -> association.getType() == LocationIdentifierType.UNLOCODE)
                    .map(LocationIdentifierAssociation::getValue)
                    .filter(unloc -> !unloc.equals(geography.getUnLocode()))
                    .collect(toList());
            identifierUnlocs.addAll(associatedUnlocs);
        }

        return identifierUnlocs;
    }


    public Optional<Geography> getById(int locationId) {
        Optional<Geography> geographyOptional = Optional.ofNullable(mapper.selectById(locationId));
        geographyOptional.ifPresent(geography -> {
            geography.setFunctions(mapper.getLocationFunctions(geography.getLocationId()));
            geography.setIdentifiers(mapper.getIdentifier(geography.getLocationId()));
            geography.setAka(mapper.getAka(geography.getLocationId()));
            geography.setIdentifierAssociations(mapper.getLocationIdentifierAssociation(geography.getLocationId()));
            setPortsOfEquivalence((String unloc) -> getByLocationCode(unloc, null), geography);
        });
        return geographyOptional;
    }

    public List<Geography> getAllByFunction(String function) {
        List<Geography> geoResult = mapper.selectAllByFunction(function);
        enrichGeoWithIdentifiers(geoResult);
        List<Geography> geographyList = geoResult.stream()
                .filter(geo -> geo.getUnLocode().equals(getUnlocOfMaxEffectiveDate(geo.getIdentifiers())))
                .collect(Collectors.toList());
        enrichGeoWithPortsOfEquivalence(geographyList);
        return geographyList;
    }

    public List<Geography> getByLocationCode(String locationCode, LocalDate effectiveDate) {
        List<Geography> geoResult = mapper.selectByLocationCode(locationCode, effectiveDate);
        if (geoResult.size() > 1) {
            return geoResult.stream()
                    .filter(geo -> geo.getUnLocode().equals(getUnlocOfMaxEffectiveDate(geo.getIdentifiers())))
                    .collect(Collectors.toList());
        }
        return geoResult;
    }

    public List<Geography> getByLocationCodes(List<String> locationCodes) throws IOException {
        List<Geography> geographyList = new ArrayList<>();
        locationCodes.forEach(locationCode -> geographyList.addAll(getByLocationCode(locationCode, null)));
        return geographyList;
    }

    public List<Geography> getByCountryAndSubdivision(Integer countryReferenceId, Integer subdivisionReferenceId) {
        List<Geography> geoResult = mapper.selectByCountryAndSubDivision(countryReferenceId , subdivisionReferenceId);
        if (geoResult.size() > 1) {
            return geoResult.stream()
                    .filter(geo -> geo.getUnLocode().equals(getUnlocOfMaxEffectiveDate(geo.getIdentifiers())))
                    .collect(Collectors.toList());
        }
        return geoResult;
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
                mapper.getAllIdentifiers().stream().collect(groupingBy(GeographyIdentifier::getParentId));

        Map<Integer, List<Aka>> geographyAKAMap =
                mapper.getAllAka().stream().collect(groupingBy(Aka::getParentId));

        Map<Integer, List<LocationIdentifierAssociation>> geoLocIdentAssocMap =
                mapper.getAllLocationIdentifierAssociation().stream()
                        .collect(groupingBy(LocationIdentifierAssociation::getParentId));

        geographyList.forEach(geography -> {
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


    private void enrichWithLocationFunctions(List<Geography> collect) {
        Map<Integer, List<LocationFunction>> locationIdToFunction = mapper.getAllLocationFunctions().stream()
                .collect(Collectors.groupingBy(LocationFunction::getLocationReferenceId));
        collect.forEach(geo -> geo.setFunctions(locationIdToFunction.get(geo.getLocationId())));
    }

    private void enrichWithContinent(List<Geography> collect) {
        Map<Integer, Continent> countryToContinent = countryToContinentMapper.getCountryToContinentMapping()
                .stream().collect(toMap(CountryToContinent::getCountryId, CountryToContinent::getContinentCode));
        collect.forEach(geo -> geo.setContinent(countryToContinent.get(geo.getCountryId())));
    }


    private void enrichLocationNameWithAKA(List<Geography> collect) {
        collect.forEach(geo -> {
            if (geo.getAka() != null && geo.getAka().size() > 0) {
                StringBuilder akaString = new StringBuilder();
                akaString.append(" (");
                geo.getAka().forEach(aka -> {
                    if (akaString.length() > 2) {
                        akaString.append(", ");
                    }
                    akaString.append(aka.getValue());
                });
                akaString.append(")");
                geo.setLocationName(geo.getLocationName() + akaString);
            }
        });
    }
}
