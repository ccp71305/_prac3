package com.inttra.mercury.networkparticipant.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.networkparticipant.model.GLVParticipantModule;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.GLVParticipantMapper;
import java.util.List;
import java.util.Optional;

/**
 * GLVParticipantdao : Dao to perform GLV db operations
 */
public class GLVParticipantDao {

    @Inject
    private GLVParticipantMapper mapper;

    public void addGLVParticipant(GLVParticipantModule glvParticipantModule) {
        mapper.addGLVParticipant(glvParticipantModule);
    }

    public List<GLVParticipantModule> getAllGLVParticipants() {
        return mapper.getAllGlvParticipants();
    }

    public List<GLVParticipantModule> getAllActiveGLVParticipants() {
        return mapper.getAllActiveGlvParticipants();
    }

    public void deleteGLVParticipants(String inttraCompanyId) {
        mapper.deleteGLVParticipant(inttraCompanyId);
    }

    public Optional<GLVParticipantModule> getGLVParticipant(String inttraCompanyId) {
       return Optional.ofNullable(mapper.getGLVParticipant(inttraCompanyId));
    }

    public void updateGLVParticipant(GLVParticipantModule glvParticipantModule) {
        mapper.updateGLVParticipant(glvParticipantModule);
    }
}
