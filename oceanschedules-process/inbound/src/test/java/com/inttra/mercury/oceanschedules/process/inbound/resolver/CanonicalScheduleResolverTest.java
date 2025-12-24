package com.inttra.mercury.oceanschedules.process.inbound.resolver;

import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.InformationLogger;
import com.inttra.mercury.oceanschedules.process.common.networkservices.geography.GeographyService;
import com.inttra.mercury.oceanschedules.process.common.networkservices.geography.model.Geography;
import com.inttra.mercury.oceanschedules.process.common.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.oceanschedules.process.common.networkservices.participant.model.Identifier;
import com.inttra.mercury.oceanschedules.process.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.oceanschedules.process.inbound.mappers.EdifactMapper;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalSchedule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class CanonicalScheduleResolverTest {
    private String responseString = "{\n" +
            "\"schedules\": [{\n" +
            "\"interchangeTimestamp\": \"1801040255\",\n" +
            "\"actionType\": \"180\",\n" +
            "\"documentDate\": {\n" +
            "\"dateFormatId\": \"203\",\n" +
            "\"dateType\": \"137\",\n" +
            "\"dateValue\": \"201801040255\"\n" +
            "},\n" +
            "\"scacCode\": \"CMDU\",\n" +
            "\"conveyanceReferenceNumber\": \"NGBLST129AJS\",\n" +
            "\"vesselOwner\": \"CMDU\",\n" +
            "\"lloydsNumber\": \"9235103\",\n" +
            "\"vesselName\": \"ANL WAHROONGA\",\n" +
            "\"voyageNumbers\": [{\n" +
            "\"voyageType\": \"VON\",\n" +
            "\"voyageValue\": \"129AJS\"\n" +
            "}],\n" +
            "\"serviceName\": [\"A3CANL\"],\n" +
            "\"ports\": [{\n" +
            "\"portType\": \"9\",\n" +
            "\"unLocCode\": \"CNNGB\",\n" +
            "\"locResponsibleAgencyCode\": \"6\",\n" +
            "\"name\": \"LAUNCESTON\",\n" +
            "\"dates\": [{\n" +
            "\"dateFormatId\": \"102\",\n" +
            "\"dateType\": \"186\",\n" +
            "\"dateValue\": \"20185506\"\n" +
            "}]\n" +
            "},\n" +
            "{\"portType\": \"11\",\n" +
            "\"unLocCode\": \"AULST\",\n" +
            "\"locResponsibleAgencyCode\": \"6\",\n" +
            "\"name\": \"LAUNCESTON\",\n" +
            "\"dates\": [{\n" +
            "\"dateFormatId\": \"203\",\n" +
            "\"dateType\": \"132\",\n" +
            "\"dateValue\": \"20180207000000\"\n" +
            "}]\n" +
            "}],\n" +
            "\"nadCodeQualifier\": \"CA\",\n" +
            "\"nadIdentificationCode\": \"160\",\n" +
            "\"nadResponsibleAgencyCode\": \"87\",\n" +
            "\"lloydsResponsibleAgencyCode\": \"11\"\n" +
            "}]\n" +
            "}";

    @Mock
    private NetworkParticipantServiceImpl networkParticipantServiceImpl;

    @Mock
    private GeographyService geographyService;

    @Mock
    private InformationLogger informationLogger;

    private EdifactMapper edifactMapper;

    private Optional<NetworkParticipant> networkParticipantOptional;
    private NetworkParticipant networkParticipant;

    private Optional<Geography> geographyOptional;
    private Geography geography;

    private String CARRIER_ID = "carrierId";
    private Integer validCarrierId = 100;
    private Integer validGeographyId = 113;

    @BeforeEach
    public void setUp() throws IOException {
        edifactMapper = new EdifactMapper(networkParticipantServiceImpl, geographyService);

        networkParticipant = new NetworkParticipant();
        networkParticipant.setId(1);
        List<Identifier> identifiers = new ArrayList<>();
        Identifier carrierId = new Identifier();
        carrierId.setType(CARRIER_ID);
        carrierId.setValue(validCarrierId.toString());
        identifiers.add(carrierId);
        networkParticipant.setIdentifier(identifiers);
        networkParticipantOptional = Optional.of(networkParticipant);

        geography = new Geography();
        geography.setLocationId(validGeographyId);
        geography.setLocationName("NAME");
        geographyOptional = Optional.of(geography);

        when(networkParticipantServiceImpl.getByScacCode(anyString())).thenReturn(networkParticipantOptional);
        when(geographyService.getByLocationCode(anyString())).thenReturn(geographyOptional);
    }

    @Test
    public void resolveCanonicalScheduleSuccess()  throws IOException {
        List<CanonicalSchedule> canonicalScheduleList = edifactMapper.mapStringToCanonical(responseString, "ID");
        assertEquals(validCarrierId, canonicalScheduleList.get(0).getCarrierId());
        assertEquals(validGeographyId, canonicalScheduleList.get(0).getPorts().get(0).getLocationId());
    }

    @Test
    public void NoCarrierIdSuccess() throws IOException {
        networkParticipant.getIdentifier().get(0).setType("OTHER");
        when(networkParticipantServiceImpl.getByScacCode(anyString())).thenReturn(networkParticipantOptional);
        when(geographyService.getByLocationCode(anyString())).thenReturn(geographyOptional);
        List<CanonicalSchedule> canonicalScheduleList = edifactMapper.mapStringToCanonical(responseString, "ID");
        assertNull(canonicalScheduleList.get(0).getCarrierId());
    }

    @Test
    public void NoGeogrpahySuccess() throws IOException {
        when(networkParticipantServiceImpl.getByScacCode(anyString())).thenReturn(networkParticipantOptional);
        when(geographyService.getByLocationCode(anyString())).thenReturn(Optional.empty());
        List<CanonicalSchedule> canonicalScheduleList = edifactMapper.mapStringToCanonical(responseString, "ID");
        assertNull(canonicalScheduleList.get(0).getPorts().get(0).getLocationId());
    }
}