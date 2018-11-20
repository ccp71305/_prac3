package com.inttra.mercury.oceanschedules.process.inbound.predicates;

import com.inttra.mercury.oceanschedules.process.common.eventhandler.logging.InformationLogger;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalPort;
import com.inttra.mercury.oceanschedules.process.inbound.models.CanonicalSchedule;
import com.inttra.mercury.oceanschedules.process.inbound.util.CanonicalActionType;
import com.inttra.mercury.oceanschedules.process.inbound.util.CanonicalPortType;
import mockit.Mocked;
import mockit.integration.junit4.JMockit;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

import static com.inttra.mercury.oceanschedules.process.inbound.predicates.CanonicalPredicates.buildCanonicalScheduleValidator;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

@RunWith(JMockit.class)
public class CanonicalPredicatesTest {

    private static final LocalDateTime localDateTime = LocalDateTime.of(2018,1, 1, 1, 1, 1);
    private static final String actionType = CanonicalActionType.ORIGINAL.getAttribute();
    private static final String scac = "SCAC";
    private static final Integer networkParticipantId = 1;
    private static final Integer carrierId = 1;
    private static final String conveyanceReferenceNumber = "Conveyance Reference";
    private static final String voyageNumber = "voyageNumber";
    private static final String portOfLoad = CanonicalPortType.PORT_OF_LOAD.getAttribute();
    private static final String portOfLoadUnLoc = "USNYC";
    private static final LocalDateTime portOfLoadDepartureDate = LocalDateTime.of(2018,1, 10, 10, 10, 10);
    private static final Boolean portOfLoadDepartureDateActual = false;
    private static final String portOfDischarge = CanonicalPortType.PORT_OF_DISCHARGE.getAttribute();
    private static final String portOfDischargeUnLoc = "AUMEL";
    private static final LocalDateTime portOfDischargeArrivalDate = LocalDateTime.of(2018,1, 10, 20, 20, 20);
    private static final Boolean portOfDischargeArrivalDateActual = true;

    @Mocked
    private InformationLogger informationLogger;

    private CanonicalSchedule canonicalSchedule;

    @Before
    public void setUp() {
        canonicalSchedule = new CanonicalSchedule();
        canonicalSchedule.setInterchangeTimestamp(localDateTime);
        canonicalSchedule.setActionType(actionType);
        canonicalSchedule.setScacCode(scac);
        canonicalSchedule.setNetworkParticipantId(networkParticipantId);
        canonicalSchedule.setCarrierId(carrierId);
        canonicalSchedule.setConveyanceReferenceNumber(conveyanceReferenceNumber);
        canonicalSchedule.setVoyageNumber(voyageNumber);
        List<CanonicalPort> ports = new ArrayList<>();
        CanonicalPort port = new CanonicalPort();
        port.setPortType(portOfLoad);
        port.setUnLocCode(portOfLoadUnLoc);
        port.setDepartureDate(portOfLoadDepartureDate);
        port.setActualDepartureIndicator(portOfLoadDepartureDateActual);
        ports.add(port);

        port = new CanonicalPort();
        port.setPortType(portOfDischarge);
        port.setUnLocCode(portOfDischargeUnLoc);
        port.setArrivalDate(portOfDischargeArrivalDate);
        port.setActualArrivalIndicator(portOfDischargeArrivalDateActual);
        ports.add(port);
        canonicalSchedule.setPorts(ports);

    }

    /**
     * Test the case when isOriginDestinationPortPresent returns true
     * No changes are needed to the canonical schedule for this test.
     */
    @Test
    public void testIsOriginDestinationPortPresentValid() {
        Predicate<CanonicalSchedule> canonicalSchedulePredicate = buildCanonicalScheduleValidator(informationLogger);
        assertTrue(canonicalSchedulePredicate.test(canonicalSchedule));
    }

    /**
     * Test the case when port values are null.
     * isOriginDestinationPortPresent returns false
     */
    @Test
    public void testIsOriginDestinationPortPresentNullPorts() {
        Predicate<CanonicalSchedule> canonicalSchedulePredicate = buildCanonicalScheduleValidator(informationLogger);
        canonicalSchedule.setPorts(null);
        assertFalse(canonicalSchedulePredicate.test(canonicalSchedule));
    }
}