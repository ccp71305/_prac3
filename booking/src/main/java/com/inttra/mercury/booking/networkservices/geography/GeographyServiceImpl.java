package com.inttra.mercury.booking.networkservices.geography;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.booking.externalwrapper.guice.annotation.ExternalCall;
import com.inttra.mercury.booking.networkservices.NetworkServiceClient;
import com.inttra.mercury.booking.networkservices.alias.model.Alias;
import com.inttra.mercury.booking.networkservices.geography.model.Country;
import com.inttra.mercury.booking.networkservices.geography.model.CustomLocation;
import com.inttra.mercury.booking.networkservices.geography.model.Geography;
import com.inttra.mercury.config.ServiceDefinition;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import lombok.extern.slf4j.Slf4j;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Slf4j
@Singleton
public class GeographyServiceImpl implements GeographyService {
    private final String GEO_SERVICE_KEY = "geography";
    private final String GEO_ALIAS_SERVICE_KEY = "geography-alias";
    private final String COUNTRY_SERVICE_KEY = "country";
    private final String PARTNER_LOCATION_SERVICE_KEY = "geography-partnerlocation";


    private final NetworkServiceClient client;
    private final ServiceDefinition geoDefinition;
    private final ServiceDefinition geoAliasDefinition;
    private final ServiceDefinition countryDefinition;
    private final ServiceDefinition partnerCustomLocationDefination;

    @Inject
    public GeographyServiceImpl(@Named(GEO_SERVICE_KEY) final ServiceDefinition geoDefinition,
                                @Named(GEO_ALIAS_SERVICE_KEY) final ServiceDefinition geoAliasDefinition,
                                @Named(COUNTRY_SERVICE_KEY) final ServiceDefinition countryDefinition,
                                @Named(PARTNER_LOCATION_SERVICE_KEY) final ServiceDefinition partnerCustomLocationDefination,
                                final NetworkServiceClient client) {
        this.client = client;
        this.geoDefinition = geoDefinition;
        this.geoAliasDefinition = geoAliasDefinition;
        this.countryDefinition = countryDefinition;
        this.partnerCustomLocationDefination = partnerCustomLocationDefination;
    }

    @Override
    @ExternalCall
    public Optional<Geography> getByLocationCode(String code) {
        final Optional<List<Geography>> geography = client.get(geoDefinition.getUri() + "/" + code, null, new GenericType<List<Geography>>(){});

        return geography.flatMap(l -> (l.isEmpty() || l.get(0) == null) ? Optional.empty() : Optional.of(l.get(0)));
    }

    @Override
    @ExternalCall
    public Optional<Geography> getByAlias(String alias, int ownerId) {

        final MultivaluedHashMap<String, Integer> params = new MultivaluedHashMap<>();
        // temp fix to queryparameter issue. network service currently uses ownerid but the QP is named as "participantid",
        // this will be changed when its fixed in Network services.
        params.putSingle("participantId", ownerId);

        final Optional<Alias> al = client.get(geoAliasDefinition.getUri() + "/" + alias, params, Alias.class);
        return al.flatMap(a -> getGeographyById(a.getRefId()));
    }

    @Override
    @ExternalCall
    public Optional<Alias> findAlias(int locationId, int ownerId){
        final MultivaluedHashMap<String, Integer> params = new MultivaluedHashMap<>();
        params.putSingle("ownerId", ownerId);
        // temp hack as the current uri cannot used directly for this method.
        ///network/geography/aliases  --> /network/geography/[locationId]/aliases
        String geoFindAliasUri = geoAliasDefinition.getUri().replace("aliases","");
        geoFindAliasUri = geoFindAliasUri.endsWith("/") ? geoFindAliasUri : geoFindAliasUri + "/";
        final Optional<Alias> al = client.get(geoFindAliasUri + String.valueOf(locationId) + "/aliases", params, Alias.class);
        return al;
    }

    @Override
    @ExternalCall
    public List<Geography> getByLocationCodes(List<String> codes) {
        final MultivaluedHashMap<String, String> params = new MultivaluedHashMap<>();

        params.put("code", codes);

        final Optional<List<Geography>> geographies = client.get(geoDefinition.getUri() + "/codes", params, new GenericType<List<Geography>>() {
        });

        return geographies.orElse(Collections.emptyList());
    }

    @Override
    @ExternalCall
    public Optional<Country> getCountryById(Integer id) {
        final MultivaluedHashMap<String, Integer> params = new MultivaluedHashMap<>();
    	// service returns null if record doesn't exist
    	return client.get(countryDefinition.getUri() + "/" + id, params, Country.class);
    }

    @Override
    @ExternalCall
    public Optional<Geography> getGeographyById(Integer id) {
    	final MultivaluedHashMap<String, Integer> params = new MultivaluedHashMap<>();
    	return client.get(geoDefinition.getUri() + "/search/" + id, params, Geography.class);	
    }

    @Override
    @ExternalCall
    public Optional<Country> getCountryByISOCode(String isoCodeValue){
        final MultivaluedHashMap<String, String> params = new MultivaluedHashMap<>();
        params.add("ISOAlpha2",isoCodeValue);

        final Optional<List<Country>> countryList = client.get(countryDefinition.getUri(), params, new GenericType<List<Country>>(){});
        return countryList.flatMap(cl -> (cl.isEmpty() || cl.get(0) == null) ? Optional.empty() : Optional.of(cl.get(0)));
    }

    @Override
    @ExternalCall
    public Optional<Country> getCountryByName(String countryName) {
        final MultivaluedHashMap<String, String> params = new MultivaluedHashMap<>();
        params.add("standardName", countryName);

        final Optional<List<Country>> countryList = client.get(countryDefinition.getUri(), params, new GenericType<List<Country>>() {
        });
        return countryList.flatMap(cl -> (cl.isEmpty() || cl.get(0) == null) ? Optional.empty() : Optional.of(cl.get(0)));
    }

    @Override
    @ExternalCall
    public Optional<Geography> getPartnerCustomGeography(String inttraCompanyId, String unlocCode) {
        final MultivaluedHashMap<String, String> params = new MultivaluedHashMap<>();
        params.add("inttracompanyid", inttraCompanyId);
        params.add("unloccode", unlocCode);

        Optional<CustomLocation> customLocation = client.get(partnerCustomLocationDefination.getUri(), params, CustomLocation.class);
        return customLocation.isPresent() ? Optional.ofNullable(mapCustomLocationToGeography(customLocation.get())) : Optional.empty();

    }

    private Geography mapCustomLocationToGeography(CustomLocation customLocation) {
        return Geography.builder()
                .locationId(customLocation.getId())
                .locationName(customLocation.getStandardName())
                .subdivisionName(customLocation.getSubdivisionName())
                .countryId(customLocation.getCountryReference())
                .countryName(customLocation.getCountryName())
                .unLocode(customLocation.getUnlocCode())
                .customLocation(true)
                .build();
    }


}
