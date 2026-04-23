package com.inttra.mercury.providers.common.service;

import com.inttra.mercury.audittrail.service.AuditTrailService;
import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.carrierservice.persistence.CountryToContinentMapper;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.geography.persistence.mapper.aurora.CountryMapper;
import com.inttra.mercury.geography.persistence.mapper.aurora.GeographyMapper;
import com.inttra.mercury.geography.persistence.mapper.aurora.LocationMapper;
import com.inttra.mercury.geography.persistence.mapper.aurora.SubdivisionMapper;
import com.inttra.mercury.integrationprofile.service.IntegrationProfileService;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.persistence.EntitlementsDao;
import com.inttra.mercury.networkparticipant.persistence.GLVParticipantDao;
import com.inttra.mercury.networkparticipant.persistence.NetworkParticipantDao;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.NetworkParticipantEntitlementsMapper;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.NetworkParticipantEntitlementsReadOnlyMapper;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.NetworkParticipantMapper;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.NetworkParticipantReadOnlyMapper;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantReadService;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import com.inttra.mercury.providers.common.model.ProviderType;
import com.inttra.mercury.providers.common.persistance.ProviderConfigurationDao;
import com.inttra.mercury.providers.common.persistance.ProviderConfigurationMapper;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.mock;

@Category(IntegrationTest.class)
public class ProviderConfigurationServiceTest {

    private static NetworkParticipantReadService networkParticipantService;
    private static ProviderConfigurationService providerConfigurationService;

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Arrays.asList(
                    GeographyMapper.class,
                    CountryToContinentMapper.class,
                    LocationMapper.class,
                    SubdivisionMapper.class,
                    CountryMapper.class,
                    NetworkParticipantMapper.class,
                    NetworkParticipantReadOnlyMapper.class,
                    NetworkParticipantEntitlementsMapper.class,
                    NetworkParticipantEntitlementsReadOnlyMapper.class,
                    ProviderConfigurationMapper.class
            ),
            Collections.emptyList(),
            ServiceName.NETWORK_PARTICIPANT
    );

    @BeforeClass
    public static void before() {
        NetworkParticipantDao networkParticipantDao = databaseRule.getInstance(NetworkParticipantDao.class);
        EntitlementsDao entitlementsDao = databaseRule.getInstance(EntitlementsDao.class);
        GLVParticipantDao glvParticipantDao = mock(GLVParticipantDao.class);
        IntegrationProfileService integrationProfileService = mock(IntegrationProfileService.class);
        ProviderConfigurationDao providerConfigurationDao = databaseRule.getInstance(ProviderConfigurationDao.class);

        networkParticipantService = new NetworkParticipantReadService(new NetworkParticipantService(networkParticipantDao,
            entitlementsDao, glvParticipantDao, integrationProfileService, mock(AuditTrailService.class)));
        providerConfigurationService = new ProviderConfigurationService(providerConfigurationDao, networkParticipantService);

    }

    @Test
    public void getProviderConfigurations() {
        List<Map<String, Object>> eblProviderConfigurationList = providerConfigurationService.getProviderConfigurations(ProviderType.EBillOfLadingProvider);
        Assert.assertNotNull(eblProviderConfigurationList);
        Assert.assertEquals(1, eblProviderConfigurationList.size());
        Map<String, Object> eblProviderConfig = eblProviderConfigurationList.get(0);
        Assert.assertEquals("https://wavebl.com/terms-and-conditions/", eblProviderConfig.get("termsAndConditionsLink").toString());
        Assert.assertEquals( "true", eblProviderConfig.get("useCustomCarrierList").toString());
        Assert.assertEquals(4, ((List) eblProviderConfig.get("carriers")).size());
        Assert.assertTrue(((List) eblProviderConfig.get("carriers")).get(0).getClass().equals(NetworkParticipant.class));
        Assert.assertTrue(eblProviderConfig.get("providerNetworkParticipant").getClass().equals(NetworkParticipant.class));
    }
}