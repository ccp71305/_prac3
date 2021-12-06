package com.inttra.mercury.integrationprofileformat.resources;

import com.inttra.mercury.integrationprofile.model.IntegrationProfile;
import com.inttra.mercury.integrationprofile.model.IntegrationProfileAttribute;
import com.inttra.mercury.integrationprofile.persistence.IntegrationProfileDao;
import com.inttra.mercury.integrationprofileformat.model.IntegrationProfileFormat;
import com.inttra.mercury.integrationprofileformat.model.IntegrationProfileFormatAttribute;
import com.inttra.mercury.integrationprofileformat.model.SubscriptionIPF;
import com.inttra.mercury.integrationprofileformat.persistence.IntegrationProfileFormatDao;
import com.inttra.mercury.integrationprofileformat.persistence.IntegrationProfileFormatInttraDao;
import com.inttra.mercury.integrationprofileformat.service.SubscriptionIPFInttraService;
import com.inttra.mercury.integrationprofileformat.service.SubscriptionIPFService;
import com.inttra.mercury.message.model.Format;
import com.inttra.mercury.message.persistence.FormatDao;
import com.inttra.mercury.networkparticipant.model.ModuleType;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import org.junit.Assert;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class SubscriptionIPFResourceTest {

    private static NetworkParticipantService networkParticipantService = mock(NetworkParticipantService.class);
    private static IntegrationProfileFormatDao integrationProfileFormatDao = mock(IntegrationProfileFormatDao.class);
    private static IntegrationProfileDao integrationProfileDao = mock(IntegrationProfileDao.class);
    private static FormatDao formatDao = mock(FormatDao.class);
    private static SubscriptionIPFInttraService subscriptionIPFInttraService = mock(SubscriptionIPFInttraService.class);
    private static SubscriptionIPFResource subscriptionIPFResource;
    private final SubscriptionIPFService subscriptionIPFService = mock(SubscriptionIPFService.class);
    private final IntegrationProfileFormatInttraDao integrationProfileFormatInttraDao = mock(IntegrationProfileFormatInttraDao.class);

    @Test
    public void getIntegrationProfileFormatsForInttraCompanyId() {

        int inttraCompanyId = 666666;
        int networkParticipantId = 123;
        int formatId = 2;
        String contextCodes = "requestBooking,confirmBooking";
        List<SubscriptionIPF> subscriptionIPFList = new ArrayList();
        subscriptionIPFList.add(SubscriptionIPF.builder().networkParticipantId(networkParticipantId).ediId("CU2000").envelope("EDIFACT").mftId("CU2000").formatDescription("IFTMBC_D99B_IN").build());

        List<IntegrationProfileAttribute> integrationProfileAttributeList = new ArrayList();
        integrationProfileAttributeList.add(IntegrationProfileAttribute.builder().code("ediId").value("CU2000").build());
        integrationProfileAttributeList.add(IntegrationProfileAttribute.builder().code("mftId").value("CU2000").build());
        IntegrationProfile integrationProfileExpected = IntegrationProfile.builder().networkParticipantId(networkParticipantId)
                .integrationProfileId(111).integrationProfileAttributes(integrationProfileAttributeList).build();
        Format format = Format.builder().id(formatId).format("IFTMBC").contextCode("requestBooking").description("IFTMBC_D99B_IN").build();

        IntegrationProfileFormatAttribute integrationProfileFormatAttribute = IntegrationProfileFormatAttribute.builder()
                .code("FTP_ID").value("TestInsert").createdDateUtc(new Date()).createdBy("100").lastModifiedByDateUtc(new Date()).lastModifiedBy("100").build();

        IntegrationProfileFormat integrationProfileFormat = IntegrationProfileFormat.builder().integrationProfileFormatId(4)
                .integrationProfileId(6).formatId(2).transformer("APISimple").active(true).integrationProfileFormatAttributes(Collections.singletonList(integrationProfileFormatAttribute))
                .createdDateUtc(new Date()).createdBy("100").lastModifiedByDateUtc(new Date()).lastModifiedBy("100").build();

        when(networkParticipantService.findNetworkParticipant(inttraCompanyId)).thenReturn(Optional.of(NetworkParticipant.builder()
                .id(networkParticipantId).build()));
        NetworkParticipant np = NetworkParticipant.builder().id(networkParticipantId).build();

        when(subscriptionIPFService.getIntegrationProfileFormats(np,contextCodes)).thenReturn(subscriptionIPFList);

        when(integrationProfileDao.getIntegrationProfile(IntegrationProfile.builder().networkParticipantId(networkParticipantId).build()))
                .thenReturn(Collections.singletonList(integrationProfileExpected));
        when(formatDao.getFormat()).thenReturn(Collections.singletonList(format));
        when(integrationProfileFormatDao.getIntegrationProfileFormat(IntegrationProfileFormat.builder().integrationProfileId(111).build()))
                .thenReturn(Collections.singletonList(integrationProfileFormat));

        subscriptionIPFResource = new SubscriptionIPFResource(networkParticipantService, integrationProfileDao, formatDao, integrationProfileFormatDao, subscriptionIPFService, subscriptionIPFInttraService);

        subscriptionIPFList = subscriptionIPFResource.getIntegrationProfileFormatsForInttraCompanyId(inttraCompanyId, contextCodes,null);
        Assert.assertNotNull(subscriptionIPFList);
        assertEquals(1, subscriptionIPFList.size());
        assertEquals("CU2000", subscriptionIPFList.get(0).getEdiId());
        assertEquals("CU2000", subscriptionIPFList.get(0).getMftId());
        assertEquals("IFTMBC_D99B_IN", subscriptionIPFList.get(0).getFormatDescription());
    }

    @Test
    public void getIntegrationProfileFormatsForInttraCompanyModule() {

        int inttraCompanyId = 666666;
        int networkParticipantId = 123;
        int formatId = 2;
        String contextCodes = "requestBooking,confirmBooking";
        String module = "ShippingInstruction";
        List<SubscriptionIPF> subscriptionIPFList = new ArrayList();
        subscriptionIPFList.add(SubscriptionIPF.builder().networkParticipantId(networkParticipantId).ediId("MSCUMIG").envelope("EDIFACT").build());

        when(networkParticipantService.findNetworkParticipant(inttraCompanyId)).thenReturn(Optional.of(NetworkParticipant.builder()
                .id(networkParticipantId).build()));
        NetworkParticipant np = NetworkParticipant.builder().id(networkParticipantId).build();
        when(subscriptionIPFInttraService.getIntegrationProfileFormatsByCompany(np,2)).thenReturn(subscriptionIPFList);

        when(integrationProfileFormatInttraDao.getIntegrationProfileFormatsByCompany(inttraCompanyId,2)).thenReturn(subscriptionIPFList);

        subscriptionIPFResource = new SubscriptionIPFResource(networkParticipantService, integrationProfileDao, formatDao, integrationProfileFormatDao, subscriptionIPFService, subscriptionIPFInttraService);

        subscriptionIPFList = subscriptionIPFResource.getIntegrationProfileFormatsForInttraCompanyId(inttraCompanyId,contextCodes,module);
        Assert.assertNotNull(subscriptionIPFList);
        assertEquals(1, subscriptionIPFList.size());
        assertEquals(networkParticipantId, subscriptionIPFList.get(0).getNetworkParticipantId());
        assertEquals("MSCUMIG", subscriptionIPFList.get(0).getEdiId());
        assertEquals("EDIFACT", subscriptionIPFList.get(0).getEnvelope());
        assertEquals(null, subscriptionIPFList.get(0).getMftId());
    }

    @Test
    public void getIntegrationProfileFormatsForShippingInstructions() {

        int networkParticipantId = 123;
        List<SubscriptionIPF> subscriptionIPFList = List.of(
                SubscriptionIPF.builder().networkParticipantId(networkParticipantId).ediId("MSCUMIG").envelope("EDIFACT").build()
        );
        when(subscriptionIPFInttraService.getAllShippingInstructionIntegrationProfileFormats()).thenReturn(subscriptionIPFList);
        subscriptionIPFResource = new SubscriptionIPFResource(networkParticipantService, integrationProfileDao, formatDao, integrationProfileFormatDao, subscriptionIPFService, subscriptionIPFInttraService);

        List<SubscriptionIPF> actualSubscriptionIPFList = subscriptionIPFResource.getAllIntegrationProfileFormatsForModule(ModuleType.ShippingInstruction.getCode());
        Assert.assertNotNull(actualSubscriptionIPFList);
        assertEquals(1, actualSubscriptionIPFList.size());
        assertEquals(networkParticipantId, actualSubscriptionIPFList.get(0).getNetworkParticipantId());
        assertEquals("MSCUMIG", subscriptionIPFList.get(0).getEdiId());
        assertEquals("EDIFACT", subscriptionIPFList.get(0).getEnvelope());
        assertNull(subscriptionIPFList.get(0).getMftId());
    }

    @Test
    public void getIntegrationProfileFormatsForInvalidModule() {
        subscriptionIPFResource = new SubscriptionIPFResource(networkParticipantService, integrationProfileDao, formatDao, integrationProfileFormatDao, subscriptionIPFService, subscriptionIPFInttraService);

        List<SubscriptionIPF> actualSubscriptionIPFList = subscriptionIPFResource.getAllIntegrationProfileFormatsForModule("bad-value");
        Assert.assertNotNull(actualSubscriptionIPFList);
        assertEquals(0, actualSubscriptionIPFList.size());
    }

    @Test
    public void getIntegrationProfileFormatsForContainerEvent() {

        int networkParticipantId = 123;
        List<SubscriptionIPF> subscriptionIPFList = List.of(
                SubscriptionIPF.builder().networkParticipantId(networkParticipantId).ediId("MSCUMIG").envelope("EDIFACT").build()
        );
        when(subscriptionIPFService.getAllIntegrationProfileFormatByModuleType(ModuleType.ContainerEvent)).thenReturn(subscriptionIPFList);

        subscriptionIPFResource = new SubscriptionIPFResource(networkParticipantService, integrationProfileDao, formatDao, integrationProfileFormatDao, subscriptionIPFService, subscriptionIPFInttraService);

        List<SubscriptionIPF> actualSubscriptionIPFList = subscriptionIPFResource.getAllIntegrationProfileFormatsForModule(ModuleType.ContainerEvent.getCode());
        Assert.assertNotNull(actualSubscriptionIPFList);
        assertEquals(1, actualSubscriptionIPFList.size());
        assertEquals(networkParticipantId, actualSubscriptionIPFList.get(0).getNetworkParticipantId());
        assertEquals("MSCUMIG", subscriptionIPFList.get(0).getEdiId());
        assertEquals("EDIFACT", subscriptionIPFList.get(0).getEnvelope());
        assertNull(subscriptionIPFList.get(0).getMftId());
    }
}
