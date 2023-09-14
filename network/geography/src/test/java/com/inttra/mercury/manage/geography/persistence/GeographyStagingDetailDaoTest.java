package com.inttra.mercury.manage.geography.persistence;

import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.geography.model.CountryIdentifierType;
import com.inttra.mercury.geography.model.LocationIdentifierType;
import com.inttra.mercury.geography.model.SubdivisionIdentifierType;
import com.inttra.mercury.manage.geography.model.FunctionCode;
import com.inttra.mercury.manage.geography.model.GeographyActionType;
import com.inttra.mercury.manage.geography.model.GeographyIdentifier;
import com.inttra.mercury.manage.geography.model.GeographyImportStatus;
import com.inttra.mercury.manage.geography.model.GeographyStagingDetail;
import com.inttra.mercury.manage.geography.model.GeographyStagingDetails;
import com.inttra.mercury.manage.geography.model.GeographyType;
import com.inttra.mercury.manage.geography.persistence.mapper.GeographyStagingMapper;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

@Category(IntegrationTest.class)
public class GeographyStagingDetailDaoTest {

    private static GeographyStagingDetailDao geographyStagingDetailDao;
    private static List<Integer> geographyStagingDetailIds = null;

    private static GeographyStagingDetail countryDetail1;
    private static GeographyStagingDetail countryDetail2;
    private static GeographyStagingDetail subDivisionDetail1;
    private static GeographyStagingDetail locationDetail1;

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Arrays.asList(GeographyStagingMapper.class),
            Collections.emptyList(),
            ServiceName.GEOGRAPHY
    );

