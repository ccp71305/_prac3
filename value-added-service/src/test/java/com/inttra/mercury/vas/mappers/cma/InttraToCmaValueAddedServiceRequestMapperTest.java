package com.inttra.mercury.vas.mappers.cma;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.vas.model.cma.Cargo;
import com.inttra.mercury.vas.model.cma.CmaValueAddedServiceRequest;
import com.inttra.mercury.vas.model.cma.constants.Channel;
import com.inttra.mercury.vas.model.cma.constants.HaulageMode;
import com.inttra.mercury.vas.model.cma.constants.Locale;
import com.inttra.mercury.vas.model.cma.constants.MovementType;
import com.inttra.mercury.vas.model.cma.constants.VolumeUom;
import com.inttra.mercury.vas.model.cma.constants.WeightUom;
import com.inttra.mercury.vas.model.inttra.Container;
import com.inttra.mercury.vas.model.inttra.ValueAddedServiceRequest;
import com.inttra.mercury.vas.networkservices.container.ContainerTypeClient;
import com.inttra.mercury.vas.networkservices.container.model.ContainerType;
import com.inttra.mercury.vas.networkservices.participant.NetworkParticipantClient;
import com.inttra.mercury.vas.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.vas.networkservices.participant.model.ParticipantIdentifier;
import mockit.Expectations;
import mockit.Mocked;
import org.junit.Test;

import javax.ws.rs.WebApplicationException;
import java.util.List;

