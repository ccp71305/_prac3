package com.inttra.mercury.integrationprofileformat.persistence;

import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.base.NetworkParticipantIntegrationTestBase;
import com.inttra.mercury.integrationprofile.model.IntegrationProfile;
import com.inttra.mercury.integrationprofile.persistence.IntegrationProfileDao;
import com.inttra.mercury.integrationprofileformat.model.IntegrationProfileFormat;
import com.inttra.mercury.integrationprofileformat.model.IntegrationProfileFormatAttribute;
import com.inttra.mercury.util.JsonSupport;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import jakarta.ws.rs.ForbiddenException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

@Category(IntegrationTest.class)
public class IntegrationProfileFormatDaoTest extends NetworkParticipantIntegrationTestBase {

        private static IntegrationProfileFormatDao persistenceLayer;
        private static IntegrationProfileFormat expectedIntegrationProfileFormatResult = null;
        private static IntegrationProfile integrationProfile;
        private static IntegrationProfileDao integrationProfileDao;

        @BeforeClass
        public static void before() {
                persistenceLayer = getInstance(IntegrationProfileFormatDao.class);

                integrationProfileDao = getInstance(IntegrationProfileDao.class);
                integrationProfile = IntegrationProfile.builder().networkParticipantId(1)
                                .name("IP Format Test")
                                .integrationProtocolCode("apiSimple")
                                .status("Active")
                                .createdDateUtc(new Date())
                                .createdBy("100")
                                .lastModifiedByDateUtc(new Date())
                                .lastModifiedBy("100")
                                .build();

                integrationProfileDao.addIntegrationProfile(integrationProfile);

                expectedIntegrationProfileFormatResult = IntegrationProfileFormat.builder()
                                .integrationProfileId(integrationProfile.getIntegrationProfileId())
                                .formatId(122)
                                .transformer("APISimple")
                                .integrationProfileFormatAttributes(new ArrayList<>())
                                .active(true)
                                .createdDateUtc(new Date())
                                .createdBy("100")
                                .lastModifiedByDateUtc(new Date())
                                .lastModifiedBy("100").build();

        }

        @AfterClass
        public static void after() {
                List<IntegrationProfileFormat> integrationProfileList = persistenceLayer
                                .getAllIntegrationProfileFormats();
                integrationProfileList.forEach(
                                profile -> persistenceLayer.deleteIntegrationProfileFormat(
                                                profile.getIntegrationProfileFormatId()));
                integrationProfileDao.deleteIntegrationProfile(integrationProfile.getIntegrationProfileId());
        }

        @Test
        public void addIntegrationProfileFormat() throws Exception {
                IntegrationProfileFormatAttribute integrationProfileFormatAttribute = IntegrationProfileFormatAttribute
                                .builder()
                                .code("ediId")
                                .value("TestInsert")
                                .createdDateUtc(new Date())
                                .createdBy("100")
                                .lastModifiedByDateUtc(new Date())
                                .lastModifiedBy("100")
                                .build();
                IntegrationProfileFormat integrationProfileFormatReq = JsonSupport
                                .deepCopy(expectedIntegrationProfileFormatResult);
                integrationProfileFormatReq.getIntegrationProfileFormatAttributes()
                                .add(integrationProfileFormatAttribute);
                IntegrationProfileFormat integrationProfile1 = persistenceLayer
                                .addIntegrationProfileFormat(integrationProfileFormatReq);

                assertEquals(integrationProfileFormatReq.getIntegrationProfileId(),
                                integrationProfile1.getIntegrationProfileId());
                assertEquals(integrationProfileFormatReq.getActive(), integrationProfile1.getActive());
                assertNotNull(integrationProfile1.getIntegrationProfileFormatId());
        }

