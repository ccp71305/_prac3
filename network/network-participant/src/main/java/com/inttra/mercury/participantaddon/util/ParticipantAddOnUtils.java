package com.inttra.mercury.participantaddon.util;

import com.inttra.mercury.participantaddon.model.ParticipantAddOn;
import com.inttra.mercury.participantaddon.model.ParticipantAddonStatusType;

public final class ParticipantAddOnUtils {

    private ParticipantAddOnUtils() {
        // Prevent instantiation
    }

    public static ParticipantAddOn setEffectiveStatus(ParticipantAddOn participantAddon) {

        if (participantAddon.getStatus() != null && participantAddon.getStatus().equalsIgnoreCase(ParticipantAddonStatusType.ENROLLED.getValue())) {
            participantAddon.setEffectiveStatus(true);
        } else {
            participantAddon.setEffectiveStatus(false);
        }
        return participantAddon;
    }

}
