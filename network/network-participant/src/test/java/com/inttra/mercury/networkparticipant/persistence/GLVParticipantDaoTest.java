package com.inttra.mercury.networkparticipant.persistence;

import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.networkparticipant.model.GLVParticipantModule;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.GLVParticipantMapper;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.NetworkParticipantMapper;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.util.Arrays;
import java.util.Collections;
import java.util.Date;

@Category(IntegrationTest.class)
public class GLVParticipantDaoTest {

    private static NetworkParticipantDao npDao;
    private static GLVParticipantDao glvParticipantDao;
    private static NetworkParticipant networkParticipant;

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Arrays.asList(GLVParticipantMapper.class, NetworkParticipantMapper.class),
            Collections.emptyList(),
            ServiceName.NETWORK_PARTICIPANT
    );

    @Before
    public void setUp() throws Exception {
        glvParticipantDao = databaseRule.getInstance(GLVParticipantDao.class);
        npDao = databaseRule.getInstance(NetworkParticipantDao.class);
        networkParticipant = npDao.addNetworkParticipant(NetworkParticipantDaoTest.buildNetworkParticipant("Test"));
    }

    @Test
    public void addGLVParticipant() {
        GLVParticipantModule glvParticipantModule = GLVParticipantModule.builder().active(true)
                .inttraCompanyId(networkParticipant.getInttraCompanyId().toString())
                .lastModifiedDate(new Date())
                .lastModifiedBy("TestUser").build();
        glvParticipantDao.addGLVParticipant(glvParticipantModule);
    }

    @Test
    public void getAllGLVParticipants() {
    }

    @Test
    public void getAllActiveGLVParticipants() {
    }

    @Test
    public void deleteGLVParticipants() {
    }

    @Test
    public void getGLVParticipant() {
    }

    @Test
    public void updateGLVParticipant() {
    }
}
