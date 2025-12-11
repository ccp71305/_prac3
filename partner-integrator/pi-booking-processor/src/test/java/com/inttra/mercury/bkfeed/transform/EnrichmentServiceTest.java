package com.inttra.mercury.bkfeed.transform;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.inttra.mercury.bkfeed.service.PartyLocator;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.Common.Artifacts.Charge;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.EquipmentHaulage;
import com.inttra.mercury.booking.model.Common.Artifacts.HaulagePoint;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Artifacts.TransportLeg;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.EquipmentSizeCode;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.SimpleParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.EquipmentSizeCodeType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PackageType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.common.networkservices.geography.GeographyService;
import com.inttra.mercury.common.networkservices.referencedata.ReferenceDataService;
import com.inttra.mercury.common.networkservices.referencedata.model.PackageTypeCodeType;

@ExtendWith(MockitoExtension.class)
public class EnrichmentServiceTest {

    @Mock
    private GeographyService geographyService;

    @Mock
    private ReferenceDataService referenceDataService;

    @Mock
    private PartyLocator partyLocator;

    @Mock
    private Contract contract;

    private EnrichmentService enrichmentService;

    @BeforeEach
    public void setUp() {
        enrichmentService = new EnrichmentService(geographyService, referenceDataService, partyLocator);
    }

