package com.inttra.mercury.networkparticipant.resources;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.networkparticipant.model.Address;
import com.inttra.mercury.networkparticipant.model.Contact;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantIdentifierType;
import com.inttra.mercury.networkparticipant.model.ParticipantModule;
import com.inttra.mercury.networkparticipant.model.company.CompanyCreationConfig;
import com.inttra.mercury.networkparticipant.persistence.EntitlementsDao;
import com.inttra.mercury.networkparticipant.persistence.NetworkParticipantDao;
import com.inttra.mercury.networkparticipant.persistence.inttra.InttraCompanyDao;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.GLVParticipantMapper;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.NetworkParticipantEntitlementsMapper;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.NetworkParticipantMapper;
import com.inttra.mercury.networkparticipant.service.CompanyService;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import com.inttra.mercury.networkparticipant.service.provider.inttra.InttraCompanyService;
import com.inttra.mercury.networkparticipant.service.provider.mercury.MercuryCompanyService;
import org.junit.AfterClass;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.experimental.categories.Category;
import org.mockito.Mock;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.SecurityContext;
import java.sql.Date;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

/**
 * Test for Company Resource
 */
@Category(IntegrationTest.class)
public class CompanyResourceTest {

    private static CompanyResource instance;

    @Mock
    private static NetworkParticipantDao networkParticipantDao;

    private static List<Integer> npIds = null;

    private static SecurityContext securityContext = null;

    private static CompanyService companyService;

    private static MercuryCompanyService mercuryCompanyService;

    private static InttraCompanyService inttraCompanyService;

    @Mock
    private static EntitlementsDao entitlementsDao;

    @Mock
    private static CompanyCreationConfig companyCreationConfig;

    private static InttraCompanyDao inttraCompanyDao;

    @BeforeClass
    public static void before() {
        networkParticipantDao = mock(NetworkParticipantDao.class);
        inttraCompanyDao = mock(InttraCompanyDao.class);
        mercuryCompanyService = new MercuryCompanyService(networkParticipantDao,entitlementsDao);
        inttraCompanyService = new InttraCompanyService(companyCreationConfig,inttraCompanyDao);
        companyService = new CompanyService(inttraCompanyService,mercuryCompanyService);
        instance = new CompanyResource(companyService);
        securityContext = mock(SecurityContext.class);
        when(securityContext.getUserPrincipal()).thenReturn(User.builder().userId(123098).legacyUserId(123455).build());
    }



    @Test
    public void companyStatusUpdate() {
        NetworkParticipant networkParticipant = NetworkParticipant.builder().id(1001).inttraCompanyId(12345).build();
        when(networkParticipantDao.getNetworkParticipantById(1001)).thenReturn(networkParticipant);
        when(networkParticipantDao.upsertNetworkParticipant(networkParticipant)).thenReturn(networkParticipant);
        instance.updateCompanyStatus(securityContext,1001,"Active");
    }

    @Test(expected = WebApplicationException.class)
    public void companyStatusUpdateWithException() {
        NetworkParticipant networkParticipant = NetworkParticipant.builder().id(1001).inttraCompanyId(12345).build();
        when(networkParticipantDao.getNetworkParticipantById(1001)).thenReturn(networkParticipant);
        instance.updateCompanyStatus(securityContext,007,"Active");
    }

    @Test
    public void updateCompanyName() {
        NetworkParticipant networkParticipant = NetworkParticipant.builder().id(1001).inttraCompanyId(12345).name("Sample New").build();
        NetworkParticipant oldNetworkParticipant = NetworkParticipant.builder().id(1001).inttraCompanyId(12345).name("Sample").build();
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        when(networkParticipantDao.updateNetworkParticipantCompanyName(networkParticipant)).thenReturn(networkParticipant);
        when(networkParticipantDao.getNetworkParticipantById(1001)).thenReturn(oldNetworkParticipant);
        instance.updateCompanyName(securityContext, networkParticipant);

        verify(networkParticipantDao, times(1)).updateNetworkParticipantCompanyName(networkParticipant);
        verify(networkParticipantDao, times(1)).getNetworkParticipantById(networkParticipant.getId());
        verify(inttraCompanyDao, times(1)).updateCompanyName(networkParticipant.getInttraCompanyId(),
                                                             inttraPrincipal.getLegacyId(), networkParticipant.getName());
        verify(networkParticipantDao, times(1)).isNetworkParticipantExist(eq(networkParticipant.getName()));
        // verifyNoMoreInteractions(networkParticipantDao, inttraCompanyDao);
    }

    @Test(expected = WebApplicationException.class)
    public void updateCompanyNameNotFound() {
        NetworkParticipant networkParticipant = NetworkParticipant.builder().id(1001).inttraCompanyId(12345).name("Sample New").build();
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        when(networkParticipantDao.updateNetworkParticipantCompanyName(networkParticipant)).thenReturn(networkParticipant);
        when(networkParticipantDao.getNetworkParticipantById(1001)).thenReturn(null);
        instance.updateCompanyName(securityContext, networkParticipant);
    }

    @Test(expected = WebApplicationException.class)
    public void companyNameIsDuplicate() {
        NetworkParticipant networkParticipant = NetworkParticipant.builder().id(1001).inttraCompanyId(12345).name("Sample New").build();
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        when(networkParticipantDao.updateNetworkParticipantCompanyName(networkParticipant)).thenReturn(networkParticipant);
        when(networkParticipantDao.getNetworkParticipantById(1001)).thenReturn(networkParticipant);
        instance.updateCompanyName(securityContext, networkParticipant);
    }

    @Test(expected = WebApplicationException.class)
    public void companyNameIsVeryLong() {
        NetworkParticipant networkParticipant = NetworkParticipant.builder().id(1001).inttraCompanyId(12345)
                .name("Sample New01234567890123456789012345678901234567890123456789012345678901234567890123456789").build();
        NetworkParticipant oldNetworkParticipant = NetworkParticipant.builder().id(1001).inttraCompanyId(12345).name("Sample").build();
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        when(networkParticipantDao.updateNetworkParticipantCompanyName(networkParticipant)).thenReturn(networkParticipant);
        when(networkParticipantDao.getNetworkParticipantById(1001)).thenReturn(oldNetworkParticipant);
        instance.updateCompanyName(securityContext, networkParticipant);
    }

    @Test(expected = WebApplicationException.class)
    public void companyNameIsAlreadyExist() {
        NetworkParticipant networkParticipant = NetworkParticipant.builder().id(1001).inttraCompanyId(12345).name("MSC").build();
        NetworkParticipant oldNetworkParticipant = NetworkParticipant.builder().id(1001).inttraCompanyId(12345).name("MSC").build();
        InttraPrincipal inttraPrincipal = (InttraPrincipal) securityContext.getUserPrincipal();
        when(networkParticipantDao.updateNetworkParticipantCompanyName(networkParticipant)).thenReturn(networkParticipant);
        when(networkParticipantDao.getNetworkParticipantById(1001)).thenReturn(oldNetworkParticipant);
        instance.updateCompanyName(securityContext, networkParticipant);
    }
}
