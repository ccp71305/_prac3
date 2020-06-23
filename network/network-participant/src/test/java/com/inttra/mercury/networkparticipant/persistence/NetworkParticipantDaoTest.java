package com.inttra.mercury.networkparticipant.persistence;

import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.networkparticipant.model.*;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.NetworkParticipantMapper;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.io.IOException;
import java.text.ParseException;
import java.time.Instant;
import java.util.*;

import static com.google.common.primitives.Ints.asList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;


/**
 * NetworkParticipantDaoTest - Test class for Network Participant Persistence via NetworkParticipantDao
 */
@Category(IntegrationTest.class)
public class NetworkParticipantDaoTest {

    private static List<Integer> npIds = null;

    @Test
    public void upsertNetworkParticipant() throws Exception {
    }

    private static NetworkParticipantDao persistenceLayer;

    @ClassRule
    public static GuiceDatabaseRule databaseRule = new GuiceDatabaseRule(
            Collections.singleton(NetworkParticipantMapper.class),
            Collections.emptyList(),
            ServiceName.NETWORK_PARTICIPANT
    );

    @AfterClass
    public static void after() {
        for (Integer npId : npIds) {
            persistenceLayer.deleteNetworkParticipant(npId);
        }
    }

    @BeforeClass
    public static void before() {
        persistenceLayer = databaseRule.getInstance(NetworkParticipantDao.class);
        npIds = new ArrayList<>();
    }

    @Test
    public void getNetworkParticipantbyId() throws Exception {
        NetworkParticipant networkParticipant1 = addNetworkParticipant("Sample Corporation");

        final NetworkParticipant networkParticipant = persistenceLayer.getNetworkParticipantById(networkParticipant1.getId());
        final int networkParticipantId = networkParticipant.getId();
        assertEquals(networkParticipant1.getId(), networkParticipantId);
    }

    @Test
    public void getNetworkParticipantsByIds() throws Exception {
        NetworkParticipant networkParticipant1 = addNetworkParticipant("Sample Corporation1");
        NetworkParticipant networkParticipant2 = addNetworkParticipant("Sample Corporation2");
        addNetworkParticipant("Sample Corporation3");

        final List<NetworkParticipant> networkParticipants = persistenceLayer.getNetworkParticipants(asList(networkParticipant1.getId(), networkParticipant2.getId()));
        assertThat(networkParticipants).hasSize(2);

        assertThat(networkParticipants.get(0).getId()).isEqualTo(networkParticipant1.getId());
        assertThat(networkParticipants.get(1).getId()).isEqualTo(networkParticipant2.getId());
    }

    @Test
    public void getNetworkParticipant() throws Exception {
        NetworkParticipant networkParticipant1 = addNetworkParticipant("testget");

        NetworkFunction networkFunction = NetworkFunction.builder().functionCode(NetworkFunctionCodeType.Carrier_VO).build();
        List<NetworkFunction> networkFunctions = new ArrayList<>();
        networkFunctions.add(networkFunction);

        NetworkParticipant np = new NetworkParticipant();
        np.setName("testget");
        np.setNetworkFunction(networkFunctions);

        List<NetworkParticipant> networkParticipants = persistenceLayer.getNetworkParticipant(null,null,null,null, "testget",
        null, networkFunctions, null, true);

        System.out.println(networkParticipants.size());
        NetworkParticipant actualNetworkParticipant = networkParticipants.get(0);
        assertEquals(networkParticipant1.getId(), actualNetworkParticipant.getId());
        System.out.println(actualNetworkParticipant.getModuleStatus().get(0).getMigrated());
        assertThat(actualNetworkParticipant.isRegistered()).isTrue();
    }

    @Test
    public void getHeadquarterNetworkParticipantByNameWildcard() throws Exception {
        NetworkParticipant participant = buildNetworkParticipant("Nike Global");
        participant.setHeadquarter(true);
        final NetworkParticipant networkParticipant = persistenceLayer.addNetworkParticipant(participant);
        npIds.add(networkParticipant.getId());

        NetworkParticipant searchBy = new NetworkParticipant();
        searchBy.setName("Nike%");
        searchBy.setHeadquarter(true);
        List<NetworkParticipant> networkParticipants = persistenceLayer.getNetworkParticipant(null,null,null,null, "Nike%",
                null, null, null, true);
        assertThat(networkParticipants).hasSize(1);
        NetworkParticipant matchingParticipant = networkParticipants.get(0);
        assertThat(matchingParticipant.getName()).isEqualTo(participant.getName());
        assertThat(matchingParticipant.isHeadquarter()).isTrue();
    }

    @Test
    public void getAllNetworkParticipants() throws Exception {
        final List<NetworkParticipant> networkParticipants = persistenceLayer.getAllActiveNetworkParticipants();

        NetworkParticipant networkParticipant1 = addNetworkParticipant("Sample Corporation");

        final List<NetworkParticipant> networkParticipants1 = persistenceLayer.getAllActiveNetworkParticipants();
        assertEquals(networkParticipants.size()+1, networkParticipants1.size());
    }

    @Test
    public void addNetworkParticipantTest() throws Exception {
        addNetworkParticipant("Sample Corporation");
    }

    private NetworkParticipant addNetworkParticipant(String name) throws IOException, ParseException {
        NetworkParticipant participant = buildNetworkParticipant(name);
        final NetworkParticipant networkParticipant = persistenceLayer.addNetworkParticipant(participant);
        npIds.add(networkParticipant.getId());

        assertTrue(networkParticipant.getId() != 0);
        return participant;
    }

    @Test
    public void deleteNetworkParticipant() throws Exception {
        NetworkParticipant networkParticipant = addNetworkParticipant("Sample Corporation");
        assertTrue(persistenceLayer.deleteNetworkParticipant(networkParticipant.getId()) != 0);
    }

    @Test
    public void updateNetworkParticipant() throws Exception {
        NetworkParticipant networkParticipant = addNetworkParticipant("Sample Corporation");

        networkParticipant.setName("Sample Update");
        NetworkParticipant networkParticipant1 = persistenceLayer.upsertNetworkParticipant(networkParticipant);
        assertEquals("Sample Update" , networkParticipant1.getName());
    }

    protected static NetworkParticipant buildNetworkParticipant(String name) {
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
        np.setName(name);
        np.setAddress(addresses);
        np.setContact(contact);
        np.setIdentifier(identifiers);
        np.setNetworkFunction(networkFunctions);
        np.setModuleStatus(participantModules);
        np.setStatus("Active");
        np.setRegistered(true);
        np.setInttraCompanyId(123456);
        return np;
    }

}
