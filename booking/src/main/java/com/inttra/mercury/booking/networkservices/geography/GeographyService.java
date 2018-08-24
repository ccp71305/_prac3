package com.inttra.mercury.booking.networkservices.geography;

import com.google.common.base.Strings;
import com.inttra.mercury.booking.networkservices.geography.model.CountryIdentifier;
import com.inttra.mercury.booking.networkservices.geography.model.CountryIdentifierType;
import io.searchbox.core.Count;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import javax.ws.rs.NotFoundException;
import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedHashMap;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.booking.externalwrapper.guice.annotation.ExternalCall;
import com.inttra.mercury.booking.networkservices.NetworkServiceClient;
import com.inttra.mercury.booking.networkservices.alias.model.Alias;
import com.inttra.mercury.booking.networkservices.geography.model.Country;
import com.inttra.mercury.booking.networkservices.geography.model.Geography;
import com.inttra.mercury.config.ServiceDefinition;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Singleton
public class GeographyService {
    private final String GEO_SERVICE_KEY = "geography";
    private final String GEO_ALIAS_SERVICE_KEY = "geography-alias";
    private final String COUNTRY_SERVICE_KEY = "country";


    private final NetworkServiceClient client;
    private final ServiceDefinition geoDefinition;
    private final ServiceDefinition geoAliasDefinition;
    private final ServiceDefinition countryDefinition;

    @Inject
    public GeographyService(@Named(GEO_SERVICE_KEY) final ServiceDefinition geoDefinition,
                            @Named(GEO_ALIAS_SERVICE_KEY) final ServiceDefinition geoAliasDefinition,
                            @Named(COUNTRY_SERVICE_KEY) final ServiceDefinition countryDefinition,
                            final NetworkServiceClient client) {
        this.client = client;
        this.geoDefinition = geoDefinition;
        this.geoAliasDefinition = geoAliasDefinition;
        this.countryDefinition = countryDefinition;
    }

    @ExternalCall
    public Optional<Geography> getByLocationCode(String code) {
        final List<Geography> geographyList = client.get(geoDefinition.getUri() + "/" + code, null, new GenericType<List<Geography>>(){});
        if (geographyList == null || geographyList.isEmpty()) {
            return Optional.empty();
        } else {
            Optional<Geography> geography = Optional.ofNullable(geographyList.get(0));
            if(geography.isPresent() && Strings.isNullOrEmpty(geography.get().getCountryCode())) {
                geography.get().setCountryCode(getCountryISOCode(geography.get().getCountryId()));
            }
            return geography;
        }
    }

    private String getCountryISOCode(Integer countryId) {
        Optional<Country> countryOptional = getCountryById(countryId);
        if(countryOptional.isPresent()) {
            return countryOptional.get().getIdentifiers().stream().filter(Objects::nonNull)
                .filter(identifier -> CountryIdentifierType.ISOAlpha2.equals(identifier.getType()))
                .map(CountryIdentifier::getValue).findFirst().orElse("");
        }
        return "";
    }

    @ExternalCall
    public Optional<Alias> getByAlias(String alias, int ownerId) {
        final MultivaluedHashMap<String, Integer> params = new MultivaluedHashMap<>();
        // temp fix to queryparameter issue. network service currently uses ownerid but the QP is named as "participantid",
        // this will be changed when its fixed in Network services.
        params.putSingle("participantId", ownerId);
        try {
            final Alias al = client.get(geoAliasDefinition.getUri() + "/" + alias, params, Alias.class);
            return Optional.ofNullable(al);
        }
        catch (NotFoundException ex){
            // Network service throws Not found exception if Alias is not found.
            // hence enclosed in try/catch block
            return Optional.empty();
        }

    }

    @ExternalCall
    public Optional<Alias> findAlias(int locationId, int ownerId){
        final MultivaluedHashMap<String, Integer> params = new MultivaluedHashMap<>();
        params.putSingle("ownerId", ownerId);
        // temp hack as the current uri cannot used directly for this method.
        ///network/geography/aliases  --> /network/geography/[locationId]/aliases
        String geoFindAliasUri = geoAliasDefinition.getUri().replace("aliases","");
        geoFindAliasUri = geoFindAliasUri.endsWith("/") ? geoFindAliasUri : geoFindAliasUri + "/";
        try {
            final Alias al = client.get(geoFindAliasUri + String.valueOf(locationId) + "/aliases", params, Alias.class);
            return Optional.ofNullable(al);
        }
        catch (NotFoundException ex){
            // Network service throws Not found exception if Alias is not found.
            // hence enclosed in try/catch block
            return Optional.empty();
        }
    }

    @ExternalCall
    public List<Geography> getByLocationCodes(List<String> codes) {
        final MultivaluedHashMap<String, String> params = new MultivaluedHashMap<>();

        params.put("code", codes);

        final List<Geography> geographies = client.get(geoDefinition.getUri() + "/codes", params, new GenericType<List<Geography>>() {
        });

        return Optional.ofNullable(geographies).orElse(Collections.emptyList());
    }
    
    @ExternalCall
    public Optional<Country> getCountryById(Integer id) {
        final MultivaluedHashMap<String, Integer> params = new MultivaluedHashMap<>();
    	// service returns null if record doesn't exist
    	return Optional.ofNullable(client.get(countryDefinition.getUri() + "/" + id, params, Country.class));
    }
    
    @ExternalCall
    public Optional<Geography> getGeographyById(Integer id) {
    	final MultivaluedHashMap<String, Integer> params = new MultivaluedHashMap<>();
    	// service throws NotFoundException if record doesn't exist
    	try { 
    		return Optional.of(client.get(geoDefinition.getUri() + "/search/" + id, params, Geography.class));	
    	}
    	catch (NotFoundException e) {
    		return Optional.empty();
    	}
    }

    @ExternalCall
    public Optional<Country> getCountryByISOCode(String isoCodeValue){
        final MultivaluedHashMap<String, String> params = new MultivaluedHashMap<>();
        params.add("ISOAlpha2",isoCodeValue);
        // service throws NotFoundException if record doesn't exist
        try {
            final List<Country> countryList = client.get(countryDefinition.getUri(), params, new GenericType<List<Country>>(){});
            return countryList != null ? countryList.stream().findFirst() : Optional.empty();
        }
        catch (NotFoundException e) {
            return Optional.empty();
        }
    }


}
