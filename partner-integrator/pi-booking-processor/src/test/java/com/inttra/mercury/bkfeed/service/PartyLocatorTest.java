package com.inttra.mercury.bkfeed.service;

import com.inttra.mercury.booking.model.Common.Artifacts.Address;
import com.inttra.mercury.booking.model.Common.Artifacts.Country;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.SimpleParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.common.networkservices.alias.ParticipantsAliasService;
import com.inttra.mercury.common.networkservices.alias.model.Alias;
import com.inttra.mercury.common.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.common.networkservices.participant.model.NetworkParticipant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PartyLocatorTest {

    @Mock
    private NetworkParticipantService networkParticipantService;

    @Mock
    private ParticipantsAliasService aliasService;

    private PartyLocator partyLocator;

    @BeforeEach
    public void setUp() {
        partyLocator = new PartyLocator(networkParticipantService, aliasService);
    }

    @Test
    public void testFindNetworkParticipant_Success() {
        // Arrange
        String inttraCompanyId = "COMPANY123";
        NetworkParticipant expectedParticipant = createNetworkParticipant(inttraCompanyId, "Test Company", "SCAC");

        when(networkParticipantService.getByInttraCompanyId(inttraCompanyId))
                .thenReturn(Optional.of(expectedParticipant));

        // Act
        Optional<NetworkParticipant> result = partyLocator.findNetworkParticipant(inttraCompanyId);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(expectedParticipant, result.get());
        verify(networkParticipantService).getByInttraCompanyId(inttraCompanyId);
    }

    @Test
    public void testFindNetworkParticipant_NotFound() {
        // Arrange
        String inttraCompanyId = "UNKNOWN";
        when(networkParticipantService.getByInttraCompanyId(inttraCompanyId))
                .thenReturn(Optional.empty());

        // Act
        Optional<NetworkParticipant> result = partyLocator.findNetworkParticipant(inttraCompanyId);

        // Assert
        assertFalse(result.isPresent());
        verify(networkParticipantService).getByInttraCompanyId(inttraCompanyId);
    }

    @Test
    public void testResolveParty_WithNullParty() {
        // Act
        TransactionParty result = partyLocator.resolveParty(null, "OWNER123");

        // Assert
        assertNull(result);
        verifyNoInteractions(networkParticipantService);
        verifyNoInteractions(aliasService);
    }

    @Test
    public void testResolveParty_WithPartyId() {
        // Arrange
        SimpleParty party = SimpleParty.builder()
                .partyId("COMPANY123")
                .partyRole(PartyRole.Shipper)
                .build();

        NetworkParticipant participant = createNetworkParticipant("COMPANY123", "Shipper Inc", "SHPR");
        when(networkParticipantService.getByInttraCompanyId("COMPANY123"))
                .thenReturn(Optional.of(participant));

        // Act
        TransactionParty result = partyLocator.resolveParty(party, "OWNER123");

        // Assert
        assertNotNull(result);
        assertEquals(PartyRole.Shipper.toString(), result.getPartyRole());
        assertEquals("COMPANY123", result.getPartyINTTRACompanyId());
        assertEquals("Shipper Inc", result.getPartyName1());
        assertEquals("SHPR", result.getPartyScac());
        verify(networkParticipantService).getByInttraCompanyId("COMPANY123");
    }

    @Test
    public void testResolveParty_WithCarrierScac_FoundByScac() {
        // Arrange
        SimpleParty party = SimpleParty.builder()
                .partyAlias("MAEU")
                .partyRole(PartyRole.Carrier)
                .build();

        NetworkParticipant carrier = createNetworkParticipant("CARRIER123", "Maersk Line", "MAEU");
        when(networkParticipantService.getByScacCode("MAEU"))
                .thenReturn(Optional.of(carrier));

        // Act
        TransactionParty result = partyLocator.resolveParty(party, "OWNER123");

        // Assert
        assertNotNull(result);
        assertEquals(PartyRole.Carrier.toString(), result.getPartyRole());
        assertEquals("CARRIER123", result.getPartyINTTRACompanyId());
        assertEquals("Maersk Line", result.getPartyName1());
        assertEquals("MAEU", result.getPartyScac());
        verify(networkParticipantService).getByScacCode("MAEU");
        verifyNoMoreInteractions(aliasService);
    }

    @Test
    public void testResolveParty_WithCarrierScac_NotFoundByScac_FallbackToAlias() {
        // Arrange
        SimpleParty party = SimpleParty.builder()
                .partyAlias("CUSTOM_ALIAS")
                .partyRole(PartyRole.Carrier)
                .build();

        NetworkParticipant owner = createNetworkParticipant("OWNER123", "Owner Company", "OWNR");
        NetworkParticipant aliasTarget = createNetworkParticipant("TARGET123", "Target Carrier", "TCAR");
        Alias alias = createAlias("CUSTOM_ALIAS", 1, 2);

        when(networkParticipantService.getByScacCode("CUSTOM_ALIAS"))
                .thenReturn(Optional.empty());
        when(networkParticipantService.getByInttraCompanyId("OWNER123"))
                .thenReturn(Optional.of(owner));
        when(aliasService.getByAliasName("CUSTOM_ALIAS", 1))
                .thenReturn(Optional.of(alias));
        when(networkParticipantService.getByNetworkParticipantId(2))
                .thenReturn(Optional.of(aliasTarget));

        // Act
        TransactionParty result = partyLocator.resolveParty(party, "OWNER123");

        // Assert
        assertNotNull(result);
        assertEquals(PartyRole.Carrier.toString(), result.getPartyRole());
        assertEquals("TARGET123", result.getPartyINTTRACompanyId());
        assertEquals("Target Carrier", result.getPartyName1());
        verify(networkParticipantService).getByScacCode("CUSTOM_ALIAS");
        verify(networkParticipantService).getByInttraCompanyId("OWNER123");
        verify(aliasService).getByAliasName("CUSTOM_ALIAS", 1);
        verify(networkParticipantService).getByNetworkParticipantId(2);
    }

    @Test
    public void testResolveParty_WithNonCarrierAlias() {
        // Arrange
        SimpleParty party = SimpleParty.builder()
                .partyAlias("CONSIGNEE_ALIAS")
                .partyRole(PartyRole.Consignee)
                .build();

        NetworkParticipant owner = createNetworkParticipant("OWNER123", "Owner Company", "OWNR");
        NetworkParticipant aliasTarget = createNetworkParticipant("CONSIGNEE456", "Consignee Inc", "CNSE");
        Alias alias = createAlias("CONSIGNEE_ALIAS", 1, 3);

        when(networkParticipantService.getByInttraCompanyId("OWNER123"))
                .thenReturn(Optional.of(owner));
        when(aliasService.getByAliasName("CONSIGNEE_ALIAS", 1))
                .thenReturn(Optional.of(alias));
        when(networkParticipantService.getByNetworkParticipantId(3))
                .thenReturn(Optional.of(aliasTarget));

        // Act
        TransactionParty result = partyLocator.resolveParty(party, "OWNER123");

        // Assert
        assertNotNull(result);
        assertEquals(PartyRole.Consignee.toString(), result.getPartyRole());
        assertEquals("CONSIGNEE456", result.getPartyINTTRACompanyId());
        assertEquals("Consignee Inc", result.getPartyName1());
        verify(networkParticipantService).getByInttraCompanyId("OWNER123");
        verify(aliasService).getByAliasName("CONSIGNEE_ALIAS", 1);
        verify(networkParticipantService).getByNetworkParticipantId(3);
    }

    @Test
    public void testResolveParty_WithBlankPartyIdAndAlias() {
        // Arrange
        SimpleParty party = SimpleParty.builder()
                .partyId("")
                .partyAlias("")
                .partyRole(PartyRole.Shipper)
                .build();

        // Act
        TransactionParty result = partyLocator.resolveParty(party, "OWNER123");

        // Assert
        assertNull(result);
        verifyNoInteractions(networkParticipantService);
        verifyNoInteractions(aliasService);
    }

    @Test
    public void testResolveInttraCompanyId_Success() {
        // Arrange
        NetworkParticipant participant = createNetworkParticipant("COMPANY123", "Test Company", "TSCM");

        when(networkParticipantService.getByInttraCompanyId("COMPANY123"))
                .thenReturn(Optional.of(participant));

        // Act
        TransactionParty result = partyLocator.resolveInttraCompanyId(PartyRole.Shipper, "COMPANY123");

        // Assert
        assertNotNull(result);
        assertEquals(PartyRole.Shipper.toString(), result.getPartyRole());
        assertEquals("COMPANY123", result.getPartyINTTRACompanyId());
        assertEquals("Test Company", result.getPartyName1());
        assertEquals("TSCM", result.getPartyScac());
        verify(networkParticipantService).getByInttraCompanyId("COMPANY123");
    }

    @Test
    public void testResolveInttraCompanyId_NotFound() {
        // Arrange
        when(networkParticipantService.getByInttraCompanyId("UNKNOWN"))
                .thenReturn(Optional.empty());

        // Act
        TransactionParty result = partyLocator.resolveInttraCompanyId(PartyRole.Shipper, "UNKNOWN");

        // Assert
        assertNull(result);
        verify(networkParticipantService).getByInttraCompanyId("UNKNOWN");
    }

    @Test
    public void testResolveInttraCompanyId_WithAddress() {
        // Arrange
        NetworkParticipant participant = createNetworkParticipantWithAddress(
                "COMPANY123", "Test Company", "TSCM",
                "New York", "10001", "NY", "123 Main St", "Suite 100", "Floor 5", "USA"
        );

        when(networkParticipantService.getByInttraCompanyId("COMPANY123"))
                .thenReturn(Optional.of(participant));

        // Act
        TransactionParty result = partyLocator.resolveInttraCompanyId(PartyRole.Shipper, "COMPANY123");

        // Assert
        assertNotNull(result);
        assertNotNull(result.getAddress());
        assertEquals("New York", result.getAddress().getCity());
        assertEquals("10001", result.getAddress().getPostalCode());
        assertEquals("NY", result.getAddress().getState());
        assertEquals("123 Main St", result.getAddress().getUnstructuredAddress01());
        assertEquals("Suite 100", result.getAddress().getUnstructuredAddress02());
        assertEquals("Floor 5", result.getAddress().getUnstructuredAddress03());
        assertEquals("USA", result.getAddress().getCountry().getCountryName());
    }

    @Test
    public void testResolveInttraCompanyId_WithNullAddress() {
        // Arrange
        NetworkParticipant participant = createNetworkParticipant("COMPANY123", "Test Company", "TSCM");
        participant.setAddress(null);

        when(networkParticipantService.getByInttraCompanyId("COMPANY123"))
                .thenReturn(Optional.of(participant));

        // Act
        TransactionParty result = partyLocator.resolveInttraCompanyId(PartyRole.Shipper, "COMPANY123");

        // Assert
        assertNotNull(result);
        assertNull(result.getAddress());
    }

    @Test
    public void testResolveInttraCompanyId_WithEmptyAddressList() {
        // Arrange
        NetworkParticipant participant = createNetworkParticipant("COMPANY123", "Test Company", "TSCM");
        participant.setAddress(Collections.emptyList());

        when(networkParticipantService.getByInttraCompanyId("COMPANY123"))
                .thenReturn(Optional.of(participant));

        // Act
        TransactionParty result = partyLocator.resolveInttraCompanyId(PartyRole.Shipper, "COMPANY123");

        // Assert
        assertNotNull(result);
        assertNull(result.getAddress());
    }

    @Test
    public void testResolveCarrierScac_NotFound() {
        // Arrange
        SimpleParty party = SimpleParty.builder()
                .partyAlias("UNKN")
                .partyRole(PartyRole.Carrier)
                .build();

        when(networkParticipantService.getByScacCode("UNKN"))
                .thenReturn(Optional.empty());
        when(networkParticipantService.getByInttraCompanyId(anyString()))
                .thenReturn(Optional.empty());

        // Act
        TransactionParty result = partyLocator.resolveParty(party, "OWNER123");

        // Assert
        assertNull(result);
        verify(networkParticipantService).getByScacCode("UNKN");
    }

    @Test
    public void testResolveAlias_OwnerNotFound() {
        // Arrange
        SimpleParty party = SimpleParty.builder()
                .partyAlias("ALIAS123")
                .partyRole(PartyRole.Shipper)
                .build();

        when(networkParticipantService.getByInttraCompanyId("OWNER123"))
                .thenReturn(Optional.empty());

        // Act
        TransactionParty result = partyLocator.resolveParty(party, "OWNER123");

        // Assert
        assertNull(result);
        verify(networkParticipantService).getByInttraCompanyId("OWNER123");
        verifyNoInteractions(aliasService);
    }

    @Test
    public void testResolveAlias_AliasNotFound() {
        // Arrange
        SimpleParty party = SimpleParty.builder()
                .partyAlias("UNKNOWN_ALIAS")
                .partyRole(PartyRole.Consignee)
                .build();

        NetworkParticipant owner = createNetworkParticipant("OWNER123", "Owner Company", "OWNR");

        when(networkParticipantService.getByInttraCompanyId("OWNER123"))
                .thenReturn(Optional.of(owner));
        when(aliasService.getByAliasName("UNKNOWN_ALIAS", 1))
                .thenReturn(Optional.empty());

        // Act
        TransactionParty result = partyLocator.resolveParty(party, "OWNER123");

        // Assert
        assertNull(result);
        verify(networkParticipantService).getByInttraCompanyId("OWNER123");
        verify(aliasService).getByAliasName("UNKNOWN_ALIAS", 1);
    }

    @Test
    public void testResolveAlias_ParticipantNotFoundByRefId() {
        // Arrange
        SimpleParty party = SimpleParty.builder()
                .partyAlias("ALIAS123")
                .partyRole(PartyRole.Shipper)
                .build();

        NetworkParticipant owner = createNetworkParticipant("OWNER123", "Owner Company", "OWNR");
        Alias alias = createAlias("ALIAS123", 1, 99);

        when(networkParticipantService.getByInttraCompanyId("OWNER123"))
                .thenReturn(Optional.of(owner));
        when(aliasService.getByAliasName("ALIAS123", 1))
                .thenReturn(Optional.of(alias));
        when(networkParticipantService.getByNetworkParticipantId(99))
                .thenReturn(Optional.empty());

        // Act
        TransactionParty result = partyLocator.resolveParty(party, "OWNER123");

        // Assert
        assertNull(result);
        verify(networkParticipantService).getByInttraCompanyId("OWNER123");
        verify(aliasService).getByAliasName("ALIAS123", 1);
        verify(networkParticipantService).getByNetworkParticipantId(99);
    }

    @Test
    public void testResolveAlias_WithAddressContainingNulls() {
        // Arrange
        SimpleParty party = SimpleParty.builder()
                .partyAlias("ALIAS123")
                .partyRole(PartyRole.Shipper)
                .build();

        NetworkParticipant owner = createNetworkParticipant("OWNER123", "Owner Company", "OWNR");
        NetworkParticipant target = createNetworkParticipant("TARGET123", "Target Company", "TRGT");
        
        // Add list with null addresses
        com.inttra.mercury.common.networkservices.participant.model.Address addr = new com.inttra.mercury.common.networkservices.participant.model.Address();
        addr.setCity("Test City");
        target.setAddress(Arrays.asList(null, addr));
        
        Alias alias = createAlias("ALIAS123", 1, 2);

        when(networkParticipantService.getByInttraCompanyId("OWNER123"))
                .thenReturn(Optional.of(owner));
        when(aliasService.getByAliasName("ALIAS123", 1))
                .thenReturn(Optional.of(alias));
        when(networkParticipantService.getByNetworkParticipantId(2))
                .thenReturn(Optional.of(target));

        // Act
        TransactionParty result = partyLocator.resolveParty(party, "OWNER123");

        // Assert
        assertNotNull(result);
        assertNotNull(result.getAddress());
        assertEquals("Test City", result.getAddress().getCity());
    }

    // Helper methods

    private NetworkParticipant createNetworkParticipant(String inttraId, String name, String scac) {
        NetworkParticipant participant = new NetworkParticipant();
        participant.setId(1);
        participant.setInttraCompanyId(inttraId);
        participant.setName1(name);
        participant.setName2(name + " Ltd");
        participant.setScacCode(scac);
        return participant;
    }

    private NetworkParticipant createNetworkParticipantWithAddress(
            String inttraId, String name, String scac,
            String city, String postalCode, String state,
            String street1, String street2, String street3, String country) {
        
        NetworkParticipant participant = createNetworkParticipant(inttraId, name, scac);
        
        com.inttra.mercury.common.networkservices.participant.model.Address address = 
                new com.inttra.mercury.common.networkservices.participant.model.Address();
        address.setCity(city);
        address.setPostalCode(postalCode);
        address.setSubdivision(state);
        address.setStreet1(street1);
        address.setStreet2(street2);
        address.setStreet3(street3);
        address.setCountry(country);
        
        participant.setAddress(Collections.singletonList(address));
        return participant;
    }

    private Alias createAlias(String aliasName, int ownerId, int refId) {
        Alias alias = new Alias();
        alias.setAlias(aliasName);
        alias.setOwnerId(ownerId);
        alias.setRefId(refId);
        return alias;
    }
}