import static com.inttra.mercury.vas.TestUtil.createInttraVasRequest;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class InttraToCmaValueAddedServiceRequestMapperTest {
    private final String SCAC = "ANNU";
    private final String ANNU_ID = "0015";

    @Mocked
    private NetworkParticipantClient networkParticipantClient;

    @Mocked
    ContainerTypeClient containerTypeClient;

    @Test
    public void mapValidRequest() {
        InttraToCmaValueAddedServiceRequestMapper mapper = new InttraToCmaValueAddedServiceRequestMapper(networkParticipantClient,containerTypeClient);
        NetworkParticipant networkParticipant = createNetworkParticipant();
        new Expectations() {{
            networkParticipantClient.getByScacCode(SCAC);
            result = networkParticipant;
        }};

        new Expectations() {{
            containerTypeClient.getContainerType("E");
            result = ContainerType.builder().id(12).groupCode("XX").build();
        }};

        ValueAddedServiceRequest inttraValueAddedServiceRequest = createInttraVasRequest(SCAC);
        CmaValueAddedServiceRequest cmaRequest = mapper.mapRequest(inttraValueAddedServiceRequest, new User());
        assertEquals(ANNU_ID, cmaRequest.getShippingCompany());
        assertEquals(inttraValueAddedServiceRequest.getPlaceOfReceipt(), cmaRequest.getPlaceOfReceipt());
        assertEquals(inttraValueAddedServiceRequest.getPortOfLoad(), cmaRequest.getPortOfLoading());
        assertEquals(inttraValueAddedServiceRequest.getPortOfDischarge(), cmaRequest.getPortOfDischarge());
        assertEquals(inttraValueAddedServiceRequest.getPlaceOfDelivery(), cmaRequest.getPlaceOfDelivery());
        assertEquals(MovementType.Port, cmaRequest.getImportMovementType());
        assertEquals(HaulageMode.Carrier, cmaRequest.getImportHaulageMode());
        assertEquals(MovementType.Door, cmaRequest.getExportMovementType());
        assertEquals(HaulageMode.Merchant, cmaRequest.getExportHaulageMode());
        assertEquals(inttraValueAddedServiceRequest.getDepartureDate() + "T00:00:00Z", cmaRequest.getDepartureDate());
        assertEquals(Locale.fr_FR, cmaRequest.getLocale());
        assertEquals(Channel.BKG, cmaRequest.getChannel());

        Container inttraCargo = inttraValueAddedServiceRequest.getContainers().get(0);
        Cargo cmaCargo = cmaRequest.getCargoes().get(0);
        assertEquals(inttraCargo.getIsoCode(), cmaCargo.getEquipmentSizeType());
        assertEquals(inttraCargo.getQuantity(), cmaCargo.getQuantity());
        assertEquals(inttraCargo.getHsCode(), cmaCargo.getCommodityCode());
        assertEquals(inttraCargo.getTotalNetWeight(), cmaCargo.getTotalNetWeight());
        assertEquals(WeightUom.KG, cmaCargo.getUomWeight());
        assertEquals(inttraCargo.getIsoCode(),cmaCargo.getEquipmentIsoCode());
        assertEquals("XX",cmaCargo.getEquipmentGroupIsoCode());

        assertEquals(inttraCargo.getTotalVolume(), cmaCargo.getVolume());
        assertEquals(VolumeUom.CM, cmaCargo.getUomVolume());
        assertEquals(inttraCargo.isHazardous(), cmaCargo.getHazardous());
        assertEquals(inttraCargo.isOverSized(), cmaCargo.getOversize());
        assertEquals(inttraCargo.isRefrigerated(), cmaCargo.getRefrigerated());
        assertEquals(inttraCargo.isShipperOwned(), cmaCargo.getShipperOwned());
    }

    @Test(expected = WebApplicationException.class)
    public void mapNullRequest() {
        InttraToCmaValueAddedServiceRequestMapper mapper = new InttraToCmaValueAddedServiceRequestMapper(networkParticipantClient,containerTypeClient);
        mapper.mapRequest(null, null);
    }

    @Test(expected = WebApplicationException.class)
    public void mapInvalidScac() {
        InttraToCmaValueAddedServiceRequestMapper mapper = new InttraToCmaValueAddedServiceRequestMapper(networkParticipantClient,containerTypeClient);
        new Expectations() {{
            networkParticipantClient.getByScacCode(anyString);
            result = null;
        }};
        ValueAddedServiceRequest inttraValueAddedServiceRequest = createInttraVasRequest("BAD");
        mapper.mapRequest(inttraValueAddedServiceRequest, new User());
    }

    @Test
    public void mapNullMovementType() {
        InttraToCmaValueAddedServiceRequestMapper mapper = new InttraToCmaValueAddedServiceRequestMapper(networkParticipantClient,containerTypeClient);
        NetworkParticipant networkParticipant = createNetworkParticipant();
        new Expectations() {{
            networkParticipantClient.getByScacCode(anyString);
            result = networkParticipant;
        }};
        ValueAddedServiceRequest inttraValueAddedServiceRequest = createInttraVasRequest(SCAC);
        inttraValueAddedServiceRequest.setMovementType(null);
        CmaValueAddedServiceRequest cmaRequest = mapper.mapRequest(inttraValueAddedServiceRequest, new User());
        assertNull(cmaRequest.getImportMovementType());
        assertNull(cmaRequest.getExportMovementType());
    }

    @Test
    public void mapInvalidLocale() {
        InttraToCmaValueAddedServiceRequestMapper mapper = new InttraToCmaValueAddedServiceRequestMapper(networkParticipantClient,containerTypeClient);
        NetworkParticipant networkParticipant = createNetworkParticipant();
        new Expectations() {{
            networkParticipantClient.getByScacCode(anyString);
            result = networkParticipant;
        }};
        ValueAddedServiceRequest inttraValueAddedServiceRequest = createInttraVasRequest(SCAC);
        inttraValueAddedServiceRequest.setLocale(null);
        CmaValueAddedServiceRequest cmaRequest = mapper.mapRequest(inttraValueAddedServiceRequest, new User());
        assertEquals(Locale.en_US, cmaRequest.getLocale());
    }

    private NetworkParticipant createNetworkParticipant() {
        NetworkParticipant networkParticipant = new NetworkParticipant();
        networkParticipant.setIdentifier(List.of(new ParticipantIdentifier("externalCompanyId", ANNU_ID)));
        return networkParticipant;
    }

}