/*
    @BeforeClass
    public static void before() {
        geographyStagingDetailDao = databaseRule.getInstance(GeographyStagingDetailDao.class);
        geographyStagingDetailIds = new ArrayList<>();

        assignGeographyDetails();
    }

    private static void assignGeographyDetails() {
         countryDetail1 = GeographyStagingDetail.builder()
                .countryId(1)
                .standardName("Country 1")
                .identifiers(Arrays.asList(
                        new GeographyIdentifier[]{
                                GeographyIdentifier.builder()
                                        .type(CountryIdentifierType.ISOAlpha2.name())
                                        .value("AD")
                                        .build()
                        }))
                .alternateNames(Arrays.asList(new String[]{"Country1AKA"}))
                .geographyActionType(GeographyActionType.ADD)
                .importStatus(GeographyImportStatus.STAGED)
                .geographyType(GeographyType.Country)
                .fileName("SampleUpload-2023061790506.xlsx")
                .fileId(111)
                .importFileLocation("importFiles/2023/SampleUpload-2023061790506.xlsx")
                .build();


         countryDetail2 = GeographyStagingDetail.builder()
                .countryId(2)
                .standardName("Country 2")
                .identifiers(Arrays.asList(
                        new GeographyIdentifier[]{
                                GeographyIdentifier.builder()
                                        .type(CountryIdentifierType.ISOAlpha2.name())
                                        .value("AD")
                                        .build()
                        }))
                .alternateNames(Arrays.asList(new String[]{"Country2AKA"}))
                .geographyActionType(GeographyActionType.ADD)
                .importStatus(GeographyImportStatus.STAGED)
                .geographyType(GeographyType.Country)
                .fileName("SampleUpload-2023061790506.xlsx")
                .fileId(111)
                .importFileLocation("importFiles/2023/SampleUpload-2023061790506.xlsx")
                .build();

        subDivisionDetail1 = GeographyStagingDetail.builder()
                .subdivisionId(1)
                .countryId(1)
                .standardName("SubDivision 1")
                .identifiers(Arrays.asList(
                        new GeographyIdentifier[]{
                                GeographyIdentifier.builder()
                                        .type(SubdivisionIdentifierType.ISO3166_2.name())
                                        .value("HUI")
                                        .build()
                        }))
                .alternateNames(Arrays.asList(new String[]{"Subdivision1AKA"}))
                .geographyActionType(GeographyActionType.ADD)
                .importStatus(GeographyImportStatus.STAGED)
                .geographyType(GeographyType.Subdivision)
                .fileName("SampleUpload-2023061790506.xlsx")
                .fileId(111)
                .importFileLocation("importFiles/2023/SampleUpload-2023061790506.xlsx")
                .build();


        locationDetail1 = GeographyStagingDetail.builder()
                .locationId(1)
                .countryId(1)
                .subdivisionId(1)
                .standardName("Location 1")
                .identifiers(Arrays.asList(
                        new GeographyIdentifier[]{
                                GeographyIdentifier.builder()
                                        .type(LocationIdentifierType.ISO3166Alpha2.name())
                                        .value("784")
                                        .build()
                        }))
                .alternateNames(Arrays.asList(new String[]{"Location1AKA"}))
                .functionCodes(Arrays.asList(new FunctionCode[]{FunctionCode.RailTerminal}))
                .geographyActionType(GeographyActionType.ADD)
                .importStatus(GeographyImportStatus.STAGED)
                .geographyType(GeographyType.Location)
                .fileName("SampleUpload-2023061790506.xlsx")
                .fileId(111)
                .importFileLocation("importFiles/2023/SampleUpload-2023061790506.xlsx")
                .build();

        geographyStagingDetailDao.insertGeographyStagingDetail(countryDetail2);
        geographyStagingDetailDao.insertGeographyStagingDetail(subDivisionDetail1);
        geographyStagingDetailDao.insertGeographyStagingDetail(locationDetail1);

        geographyStagingDetailIds.add(countryDetail2.getId());
        geographyStagingDetailIds.add(subDivisionDetail1.getId());
        geographyStagingDetailIds.add(locationDetail1.getId());

    }


    @Test
    public void addGeographyStagingDetail() {
        geographyStagingDetailDao.insertGeographyStagingDetail(countryDetail1);

        geographyStagingDetailIds.add(countryDetail1.getId());

        Optional<GeographyStagingDetail> result = geographyStagingDetailDao.getGeographyStagingDetail(countryDetail1.getId());

        assertEquals(result.get().getCountryId(), countryDetail1.getCountryId());
        assertEquals(result.get().getStandardName(), countryDetail1.getStandardName());
        assertEquals(result.get().getGeographyActionType(), countryDetail1.getGeographyActionType());
        assertEquals(result.get().getImportStatus(), countryDetail1.getImportStatus());
        assertEquals(result.get().getGeographyType(), countryDetail1.getGeographyType());
    }

    @Test
    public void getGeographyStagingDetails() {
        List<GeographyStagingDetail> list = geographyStagingDetailDao.getStagedGeographyStagingDetail(10);

        System.out.println(list.size());

        assertTrue(list.size() == 3);
    }


    @Test
    public void getGeographyStagingDetailsById() {
        Optional<GeographyStagingDetail> result = geographyStagingDetailDao.getGeographyStagingDetail(locationDetail1.getId());

        assertEquals(result.get().getCountryId(), locationDetail1.getCountryId());
        assertEquals(result.get().getSubdivisionId(), locationDetail1.getSubdivisionId());
        assertEquals(result.get().getLocationId(), locationDetail1.getLocationId());
        assertEquals(result.get().getStandardName(), locationDetail1.getStandardName());
        assertEquals(result.get().getGeographyActionType(), locationDetail1.getGeographyActionType());
        assertEquals(result.get().getImportStatus(), locationDetail1.getImportStatus());
        assertEquals(result.get().getGeographyType(), locationDetail1.getGeographyType());
    }

    @Test
    public void getLatestGeographyStagingDetail() {
        Optional<GeographyStagingDetail> result = geographyStagingDetailDao.getLatestGeographyStagingDetail(GeographyType.Location,
                                                                                                            locationDetail1.getStandardName());

        assertEquals(result.get().getCountryId(), locationDetail1.getCountryId());
        assertEquals(result.get().getSubdivisionId(), locationDetail1.getSubdivisionId());
        assertEquals(result.get().getLocationId(), locationDetail1.getLocationId());
        assertEquals(result.get().getStandardName(), locationDetail1.getStandardName());
        assertEquals(result.get().getGeographyActionType(), locationDetail1.getGeographyActionType());
        assertEquals(result.get().getImportStatus(), locationDetail1.getImportStatus());
        assertEquals(result.get().getGeographyType(), locationDetail1.getGeographyType());
    }


    @Test
    public void getLatestGeographyStagingDetailByAttribute1() {
        Optional<GeographyStagingDetail> result = geographyStagingDetailDao.getLatestGeographyStagingDetailByAttribute(GeographyType.Location,
                                                                                                            locationDetail1.getIdentifiers().get(0).getType(),
                                                                                                            locationDetail1.getIdentifiers().get(0).getValue());

        assertEquals(result.get().getCountryId(), locationDetail1.getCountryId());
        assertEquals(result.get().getSubdivisionId(), locationDetail1.getSubdivisionId());
        assertEquals(result.get().getLocationId(), locationDetail1.getLocationId());
        assertEquals(result.get().getStandardName(), locationDetail1.getStandardName());
        assertEquals(result.get().getGeographyActionType(), locationDetail1.getGeographyActionType());
        assertEquals(result.get().getImportStatus(), locationDetail1.getImportStatus());
        assertEquals(result.get().getGeographyType(), locationDetail1.getGeographyType());
    }

    @Test
    public void getLatestGeographyStagingDetailByAttribute2() {
        Optional<GeographyStagingDetail> result = geographyStagingDetailDao.getLatestGeographyStagingDetailByAttribute(GeographyType.Location,
                                                                                                                       "AlternateName",
                                                                                                                       locationDetail1.getAlternateNames().get(0));

        assertEquals(result.get().getCountryId(), locationDetail1.getCountryId());
        assertEquals(result.get().getSubdivisionId(), locationDetail1.getSubdivisionId());
        assertEquals(result.get().getLocationId(), locationDetail1.getLocationId());
        assertEquals(result.get().getStandardName(), locationDetail1.getStandardName());
        assertEquals(result.get().getGeographyActionType(), locationDetail1.getGeographyActionType());
        assertEquals(result.get().getImportStatus(), locationDetail1.getImportStatus());
        assertEquals(result.get().getGeographyType(), locationDetail1.getGeographyType());
    }

    @Test
    public void getLatestGeographyStagingDetailByAttribute3() {
        Optional<GeographyStagingDetail> result = geographyStagingDetailDao.getLatestGeographyStagingDetailByAttribute(GeographyType.Location,
                                                                                                                       "FunctionCode",
                                                                                                                       locationDetail1.getFunctionCodes().get(0).name());

        assertEquals(result.get().getCountryId(), locationDetail1.getCountryId());
        assertEquals(result.get().getSubdivisionId(), locationDetail1.getSubdivisionId());
        assertEquals(result.get().getLocationId(), locationDetail1.getLocationId());
        assertEquals(result.get().getStandardName(), locationDetail1.getStandardName());
        assertEquals(result.get().getGeographyActionType(), locationDetail1.getGeographyActionType());
        assertEquals(result.get().getImportStatus(), locationDetail1.getImportStatus());
        assertEquals(result.get().getGeographyType(), locationDetail1.getGeographyType());
    }

    @Test
    public void getLatestGeographyStagingDetailByTypeFileNameImportStatus() {
        GeographyStagingDetails details = geographyStagingDetailDao.getGeographyStagingDetails(GeographyType.Location,
                                                                                              "SampleUpload-2023061790506.xlsx",
                                                                                               GeographyImportStatus.STAGED,
                                                                                               10, 0);

        assertTrue(details.getResults().size() == 1);

        assertEquals(details.getResults().get(0).getCountryId(), locationDetail1.getCountryId());
        assertEquals(details.getResults().get(0).getSubdivisionId(), locationDetail1.getSubdivisionId());
        assertEquals(details.getResults().get(0).getLocationId(), locationDetail1.getLocationId());
        assertEquals(details.getResults().get(0).getStandardName(), locationDetail1.getStandardName());
        assertEquals(details.getResults().get(0).getGeographyActionType(), locationDetail1.getGeographyActionType());
        assertEquals(details.getResults().get(0).getImportStatus(), locationDetail1.getImportStatus());
        assertEquals(details.getResults().get(0).getGeographyType(), locationDetail1.getGeographyType());
    }

    @Test
    public void updateValidationStatus() {
        Optional<GeographyStagingDetail> result = geographyStagingDetailDao.getGeographyStagingDetail(countryDetail2.getId());

        result.get().setImportStatus(GeographyImportStatus.PENDING_APPROVAL);

        geographyStagingDetailDao.updateValidationStatus(result.get());

        assertEquals(result.get().getCountryId(), countryDetail2.getCountryId());
        assertEquals(result.get().getImportStatus(), GeographyImportStatus.PENDING_APPROVAL);
    }
*/
}