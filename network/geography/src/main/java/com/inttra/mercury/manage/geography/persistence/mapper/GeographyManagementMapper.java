package com.inttra.mercury.manage.geography.persistence.mapper;

import com.inttra.mercury.manage.geography.model.CountryDetail;
import com.inttra.mercury.manage.geography.model.LocationDetail;
import com.inttra.mercury.manage.geography.model.SubdivisionDetail;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface GeographyManagementMapper {

    @Select("SELECT " +
            "c.Id AS countryId, " +
            "c.standardName, " +
            "c.statusCode AS status, " +
            "c.createdDate, " +
            "c.createdBy, " +
            "c.lastModifiedDate, " +
            "c.lastModifiedBy, " +
            "GROUP_CONCAT(DISTINCT ca.alternativeName SEPARATOR '|') AS alternateNames, " +
            "GROUP_CONCAT(DISTINCT (CONCAT(ci.type, '-', ci.value)) SEPARATOR '|') AS identifiers , " +
            "'EXPORT' as action " +
            "FROM Network.Country c " +
            "JOIN Network.CountryIdentifier ci ON c.Id = ci.countryReferenceId " +
            "LEFT JOIN Network.CountryAKA ca ON c.Id = ca.countryReferenceId " +
            "GROUP BY c.Id ")
    List<CountryDetail> getAllCountry();

    @Select("SELECT " +
            "c.Id AS countryId, " +
            "c.standardName, " +
            "c.statusCode AS status, " +
            "c.createdDate, " +
            "c.createdBy, " +
            "c.lastModifiedDate, " +
            "c.lastModifiedBy, " +
            "GROUP_CONCAT(DISTINCT ca.alternativeName SEPARATOR '|') AS alternateNames, " +
            "GROUP_CONCAT(DISTINCT (CONCAT(ci.type, '-', ci.value)) SEPARATOR '|') AS identifiers , " +
            "'EXPORT' as action " +
            "FROM Network.Country c " +
            "LEFT OUTER JOIN Network.EmbargoedCountry ec ON c.Id = ec.countryId "+
            "JOIN Network.CountryIdentifier ci ON c.Id = ci.countryReferenceId " +
            "LEFT JOIN Network.CountryAKA ca ON c.Id = ca.countryReferenceId " +
            "WHERE ec.id IS NULL "+
            "GROUP BY c.Id ")
    List<CountryDetail> getAllCountryExceptEmbargoedCountry();

    @Select("SELECT " +
            "s.Id AS subdivisionId, " +
            "s.standardName, " +
            "s.statusCode AS status, " +
            "s.countryReferenceId, " +
            "s.createdDate, " +
            "s.createdBy, " +
            "s.lastModifiedDate, " +
            "s.lastModifiedBy, " +
            "GROUP_CONCAT(DISTINCT sa.alternativeName SEPARATOR '|') AS alternateNames, " +
            "GROUP_CONCAT(DISTINCT (CONCAT(si.type, '-', si.value)) SEPARATOR '|') AS identifiers, " +
            "'EXPORT' as action " +
            "FROM Network.Subdivision s " +
            "JOIN Network.SubdivisionIdentifier si ON s.Id = si.subdivisionReferenceId " +
            "LEFT JOIN Network.SubdivisionAKA sa ON s.Id = sa.subdivisionReferenceId " +
            "GROUP BY s.Id ")
    List<SubdivisionDetail> getAllSubDivision();

    @Select("SELECT " +
            "s.Id AS subdivisionId, " +
            "s.standardName, " +
            "s.statusCode AS status, " +
            "s.countryReferenceId, " +
            "s.createdDate, " +
            "s.createdBy, " +
            "s.lastModifiedDate, " +
            "s.lastModifiedBy, " +
            "GROUP_CONCAT(DISTINCT sa.alternativeName SEPARATOR '|') AS alternateNames, " +
            "GROUP_CONCAT(DISTINCT (CONCAT(si.type, '-', si.value)) SEPARATOR '|') AS identifiers, " +
            "'EXPORT' as action " +
            "FROM Network.Subdivision s " +
            "LEFT JOIN Country c on  c.Id = s.countryReferenceId "+
            "LEFT OUTER JOIN  EmbargoedCountry ec ON c.Id = ec.countryId "+
            "JOIN Network.SubdivisionIdentifier si ON s.Id = si.subdivisionReferenceId " +
            "LEFT JOIN Network.SubdivisionAKA sa ON s.Id = sa.subdivisionReferenceId " +
            "WHERE ec.id IS NULL "+
            "GROUP BY s.Id ")
    List<SubdivisionDetail> getAllSubDivisionExceptEmbargoedCountry();

    @Select("SELECT " +
            "l.Id AS locationId, " +
            "l.standardName, " +
            "l.countryReferenceId, " +
            "l.subdivisionReferenceId, " +
            "l.statusCode AS status, " +
            "l.createdDate, " +
            "l.createdBy, " +
            "l.lastModifiedDate, " +
            "l.lastModifiedBy, " +
            "GROUP_CONCAT(DISTINCT la.alternativeName SEPARATOR '|') AS alternateNames, " +
            "GROUP_CONCAT(DISTINCT (CONCAT(li.type, '-', li.value)) SEPARATOR '|') AS identifiers, " +
            "GROUP_CONCAT(DISTINCT (lf.functionCode) SEPARATOR '|') AS functionCodes, " +
            "'EXPORT' as action " +
            "FROM Network.Location l " +
            "JOIN Network.LocationIdentifier li ON l.Id = li.locationReferenceId " +
            "LEFT JOIN Network.LocationFunction lf ON l.id = lf.locationReferenceId " +
            "LEFT JOIN Network.LocationAKA la ON l.Id = la.locationReferenceId " +
            "GROUP BY l.Id " +
            "LIMIT #{limit} OFFSET #{offset}")
    List<LocationDetail> getBatchedLocations(@Param("limit") int limit, @Param("offset") int offset);
}
