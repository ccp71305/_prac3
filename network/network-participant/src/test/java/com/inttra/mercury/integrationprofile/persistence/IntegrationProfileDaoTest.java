package com.inttra.mercury.integrationprofile.persistence;

import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.integrationprofile.model.IntegrationProfile;
import com.inttra.mercury.integrationprofile.model.IntegrationProfileAttribute;
import com.inttra.mercury.integrationprofile.persistence.mapper.aurora.IntegrationProfileMapper;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.*;

@Category(IntegrationTest.class)
public class IntegrationProfileDaoTest {

    private static IntegrationProfileDao persistenceLayer;

    private static IntegrationProfile expectedIntegrationProfileResult = null;
    private static IntegrationProfile expectedUpdateIntegrationProfileResult = null;
    private static List<IntegrationProfile> expectedIntegrationProfileList = null;

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Collections.singleton(IntegrationProfileMapper.class),
            Collections.emptyList(),
            new String[] {ServiceName.NETWORK_PARTICIPANT, ServiceName.INTEGRATION_PROFILE}
    );

    @BeforeClass
    public static void before() {
        persistenceLayer = databaseRule.getInstance(IntegrationProfileDao.class);

        IntegrationProfileAttribute integrationProfileAttribute1 = IntegrationProfileAttribute.builder().code("ediId").value("TestInsert")
              .createdDateUtc(new Date()).createdBy("100").lastModifiedByDateUtc(new Date()).lastModifiedBy("100").build();

        List<IntegrationProfileAttribute> integrationProfileAttributes = new ArrayList<>();
        integrationProfileAttributes.add(integrationProfileAttribute1);

        expectedIntegrationProfileResult = IntegrationProfile.builder().networkParticipantId(1)
              .name("APISimple Test Update").integrationProtocolCode("APISimple").integrationProfileAttributes(integrationProfileAttributes).status("Active")
              .createdDateUtc(new Date()).createdBy("100").lastModifiedByDateUtc(new Date()).lastModifiedBy("100").build();

        IntegrationProfileAttribute integrationProfileAttribute2 = IntegrationProfileAttribute.builder().code("ediId").value("TestInsert")
              .createdDateUtc(new Date()).createdBy("100").lastModifiedByDateUtc(new Date()).lastModifiedBy("100").build();

        IntegrationProfileAttribute integrationProfileAttribute3 = IntegrationProfileAttribute.builder().code("ediId").value("TestInsert")
              .createdDateUtc(new Date()).createdBy("100").lastModifiedByDateUtc(new Date()).lastModifiedBy("100").build();

        List<IntegrationProfileAttribute> integrationProfileAttributes1 = new ArrayList<>();
        integrationProfileAttributes1.add(integrationProfileAttribute2);
        integrationProfileAttributes1.add(integrationProfileAttribute3);

        expectedUpdateIntegrationProfileResult = IntegrationProfile.builder().networkParticipantId(1)
              .name("APISimple Test Insert").integrationProtocolCode("APISimple").integrationProfileAttributes(integrationProfileAttributes1).status("Active")
              .createdDateUtc(new Date()).createdBy("100").lastModifiedByDateUtc(new Date()).lastModifiedBy("100").build();

        expectedIntegrationProfileList = new ArrayList<>();
        expectedIntegrationProfileList.add(expectedIntegrationProfileResult);
        expectedIntegrationProfileList.add(expectedUpdateIntegrationProfileResult);
    }

    @AfterClass
    public static void after() {
        expectedIntegrationProfileList.forEach(profile -> persistenceLayer.deleteIntegrationProfile(profile.getIntegrationProfileId()));
    }

    @Test
    public void addIntegrationProfile() throws Exception {
        IntegrationProfile integrationProfile1 = persistenceLayer.addIntegrationProfile(expectedIntegrationProfileResult);

        assertEquals(expectedIntegrationProfileResult.getNetworkParticipantId(), integrationProfile1.getNetworkParticipantId());
        assertEquals(expectedIntegrationProfileResult.getStatus(), integrationProfile1.getStatus());
        assertNotNull(integrationProfile1.getIntegrationProfileId());
    }

    @Test
    public void getIntegrationProfileById() throws Exception {
        IntegrationProfile integrationProfile1 = persistenceLayer.getIntegrationProfileById(expectedIntegrationProfileResult.getIntegrationProfileId());
        assertEquals(expectedIntegrationProfileResult.getNetworkParticipantId(), integrationProfile1.getNetworkParticipantId());
        assertEquals(expectedIntegrationProfileResult.getStatus(), integrationProfile1.getStatus());
        assertNotNull(integrationProfile1.getIntegrationProfileId());
    }

    @Test
    public void getAllIntegrationProfiles() throws Exception {
        List<IntegrationProfile> integrationProfileList = persistenceLayer.getAllIntegrationProfiles();
        assertEquals(2, integrationProfileList.size());
    }

    @Test
    public void updateIntegrationProfile() throws Exception {
        expectedUpdateIntegrationProfileResult = persistenceLayer.addIntegrationProfile(expectedUpdateIntegrationProfileResult);

        expectedUpdateIntegrationProfileResult.setName("API Simple Test Update");
        IntegrationProfile integrationProfile1 = persistenceLayer.updateIntegrationProfile(expectedUpdateIntegrationProfileResult);

        assertEquals(expectedUpdateIntegrationProfileResult.getNetworkParticipantId(), integrationProfile1.getNetworkParticipantId());
        assertEquals(expectedUpdateIntegrationProfileResult.getStatus(), integrationProfile1.getStatus());
        assertEquals(expectedUpdateIntegrationProfileResult.getIntegrationProtocolCode(), integrationProfile1.getIntegrationProtocolCode());
        assertEquals(expectedUpdateIntegrationProfileResult.getName(), integrationProfile1.getName());
        assertNotNull(integrationProfile1.getIntegrationProfileId());
        assertEquals(integrationProfile1.getIntegrationProfileAttributes().size(), 2);
    }

    @Test
    public void deleteIntegrationProfile() throws Exception {
        expectedIntegrationProfileList.forEach(
                x -> persistenceLayer.deleteIntegrationProfile(x.getIntegrationProfileId()));

        expectedIntegrationProfileList.forEach(
                x -> {
                    IntegrationProfile profile = persistenceLayer.getIntegrationProfileById(x.getIntegrationProfileId());
                    assertNull(profile);
                });
    }

    @Test
    public void searchIntegrationProfileByNameOrEdiId() throws Exception {
        String nameOrEdiId = "test";
        List<IntegrationProfile> integrationProfiles = persistenceLayer.searchByNameOrEdiId(nameOrEdiId);
        assertEquals(2, integrationProfiles.size(), 2);
    }

    @Test
    public void searchIntegrationProfileByNameOrEdiIdWithSpace() throws Exception {
        String nameOrEdiId = " test ";
        List<IntegrationProfile> integrationProfiles = persistenceLayer.searchByNameOrEdiId(nameOrEdiId);
        assertEquals(2, integrationProfiles.size(), 2);
    }
}
