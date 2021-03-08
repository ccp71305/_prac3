package com.inttra.mercury.geography.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.geography.model.Continent;
import com.inttra.mercury.geography.model.CustomLocation;
import com.inttra.mercury.geography.model.Geography;
import com.inttra.mercury.geography.persistence.GeographyDao;
import com.inttra.mercury.geography.services.CustomLocationSearchService;
import com.inttra.mercury.geography.services.GeographySearchService;
import com.mysql.cj.util.StringUtils;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.BadRequestException;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Optional;


/**
 * {@inheritDoc}
 */
@Singleton
@Path("/reference/geography")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class GeographyResource {

    public static final String DATE_FORMAT = "yyyy-MM-dd";

    private final GeographyDao persistenceLayer;
    private final GeographySearchService geographySearchService;
    private final CustomLocationSearchService customLocationSearchService;
    
    @Context
    private SecurityContext securityContext;

    @Inject
    public GeographyResource(GeographyDao persistenceLayer,
                             GeographySearchService geographySearchService,
                             CustomLocationSearchService customLocationSearchService) {
        this.persistenceLayer = persistenceLayer;
        this.geographySearchService = geographySearchService;
        this.customLocationSearchService = customLocationSearchService;
    }

    @GET
    @Timed
    @Path("/{code}")
    public List<Geography> getByLocationCode(@PathParam("code") String code,
                                       @QueryParam("effectiveDate") String dateString) {
        try {
            if (Strings.isNullOrEmpty(code)) {
                throw new WebApplicationException(Response.Status.BAD_REQUEST);
            }
            LocalDate localDate = null;

            if (!Strings.isNullOrEmpty(dateString)) {
                Date date = new SimpleDateFormat(DATE_FORMAT).parse(dateString);
                localDate = date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            }

            return persistenceLayer.getByLocationCode(code, localDate);
        } catch (ParseException e) {
            e.printStackTrace();
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }
    }

    @GET
    @Timed
    @Path("/codes")
    public List<Geography> getByLocationCodes(@QueryParam("code") final List<String> codes) {
        try {
            if (codes.isEmpty()) {
                throw new WebApplicationException(Response.Status.BAD_REQUEST);
            }
            final List<Geography> geographies = persistenceLayer.getByLocationCodes(codes);

            return geographies;
        } catch (IOException e) {
            e.printStackTrace();
            throw new WebApplicationException(Response.Status.NOT_FOUND);
        }
    }

    @GET
    @Timed
    @Path("/search")
    public List<Geography> search(@QueryParam("input") String input,
                                  @QueryParam("seaports") boolean seaportsOnly,
                                  @QueryParam("continent") Continent continent,
                                  @QueryParam("carrierId") String carrierId,
                                  @QueryParam("bookerId") String bookerId) {
        if ((!StringUtils.isNullOrEmpty(input))){
            List<Geography> result = new ArrayList<>();
            // Get List of Standard Locations
            result.addAll(geographySearchService.search(input, seaportsOnly, continent));
            
            // Get list of Custom Locations matching search string and owned by INTTRA, carrier-id and booker-id
            if(StringUtils.isNullOrEmpty(bookerId)){
                bookerId = getBookerIdFromContext();
                log.debug("BookerId from SecurityContext ="+bookerId);
            }
        result.addAll(transform(customLocationSearchService.search(input, Arrays.asList(carrierId, bookerId))));
            return result;
        } else {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }
    }

    @GET
    @Timed
    @Path("/cns")
    public List<Geography> getByCountryAndSubdivision(@QueryParam("countryReferenceId") Integer countryReferenceId,
                                                      @QueryParam("subdivisionReferenceId") Integer subdivisionReferenceId) {


        if(countryReferenceId == null || countryReferenceId <= 0 || (subdivisionReferenceId != null &&  subdivisionReferenceId <= 0)) {
            throw new BadRequestException( "CountryReferenceId & SubdivisionReferenceId (Optional) should be greater than 0.");
        }

        List<Geography> resulList = new ArrayList<>();
        // Get Standard Locations
        resulList.addAll(persistenceLayer.getByCountryAndSubdivision(countryReferenceId, subdivisionReferenceId));
        return resulList;
    }
    
    private String getBookerIdFromContext(){
        // Note : Handle edge case to verify Function is not Carrier. Not needed at this time
        return ((InttraPrincipal)securityContext.getUserPrincipal()).getCompanyId().toString();
    }
    
    private List<Geography> transform(List<CustomLocation> customLocation){
        List<Geography> geographyList = new ArrayList<>();
        if(customLocation != null && !customLocation.isEmpty()){
            customLocation.stream()
                .forEach(el -> geographyList.add(mapCustomLocationToGeography(el)));
        }
        return geographyList;
    }
    
    private Geography mapCustomLocationToGeography(CustomLocation customLocation){
        return Geography.builder()
            .locationId(customLocation.getId())
            .locationName(customLocation.getStandardName())
            .subdivisionName(customLocation.getSubdivisionName())
            .countryId(customLocation.getCountryReference())
            .countryName(customLocation.getCountryName())
            .countryCode(customLocation.getCountryCode())
            .unLocode(customLocation.getUnlocCode())
            .customLocation(true)
            .build();
    }

    @GET
    @Timed
    @Path("/search/{id}")
    public Optional<Geography> getByGeographyCode(@PathParam("id") Integer id) {
            return persistenceLayer.getById(id);
    }
}
