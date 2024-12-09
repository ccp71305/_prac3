package com.inttra.mercury.booking.outbound.services;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.EquipmentHaulage;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.EquipmentSizeCode;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import com.inttra.mercury.booking.model.INTTRACommon.Types.EquipmentSizeCodeType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PackageTypeCodeType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.networkservices.alias.ParticipantsAliasService;
import com.inttra.mercury.booking.networkservices.alias.ParticipantsAliasServiceCacheImpl;
import com.inttra.mercury.booking.networkservices.geography.GeographyService;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.booking.networkservices.referencedata.ReferenceDataService;
import com.inttra.mercury.booking.networkservices.referencedata.model.ContainerType;
import com.inttra.mercury.booking.networkservices.referencedata.model.PackageType;
import com.inttra.mercury.booking.outbound.OutboundSupport;
import com.inttra.mercury.booking.outbound.enrichment.EquipmentEnrichment;
import com.inttra.mercury.booking.outbound.enrichment.LocationEnrichment;
import com.inttra.mercury.booking.outbound.enrichment.PackageEnrichment;
import com.inttra.mercury.booking.outbound.enrichment.PartyEnrichment;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import org.junit.jupiter.api.Assertions;
import org.mockito.Mockito;
import org.testng.annotations.Test;

import java.util.Arrays;
import java.util.Optional;

public class EnrichmentServiceTest {

    private BookingRequestContract contract;
    EnrichedAttributes enrichedAttributes;
    String bookerID = "99999";
    String carrierID = "88888";
    NetworkParticipant carrierNetworkParticipant;
    int carrierNetworkId = 88888;
    int locationId = 88999;
    String packageCodeTypeValue = TestSupport.genRandomString("PKG_CODETYPE_VAL_");
    String packageCodeTypeValueEDI = "AE";
    ReferenceDataService referenceDataService;
    String equipmentSizeCodeValue;
    String equipmentGroupCodeValue;
    final String typeCodePrefix = "TYPECODE_";
    final String groupCodePrefix = "GROUP_CODE_";


  private void initialSetUp() {

      contract = new BookingRequestContract();
      enrichedAttributes = new EnrichedAttributes();
      contract.setBookingState(BookingState.REQUEST);

      // set parties.
      contract.getTransactionParties().add(OutboundSupport.getTransactionParty(bookerID, PartyRole.Booker));
      contract.getTransactionParties().add(OutboundSupport.getTransactionParty(carrierID, PartyRole.Carrier));

      enrichedAttributes.addTransactionParty(OutboundSupport.getTransactionParty(bookerID, PartyRole.Booker));
      enrichedAttributes.addTransactionParty(OutboundSupport.getTransactionParty(carrierID, PartyRole.Carrier));

      // set locations.
      contract.getTransactionLocations().add(OutboundSupport.getLocation(locationId, LocationType.PlaceOfDelivery));
      enrichedAttributes.addTransactionLocationInfo(OutboundSupport.getLocationAdditionalInfo(locationId,LocationType.PlaceOfDelivery));

      // Set Package details
      PackageDetails packageDetails = PackageDetails.builder()
          .lineNumber(1)
          .count(1)
          .typeCode(PackageTypeCodeType.StandardName.toString())
          .typeValue(packageCodeTypeValue)
          .build();

      contract.setPackageDetails(Arrays.asList(packageDetails));

      PackageType packageType = PackageType.builder()
          .description(TestSupport.genRandomString("DESC_"))
          .edifactCode(packageCodeTypeValueEDI)
          .id(1)
          .shortName(TestSupport.genRandomString("SHORT_NAME"))
          .standardName(packageCodeTypeValue)
          .build();
      enrichedAttributes.addPackageType(packageType);

      // set Equipments
      equipmentSizeCodeValue = TestSupport.genRandomString(typeCodePrefix);
      equipmentGroupCodeValue = TestSupport.genRandomString(groupCodePrefix);
      Equipment equipment = new Equipment();
      equipment.setEquipmentSizeCode(EquipmentSizeCode.builder()
          .sizeCodeType(EquipmentSizeCodeType.ISO.toString())
          .sizeCodeValue(equipmentSizeCodeValue).build());
      equipment.setHaulage(EquipmentHaulage.builder().build());
      contract.setEquipments(Arrays.asList(equipment));

      carrierNetworkParticipant = new NetworkParticipant();
      carrierNetworkParticipant.setInttraCompanyId(carrierID);
      carrierNetworkParticipant.setId(carrierNetworkId);
  }

