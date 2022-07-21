package com.inttra.mercury.networkparticipant.persistence;

import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.networkparticipant.model.GLVParticipantModule;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.GLVParticipantMapper;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.NetworkParticipantMapper;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.NetworkParticipantReadOnlyMapper;
import org.junit.Assert;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.experimental.categories.Category;
import org.junit.runners.MethodSorters;

import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Category(IntegrationTest.class)
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class GLVParticipantDaoTest {

    private static NetworkParticipantDao npDao;
    private static GLVParticipantDao glvParticipantDao;
    private static NetworkParticipant networkParticipant;

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Arrays.asList(GLVParticipantMapper.class, NetworkParticipantMapper.class, NetworkParticipantReadOnlyMapper.class),
            Collections.emptyList(),
            ServiceName.NETWORK_PARTICIPANT
    );

    @Before
    public void setUp() throws Exception {
        glvParticipantDao = databaseRule.getInstance(GLVParticipantDao.class);
        npDao = databaseRule.getInstance(NetworkParticipantDao.class);
        networkParticipant = npDao.addNetworkParticipant(NetworkParticipantDaoTest.buildNetworkParticipant("Test"));
        glvParticipantDao.deleteGLVParticipants(networkParticipant.getInttraCompanyId().toString());
        addGLVParticipant();

    }

    private void addGLVParticipant() {
        GLVParticipantModule glvParticipantModule = GLVParticipantModule.builder().active(true)
                .inttraCompanyId(networkParticipant.getInttraCompanyId().toString())
                .lastModifiedDate(new Date())
                .lastModifiedBy("TestUser").build();
        glvParticipantDao.addGLVParticipant(glvParticipantModule);
    }


    @Test
    public void getAllActiveGLVParticipants() {
        List<GLVParticipantModule> results = glvParticipantDao.getAllGLVParticipants();
        Assert.assertNotNull(results);
        Assert.assertFalse(results.isEmpty());
        Assert.assertEquals(networkParticipant.getInttraCompanyId().toString(), results.get(0).getInttraCompanyId());
    }

    @Test
    public void deleteGLVParticipants() {
        glvParticipantDao.deleteGLVParticipants(networkParticipant.getInttraCompanyId().toString());
        List<GLVParticipantModule> results = glvParticipantDao.getAllGLVParticipants();
        Assert.assertNotNull(results);
        Assert.assertTrue(results.isEmpty());
    }

    @Test
    public void getGLVParticipant() {
        Optional<GLVParticipantModule> result = glvParticipantDao.getGLVParticipant(networkParticipant.getInttraCompanyId().toString());
        Assert.assertNotNull(result);
        Assert.assertTrue(result.isPresent());
    }

    @Test
    public void updateGLVParticipant() {
        GLVParticipantModule request = glvParticipantDao.getGLVParticipant(networkParticipant.getInttraCompanyId().toString()).get();
        request.setActive(false);
        glvParticipantDao.updateGLVParticipant(request);
        Optional<GLVParticipantModule> result = glvParticipantDao.getGLVParticipant(networkParticipant.getInttraCompanyId().toString());
        Assert.assertNotNull(result);
        Assert.assertTrue(result.isPresent());
    }
}