        @Test
        public void getIntegrationProfileFormatById() throws Exception {
                IntegrationProfileFormatAttribute integrationProfileFormatAttribute = IntegrationProfileFormatAttribute
                                .builder()
                                .code("faIntegrationProfileFormatId")
                                .value("TestInsert")
                                .createdDateUtc(new Date())
                                .createdBy("100")
                                .lastModifiedByDateUtc(new Date())
                                .lastModifiedBy("100")
                                .build();
                IntegrationProfileFormat integrationProfileFormatReq = JsonSupport
                                .deepCopy(expectedIntegrationProfileFormatResult);
                integrationProfileFormatReq.getIntegrationProfileFormatAttributes()
                                .add(integrationProfileFormatAttribute);
                IntegrationProfileFormat integrationProfileFromDB = persistenceLayer
                                .addIntegrationProfileFormat(integrationProfileFormatReq);

                IntegrationProfileFormat integrationProfileFormat1 = persistenceLayer.getIntegrationProfileFormatById(
                                integrationProfileFromDB.getIntegrationProfileFormatId());
                assertEquals(integrationProfileFromDB.getIntegrationProfileId(),
                                integrationProfileFormat1.getIntegrationProfileId());
                assertEquals(integrationProfileFromDB.getActive(), integrationProfileFormat1.getActive());
                assertNotNull(integrationProfileFormat1.getIntegrationProfileId());
        }

        @Test
        public void getIntegrationProfileFormat() throws Exception {
                IntegrationProfileFormatAttribute integrationProfileFormatAttribute = IntegrationProfileFormatAttribute
                                .builder()
                                .code("faRequested")
                                .value("TestInsert")
                                .createdDateUtc(new Date())
                                .createdBy("100")
                                .lastModifiedByDateUtc(new Date())
                                .lastModifiedBy("100")
                                .build();
                IntegrationProfileFormat integrationProfileFormatReq = JsonSupport
                                .deepCopy(expectedIntegrationProfileFormatResult);
                integrationProfileFormatReq.getIntegrationProfileFormatAttributes()
                                .add(integrationProfileFormatAttribute);
                IntegrationProfileFormat integrationProfileFromDB = persistenceLayer
                                .addIntegrationProfileFormat(integrationProfileFormatReq);
                integrationProfileFromDB.setDirectionCode("inbound");

                List<IntegrationProfileFormat> integrationProfileFormat1 = persistenceLayer
                                .getIntegrationProfileFormat(integrationProfileFromDB);
                assertEquals(integrationProfileFromDB.getIntegrationProfileId(),
                                integrationProfileFormat1.get(0).getIntegrationProfileId());
                assertEquals(integrationProfileFromDB.getActive(), integrationProfileFormat1.get(0).getActive());
                assertNotNull(integrationProfileFormat1.get(0).getIntegrationProfileId());
        }

        @Test
        public void updateIntegrationProfileFormat() throws Exception {
                IntegrationProfileFormatAttribute integrationProfileFormatAttribute = IntegrationProfileFormatAttribute
                                .builder()
                                .code("fileArchivePath")
                                .value("TestInsert")
                                .createdDateUtc(new Date())
                                .createdBy("100")
                                .lastModifiedByDateUtc(new Date())
                                .lastModifiedBy("100")
                                .build();
                IntegrationProfileFormat integrationProfileFormatReq = JsonSupport
                                .deepCopy(expectedIntegrationProfileFormatResult);
                integrationProfileFormatReq.getIntegrationProfileFormatAttributes()
                                .add(integrationProfileFormatAttribute);
                IntegrationProfileFormat integrationProfileFromDB = persistenceLayer
                                .addIntegrationProfileFormat(integrationProfileFormatReq);
                integrationProfileFromDB.setTransformer("API Update");

                IntegrationProfileFormat integrationProfile1 = persistenceLayer
                                .updateIntegrationProfileFormat(integrationProfileFromDB);

                assertEquals(integrationProfileFromDB.getIntegrationProfileId(),
                                integrationProfile1.getIntegrationProfileId());
                assertEquals(integrationProfileFromDB.getActive(), integrationProfile1.getActive());
                assertEquals(integrationProfileFromDB.getTransformer(), integrationProfile1.getTransformer());
                assertNotNull(integrationProfile1.getIntegrationProfileFormatId());
                assertEquals(1, integrationProfile1.getIntegrationProfileFormatAttributes().size());
        }

        @Test
        public void getAllIntegrationProfileFormats() throws Exception {
                List<IntegrationProfileFormat> integrationProfileList = persistenceLayer
                                .getAllIntegrationProfileFormats();
                // TODO Improve brittle test, depends on tables being empty prior to test suite.
                // and before deleteIntegrationProfileFormat
                assertEquals(6, integrationProfileList.size());
        }

