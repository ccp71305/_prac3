package com.inttra.mercury.manage.geography.services;

import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.geography.base.GeographyIntegrationTestBase;
import com.inttra.mercury.geography.model.Country;
import com.inttra.mercury.geography.model.CountryIdentifierType;
import com.inttra.mercury.geography.model.GeographyIdentifier;
import com.inttra.mercury.geography.model.Location;
import com.inttra.mercury.geography.model.LocationIdentifierType;
import com.inttra.mercury.geography.model.Subdivision;
import com.inttra.mercury.geography.model.SubdivisionIdentifierType;
import com.inttra.mercury.geography.persistence.CountryDao;
import com.inttra.mercury.geography.persistence.CustomLocationDao;
import com.inttra.mercury.geography.persistence.LocationDao;
import com.inttra.mercury.geography.persistence.PartnerCustomLocationDao;
import com.inttra.mercury.geography.persistence.SubdivisionDao;
import com.inttra.mercury.geography.persistence.mapper.aurora.CountryMapper;
import com.inttra.mercury.geography.persistence.mapper.aurora.CountryMapperReadOnly;
import com.inttra.mercury.geography.persistence.mapper.aurora.CustomLocationMapper;
import com.inttra.mercury.geography.persistence.mapper.aurora.CustomLocationMapperReadOnly;
import com.inttra.mercury.geography.persistence.mapper.aurora.LocationMapper;
import com.inttra.mercury.geography.persistence.mapper.aurora.PartnerCustomLocationMapper;
import com.inttra.mercury.geography.persistence.mapper.aurora.PartnerCustomLocationMapperReadOnly;
import com.inttra.mercury.geography.persistence.mapper.aurora.SubdivisionMapper;
import com.inttra.mercury.manage.geography.model.Constants;
import com.inttra.mercury.manage.geography.model.GeographyFileDetails;
import com.inttra.mercury.manage.geography.model.GeographyFileStatus;
import com.inttra.mercury.manage.geography.model.GeographyImportStatus;
import com.inttra.mercury.manage.geography.model.SubdivisionDetail;
import com.inttra.mercury.manage.geography.persistence.GeographyFileDetailsDao;
import com.inttra.mercury.manage.geography.persistence.GeographyManagementDao;
import com.inttra.mercury.manage.geography.persistence.GeographyStagingDetailDao;
import com.inttra.mercury.manage.geography.persistence.mapper.GeographyFileDetailsMapper;
import com.inttra.mercury.manage.geography.persistence.mapper.GeographyManagementMapper;
import com.inttra.mercury.manage.geography.persistence.mapper.GeographyStagingMapper;
import com.inttra.mercury.util.ResourceHelper;
import org.apache.commons.io.FileUtils;
import org.apache.poi.util.TempFile;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.io.File;
import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Category(IntegrationTest.class)
public class GeographyFileProcessServiceTest extends GeographyIntegrationTestBase {

        private GeographyStagingDetailDao geographyStagingDetailDao;
        private GeographyFileDetailsDao geographyFileDetailsDao;
        private ImportValidator validatorService;
        private GeographyMasterService importerService;

        private CountryValidator countryValidator;
        private SubdivisionValidator subdivisionValidator;
        private LocationValidator locationValidator;
        private CountryDao countryDao;
        private SubdivisionDao subdivisionDao;
        private LocationDao locationDao;
        private GeographyManagementDao managementDao;
        private CustomLocationDao customLocationDao;
        private PartnerCustomLocationDao partnerCustomLocationDao;

        private GeographyFileProcessService fileProcessService;

        @Before
        public void setUp() throws Exception {

                geographyFileDetailsDao = getInstance(GeographyFileDetailsDao.class);
                geographyStagingDetailDao = getInstance(GeographyStagingDetailDao.class);

                countryDao = getInstance(CountryDao.class);
                subdivisionDao = getInstance(SubdivisionDao.class);
                locationDao = getInstance(LocationDao.class);
                managementDao = getInstance(GeographyManagementDao.class);
                customLocationDao = getInstance(CustomLocationDao.class);
                partnerCustomLocationDao = getInstance(PartnerCustomLocationDao.class);

                countryValidator = new CountryValidator(countryDao, geographyStagingDetailDao);
                subdivisionValidator = new SubdivisionValidator(subdivisionDao, geographyStagingDetailDao);
                locationValidator = new LocationValidator(locationDao, geographyStagingDetailDao);

                validatorService = new ImportValidator(countryValidator, subdivisionValidator, locationValidator);
                importerService = new GeographyMasterService(countryDao, subdivisionDao, locationDao, managementDao,
                                customLocationDao, partnerCustomLocationDao);

                fileProcessService = new GeographyFileProcessService(geographyFileDetailsDao, geographyStagingDetailDao,
                                validatorService, importerService);
        }

