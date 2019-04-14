package com.inttra.mercury.integrationprofileformat.resources;

import com.inttra.mercury.integrationprofile.persistence.IntegrationProfileDao;
import com.inttra.mercury.integrationprofileformat.model.IntegrationProfileFormat;
import com.inttra.mercury.integrationprofileformat.model.IntegrationProfileFormatAttribute;
import com.inttra.mercury.integrationprofileformat.model.IntegrationProfileFormats;
import com.inttra.mercury.integrationprofileformat.persistence.IntegrationProfileFormatDao;
import com.inttra.mercury.message.persistence.FormatDao;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Test for Network Participant Resource
 */
public class IntegrationProfileFormatResourceTest {

    @Mock
    private static IntegrationProfileFormatDao integrationProfileFormatDao = mock(IntegrationProfileFormatDao.class);
    private static IntegrationProfileFormatResource resource;

    private static IntegrationProfileFormat expectedIntegrationProfileFormatResult = null;
    private static IntegrationProfileFormat expectedUpdateIntegrationProfileFormatResult = null;
    private static List<IntegrationProfileFormat> expectedIntegrationProfileFormatList = null;
    private static final NetworkParticipantService networkParticipantService = mock(NetworkParticipantService.class);
    private static final FormatDao formatDao = mock(FormatDao.class);
    private static final IntegrationProfileDao integrationProfileDao = mock(IntegrationProfileDao.class);


    @Before
    public void setUp() throws Exception {
        resource = new IntegrationProfileFormatResource(integrationProfileFormatDao);

        IntegrationProfileFormatAttribute integrationProfileFormatAttribute = IntegrationProfileFormatAttribute.builder()
              .code("FTP_ID").value("TestInsert").createdDateUtc(new Date()).createdBy("100").lastModifiedByDateUtc(new Date()).lastModifiedBy("100").build();

        List<IntegrationProfileFormatAttribute> integrationProfileFormatAttributes = new ArrayList<>();
        integrationProfileFormatAttributes.add(integrationProfileFormatAttribute);

        expectedIntegrationProfileFormatResult = IntegrationProfileFormat.builder().integrationProfileFormatId(4)
              .integrationProfileId(6).formatId(2).transformer("APISimple").active(true).integrationProfileFormatAttributes(integrationProfileFormatAttributes)
              .createdDateUtc(new Date()).createdBy("100").lastModifiedByDateUtc(new Date()).lastModifiedBy("100").build();

        IntegrationProfileFormatAttribute integrationProfileFormatAttribute1 = IntegrationProfileFormatAttribute.builder()
              .code("FTP_ID").value("TestInsert").createdDateUtc(new Date()).createdBy("100").lastModifiedByDateUtc(new Date()).lastModifiedBy("100").build();

        IntegrationProfileFormatAttribute integrationProfileFormatAttribute2 = IntegrationProfileFormatAttribute.builder().integrationProfileFormatAttributeId(7)
              .code("FTP_ID").value("TestInsertUpdate").createdDateUtc(new Date()).createdBy("100").lastModifiedByDateUtc(new Date()).lastModifiedBy("100").build();

        List<IntegrationProfileFormatAttribute> integrationProfileFormatAttributes1 = new ArrayList<>();
        integrationProfileFormatAttributes1.add(integrationProfileFormatAttribute1);
        integrationProfileFormatAttributes1.add(integrationProfileFormatAttribute2);

        expectedUpdateIntegrationProfileFormatResult = IntegrationProfileFormat.builder().integrationProfileFormatId(10)
              .integrationProfileId(6).formatId(2).transformer("APISimpleUpdate").active(true).integrationProfileFormatAttributes(integrationProfileFormatAttributes1)
              .createdDateUtc(new Date()).createdBy("100").lastModifiedByDateUtc(new Date()).lastModifiedBy("100").build();

        expectedIntegrationProfileFormatList = new ArrayList<>();
        expectedIntegrationProfileFormatList.add(expectedIntegrationProfileFormatResult);
        expectedIntegrationProfileFormatList.add(expectedUpdateIntegrationProfileFormatResult);

    }

    @Test
    public void getIntegrationProfileFormatById() throws Exception {
        when(integrationProfileFormatDao.getIntegrationProfileFormatById(4)).thenReturn(expectedIntegrationProfileFormatResult);
        IntegrationProfileFormat integrationProfileFormat = resource.getIntegrationProfileFormatById(4);
        assertEquals(expectedIntegrationProfileFormatResult.getIntegrationProfileFormatId(), integrationProfileFormat.getIntegrationProfileFormatId());
    }

    @Test
    public void getIntegrationAllProfileFormat() throws Exception {
        when(integrationProfileFormatDao.getAllIntegrationProfileFormats()).thenReturn(expectedIntegrationProfileFormatList);
        IntegrationProfileFormats integrationProfileFormats = resource.getIntegrationProfileFormat(0, 0, null, null, null, null, null, null);
        assertTrue(2 == integrationProfileFormats.getIntegrationProfileFormats().size());
    }

    @Test
    public void getIntegrationProfileFormat() throws Exception {
        IntegrationProfileFormat ipfQuery = IntegrationProfileFormat.builder()
              .integrationProfileId(6).formatId(2).format("format").envelopeVersion("V2.1").directionCode("inbound").transformer("APISimple").active(Boolean.TRUE).build();

        when(integrationProfileFormatDao.getIntegrationProfileFormat(ipfQuery)).thenReturn(expectedIntegrationProfileFormatList);
        IntegrationProfileFormats integrationProfileFormats = resource.getIntegrationProfileFormat(ipfQuery.getIntegrationProfileId(),
              ipfQuery.getFormatId(), ipfQuery.getFormat(),
              ipfQuery.getEnvelopeVersion(), ipfQuery.getDirectionCode(), ipfQuery.getTransformer(), ipfQuery.getActive().toString(), null);
        assertTrue(2 == integrationProfileFormats.getIntegrationProfileFormats().size());
    }

    @Test
    public void addIntegrationProfileFormat() throws Exception {
        when(integrationProfileFormatDao.addIntegrationProfileFormat(expectedIntegrationProfileFormatResult)).thenReturn(expectedIntegrationProfileFormatResult);
        IntegrationProfileFormat integrationProfileFormat = resource.addIntegrationProfileFormat(expectedIntegrationProfileFormatResult);
        assertEquals(expectedIntegrationProfileFormatResult.getIntegrationProfileFormatId(), integrationProfileFormat.getIntegrationProfileFormatId());
    }

    @Test
    public void updateIntegrationProfileFormat() throws Exception {
        when(integrationProfileFormatDao.updateIntegrationProfileFormat(expectedUpdateIntegrationProfileFormatResult)).thenReturn(expectedUpdateIntegrationProfileFormatResult);
        IntegrationProfileFormat integrationProfileFormat = resource.updateIntegrationProfileFormat(expectedUpdateIntegrationProfileFormatResult, expectedUpdateIntegrationProfileFormatResult.getIntegrationProfileFormatId());
        assertTrue(2 == integrationProfileFormat.getIntegrationProfileFormatAttributes().size());
    }

    @Test
    public void searchIntegrationProfileFormat() throws Exception {
        //TODO: Implement Test
    }

    @Test
    public void deleteIntegrationProfileFormat() throws Exception {
        resource.deleteIntegrationProfileFormat(10);
    }
}