        @Test
        public void deleteIntegrationProfileFormat() throws Exception {
                int id = expectedIntegrationProfileFormatResult.getIntegrationProfileFormatId();
                persistenceLayer.deleteIntegrationProfileFormat(id);
                assertNull(persistenceLayer.getIntegrationProfileFormatById(id));
        }

        @Test(expected = IllegalArgumentException.class)
        public void addEx() {

                IntegrationProfileFormatAttribute integrationProfileFormatAttribute1 = IntegrationProfileFormatAttribute
                                .builder()
                                .code("fileDeliveryPath")
                                .value("TestInsert")
                                .createdDateUtc(new Date())
                                .createdBy("100")
                                .lastModifiedByDateUtc(new Date())
                                .lastModifiedBy("100")
                                .build();

                IntegrationProfileFormatAttribute integrationProfileFormatAttribute2 = IntegrationProfileFormatAttribute
                                .builder()
                                .code("fileDeliveryPath")
                                .value("TestInsert")
                                .createdDateUtc(new Date())
                                .createdBy("100")
                                .lastModifiedByDateUtc(new Date())
                                .lastModifiedBy("100")
                                .build();
                IntegrationProfileFormat integrationProfileFormatAddRequest = JsonSupport
                                .deepCopy(expectedIntegrationProfileFormatResult);
                // Add duplicate Attribute
                integrationProfileFormatAddRequest.getIntegrationProfileFormatAttributes().addAll(
                                Arrays.asList(integrationProfileFormatAttribute1, integrationProfileFormatAttribute2));
                persistenceLayer.addIntegrationProfileFormat(integrationProfileFormatAddRequest);
        }

        @Test(expected = IllegalArgumentException.class)
        public void updateEx() {
                IntegrationProfileFormatAttribute integrationProfileFormatAttribute = IntegrationProfileFormatAttribute
                                .builder()
                                .code("fileNameSuffix")
                                .value("TestInsert")
                                .createdDateUtc(new Date())
                                .createdBy("100")
                                .lastModifiedByDateUtc(new Date())
                                .lastModifiedBy("100")
                                .build();
                IntegrationProfileFormat integrationProfileFormatAddRequest = JsonSupport
                                .deepCopy(expectedIntegrationProfileFormatResult);
                integrationProfileFormatAddRequest.getIntegrationProfileFormatAttributes()
                                .add(integrationProfileFormatAttribute);
                IntegrationProfileFormat integrationProfileFormatFromDB = persistenceLayer
                                .addIntegrationProfileFormat(integrationProfileFormatAddRequest);

                // Add duplicate Attribute
                integrationProfileFormatFromDB.getIntegrationProfileFormatAttributes()
                                .add(IntegrationProfileFormatAttribute.builder()
                                                .code("fileNameSuffix")
                                                .value("TestInsert")
                                                .createdDateUtc(new Date())
                                                .createdBy("100")
                                                .lastModifiedByDateUtc(new Date())
                                                .lastModifiedBy("100")
                                                .build());

                persistenceLayer.updateIntegrationProfileFormat(integrationProfileFormatFromDB);

        }

        @Test(expected = ForbiddenException.class)
        public void updateCodeEx() {
                IntegrationProfileFormatAttribute integrationProfileFormatAttribute = IntegrationProfileFormatAttribute
                                .builder()
                                .code("groupSenderEDIId")
                                .value("TestInsert")
                                .createdDateUtc(new Date())
                                .createdBy("100")
                                .lastModifiedByDateUtc(new Date())
                                .lastModifiedBy("100")
                                .build();
                IntegrationProfileFormat integrationProfileFormatAddRequest = JsonSupport
                                .deepCopy(expectedIntegrationProfileFormatResult);
                integrationProfileFormatAddRequest.getIntegrationProfileFormatAttributes()
                                .add(integrationProfileFormatAttribute);
                IntegrationProfileFormat integrationProfileFormatFromDB = persistenceLayer
                                .addIntegrationProfileFormat(integrationProfileFormatAddRequest);

                // Add duplicate Attribute
                integrationProfileFormatFromDB.getIntegrationProfileFormatAttributes()
                                .forEach(att -> att.setCode("receiverEDIId"));
                persistenceLayer.updateIntegrationProfileFormat(integrationProfileFormatFromDB);
        }
}
