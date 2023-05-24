package com.inttra.mercury.manage.geography.persistence.mapper;

import com.inttra.mercury.manage.geography.model.CountryDetail;
import com.inttra.mercury.manage.geography.model.LocationDetail;
import com.inttra.mercury.manage.geography.model.SubdivisionDetail;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * Persist Network Participant to MySQL using MyBatis
 */
public interface GeographyManagementReadOnlyMapper {

    @Select("SELECT " +
            "c.Id, " +
            "c.standardName, " +
            "c.statusCode AS status, " +
            "c.createdDate, " +
            "c.createdBy, " +
            "c.lastModifiedDate, " +
            "c.lastModifiedBy, " +
            "GROUP_CONCAT(CONCAT(ci.type, '-', ci.value) SEPARATOR '|') AS identifiers " +
            "FROM Network.Country c " +
            "JOIN Network.CountryIdentifier ci " +
            "WHERE c.Id = ci.countryReferenceId " +
            "GROUP BY ci.countryReferenceId ")
    List<CountryDetail> selectAllCountryToExport();


    @Select("SELECT " +
            "s.Id, " +
            "s.standardName, " +
            "s.statusCode AS status, " +
            "s.countryReferenceId, " +
            "s.createdDate, " +
            "s.createdBy, " +
            "s.lastModifiedDate, " +
            "s.lastModifiedBy, " +
            "GROUP_CONCAT(CONCAT(si.type, '-', si.value) SEPARATOR '|') AS identifiers " +
            "FROM Network.Subdivision s " +
            "JOIN Network.SubdivisionIdentifier si " +
            "WHERE s.Id = si.subdivisionReferenceId " +
            "GROUP BY si.subdivisionReferenceId ")
    List<SubdivisionDetail> selectAllSubDivisionToExport();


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
            "GROUP_CONCAT(CONCAT(li.type, '-', li.value) SEPARATOR '|') AS identifiers " +
            "FROM Network.Location l " +
            "JOIN Network.LocationIdentifier li " +
            "WHERE l.Id = li.locationReferenceId " +
            "GROUP BY li.locationReferenceId " +
            "LIMIT #{limit} OFFSET #{offset}")
    List<LocationDetail> getAllLocationsToExportWithLimit(@Param("limit") int limit, @Param("offset") int offset);
}
