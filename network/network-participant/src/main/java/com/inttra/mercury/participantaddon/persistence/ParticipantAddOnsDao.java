package com.inttra.mercury.participantaddon.persistence;

import com.inttra.mercury.participantaddon.model.ParticipantAddOnType;
import com.inttra.mercury.participantaddon.util.ParticipantAddOnUtils;
import com.inttra.mercury.participantaddon.model.ParticipantAddOnAttribute;
import com.inttra.mercury.participantaddon.model.ParticipantAddOnTypeAttribute;

import java.util.List;

import org.mybatis.guice.transactional.Transactional;

import com.inttra.mercury.participantaddon.model.ParticipantAddOn;
import jakarta.inject.Inject;
import lombok.extern.slf4j.Slf4j;
@Slf4j
public class ParticipantAddOnsDao {
    private final ParticipantAddOnsMapper participantAddOnsMapper;

    @Inject
    public ParticipantAddOnsDao(ParticipantAddOnsMapper participantAddOnsMapper) {
        this.participantAddOnsMapper = participantAddOnsMapper;
    }

    public int insertParticipantAddOn(ParticipantAddOn participantAddon) {
        return participantAddOnsMapper.insertParticipantAddOn(participantAddon);
    }

    public int updateParticipantAddOn(ParticipantAddOn participantAddon) {
        return participantAddOnsMapper.updateParticipantAddOn(participantAddon);
    }

    public ParticipantAddOnType getByAddOnType(String addOnType) {
        return participantAddOnsMapper.getByAddOnType(addOnType);
    }

    public int insertParticipantAddOnAttribute(ParticipantAddOnAttribute attribute) {
        return participantAddOnsMapper.insertParticipantAddOnAttribute(attribute);
    }

    public int upsertParticipantAddOnAttribute(ParticipantAddOnAttribute attribute) {
        ParticipantAddOnAttribute existing = participantAddOnsMapper.findAttributeByAddOnIdAndType(
                attribute.getAddOnId(), attribute.getAddOnAttributeType());
        if (existing != null) {
            attribute.setId(existing.getId());
            attribute.setCreatedBy(existing.getCreatedBy());
            attribute.setCreatedDate(existing.getCreatedDate());
            return participantAddOnsMapper.updateParticipantAddOnAttribute(attribute);
        } else {
            return participantAddOnsMapper.insertParticipantAddOnAttribute(attribute);
        }
    }

    public void upsertParticipantAddOnAttributes(List<ParticipantAddOnAttribute> attributes) {
        if (attributes != null && !attributes.isEmpty()) {
            for (ParticipantAddOnAttribute attribute : attributes) {
                upsertParticipantAddOnAttribute(attribute);
            }
        }
    }

    public ParticipantAddOn findByNetworkParticipantIdAndAddOnType(Integer networkParticipantId, Integer addOnTypeId) {
        
        ParticipantAddOn participantAddOn = participantAddOnsMapper.findByNetworkParticipantIdAndAddOnType(networkParticipantId, addOnTypeId);
        if (participantAddOn != null) {
            participantAddOn = ParticipantAddOnUtils.setEffectiveStatus(participantAddOn);
            List<ParticipantAddOnAttribute> attributes = participantAddOnsMapper.findAttributesByAddOnId(participantAddOn.getId());
            participantAddOn.setAttributes(attributes);
        }
        return participantAddOn;
    }

        public ParticipantAddOn findAddOnByAddOnId(Integer addOnId) {
        
        ParticipantAddOn participantAddOn = participantAddOnsMapper.findAddOnByAddOnId(addOnId);
        if (participantAddOn != null) {
            participantAddOn = ParticipantAddOnUtils.setEffectiveStatus(participantAddOn);
            List<ParticipantAddOnAttribute> attributes = participantAddOnsMapper.findAttributesByAddOnId(participantAddOn.getId());
            participantAddOn.setAttributes(attributes);
        }
        return participantAddOn;
    }

    public List<ParticipantAddOn> findByNetworkParticipantId(Integer networkParticipantId) {
        List<ParticipantAddOn> participantAddOns = participantAddOnsMapper.findByNetworkParticipantId(networkParticipantId);
        if (participantAddOns != null) {
            for (ParticipantAddOn participantAddOn : participantAddOns) {
                participantAddOn = ParticipantAddOnUtils.setEffectiveStatus(participantAddOn);
                List<ParticipantAddOnAttribute> attributes = participantAddOnsMapper.findAttributesByAddOnId(participantAddOn.getId());
                participantAddOn.setAttributes(attributes);
            }
        }
        return participantAddOns;
    }

    @Transactional
    public void deleteByNetworkParticipantIdAndAddOnId(Integer networkParticipantId, Integer addOnId) {
        log.info("Deleting ParticipantAddOn with id {} for networkParticipantId {}", addOnId, networkParticipantId);
        participantAddOnsMapper.deleteParticipantAddOnAttributeByAddOnId(addOnId);
        participantAddOnsMapper.deleteByNetworkParticipantIdAndAddOnId(networkParticipantId, addOnId);
        log.info("Deleted ParticipantAddOn and ParticipantAddOnAttributes with id {} for networkParticipantId {}", addOnId, networkParticipantId);

    }

    // Methods for ParticipantAddOnTypeAttributes
    public List<ParticipantAddOnTypeAttribute> findAddOnTypeAttributesByAddOnType(String addOnType) {
        return participantAddOnsMapper.findAddOnTypeAttributesByAddOnType(addOnType);
    }

    public int insertParticipantAddOnTypeAttribute(ParticipantAddOnTypeAttribute attribute) {
        return participantAddOnsMapper.insertParticipantAddOnTypeAttribute(attribute);
    }

    public ParticipantAddOnTypeAttribute findParticipantAddOnTypeAttributeById(Integer id) {
        return participantAddOnsMapper.findParticipantAddOnTypeAttributeById(id);
    }

    public void deleteParticipantAddOnTypeAttribute(Integer id) {
        participantAddOnsMapper.deleteParticipantAddOnTypeAttribute(id);
    }
}
