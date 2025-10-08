package com.inttra.mercury.vas.mappers.cma;

import static com.inttra.mercury.vas.TestUtil.createInttraVasRequest;
// ...existing code...
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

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
import com.inttra.mercury.vas.networkservices.participant.NetworkParticipantClient;
import com.inttra.mercury.vas.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.vas.networkservices.participant.model.ParticipantIdentifier;

import jakarta.ws.rs.WebApplicationException;

public class InttraToCmaValueAddedServiceRequestMapperTest {
    private final String SCAC = "ANNU";
    private final String ANNU_ID = "0015";

    @Mock
    private NetworkParticipantClient networkParticipantClient;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void mapValidRequest() {

        InttraToCmaValueAddedServiceRequestMapper mapper = new InttraToCmaValueAddedServiceRequestMapper(networkParticipantClient);
        NetworkParticipant networkParticipant = createNetworkParticipant();
        Mockito.when(
            networkParticipantClient.getByScacCode(Mockito.anyString())).thenReturn(networkParticipant);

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
        assertEquals(inttraCargo.getIsoCode(), cmaCargo.getEquipmentIsoCode());
        assertEquals(inttraCargo.getQuantity(), cmaCargo.getNumberOfPackages());
        assertEquals(inttraCargo.getHsCode(), cmaCargo.getCommodityCode());
        assertEquals(inttraCargo.getTotalNetWeight(), cmaCargo.getTotalNetWeight());
        assertEquals(WeightUom.KG, cmaCargo.getWeightUom());

        assertEquals(inttraCargo.getTotalVolume(), cmaCargo.getVolume());
        assertEquals(VolumeUom.CM, cmaCargo.getVolumeUom());
        assertEquals(inttraCargo.isHazardous(), cmaCargo.getHazardous());
        assertEquals(inttraCargo.isOverSized(), cmaCargo.getOversize());
        assertEquals(inttraCargo.isRefrigerated(), cmaCargo.getReefer());
        assertEquals(inttraCargo.isShipperOwned(), cmaCargo.getShipperOwnedContainer());
    }

    @Test
    public void mapNullRequest() {
        InttraToCmaValueAddedServiceRequestMapper mapper = new InttraToCmaValueAddedServiceRequestMapper(networkParticipantClient);
        assertThrows(WebApplicationException.class, () -> mapper.mapRequest(null, null));
    }

    @Test
    public void mapInvalidScac() {
        InttraToCmaValueAddedServiceRequestMapper mapper = new InttraToCmaValueAddedServiceRequestMapper(networkParticipantClient);
        Mockito.when(
                networkParticipantClient.getByScacCode(Mockito.anyString())).thenReturn(null);
        ValueAddedServiceRequest inttraValueAddedServiceRequest = createInttraVasRequest("BAD");
        assertThrows(WebApplicationException.class, () -> mapper.mapRequest(inttraValueAddedServiceRequest, new User()));
    }

    @Test
    public void mapNullMovementType() {
        InttraToCmaValueAddedServiceRequestMapper mapper = new InttraToCmaValueAddedServiceRequestMapper(networkParticipantClient);
        NetworkParticipant networkParticipant = createNetworkParticipant();
        Mockito.when(
                networkParticipantClient.getByScacCode(Mockito.anyString())).thenReturn(networkParticipant);
        ValueAddedServiceRequest inttraValueAddedServiceRequest = createInttraVasRequest(SCAC);
        inttraValueAddedServiceRequest.setMovementType(null);
        CmaValueAddedServiceRequest cmaRequest = mapper.mapRequest(inttraValueAddedServiceRequest, new User());
        assertNull(cmaRequest.getImportMovementType());
        assertNull(cmaRequest.getExportMovementType());
    }

    @Test
    public void mapInvalidLocale() {
        InttraToCmaValueAddedServiceRequestMapper mapper = new InttraToCmaValueAddedServiceRequestMapper(networkParticipantClient);
        NetworkParticipant networkParticipant = createNetworkParticipant();
        Mockito.when(
                networkParticipantClient.getByScacCode(Mockito.anyString())).thenReturn(networkParticipant);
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