  @Test
  public void testContractEnrichment() throws Exception {

      initialSetUp();

      GeographyService geographyService = Mockito.mock(GeographyService.class);
      NetworkParticipantServiceImpl networkParticipantService = Mockito.mock(NetworkParticipantServiceImpl.class);
      ParticipantsAliasService participantsAliasService = Mockito.mock(ParticipantsAliasServiceCacheImpl.class);

      Mockito.when(networkParticipantService.getByInttraCompanyId(bookerID)).thenReturn(Optional.ofNullable(OutboundSupport.getNetworkParticipant(bookerID)));
      Mockito.when(networkParticipantService.getByInttraCompanyId(carrierID)).thenReturn(Optional.ofNullable(OutboundSupport.getNetworkParticipant(carrierID)));

      Mockito.when(participantsAliasService.getByParticipantId(Mockito.anyInt(),Mockito.anyInt())).thenReturn(Optional.ofNullable(OutboundSupport.getTestAlias()));

      Location location = OutboundSupport.getLocation(locationId,LocationType.PlaceOfDelivery);
      LocationAdditionalInfo locationAdditionalInfo= OutboundSupport.getLocationAdditionalInfo(locationId,LocationType.PlaceOfDelivery);


      Mockito.when(geographyService.findAlias(Mockito.anyInt(),Mockito.anyInt())).thenReturn(Optional.ofNullable(OutboundSupport.getTestAlias()));

      ContainerType containerType = ContainerType.builder()
          .typeCode(equipmentSizeCodeValue)
          .groupCode(equipmentGroupCodeValue)
          .build();
      referenceDataService = Mockito.mock(ReferenceDataService.class);
      Mockito.when(referenceDataService.getContainerGroupType(equipmentSizeCodeValue))
          .thenReturn(Optional.ofNullable(containerType));

      PartyEnrichment partyEnrichment = new PartyEnrichment(networkParticipantService, participantsAliasService, geographyService);
      LocationEnrichment locationEnrichment = new LocationEnrichment(geographyService);
      PackageEnrichment packageEnrichment = new PackageEnrichment();
      EquipmentEnrichment equipmentEnrichment = new EquipmentEnrichment(referenceDataService);

      EnrichmentService enrichmentService = new EnrichmentService(locationEnrichment,
          partyEnrichment, packageEnrichment, equipmentEnrichment);
      enrichmentService.contractEnrichment(contract, enrichedAttributes, null, Integer.valueOf(carrierID),true, true,
              true);

      PackageDetails enrichedPackageDetails = contract.calcPackageDetails().get(0);
      Assertions.assertNotNull(contract);
      Assertions.assertNotNull(contract.getTransactionLocations());
      Assertions.assertNotNull(contract.getTransactionParties());
      Assertions.assertEquals(contract.getTransactionLocations().size(),1);
      Assertions.assertEquals(contract.getTransactionParties().size(),2);
      Assertions.assertNotNull(contract.getTransactionLocations().get(0).getLocationResolvedAlias());
      Assertions.assertNotNull(contract.getTransactionParties().get(0).getPartyResolvedAlias());
      Assertions.assertNotNull(contract.getTransactionParties().get(1).getPartyResolvedAlias());
      Assertions.assertNotNull(enrichedPackageDetails);
      Assertions.assertNotNull(enrichedPackageDetails.getTypeCode());
      Assertions.assertNotNull(enrichedPackageDetails.getTypeValue());
      Assertions.assertEquals(enrichedPackageDetails.getTypeCode(),PackageTypeCodeType.EDI.toString());
      Assertions.assertEquals(enrichedPackageDetails.getTypeValue(),packageCodeTypeValueEDI);
      Assertions.assertEquals(1,contract.getEquipments().size());
      Assertions.assertEquals(contract.getEquipments().get(0).getEquipmentSizeCode().getSizeCodeValue(),equipmentGroupCodeValue);
  }
}
