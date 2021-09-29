package com.inttra.mercury.integrationprofileformat.persistence;

import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.integrationprofile.model.IntegrationProfile;
import com.inttra.mercury.integrationprofile.persistence.IntegrationProfileDao;
import com.inttra.mercury.integrationprofile.persistence.mapper.aurora.IntegrationProfileMapper;
import com.inttra.mercury.integrationprofileformat.model.IntegrationProfileFormat;
import com.inttra.mercury.integrationprofileformat.model.IntegrationProfileFormatAttribute;
import com.inttra.mercury.integrationprofileformat.persistence.mapper.aurora.IntegrationProfileFormatMapper;
import com.inttra.mercury.integrationprofileformat.persistence.mapper.aurora.IntegrationProfileFormatReadOnlyMapper;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

@Category(IntegrationTest.class)
public class IntegrationProfileFormatDaoTest {

    private static IntegrationProfileFormatDao persistenceLayer;
    private static IntegrationProfileFormat expectedIntegrationProfileFormatResult = null;
    private static IntegrationProfileFormat expectedUpdateIntegrationProfileFormatResult = null;
    private static List<IntegrationProfileFormat> expectedIntegrationProfileFormatList = null;

    private static IntegrationProfile integrationProfile;
    private static IntegrationProfileDao integrationProfileDao;

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Arrays.asList(IntegrationProfileFormatMapper.class,
                    IntegrationProfileFormatReadOnlyMapper.class,
                    IntegrationProfileMapper.class),
            Collections.emptyList(),
            ServiceName.INTEGRATION_PROFILE
    );

    @BeforeClass
    public static void before() {
        persistenceLayer = databaseRule.getInstance(IntegrationProfileFormatDao.class);

        integrationProfileDao = databaseRule.getInstance(IntegrationProfileDao.class);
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

        IntegrationProfileFormatAttribute integrationProfileFormatAttribute = IntegrationProfileFormatAttribute.builder()
                .code("ediId")
                .value("TestInsert")
                .createdDateUtc(new Date())
                .createdBy("100")
                .lastModifiedByDateUtc(new Date())
                .lastModifiedBy("100")
                .build();

        List<IntegrationProfileFormatAttribute> integrationProfileFormatAttributes = new ArrayList<>();
        integrationProfileFormatAttributes.add(integrationProfileFormatAttribute);

        expectedIntegrationProfileFormatResult = IntegrationProfileFormat.builder().integrationProfileFormatId(1)
                .integrationProfileId(integrationProfile.getIntegrationProfileId())
                .formatId(122)
                .transformer("APISimple")
                .active(true)
                .integrationProfileFormatAttributes(integrationProfileFormatAttributes)
                .createdDateUtc(new Date())
                .createdBy("100")
                .lastModifiedByDateUtc(new Date())
                .lastModifiedBy("100").build();

        IntegrationProfileFormatAttribute integrationProfileFormatAttribute1 = IntegrationProfileFormatAttribute.builder()
                .code("ediId")
                .value("TestInsert")
                .createdDateUtc(new Date())
                .createdBy("100")
                .lastModifiedByDateUtc(new Date())
                .lastModifiedBy("100")
                .build();

        IntegrationProfileFormatAttribute integrationProfileFormatAttribute2 = IntegrationProfileFormatAttribute.builder()
                .integrationProfileFormatAttributeId(7)
                .code("ediId")
                .value("TestInsertUpdate")
                .createdDateUtc(new Date())
                .createdBy("100")
                .lastModifiedByDateUtc(new Date())
                .lastModifiedBy("100")
                .build();

        List<IntegrationProfileFormatAttribute> integrationProfileFormatAttributes1 = new ArrayList<>();
        integrationProfileFormatAttributes1.add(integrationProfileFormatAttribute1);
        integrationProfileFormatAttributes1.add(integrationProfileFormatAttribute2);

        expectedUpdateIntegrationProfileFormatResult = IntegrationProfileFormat.builder()
                .integrationProfileFormatId(2)
                .integrationProfileId(integrationProfile.getIntegrationProfileId())
                .formatId(124)
                .transformer("APISimpleUpdate")
                .active(true)
                .integrationProfileFormatAttributes(integrationProfileFormatAttributes1)
                .createdDateUtc(new Date())
                .createdBy("100")
                .lastModifiedByDateUtc(new Date())
                .lastModifiedBy("100")
                .build();

        expectedIntegrationProfileFormatList = new ArrayList<>();
        expectedIntegrationProfileFormatList.add(expectedIntegrationProfileFormatResult);
        expectedIntegrationProfileFormatList.add(expectedUpdateIntegrationProfileFormatResult);
    }

    @AfterClass
    public static void after() {
        expectedIntegrationProfileFormatList.forEach(
                profile -> persistenceLayer.deleteIntegrationProfileFormat(profile.getIntegrationProfileFormatId()));
        integrationProfileDao.deleteIntegrationProfile(integrationProfile.getIntegrationProfileId());
    }

    @Test
    public void addIntegrationProfileFormat() throws Exception {
        IntegrationProfileFormat integrationProfile1 = persistenceLayer.addIntegrationProfileFormat(expectedIntegrationProfileFormatResult);

        assertEquals(expectedIntegrationProfileFormatResult.getIntegrationProfileId(), integrationProfile1.getIntegrationProfileId());
        assertEquals(expectedIntegrationProfileFormatResult.getActive(), integrationProfile1.getActive());
        assertNotNull(integrationProfile1.getIntegrationProfileFormatId());
    }

    @Test
    public void getIntegrationProfileFormatById() throws Exception {
        IntegrationProfileFormat integrationProfileFormat1 = persistenceLayer.getIntegrationProfileFormatById(expectedIntegrationProfileFormatResult.getIntegrationProfileFormatId());
        assertEquals(expectedIntegrationProfileFormatResult.getIntegrationProfileId(), integrationProfileFormat1.getIntegrationProfileId());
        assertEquals(expectedIntegrationProfileFormatResult.getActive(), integrationProfileFormat1.getActive());
        assertNotNull(integrationProfileFormat1.getIntegrationProfileId());
    }

    @Test
    public void getIntegrationProfileFormat() throws Exception {
        IntegrationProfileFormat integrationProfile1 = persistenceLayer.addIntegrationProfileFormat(expectedIntegrationProfileFormatResult);

        integrationProfile1.setDirectionCode("inbound");

        List<IntegrationProfileFormat> integrationProfileFormat1 = persistenceLayer.getIntegrationProfileFormat(integrationProfile1);
        assertEquals(expectedIntegrationProfileFormatResult.getIntegrationProfileId(), integrationProfileFormat1.get(0).getIntegrationProfileId());
        assertEquals(expectedIntegrationProfileFormatResult.getActive(), integrationProfileFormat1.get(0).getActive());
        assertNotNull(integrationProfileFormat1.get(0).getIntegrationProfileId());
    }

    @Test
    public void updateIntegrationProfileFormat() throws Exception {
        expectedUpdateIntegrationProfileFormatResult = persistenceLayer.addIntegrationProfileFormat(expectedUpdateIntegrationProfileFormatResult);
        expectedUpdateIntegrationProfileFormatResult.setTransformer("API Update");

        IntegrationProfileFormat integrationProfile1 = persistenceLayer.updateIntegrationProfileFormat(expectedUpdateIntegrationProfileFormatResult);

        assertEquals(expectedUpdateIntegrationProfileFormatResult.getIntegrationProfileId(), integrationProfile1.getIntegrationProfileId());
        assertEquals(expectedUpdateIntegrationProfileFormatResult.getActive(), integrationProfile1.getActive());
        assertEquals(expectedUpdateIntegrationProfileFormatResult.getTransformer(), integrationProfile1.getTransformer());
        assertNotNull(integrationProfile1.getIntegrationProfileFormatId());
        assertEquals(integrationProfile1.getIntegrationProfileFormatAttributes().size(), 2);
    }

    @Test
    public void getAllIntegrationProfileFormats() throws Exception {
        List<IntegrationProfileFormat> integrationProfileList = persistenceLayer.getAllIntegrationProfileFormats();
        //TODO Improve brittle test, depends on tables being empty prior to test suite. and before deleteIntegrationProfileFormat
        assertEquals(4, integrationProfileList.size());
    }

    @Test
    public void deleteIntegrationProfileFormat() throws Exception {
        int id = expectedIntegrationProfileFormatResult.getIntegrationProfileFormatId();
        persistenceLayer.deleteIntegrationProfileFormat(id);
        assertNull(persistenceLayer.getIntegrationProfileFormatById(id));
    }
}
