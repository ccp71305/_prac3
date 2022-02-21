package com.inttra.mercury.globalCompany.service;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.globalcompany.persistence.GlobalCompanyRepository;
import com.inttra.mercury.globalcompany.persistence.InttraGlobalCompanyMapper;
import com.inttra.mercury.globalcompany.resource.GlobalCompanyResource;
import com.inttra.mercury.globalcompany.service.GlobalCompanyInttraService;
import com.inttra.mercury.globalcompany.service.GlobalCompanyService;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.networkparticipant.model.Address;
import com.inttra.mercury.networkparticipant.model.Contact;
import com.inttra.mercury.networkparticipant.model.NetworkFunction;
import com.inttra.mercury.networkparticipant.model.NetworkFunctionCodeType;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantIdentifierType;
import com.inttra.mercury.networkparticipant.model.ParticipantModule;
import com.inttra.mercury.networkparticipant.persistence.NetworkParticipantDao;
import com.inttra.mercury.networkparticipant.persistence.inttra.mapper.oracle.InttraCompanyMapper;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.NetworkParticipantMapper;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;
import com.inttra.mercury.rewards.persistence.mapper.RewardsMapper;
import com.inttra.mercury.rewards.persistence.mapper.RewardsReadOnlyMapper;
import com.inttra.mercury.rewards.service.RewardsServiceTest;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.mockito.Mock;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.SecurityContext;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Test for Network Participant Resource
 */
public class GlobalCompanyServiceTest {