    @Test
    public void testGetEnrichedAttributes_WithCarrierStatus_ReturnsEnrichedAttributes() {
        // Arrange
        when(contract.getBookingStateValue()).thenReturn(BookingState.CONFIRM);
        when(contract.getCarrier()).thenReturn(createTransactionParty("CARRIER123", PartyRole.Carrier));
        when(contract.getParties()).thenReturn(new ArrayList<>());
        when(contract.getTransactionLocations()).thenReturn(new ArrayList<>());
        when(contract.getTransactionParties()).thenReturn(new ArrayList<>());
        when(contract.calcEquipment()).thenReturn(new ArrayList<>());
        when(contract.calcPackageDetails()).thenReturn(new ArrayList<>());
        when(contract.calcTrasnportLegs()).thenReturn(new ArrayList<>());

        TransactionParty carrierParty = createTransactionParty("CARRIER123", PartyRole.Carrier);
        when(partyLocator.resolveParty(any(TransactionParty.class), anyString())).thenReturn(carrierParty);

        // Act
        EnrichedAttributes result = enrichmentService.getEnrichedAttributes(contract);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getTransactionPartyList());
        assertNotNull(result.getTransactionLocationInfoList());
        verify(partyLocator, atLeastOnce()).resolveParty(any(TransactionParty.class), anyString());
    }

    @Test
    public void testGetEnrichedAttributes_WithBookerStatus_ReturnsEnrichedAttributes() {
        // Arrange
        when(contract.getBookingStateValue()).thenReturn(BookingState.REQUEST);
        when(contract.getBooker()).thenReturn(createTransactionParty("BOOKER123", PartyRole.Booker));
        when(contract.getCarrier()).thenReturn(createTransactionParty("CARRIER123", PartyRole.Carrier));
        when(contract.getParties()).thenReturn(new ArrayList<>());
        when(contract.getTransactionLocations()).thenReturn(new ArrayList<>());
        when(contract.getTransactionParties()).thenReturn(new ArrayList<>());
        when(contract.calcEquipment()).thenReturn(new ArrayList<>());
        when(contract.calcPackageDetails()).thenReturn(new ArrayList<>());
        when(contract.calcTrasnportLegs()).thenReturn(new ArrayList<>());

        TransactionParty bookerParty = createTransactionParty("BOOKER123", PartyRole.Booker);
        TransactionParty carrierParty = createTransactionParty("CARRIER123", PartyRole.Carrier);
        when(partyLocator.resolveParty(any(TransactionParty.class), anyString()))
                .thenReturn(bookerParty, carrierParty);

        // Act
        EnrichedAttributes result = enrichmentService.getEnrichedAttributes(contract);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getTransactionPartyList());
        verify(partyLocator, atLeast(2)).resolveParty(any(TransactionParty.class), anyString());
    }

    @Test
    public void testGetEnrichedAttributes_WithHaulageParties_ResolvesHaulageParties() {
        // Arrange
        when(contract.getBookingStateValue()).thenReturn(BookingState.CONFIRM);
        when(contract.getCarrier()).thenReturn(createTransactionParty("CARRIER123", PartyRole.Carrier));
        when(contract.getParties()).thenReturn(new ArrayList<>());
        when(contract.getTransactionLocations()).thenReturn(new ArrayList<>());
        when(contract.getTransactionParties()).thenReturn(new ArrayList<>());
        when(contract.calcPackageDetails()).thenReturn(new ArrayList<>());
        when(contract.calcTrasnportLegs()).thenReturn(new ArrayList<>());

        // Create equipment with haulage
        Equipment equipment = new Equipment();
        EquipmentHaulage haulage = new EquipmentHaulage();
        HaulagePoint point = new HaulagePoint();
        point.setHaulageParty(createTransactionParty("HAULAGE456", PartyRole.ShipFrom));
        haulage.setPoints(Arrays.asList(point));
        equipment.setHaulage(haulage);
        when(contract.calcEquipment()).thenReturn(Arrays.asList(equipment));

        TransactionParty carrierParty = createTransactionParty("CARRIER123", PartyRole.Carrier);
        TransactionParty haulageParty = createTransactionParty("HAULAGE456", PartyRole.ShipFrom);
        when(partyLocator.resolveParty(any(TransactionParty.class), anyString()))
                .thenReturn(carrierParty, haulageParty);

        // Act
        EnrichedAttributes result = enrichmentService.getEnrichedAttributes(contract);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getTransactionPartyList());
        verify(partyLocator, atLeast(2)).resolveParty(any(TransactionParty.class), anyString());
    }

    @Test
    public void testGetEnrichedAttributes_WithLocations_EnrichesLocations() {
        // Arrange
        when(contract.getBookingStateValue()).thenReturn(BookingState.CONFIRM);
        when(contract.getCarrier()).thenReturn(createTransactionParty("CARRIER123", PartyRole.Carrier));
        when(contract.getParties()).thenReturn(new ArrayList<>());
        when(contract.getTransactionParties()).thenReturn(new ArrayList<>());
        when(contract.calcEquipment()).thenReturn(new ArrayList<>());
        when(contract.calcPackageDetails()).thenReturn(new ArrayList<>());
        when(contract.calcTrasnportLegs()).thenReturn(new ArrayList<>());

        Location location = new Location();
        location.setIdentifierType(LocationIdentifierType.UNLOC);
        location.setIdentifierValue("USNYC");
        when(contract.getTransactionLocations()).thenReturn(Arrays.asList(location));

        TransactionParty carrierParty = createTransactionParty("CARRIER123", PartyRole.Carrier);
        when(partyLocator.resolveParty(any(TransactionParty.class), anyString())).thenReturn(carrierParty);

        com.inttra.mercury.common.networkservices.geography.model.Geography geography = createGeography();
        when(geographyService.getByLocationCode("USNYC")).thenReturn(Optional.of(geography));

        com.inttra.mercury.common.networkservices.geography.model.Country country = createCountry();
        when(geographyService.getCountryById(anyInt())).thenReturn(Optional.of(country));

        // Act
        EnrichedAttributes result = enrichmentService.getEnrichedAttributes(contract);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getTransactionLocationInfoList());
        assertFalse(result.getTransactionLocationInfoList().isEmpty());
    }

    @Test
    public void testGetEnrichedAttributes_WithTransportLegs_EnrichesLegLocations() {
        // Arrange
        when(contract.getBookingStateValue()).thenReturn(BookingState.CONFIRM);
        when(contract.getCarrier()).thenReturn(createTransactionParty("CARRIER123", PartyRole.Carrier));
        when(contract.getParties()).thenReturn(new ArrayList<>());
        when(contract.getTransactionLocations()).thenReturn(new ArrayList<>());
        when(contract.getTransactionParties()).thenReturn(new ArrayList<>());
        when(contract.calcEquipment()).thenReturn(new ArrayList<>());
        when(contract.calcPackageDetails()).thenReturn(new ArrayList<>());

        TransportLeg leg = mock(TransportLeg.class);
        Location startLoc = new Location();
        startLoc.setIdentifierType(LocationIdentifierType.UNLOC);
        startLoc.setIdentifierValue("USNYC");
        when(leg.getStartLocation()).thenReturn(startLoc);

        Location endLoc = new Location();
        endLoc.setIdentifierType(LocationIdentifierType.UNLOC);
        endLoc.setIdentifierValue("GBLON");
        when(leg.getEndLocation()).thenReturn(endLoc);

        when(contract.calcTrasnportLegs()).thenReturn(Arrays.asList(leg));

        TransactionParty carrierParty = createTransactionParty("CARRIER123", PartyRole.Carrier);
        when(partyLocator.resolveParty(any(TransactionParty.class), anyString())).thenReturn(carrierParty);

        com.inttra.mercury.common.networkservices.geography.model.Geography geography = createGeography();
        when(geographyService.getByLocationCode(anyString())).thenReturn(Optional.of(geography));

        com.inttra.mercury.common.networkservices.geography.model.Country country = createCountry();
        when(geographyService.getCountryById(anyInt())).thenReturn(Optional.of(country));

        // Act
        EnrichedAttributes result = enrichmentService.getEnrichedAttributes(contract);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getTransactionLocationInfoList());
    }

    @Test
    public void testGetEnrichedAttributes_WithChargeLocations_EnrichesChargeLocations() {
        // Arrange
        when(contract.getBookingStateValue()).thenReturn(BookingState.CONFIRM);
        when(contract.getCarrier()).thenReturn(createTransactionParty("CARRIER123", PartyRole.Carrier));
        when(contract.getParties()).thenReturn(new ArrayList<>());
        when(contract.getTransactionLocations()).thenReturn(new ArrayList<>());
        when(contract.calcEquipment()).thenReturn(new ArrayList<>());
        when(contract.calcPackageDetails()).thenReturn(new ArrayList<>());
        when(contract.calcTrasnportLegs()).thenReturn(new ArrayList<>());

        TransactionParty party = createTransactionParty("PARTY123", PartyRole.Shipper);
        Charge charge = new Charge();
        Location chargeLocation = new Location();
        chargeLocation.setIdentifierType(LocationIdentifierType.UNLOC);
        chargeLocation.setIdentifierValue("USNYC");
        charge.setChargeLocation(chargeLocation);
        party.setCharges(Arrays.asList(charge));
        when(contract.getTransactionParties()).thenReturn(Arrays.asList(party));

        TransactionParty carrierParty = createTransactionParty("CARRIER123", PartyRole.Carrier);
        when(partyLocator.resolveParty(any(TransactionParty.class), anyString())).thenReturn(carrierParty);

        com.inttra.mercury.common.networkservices.geography.model.Geography geography = createGeography();
        when(geographyService.getByLocationCode("USNYC")).thenReturn(Optional.of(geography));

        com.inttra.mercury.common.networkservices.geography.model.Country country = createCountry();
        when(geographyService.getCountryById(anyInt())).thenReturn(Optional.of(country));

        // Act
        EnrichedAttributes result = enrichmentService.getEnrichedAttributes(contract);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getTransactionLocationInfoList());
    }

    @Test
    public void testGetEnrichedAttributes_WithPackageTypes_CollectsPackageTypes() {
        // Arrange
        when(contract.getBookingStateValue()).thenReturn(BookingState.CONFIRM);
        when(contract.getCarrier()).thenReturn(createTransactionParty("CARRIER123", PartyRole.Carrier));
        when(contract.getParties()).thenReturn(new ArrayList<>());
        when(contract.getTransactionLocations()).thenReturn(new ArrayList<>());
        when(contract.getTransactionParties()).thenReturn(new ArrayList<>());
        when(contract.calcEquipment()).thenReturn(new ArrayList<>());
        when(contract.calcTrasnportLegs()).thenReturn(new ArrayList<>());

        PackageDetails outerPkg = new PackageDetails();
        outerPkg.setPackageType(PackageType.OUTER);
        outerPkg.setTypeValue("BOX");
        when(contract.calcPackageDetails()).thenReturn(Arrays.asList(outerPkg));

        TransactionParty carrierParty = createTransactionParty("CARRIER123", PartyRole.Carrier);
        when(partyLocator.resolveParty(any(TransactionParty.class), anyString())).thenReturn(carrierParty);

        com.inttra.mercury.common.networkservices.referencedata.model.PackageType packageType =
                new com.inttra.mercury.common.networkservices.referencedata.model.PackageType();
        when(referenceDataService.getPackageType(any(PackageTypeCodeType.class), eq("BOX")))
                .thenReturn(Optional.of(packageType));

        // Act
        EnrichedAttributes result = enrichmentService.getEnrichedAttributes(contract);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getPackageTypeList());
    }

    @Test
    public void testGetEnrichedAttributes_WithInnerPackageTypes_CollectsPackageTypes() {
        // Arrange
        when(contract.getBookingStateValue()).thenReturn(BookingState.CONFIRM);
        when(contract.getCarrier()).thenReturn(createTransactionParty("CARRIER123", PartyRole.Carrier));
        when(contract.getParties()).thenReturn(new ArrayList<>());
        when(contract.getTransactionLocations()).thenReturn(new ArrayList<>());
        when(contract.getTransactionParties()).thenReturn(new ArrayList<>());
        when(contract.calcEquipment()).thenReturn(new ArrayList<>());
        when(contract.calcTrasnportLegs()).thenReturn(new ArrayList<>());

        PackageDetails innerPkg = new PackageDetails();
        innerPkg.setPackageType(PackageType.INNER);
        innerPkg.setInTypeValue("CRATE");
        when(contract.calcPackageDetails()).thenReturn(Arrays.asList(innerPkg));

        TransactionParty carrierParty = createTransactionParty("CARRIER123", PartyRole.Carrier);
        when(partyLocator.resolveParty(any(TransactionParty.class), anyString())).thenReturn(carrierParty);

        com.inttra.mercury.common.networkservices.referencedata.model.PackageType packageType =
                new com.inttra.mercury.common.networkservices.referencedata.model.PackageType();
        when(referenceDataService.getPackageType(any(PackageTypeCodeType.class), eq("CRATE")))
                .thenReturn(Optional.of(packageType));

        // Act
        EnrichedAttributes result = enrichmentService.getEnrichedAttributes(contract);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getPackageTypeList());
    }

    @Test
    public void testGetEnrichedAttributes_WithInnerInnerPackageTypes_CollectsPackageTypes() {
        // Arrange
        when(contract.getBookingStateValue()).thenReturn(BookingState.CONFIRM);
        when(contract.getCarrier()).thenReturn(createTransactionParty("CARRIER123", PartyRole.Carrier));
        when(contract.getParties()).thenReturn(new ArrayList<>());
        when(contract.getTransactionLocations()).thenReturn(new ArrayList<>());
        when(contract.getTransactionParties()).thenReturn(new ArrayList<>());
        when(contract.calcEquipment()).thenReturn(new ArrayList<>());
        when(contract.calcTrasnportLegs()).thenReturn(new ArrayList<>());

        PackageDetails innerInnerPkg = new PackageDetails();
        innerInnerPkg.setPackageType(PackageType.INNERINNER);
        innerInnerPkg.setInInTypeValue("PALLET");
        when(contract.calcPackageDetails()).thenReturn(Arrays.asList(innerInnerPkg));

        TransactionParty carrierParty = createTransactionParty("CARRIER123", PartyRole.Carrier);
        when(partyLocator.resolveParty(any(TransactionParty.class), anyString())).thenReturn(carrierParty);

        com.inttra.mercury.common.networkservices.referencedata.model.PackageType packageType =
                new com.inttra.mercury.common.networkservices.referencedata.model.PackageType();
        when(referenceDataService.getPackageType(any(PackageTypeCodeType.class), eq("PALLET")))
                .thenReturn(Optional.of(packageType));

        // Act
        EnrichedAttributes result = enrichmentService.getEnrichedAttributes(contract);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getPackageTypeList());
    }

    @Test
    public void testGetEnrichedAttributes_WithContainerTypes_CollectsContainerTypes() {
        // Arrange
        when(contract.getBookingStateValue()).thenReturn(BookingState.CONFIRM);
        when(contract.getCarrier()).thenReturn(createTransactionParty("CARRIER123", PartyRole.Carrier));
        when(contract.getParties()).thenReturn(new ArrayList<>());
        when(contract.getTransactionLocations()).thenReturn(new ArrayList<>());
        when(contract.getTransactionParties()).thenReturn(new ArrayList<>());
        when(contract.calcPackageDetails()).thenReturn(new ArrayList<>());
        when(contract.calcTrasnportLegs()).thenReturn(new ArrayList<>());

        Equipment equipment = new Equipment();
        EquipmentSizeCode sizeCode = new EquipmentSizeCode();
        sizeCode.setSizeCodeType(EquipmentSizeCodeType.ISO.toString());
        sizeCode.setSizeCodeValue("20GP");
        equipment.setEquipmentSizeCode(sizeCode);
        when(contract.calcEquipment()).thenReturn(Arrays.asList(equipment));

        TransactionParty carrierParty = createTransactionParty("CARRIER123", PartyRole.Carrier);
        when(partyLocator.resolveParty(any(TransactionParty.class), anyString())).thenReturn(carrierParty);

        com.inttra.mercury.common.networkservices.referencedata.model.ContainerType containerType =
                new com.inttra.mercury.common.networkservices.referencedata.model.ContainerType();
        when(referenceDataService.getContainerGroupType("20GP")).thenReturn(Optional.of(containerType));

        // Act
        EnrichedAttributes result = enrichmentService.getEnrichedAttributes(contract);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getContainerTypeList());
    }

    @Test
    public void testGetEnrichedAttributes_WithNullLocations_HandlesGracefully() {
        // Arrange
        when(contract.getBookingStateValue()).thenReturn(BookingState.CONFIRM);
        when(contract.getCarrier()).thenReturn(createTransactionParty("CARRIER123", PartyRole.Carrier));
        when(contract.getParties()).thenReturn(new ArrayList<>());
        when(contract.getTransactionLocations()).thenReturn(null);
        when(contract.getTransactionParties()).thenReturn(new ArrayList<>());
        when(contract.calcEquipment()).thenReturn(new ArrayList<>());
        when(contract.calcPackageDetails()).thenReturn(new ArrayList<>());
        when(contract.calcTrasnportLegs()).thenReturn(new ArrayList<>());

        TransactionParty carrierParty = createTransactionParty("CARRIER123", PartyRole.Carrier);
        when(partyLocator.resolveParty(any(TransactionParty.class), anyString())).thenReturn(carrierParty);

        // Act
        EnrichedAttributes result = enrichmentService.getEnrichedAttributes(contract);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testGetEnrichedAttributes_WithNullTransactionParties_HandlesGracefully() {
        // Arrange
        when(contract.getBookingStateValue()).thenReturn(BookingState.CONFIRM);
        when(contract.getCarrier()).thenReturn(createTransactionParty("CARRIER123", PartyRole.Carrier));
        when(contract.getParties()).thenReturn(new ArrayList<>());
        when(contract.getTransactionLocations()).thenReturn(new ArrayList<>());
        when(contract.getTransactionParties()).thenReturn(null);
        when(contract.calcEquipment()).thenReturn(new ArrayList<>());
        when(contract.calcPackageDetails()).thenReturn(new ArrayList<>());
        when(contract.calcTrasnportLegs()).thenReturn(new ArrayList<>());

        TransactionParty carrierParty = createTransactionParty("CARRIER123", PartyRole.Carrier);
        when(partyLocator.resolveParty(any(TransactionParty.class), anyString())).thenReturn(carrierParty);

        // Act
        EnrichedAttributes result = enrichmentService.getEnrichedAttributes(contract);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testGetEnrichedAttributes_WithNullEquipmentSizeCode_HandlesGracefully() {
        // Arrange
        when(contract.getBookingStateValue()).thenReturn(BookingState.CONFIRM);
        when(contract.getCarrier()).thenReturn(createTransactionParty("CARRIER123", PartyRole.Carrier));
        when(contract.getParties()).thenReturn(new ArrayList<>());
        when(contract.getTransactionLocations()).thenReturn(new ArrayList<>());
        when(contract.getTransactionParties()).thenReturn(new ArrayList<>());
        when(contract.calcPackageDetails()).thenReturn(new ArrayList<>());
        when(contract.calcTrasnportLegs()).thenReturn(new ArrayList<>());

        Equipment equipment = new Equipment();
        equipment.setEquipmentSizeCode(null);
        when(contract.calcEquipment()).thenReturn(Arrays.asList(equipment));

        TransactionParty carrierParty = createTransactionParty("CARRIER123", PartyRole.Carrier);
        when(partyLocator.resolveParty(any(TransactionParty.class), anyString())).thenReturn(carrierParty);

        // Act
        EnrichedAttributes result = enrichmentService.getEnrichedAttributes(contract);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testGetEnrichedAttributes_WithNonISOSizeCode_HandlesGracefully() {
        // Arrange
        when(contract.getBookingStateValue()).thenReturn(BookingState.CONFIRM);
        when(contract.getCarrier()).thenReturn(createTransactionParty("CARRIER123", PartyRole.Carrier));
        when(contract.getParties()).thenReturn(new ArrayList<>());
        when(contract.getTransactionLocations()).thenReturn(new ArrayList<>());
        when(contract.getTransactionParties()).thenReturn(new ArrayList<>());
        when(contract.calcPackageDetails()).thenReturn(new ArrayList<>());
        when(contract.calcTrasnportLegs()).thenReturn(new ArrayList<>());

        Equipment equipment = new Equipment();
        EquipmentSizeCode sizeCode = new EquipmentSizeCode();
        sizeCode.setSizeCodeType("NON_ISO");
        sizeCode.setSizeCodeValue("20GP");
        equipment.setEquipmentSizeCode(sizeCode);
        when(contract.calcEquipment()).thenReturn(Arrays.asList(equipment));

        TransactionParty carrierParty = createTransactionParty("CARRIER123", PartyRole.Carrier);
        when(partyLocator.resolveParty(any(TransactionParty.class), anyString())).thenReturn(carrierParty);

        // Act
        EnrichedAttributes result = enrichmentService.getEnrichedAttributes(contract);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getContainerTypeList());
        assertTrue(result.getContainerTypeList().isEmpty());
    }

    @Test
    public void testGetEnrichedAttributes_WithGeographyNotFound_HandlesGracefully() {
        // Arrange
        when(contract.getBookingStateValue()).thenReturn(BookingState.CONFIRM);
        when(contract.getCarrier()).thenReturn(createTransactionParty("CARRIER123", PartyRole.Carrier));
        when(contract.getParties()).thenReturn(new ArrayList<>());
        when(contract.getTransactionParties()).thenReturn(new ArrayList<>());
        when(contract.calcEquipment()).thenReturn(new ArrayList<>());
        when(contract.calcPackageDetails()).thenReturn(new ArrayList<>());
        when(contract.calcTrasnportLegs()).thenReturn(new ArrayList<>());

        Location location = new Location();
        location.setIdentifierType(LocationIdentifierType.UNLOC);
        location.setIdentifierValue("INVALID");
        when(contract.getTransactionLocations()).thenReturn(Arrays.asList(location));

        TransactionParty carrierParty = createTransactionParty("CARRIER123", PartyRole.Carrier);
        when(partyLocator.resolveParty(any(TransactionParty.class), anyString())).thenReturn(carrierParty);
        when(geographyService.getByLocationCode("INVALID")).thenReturn(Optional.empty());

        // Act
        EnrichedAttributes result = enrichmentService.getEnrichedAttributes(contract);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testGetEnrichedAttributes_WithCountryNotFound_HandlesGracefully() {
        // Arrange
        when(contract.getBookingStateValue()).thenReturn(BookingState.CONFIRM);
        when(contract.getCarrier()).thenReturn(createTransactionParty("CARRIER123", PartyRole.Carrier));
        when(contract.getParties()).thenReturn(new ArrayList<>());
        when(contract.getTransactionParties()).thenReturn(new ArrayList<>());
        when(contract.calcEquipment()).thenReturn(new ArrayList<>());
        when(contract.calcPackageDetails()).thenReturn(new ArrayList<>());
        when(contract.calcTrasnportLegs()).thenReturn(new ArrayList<>());

        Location location = new Location();
        location.setIdentifierType(LocationIdentifierType.UNLOC);
        location.setIdentifierValue("USNYC");
        when(contract.getTransactionLocations()).thenReturn(Arrays.asList(location));

        TransactionParty carrierParty = createTransactionParty("CARRIER123", PartyRole.Carrier);
        when(partyLocator.resolveParty(any(TransactionParty.class), anyString())).thenReturn(carrierParty);

        com.inttra.mercury.common.networkservices.geography.model.Geography geography = createGeography();
        when(geographyService.getByLocationCode("USNYC")).thenReturn(Optional.of(geography));
        when(geographyService.getCountryById(anyInt())).thenReturn(Optional.empty());

        // Act
        EnrichedAttributes result = enrichmentService.getEnrichedAttributes(contract);

        // Assert
        assertNotNull(result);
    }

    // Helper methods
    private TransactionParty createTransactionParty(String partyId, PartyRole role) {
        return SimpleParty.builder()
                .partyId(partyId)
                .partyRole(role)
                .build();
    }

    private com.inttra.mercury.common.networkservices.geography.model.Geography createGeography() {
        com.inttra.mercury.common.networkservices.geography.model.Geography geography =
                new com.inttra.mercury.common.networkservices.geography.model.Geography();
        geography.setCountryId(1);
        return geography;
    }

    private com.inttra.mercury.common.networkservices.geography.model.Country createCountry() {
        com.inttra.mercury.common.networkservices.geography.model.Country country =
                new com.inttra.mercury.common.networkservices.geography.model.Country();
        com.inttra.mercury.common.networkservices.geography.model.CountryIdentifier identifier =
                new com.inttra.mercury.common.networkservices.geography.model.CountryIdentifier();
        identifier.setType(com.inttra.mercury.common.networkservices.geography.model.CountryIdentifierType.ISOAlpha2);
        identifier.setValue("US");
        country.setIdentifiers(Arrays.asList(identifier));
        return country;
    }
}
