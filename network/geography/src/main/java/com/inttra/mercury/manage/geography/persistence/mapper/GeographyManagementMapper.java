package com.inttra.mercury.manage.geography.persistence.mapper;

import com.inttra.mercury.manage.geography.model.CountryDetail;
import com.inttra.mercury.manage.geography.model.LocationDetail;
import com.inttra.mercury.manage.geography.model.SubdivisionDetail;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface GeographyManagementMapper {

    @Select("SELECT " +
            "c.Id, " +
            "c.standardName, " +
            "c.statusCode AS status, " +
            "c.createdDate, " +
            "c.createdBy, " +
            "c.lastModifiedDate, " +
            "c.lastModifiedBy, " +
            "GROUP_CONCAT(DISTINCT (CONCAT(ci.type, '-', ci.value)) SEPARATOR '|') AS identifiers " +
            "FROM Network.Country c " +
            "JOIN Network.CountryIdentifier ci " +
            "WHERE c.Id = ci.countryReferenceId " +
            "GROUP BY ci.countryReferenceId ")
    List<CountryDetail> getAllCountry();


    @Select("SELECT " +
            "s.Id, " +
            "s.standardName, " +
            "s.statusCode AS status, " +
            "s.countryReferenceId, " +
            "s.createdDate, " +
            "s.createdBy, " +
            "s.lastModifiedDate, " +
            "s.lastModifiedBy, " +
            "GROUP_CONCAT(DISTINCT (CONCAT(si.type, '-', si.value)) SEPARATOR '|') AS identifiers " +
            "FROM Network.Subdivision s " +
            "JOIN Network.SubdivisionIdentifier si " +
            "WHERE s.Id = si.subdivisionReferenceId " +
            "GROUP BY si.subdivisionReferenceId ")
    List<SubdivisionDetail> getAllSubDivision();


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
            "GROUP_CONCAT(DISTINCT (CONCAT(li.type, '-', li.value)) SEPARATOR '|') AS identifiers, " +
            "GROUP_CONCAT(DISTINCT (lf.functionCode) SEPARATOR '|') AS functionCodes " +
            "FROM Network.Location l " +
            "JOIN Network.LocationIdentifier li " +
            "JOIN Network.LocationFunction lf " +
            "WHERE l.Id = li.locationReferenceId AND l.id = lf.locationReferenceId " +
            "GROUP BY li.locationReferenceId " +
            "LIMIT #{limit} OFFSET #{offset}")
    List<LocationDetail> getBatchedLocations(@Param("limit") int limit, @Param("offset") int offset);
}
