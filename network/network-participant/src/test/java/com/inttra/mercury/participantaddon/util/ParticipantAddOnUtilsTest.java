package com.inttra.mercury.participantaddon.util;

import com.inttra.mercury.participantaddon.model.ParticipantAddOn;
import com.inttra.mercury.participantaddon.model.ParticipantAddonStatusType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ParticipantAddOnUtilsTest {

    @Test
    void setEffectiveStatus_enrolled_setsTrue() {
        ParticipantAddOn addOn = new ParticipantAddOn();
        addOn.setStatus(ParticipantAddonStatusType.ENROLLED.getValue());
        ParticipantAddOnUtils.setEffectiveStatus(addOn);
        assertTrue(addOn.isEffectiveStatus());
    }

    @Test
    void setEffectiveStatus_notEnrolled_setsFalse() {
        ParticipantAddOn addOn = new ParticipantAddOn();
        addOn.setStatus(ParticipantAddonStatusType.DECLINED.getValue());
        ParticipantAddOnUtils.setEffectiveStatus(addOn);
        assertFalse(addOn.isEffectiveStatus());
    }

    @Test
    void setEffectiveStatus_nullStatus_throwsNPE() {
        ParticipantAddOn addOn = new ParticipantAddOn();
        assertThrows(NullPointerException.class, () -> ParticipantAddOnUtils.setEffectiveStatus(addOn));
    }
}
