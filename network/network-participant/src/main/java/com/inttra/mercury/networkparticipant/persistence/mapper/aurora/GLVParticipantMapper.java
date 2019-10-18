package com.inttra.mercury.networkparticipant.persistence.mapper.aurora;

import com.inttra.mercury.networkparticipant.model.GLVParticipantModule;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import java.util.List;

/**
 *  GLVParticipant Mapper interface to perform DB Operations.
 */
public interface GLVParticipantMapper {

    @Insert("INSERT INTO GLVParticipant (inttraCompanyId, active, lastModifiedDate, lastModifiedBy) " +
            "VALUES(#{inttraCompanyId}, #{active}, #{lastModifiedDate}, #{lastModifiedBy})")
    void addGLVParticipant(GLVParticipantModule glvParticipantModule);

    @Select("SELECT gp.id, gp.inttraCompanyId, gp.active, gp.lastModifiedDate, gp.lastModifiedBy " +
            " from GLVParticipant gp")
    List<GLVParticipantModule> getAllGlvParticipants();

    @Select("select gp.id, gp.inttraCompanyId, np.name, gp.active, gp.lastModifiedDate, gp.lastModifiedBy " +
            "from GLVParticipant gp " +
            "inner join NetworkParticipant np " +
            "on gp.inttraCompanyId = np.inttraCompanyId " +
            "where gp.active = 1 ")
    List<GLVParticipantModule> getAllActiveGlvParticipants();

    @Select("select gp.id, gp.inttraCompanyId, np.name, gp.active, gp.lastModifiedDate, gp.lastModifiedBy " +
            "from GLVParticipant gp " +
            "inner join NetworkParticipant np " +
            "on gp.inttraCompanyId = np.inttraCompanyId where gp.inttraCompanyId = #{inttraCompanyId} " +
            "LIMIT 1")
    GLVParticipantModule getGLVParticipant(String inttraCompanyId);

    @Delete("DELETE FROM GLVParticipant WHERE inttraCompanyId = #{inttraCompanyId}")
    void deleteGLVParticipant(String inttraCompanyId);

    @Update("UPDATE GLVParticipant gp set gp.active = #{active}, gp.lastModifiedDate = #{lastModifiedDate}, " +
            "gp.lastModifiedBy = #{lastModifiedBy} WHERE gp.inttraCompanyId = #{inttraCompanyId}")
    void updateGLVParticipant(GLVParticipantModule glvParticipantModule);
}