        /*
         * Test GeographyData file upload with ImportGeographyFile file which test ADD,
         * UPDATE, DELETE of Country, Sub-Division, Location
         * Total 9 GeographyStagingDetail record will be created.
         */
        @Test
        public void testProcessFileImports_add_new() throws IOException {

                // validate if the country exists
                Country countrySearchRequest = Country.builder()
                                .identifiers(Collections
                                                .singletonList(GeographyIdentifier.<CountryIdentifierType>builder()
                                                                .type(CountryIdentifierType.ISOAlpha2)
                                                                .value("AB").build()))
                                .build();
                Country country = countryDao.getCountry(countrySearchRequest)
                                .stream().findFirst().orElse(null);
                Assert.assertNull(country);

                // validate if the Sub-division exists
                Subdivision subdivisionSearchRequest = Subdivision.builder()
                                .identifiers(Collections
                                                .singletonList(GeographyIdentifier.<SubdivisionIdentifierType>builder()
                                                                .type(SubdivisionIdentifierType.ISO3166_2)
                                                                .value("GUJN").build()))
                                .build();
                Subdivision subdivisionImported = subdivisionDao.getSubdivision(subdivisionSearchRequest).stream()
                                .findFirst().orElse(null);
                Assert.assertNull(subdivisionImported);

                // validate if the location exists
                Location locationSearchRequest = Location.builder()
                                .identifiers(Collections
                                                .singletonList(GeographyIdentifier.<LocationIdentifierType>builder()
                                                                .type(LocationIdentifierType.UNLOCODE)
                                                                .value("RAJA")
                                                                .build()))
                                .build();
                ;
                Location locationImported = locationDao.getLocation(locationSearchRequest).stream().findFirst()
                                .orElse(null);
                Assert.assertNull(locationImported);

                // process file.
                processFile("importfiles/importgeographyfile_add_new.xlsx");

                // re-validate if the country exists
                country = countryDao.getCountry(countrySearchRequest).stream().findFirst().orElse(null);
                Assert.assertNotNull(country);

                // re-validate if the Sub-division exists
                subdivisionImported = subdivisionDao.getSubdivision(subdivisionSearchRequest).stream().findFirst()
                                .orElse(null);
                Assert.assertNotNull(subdivisionImported);

                // re-validate if the location exists
                locationImported = locationDao.getLocation(locationSearchRequest).stream().findFirst().orElse(null);
                Assert.assertNotNull(locationImported);
        }

        @Test
        public void testProcessFileImports_update() throws IOException {

                // proces file.
                processFile("importfiles/importgeographyfile_update.xlsx");

                // Validate the country name - Updated
                Country updatedCountry = countryDao.getCountryById(1844);
                Assert.assertNotNull(updatedCountry);
                Assert.assertEquals("ANDORRA1", updatedCountry.getStandardName());

                // Validate the Sub-Division name -- Updated
                Subdivision updateSubDivision = subdivisionDao.getSubdivisionById(179);
                Assert.assertNotNull(updateSubDivision);
                Assert.assertEquals("Canillo1", updateSubDivision.getStandardName());
        }

        @Test
        public void testProcessFileImports_delete() throws IOException {

                // proces file.
                processFile("importfiles/importgeographyfile_delete.xlsx");

                // Validate the country - Deleted
                Country deletedCountry = countryDao.getCountryById(1846);
                Assert.assertNull(deletedCountry);

                // Validate the Sub-Division -- Deleted
                Subdivision updateSubDivision = subdivisionDao.getSubdivisionById(1);
                Assert.assertNull(updateSubDivision);

                // Validate the Location -- Deleted
                Location deletedLocation = locationDao.getLocationById(206162);
                Assert.assertNull(deletedLocation);
        }

        private Integer processFile(String resourcePath) throws IOException {

                File tempFile = TempFile.createTempFile(UUID.randomUUID().toString(), ".xlsx");
                FileUtils.copyInputStreamToFile(ResourceHelper.getResource(resourcePath), tempFile);
                GeographyFileDetails fileDetails = GeographyFileDetails.builder()
                                .fileName("Sample.xlsx")
                                .fileDisplayName("importFiles/2023/Sample-01029.xlsx")
                                .fileS3Path("importFiles/2023/Sample-0129.xlsx")
                                .status(GeographyFileStatus.SUBMITTED)
                                .importUser("admin")
                                .build();
                geographyFileDetailsDao.insertGeographyFileDetails(fileDetails);
                fileProcessService.processFileImports("admin", fileDetails.getFileId(), tempFile);

                return fileDetails.getFileId();
        }
}
