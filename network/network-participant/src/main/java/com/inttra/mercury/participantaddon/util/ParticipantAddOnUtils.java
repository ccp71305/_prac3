package com.inttra.mercury.participantaddon.util;

import com.inttra.mercury.participantaddon.model.ParticipantAddOn;
import com.inttra.mercury.participantaddon.model.ParticipantAddOnAttribute;
import com.inttra.mercury.participantaddon.model.ParticipantAddonStatusType;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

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

    public static HashMap<String, Object> attributesToMap(List<ParticipantAddOnAttribute> attributes) {
        HashMap<String, Object> attributeMap = new HashMap<>();
        if (attributes != null && !attributes.isEmpty()) {
            for (ParticipantAddOnAttribute attribute : attributes) {
                if (attribute.getAddOnAttributeType() != null && attribute.getValue() != null) {
                    attributeMap.put(attribute.getAddOnAttributeType(), attribute.getValue());
                }
            }
        }
        return attributeMap;
    }

}
