package com.inttra.mercury.booking.outbound.diffGenerator;

import com.inttra.mercury.booking.model.Common.Artifacts.Leg;
import com.inttra.mercury.booking.model.Common.Artifacts.TransportLeg;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportStageType;
import com.inttra.mercury.booking.outbound.diffGenerator.model.ArtifactType;
import com.inttra.mercury.booking.outbound.diffGenerator.model.TranslatedDiff;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class TransportLegDiffTest {

    private TransportLegDiff transportLegDiff;
    private Util util;

    @BeforeEach
    void setUp() {
        util = new Util();
        transportLegDiff = new TransportLegDiff(util);
    }

    @Test
    void translate_returnsNullWhenNoChanges() {
        List<TransportLeg> presentLegs = Collections.emptyList();
        List<TransportLeg> previousLegs = Collections.emptyList();

        TranslatedDiff result = transportLegDiff.translate(presentLegs, previousLegs);

        assertNull(result);
    }

    @Test
    void translate_returnsTranslatedDiffWhenChangesExist() {
        TransportLeg presentLeg = Leg.builder()
                .stage(TransportStageType.PreCarriage)
                .startLocation(mock(Location.class))
                .endLocation(mock(Location.class))
                .vesselName("VesselName")
                .conveyanceNumber("Voyage123")
                .build();
        TransportLeg previousLeg =Leg.builder()
                .stage(TransportStageType.PreCarriage)
                .startLocation(mock(Location.class))
                .endLocation(mock(Location.class))
                .vesselName("OldVesselName")
                .conveyanceNumber("OldVoyage123")
                .build();

        TranslatedDiff result = transportLegDiff.translate(List.of(presentLeg), List.of(previousLeg));

        assertNotNull(result);
        assertEquals(ArtifactType.TransportLegChanges, result.getDiffType());
        assertFalse(result.getChanges().isEmpty());
    }

    @Test
    void translateCarriage_addsNewLegsWhenNoPreviousLegsExist() {
        TransportLeg presentLeg = Leg.builder()
                .stage(TransportStageType.PreCarriage)
                .startLocation(mock(Location.class))
                .endLocation(mock(Location.class))
                .vesselName("VesselName")
                .conveyanceNumber("Voyage123")
                .build();
       

        TranslatedDiff result = transportLegDiff.translate(List.of(presentLeg), Collections.emptyList());

        assertNotNull(result);
    }


    @Test
    void constructor_withNullUtil() {
        assertDoesNotThrow(() -> new TransportLegDiff(null));
    }
}