    @Mock
    private static GlobalCompanyRepository repository = mock(GlobalCompanyRepository.class);
    private static GlobalCompanyResource resource;
    private static GlobalCompanyService service;
    private static SecurityContext securityContext = mock(SecurityContext.class);
    private static GlobalCompanyInttraService inttraService = mock(GlobalCompanyInttraService.class);
    private static NetworkParticipantService networkParticipantService = mock(NetworkParticipantService.class);
    private static NetworkParticipantDao npDao;
    private static NetworkParticipant networkParticipant;

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Arrays.asList(InttraGlobalCompanyMapper.class, NetworkParticipantMapper.class, InttraCompanyMapper.class),
            Collections.emptyList(),
            ServiceName.NETWORK_PARTICIPANT
    );

    @BeforeClass
    public static void before() {
        npDao = databaseRule.getInstance(NetworkParticipantDao.class);
        networkParticipant = npDao.addNetworkParticipant(buildNetworkParticipant(1234));
        service = new GlobalCompanyService(repository,inttraService,npDao);
        resource = new GlobalCompanyResource(service,networkParticipantService);
    }

    @Test
    public void mapGlobalCompanyId() throws Exception {
        NetworkParticipant networkParticipantNew = NetworkParticipant.builder().id(networkParticipant.getId())
                    .lastModifiedBy("00009")
                    .lastModifiedDateUtc(new Date()).globalId("1234").build();
        service.mapGlobalCompany(networkParticipant,networkParticipantNew);
        NetworkParticipant networkParticipantAfterUpdate = npDao.getNetworkParticipantById(networkParticipantNew.getId());
        assertEquals("1234",networkParticipantAfterUpdate.getGlobalId());
    }

    @Test
    public void unMapGlobalCompanyId() throws Exception {
        NetworkParticipant networkParticipantNew = NetworkParticipant.builder().id(networkParticipant.getId())
                .lastModifiedBy("00009")
                .lastModifiedDateUtc(new Date()).globalId("1234").build();
        npDao.updateGlobalId(networkParticipantNew);
        networkParticipantNew.setGlobalId(null);
        service.mapGlobalCompany(networkParticipant,networkParticipantNew);
        NetworkParticipant networkParticipantAfterUpdate = npDao.getNetworkParticipantById(networkParticipantNew.getId());
        assertEquals(null,networkParticipantAfterUpdate.getGlobalId());
    }

    protected static NetworkParticipant buildNetworkParticipant(int inttraCompanyId) {
        Address address = Address.builder().city("Parsippany").subdivision("New Jersey").country("United States").build();

        List<Address> addresses = new ArrayList<>();
        addresses.add(address);

        Contact contact = Contact.builder().firstName("firstName").surname("surName").emailAddress("a@b.com").department("Shipping")
                .fax("+1 111 111 1111").primaryPhone("+1 111 111 1111").mobilePhone("+1 111 111 1111").preferredLanguage("English")
                .lastModifiedBy("Admin").build();

        ParticipantModule participantModule = ParticipantModule.builder().module("Booking").migrated(1).build();
        List<ParticipantModule> participantModules = Arrays.asList(participantModule);

        Identifier<NetworkParticipantIdentifierType> networkParticipantIdentifierTypeIdentifier1 = new Identifier<>();
        networkParticipantIdentifierTypeIdentifier1.setType(NetworkParticipantIdentifierType.inttraCompanyId);
        networkParticipantIdentifierTypeIdentifier1.setLastModifiedBy("Admin");
        networkParticipantIdentifierTypeIdentifier1.setValue("123456");
        networkParticipantIdentifierTypeIdentifier1.setEffectiveFromUtc(Date.from(Instant.now()));
        Identifier<NetworkParticipantIdentifierType> networkParticipantIdentifierTypeIdentifier2 = new Identifier<NetworkParticipantIdentifierType>();
        networkParticipantIdentifierTypeIdentifier2.setType(NetworkParticipantIdentifierType.scacCode);
        networkParticipantIdentifierTypeIdentifier2.setLastModifiedBy("Admin");
        networkParticipantIdentifierTypeIdentifier2.setValue("789012");
        networkParticipantIdentifierTypeIdentifier2.setEffectiveFromUtc(Date.from(Instant.now()));
        Identifier<NetworkParticipantIdentifierType> networkParticipantIdentifierTypeIdentifier3 = new Identifier<NetworkParticipantIdentifierType>();
        networkParticipantIdentifierTypeIdentifier3.setType(NetworkParticipantIdentifierType.carrierId);
        networkParticipantIdentifierTypeIdentifier3.setLastModifiedBy("Admin");
        networkParticipantIdentifierTypeIdentifier3.setValue("Fred");
        networkParticipantIdentifierTypeIdentifier3.setEffectiveFromUtc(Date.from(Instant.now()));
        Identifier<NetworkParticipantIdentifierType> networkParticipantIdentifierTypeIdentifier4 = new Identifier<NetworkParticipantIdentifierType>();
        networkParticipantIdentifierTypeIdentifier4.setType(NetworkParticipantIdentifierType.externalCompanyId);
        networkParticipantIdentifierTypeIdentifier4.setLastModifiedBy("Admin");
        networkParticipantIdentifierTypeIdentifier4.setValue("001");
        networkParticipantIdentifierTypeIdentifier4.setEffectiveFromUtc(Date.from(Instant.now()));

        List<Identifier<NetworkParticipantIdentifierType>> identifiers = new ArrayList<>();
        identifiers.add(networkParticipantIdentifierTypeIdentifier1);
        identifiers.add(networkParticipantIdentifierTypeIdentifier2);
        identifiers.add(networkParticipantIdentifierTypeIdentifier3);
        identifiers.add(networkParticipantIdentifierTypeIdentifier4);

        NetworkFunction networkFunction = NetworkFunction.builder().functionCode(NetworkFunctionCodeType.Carrier_VO).build();
        List<NetworkFunction> networkFunctions = new ArrayList<>();
        networkFunctions.add(networkFunction);

        NetworkParticipant np = new NetworkParticipant();
        np.setName("name"+inttraCompanyId);
        np.setAddress(addresses);
        np.setContact(contact);
        np.setIdentifier(identifiers);
        np.setNetworkFunction(networkFunctions);
        np.setModuleStatus(participantModules);
        np.setStatus("Active");
        np.setRegistered(true);
        np.setInttraCompanyId(inttraCompanyId);
        return np;
    }
}
