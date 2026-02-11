package com.inttra.mercury.participantaddon.persistence;

import com.inttra.mercury.participantaddon.model.ParticipantAddOn;
import com.inttra.mercury.participantaddon.model.ParticipantAddOnAttribute;
import com.inttra.mercury.participantaddon.model.ParticipantAddOnType;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class ParticipantAddOnsMapperTest {
    // These are interface method presence and signature tests.
    // True MyBatis integration tests require a real or in-memory DB and MyBatis test runner.

    @Test
    void methodSignatures() {
        // This test ensures the interface compiles and all methods are present.
        // Actual DB interaction is not tested here.
        assertDoesNotThrow(() -> {
            ParticipantAddOnsMapper mapper = new ParticipantAddOnsMapper() {
                public int insertParticipantAddOn(ParticipantAddOn p) { return 1; }
                public int updateParticipantAddOn(ParticipantAddOn p) { return 1; }
                public int insertParticipantAddOnAttribute(ParticipantAddOnAttribute a) { return 1; }
                public ParticipantAddOnType getByAddOnType(String t) { return new ParticipantAddOnType(); }
                public ParticipantAddOn findByNetworkParticipantIdAndAddOnType(Integer n, Integer a) { return new ParticipantAddOn(); }
                public List<ParticipantAddOnAttribute> findAttributesByAddOnId(Integer a) { return List.of(new ParticipantAddOnAttribute()); }
                public List<ParticipantAddOn> findByNetworkParticipantId(Integer n) { return List.of(new ParticipantAddOn()); }
            };
            mapper.insertParticipantAddOn(new ParticipantAddOn());
            mapper.updateParticipantAddOn(new ParticipantAddOn());
            mapper.insertParticipantAddOnAttribute(new ParticipantAddOnAttribute());
            mapper.getByAddOnType("TYPE");
            mapper.findByNetworkParticipantIdAndAddOnType(1, 2);
            mapper.findAttributesByAddOnId(1);
            mapper.findByNetworkParticipantId(1);
        });
    }
}
