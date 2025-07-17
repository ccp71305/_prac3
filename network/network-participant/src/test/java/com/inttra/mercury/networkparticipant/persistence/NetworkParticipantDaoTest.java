package com.inttra.mercury.networkparticipant.persistence;

import com.inttra.mercury.base.GuiceDatabaseRule;
import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.db.migration.ServiceName;
import com.inttra.mercury.model.Identifier;
import com.inttra.mercury.networkparticipant.model.Address;
import com.inttra.mercury.networkparticipant.model.Contact;
import com.inttra.mercury.networkparticipant.model.NetworkFunction;
import com.inttra.mercury.networkparticipant.model.NetworkFunctionCodeType;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantIdentifierType;
import com.inttra.mercury.networkparticipant.model.NetworkParticipantSearchAttributes;
import com.inttra.mercury.networkparticipant.model.ParticipantModule;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.NetworkParticipantMapper;
import com.inttra.mercury.networkparticipant.persistence.mapper.aurora.NetworkParticipantReadOnlyMapper;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import java.io.IOException;
import java.text.ParseException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.google.common.primitives.Ints.asList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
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
            Arrays.asList(NetworkParticipantMapper.class, NetworkParticipantReadOnlyMapper.class),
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
        String npName = "testName_"+ UUID.randomUUID().toString().substring(0, 5);
        NetworkParticipant networkParticipant1 = addNetworkParticipant(npName);

        NetworkFunction networkFunction = NetworkFunction.builder().functionCode(NetworkFunctionCodeType.Carrier_VO).build();
        List<NetworkFunction> networkFunctions = new ArrayList<>();
        networkFunctions.add(networkFunction);

        NetworkParticipantSearchAttributes networkParticipantSearchAttributes = NetworkParticipantSearchAttributes.builder()
                .name(npName)
                .matchExactName(true)
                .includeInactive(false)
                .networkFunctions(networkFunctions)
                .build();
        List<NetworkParticipant> networkParticipants = persistenceLayer.getNetworkParticipant(networkParticipantSearchAttributes);

        NetworkParticipant actualNetworkParticipant = networkParticipants.get(0);
        assertEquals(networkParticipant1.getId(), actualNetworkParticipant.getId());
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
        List<NetworkParticipant> networkParticipants = persistenceLayer.getNetworkParticipant(NetworkParticipantSearchAttributes.builder()
                .name("Nike")
                .matchExactName(false)
                .includeInactive(false)
                .build());
        assertThat(networkParticipants).hasSize(1);
        NetworkParticipant matchingParticipant = networkParticipants.get(0);
        assertThat(matchingParticipant.getName()).isEqualTo(participant.getName());
        assertThat(matchingParticipant.isHeadquarter()).isTrue();
    }

    @Test
    public void searchNetworkParticipant_MatchExactName() throws IOException, ParseException {
        String npName1 = UUID.randomUUID().toString().substring(0, 10);
        String npName2 = npName1.substring(0,5);

        NetworkParticipant networkParticipant1 = addNetworkParticipant(npName1);
        NetworkParticipant networkParticipant2 = addNetworkParticipant(npName2);

        List<NetworkParticipant> networkParticipantWithOutExactMatch = persistenceLayer.getNetworkParticipant(NetworkParticipantSearchAttributes.builder()
                .name(npName2)
                .matchExactName(false)
                .includeInactive(false)
                .build());

        assertNotNull(networkParticipantWithOutExactMatch);
        assertEquals(2, networkParticipantWithOutExactMatch.size());
        List<Integer> networkParticipantIdList = networkParticipantWithOutExactMatch.stream().map(NetworkParticipant::getId).collect(Collectors.toList());
        assertTrue(networkParticipantIdList.contains(networkParticipant1.getId()));
        assertTrue(networkParticipantIdList.contains(networkParticipant2.getId()));


        List<NetworkParticipant> networkParticipantWithExactMatch = persistenceLayer.getNetworkParticipant(NetworkParticipantSearchAttributes.builder()
                .name(npName2)
                .matchExactName(true)
                .includeInactive(false)
                .build());

        assertNotNull(networkParticipantWithExactMatch);
        assertEquals(1, networkParticipantWithExactMatch.size());
        networkParticipantIdList = networkParticipantWithExactMatch.stream().map(NetworkParticipant::getId).collect(Collectors.toList());
        assertFalse(networkParticipantIdList.contains(networkParticipant1.getId()));
        assertTrue(networkParticipantIdList.contains(networkParticipant2.getId()));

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

    @Test
    public void upsertNetworkIdentifier() throws Exception {
        Identifier<NetworkParticipantIdentifierType> identifier =
                Identifier.<NetworkParticipantIdentifierType>builder()
                        .parentId(125)
                        .type(NetworkParticipantIdentifierType.scacCode)
                        .value("MSCU")
                        .effectiveFromUtc(Date.from(Instant.now()))
                        .build();
        persistenceLayer.upsertNetworkIdentifier(identifier);
    }

    @Test
    public void updateNetworkParticipantWithGlobalId() throws Exception {
        NetworkParticipant networkParticipant = addNetworkParticipant("Sample Corporation");
        networkParticipant.setGlobalId("12345");
        networkParticipant.setName("Sample Update");
        persistenceLayer.updateGlobalId(networkParticipant);
        NetworkParticipant updatedNP = persistenceLayer.getNetworkParticipantById(networkParticipant.getId());
        assertEquals("12345" , updatedNP.getGlobalId());
    }

    protected static NetworkParticipant buildNetworkParticipant(String name) {
        Address address = Address.builder().city("Parsippany").subdivision("New Jersey").country("United States").type(Address.AddressType.Primary).build();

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

    @Test
    public void updateCompanyStatus() throws Exception {
        NetworkParticipant networkParticipant = addNetworkParticipant("Sample Corporation");
        networkParticipant.setName("Sample Update");
        networkParticipant.setStatus("Inactive");
        persistenceLayer.upsertNetworkParticipant(networkParticipant);
        networkParticipant = persistenceLayer.getNetworkParticipantById(networkParticipant.getId());
        assertEquals("Inactive" , networkParticipant.getStatus());
    }

    @Test(expected = IllegalArgumentException.class)
    public void addNetworkParticipant_withScacForNonCarrier_shouldFail() throws Exception {
        NetworkParticipant participant = buildNetworkParticipant("NonCarrier SCAC");
        // Remove carrier function, keep SCAC
        participant.setNetworkFunction(Collections.emptyList());
        participant.getIdentifier().stream()
            .filter(i -> i.getType() == NetworkParticipantIdentifierType.scacCode)
            .forEach(i -> i.setValue("AB12"));
        persistenceLayer.addNetworkParticipant(participant);
    }

    @Test(expected = IllegalArgumentException.class)
    public void addNetworkParticipant_withScacTooLong_shouldFail() throws Exception {
        NetworkParticipant participant = buildNetworkParticipant("Long SCAC");
        participant.getIdentifier().stream()
            .filter(i -> i.getType() == NetworkParticipantIdentifierType.scacCode)
            .forEach(i -> i.setValue("A".repeat(36)));
        participant.setNetworkFunction(Collections.singletonList(NetworkFunction.builder().functionCode(NetworkFunctionCodeType.Carrier_VO).build()));
        persistenceLayer.addNetworkParticipant(participant);
    }

    @Test
    public void addNetworkParticipant_scacConvertedToUppercase() throws Exception {
        NetworkParticipant participant = buildNetworkParticipant("Lowercase SCAC");
        participant.getIdentifier().stream()
            .filter(i -> i.getType() == NetworkParticipantIdentifierType.scacCode)
            .forEach(i -> i.setValue("ab12"));
        participant.setNetworkFunction(Collections.singletonList(NetworkFunction.builder().functionCode(NetworkFunctionCodeType.Carrier_VO).build()));
        NetworkParticipant np = persistenceLayer.addNetworkParticipant(participant);
        npIds.add(np.getId());
        assertTrue(np.getIdentifier().stream().anyMatch(i -> i.getType() == NetworkParticipantIdentifierType.scacCode && i.getValue().equals("AB12")));
    }
}