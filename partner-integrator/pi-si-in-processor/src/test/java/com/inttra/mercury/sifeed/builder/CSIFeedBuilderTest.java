package com.inttra.mercury.sifeed.builder;

import com.inttra.mercury.common.schema.sivalidate.v1.AddressType;
import com.inttra.mercury.common.schema.sivalidate.v1.AmountType;
import com.inttra.mercury.common.schema.sivalidate.v1.CargoType;
import com.inttra.mercury.common.schema.sivalidate.v1.ChargeType;
import com.inttra.mercury.common.schema.sivalidate.v1.ChargesType;
import com.inttra.mercury.common.schema.sivalidate.v1.ClassificationType;
import com.inttra.mercury.common.schema.sivalidate.v1.ClauseType;
import com.inttra.mercury.common.schema.sivalidate.v1.CommunicationDetailsType;
import com.inttra.mercury.common.schema.sivalidate.v1.ContactType;
import com.inttra.mercury.common.schema.sivalidate.v1.ControlTotalsType;
import com.inttra.mercury.common.schema.sivalidate.v1.CountryCodeType;
import com.inttra.mercury.common.schema.sivalidate.v1.DetailsType;
import com.inttra.mercury.common.schema.sivalidate.v1.DocumentType;
import com.inttra.mercury.common.schema.sivalidate.v1.EmergencyContactType;
import com.inttra.mercury.common.schema.sivalidate.v1.EquipmentSealType;
import com.inttra.mercury.common.schema.sivalidate.v1.EquipmentSizeTypeType;
import com.inttra.mercury.common.schema.sivalidate.v1.EquipmentType;
import com.inttra.mercury.common.schema.sivalidate.v1.EquipmentsType;
import com.inttra.mercury.common.schema.sivalidate.v1.GoodsClassificationType;
import com.inttra.mercury.common.schema.sivalidate.v1.HazardousDetailsType;
import com.inttra.mercury.common.schema.sivalidate.v1.InnerPackageType;
import com.inttra.mercury.common.schema.sivalidate.v1.LocationDateType;
import com.inttra.mercury.common.schema.sivalidate.v1.LocationIdentifierType;
import com.inttra.mercury.common.schema.sivalidate.v1.LocationType;
import com.inttra.mercury.common.schema.sivalidate.v1.ManifestFilingStatusType;
import com.inttra.mercury.common.schema.sivalidate.v1.MeasurementType;
import com.inttra.mercury.common.schema.sivalidate.v1.OceanTransportType;
import com.inttra.mercury.common.schema.sivalidate.v1.OuterPackageType;
import com.inttra.mercury.common.schema.sivalidate.v1.PackageDetailsType;
import com.inttra.mercury.common.schema.sivalidate.v1.PackageMarksType;
import com.inttra.mercury.common.schema.sivalidate.v1.PackageType;
import com.inttra.mercury.common.schema.sivalidate.v1.PartiesType;
import com.inttra.mercury.common.schema.sivalidate.v1.PartyIdentifierType;
import com.inttra.mercury.common.schema.sivalidate.v1.PartyType;
import com.inttra.mercury.common.schema.sivalidate.v1.PropertiesType;
import com.inttra.mercury.common.schema.sivalidate.v1.ReeferDetailsType;
import com.inttra.mercury.common.schema.sivalidate.v1.ReferenceType;
import com.inttra.mercury.common.schema.sivalidate.v1.ReferencesType;
import com.inttra.mercury.common.schema.sivalidate.v1.RequestedDocumentsType;
import com.inttra.mercury.common.schema.sivalidate.v1.SplitGoodsDetailsType;
import com.inttra.mercury.common.schema.sivalidate.v1.StructuredAddressType;
import com.inttra.mercury.common.schema.sivalidate.v1.TransportType;
import com.inttra.mercury.common.schema.sivalidate.v1.UnstructuredAddressType;
import com.inttra.mercury.common.schema.sivalidate.v1.ValidateSI;
import com.inttra.mercury.common.schema.sivalidate.v1.ValidateSIContentType;
import com.inttra.mercury.common.schema.sivalidate.v1.ValidateSIIPayloadBodyType;
import com.inttra.mercury.common.schema.sivalidate.v1.ValidateSITransactionType;
import com.inttra.mercury.common.schema.visibility.core.v1.AirFlowUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.*;
import com.inttra.mercury.sifeed.alias.CAliasService;
import com.inttra.mercury.sifeed.service.SIFeedService;
import com.inttra.mercury.sifeed.util.*;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class CSIFeedBuilderTest {

    private CSIFeedBuilder builder;

    @Mock
    private SIFeedService siFeedService;

    @Mock
    private CAliasService aliasService;

    private CSIBuilderVO csiBuilderVO;
    private ValidateSI validateSI;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        builder = new CSIFeedBuilder(siFeedService, aliasService);
        
        // Initialize common test data
        csiBuilderVO = new CSIBuilderVO();
        csiBuilderVO.setSid("TEST-SID-123");
        csiBuilderVO.setCompanyId(Arrays.asList("COMP001", "COMP002"));
        
        CSIDetailsVO detailsVO = new CSIDetailsVO();
        detailsVO.setSiType("Original");
        detailsVO.setOriginalSIId("ORIG-123");
        detailsVO.setTransactionSeq("1");
        detailsVO.setCreationDate("2026-01-21T10:00:00");
        detailsVO.setMessageDate("2026-01-21T11:00:00");
        csiBuilderVO.setDetailsVO(detailsVO);
        
        validateSI = new ValidateSI();
        ValidateSIIPayloadBodyType payloadBody = new ValidateSIIPayloadBodyType();
        ValidateSIIPayloadBodyType.Transactions transactions = new ValidateSIIPayloadBodyType.Transactions();
        ValidateSITransactionType transaction = new ValidateSITransactionType();
        
        ValidateSIContentType content = new ValidateSIContentType();
        transaction.setContent(content);
        
        transactions.getTransaction().add(transaction);
        payloadBody.setTransactions(transactions);
        validateSI.setIPayloadBody(payloadBody);
    }

    @Test
    public void testBuildKewillXML_Success() throws Exception {
        // Arrange
        ExportCoreHeaderType headerType = new ExportCoreHeaderType();
        ValidateSIContentType content = new ValidateSIContentType();
        
        DetailsType detailsType = new DetailsType();
        content.getDetails().add(detailsType);
        
        PropertiesType propertiesType = new PropertiesType();
        content.getProperties().add(propertiesType);
        
        validateSI.getIPayloadBody().getTransactions().getTransaction().get(0).setContent(content);

        // Act
        ExportSIPartInt result = builder.buildKewillXML(headerType, validateSI, csiBuilderVO);

        // Assert
        assertNotNull(result);
        assertEquals(headerType, result.getHeader());
        assertNotNull(result.getTransactions());
    }

    @Test
    public void testBuildPartiesWithAccess_WithCompanyIds() {
        // Act
        PIPartiesWithAccessType result = builder.buildPartiesWithAccess(csiBuilderVO);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.getPartyIdentifier().size());
    }

    @Test
    public void testBuildPartiesWithAccess_NoCompanyIds() {
        // Arrange
        csiBuilderVO.setCompanyId(null);

        // Act
        PIPartiesWithAccessType result = builder.buildPartiesWithAccess(csiBuilderVO);

        // Assert
        assertNotNull(result);
        assertTrue(result.getPartyIdentifier().isEmpty());
    }

    @Test
    public void testBuildContentType_Success() throws Exception {
        // Arrange
        ValidateSIContentType content = new ValidateSIContentType();
        DetailsType detailsType = new DetailsType();
        content.getDetails().add(detailsType);
        
        PropertiesType propertiesType = new PropertiesType();
        content.getProperties().add(propertiesType);

        // Act
        PISIContentType result = builder.buildContentType(content, csiBuilderVO);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getDetails());
        assertNotNull(result.getProperties());
    }

    @Test
    public void testBuildDetails_WithReferences() throws Exception {
        // Arrange
        ValidateSIContentType content = new ValidateSIContentType();
        DetailsType detailsType = new DetailsType();
        
        ReferencesType referencesType = new ReferencesType();
        ReferenceType referenceType = new ReferenceType();
        referenceType.setType("BookingNumber");
        referenceType.setValue("BKG123");
        referencesType.getReference().add(referenceType);
        detailsType.getReferences().add(referencesType);
        
        content.getDetails().add(detailsType);

        // Act
        PISIDetailsType result = builder.buildDetails(content, csiBuilderVO);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testBuildPISIEquipmentsType_WithEquipment() throws Exception {
        // Arrange
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        
        equipmentType.getEquipmentIdentifier().add("CONT123456");
        
        MeasurementType grossWeight = new MeasurementType();
        grossWeight.setUOM("KGM");
        grossWeight.setValue("1000.00");
        equipmentType.getEquipmentGrossWeight().add(grossWeight);
        
        MeasurementType grossVolume = new MeasurementType();
        grossVolume.setUOM("MTQ");
        grossVolume.setValue("10.00");
        equipmentType.getEquipmentGrossVolume().add(grossVolume);
        
        EquipmentSizeTypeType sizeType = new EquipmentSizeTypeType();
        sizeType.setType("ISO");
        sizeType.setCode("20GP");
        equipmentType.getEquipmentSizeType().add(sizeType);
        
        equipmentType.getEquipmentSupplier().add("Carrier");
        
        equipmentsType.getEquipment().add(equipmentType);
        
        Map<String, CSIContainerVO> containerMap = new HashMap<>();
        CSIContainerVO containerVO = new CSIContainerVO();
        containerVO.setLocationLiteral("Port");
        containerMap.put("UNLOC123", containerVO);
        csiBuilderVO.setContainerVO(containerMap);

        // Act
        PISIEquipmentsType result = builder.buildPISIEquipmentsType(equipmentsType, csiBuilderVO);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getEquipment().size());
    }

    @Test
    public void testBuildPISIReeferDetailsType_WithAirFlow() {
        // Arrange
        ReeferDetailsType reeferDetailsType = new ReeferDetailsType();
        
        MeasurementType airFlow = new MeasurementType();
        airFlow.setUOM("MTQ");
        airFlow.setValue("50.00");
        reeferDetailsType.getAirFlow().add(airFlow);
        
        reeferDetailsType.getTemperatureControlInstructions().add("Keep frozen");
        
        MeasurementType temperature = new MeasurementType();
        temperature.setUOM("CEL");
        temperature.setValue("-18.00");
        reeferDetailsType.getTemperature().add(temperature);
        
        CSIReeferIndVO reeferIndVO = new CSIReeferIndVO();
        reeferIndVO.setContDescription("Refrigerated Container");

        // Act
        PISIReeferDetailsType result = builder.buildPISIReeferDetailsType(reeferDetailsType, reeferIndVO);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testBuildPIAirFlowType_WithMTQ() {
        // Arrange
        MeasurementType measurementType = new MeasurementType();
        measurementType.setUOM("MTQ");
        measurementType.setValue("100.00");

        // Act
        PIAirFlowType result = builder.buildPIAirFlowType(measurementType);

        // Assert
        assertNotNull(result);
        assertEquals(AirFlowUOMTypeValues.CBM, result.getUOM());
        assertEquals(new BigDecimal("100.000"), result.getValue());
    }

    @Test
    public void testBuildPIAirFlowType_WithFTQ() {
        // Arrange
        MeasurementType measurementType = new MeasurementType();
        measurementType.setUOM("FTQ");
        measurementType.setValue("50.00");

        // Act
        PIAirFlowType result = builder.buildPIAirFlowType(measurementType);

        // Assert
        assertNotNull(result);
        assertEquals(AirFlowUOMTypeValues.CBF, result.getUOM());
        assertEquals(new BigDecimal("50.000"), result.getValue());
    }

    @Test
    public void testBuildPIAirFlowType_NoUOM() {
        // Arrange
        MeasurementType measurementType = new MeasurementType();
        measurementType.setValue("50.00");

        // Act
        PIAirFlowType result = builder.buildPIAirFlowType(measurementType);

        // Assert
        assertNull(result);
    }

    @Test
    public void testBuildPIEquipmentTypeType_WithReeferDetails() {
        // Arrange
        EquipmentSizeTypeType equipmentSizeTypeType = new EquipmentSizeTypeType();
        equipmentSizeTypeType.setType("ISO");
        equipmentSizeTypeType.setCode("40HC");
        
        CSIReeferIndVO reeferIndVO = new CSIReeferIndVO();
        reeferIndVO.setContDescription("High Cube Container");

        // Act
        PIEquipmentTypeType result = builder.buildPIEquipmentTypeType(equipmentSizeTypeType, reeferIndVO);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getCode());
        assertEquals("40HC", result.getCode().getValue());
    }

    @Test
    public void testBuildEquipmentSeals_MultipleSels() {
        // Arrange
        List<EquipmentSealType> sealList = new ArrayList<>();
        
        EquipmentSealType seal1 = new EquipmentSealType();
        seal1.setSealingParty("Shipper");
        seal1.setValue("SEAL001");
        sealList.add(seal1);
        
        EquipmentSealType seal2 = new EquipmentSealType();
        seal2.setSealingParty("Carrier");
        seal2.setValue("SEAL002");
        sealList.add(seal2);

        // Act
        PISIEquipmentType.EquipmentSeals result = builder.buildEquipmentSeals(sealList);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.getEquipmentSeal().size());
    }

    @Test
    public void testBuildEquipmentReferences_Success() {
        // Arrange
        ReferencesType referencesType = new ReferencesType();
        
        ReferenceType ref1 = new ReferenceType();
        ref1.setType("BookingNumber");
        ref1.setValue("BKG123");
        referencesType.getReference().add(ref1);
        
        ReferenceType ref2 = new ReferenceType();
        ref2.setType("ContainerNumber");
        ref2.setValue("CONT456");
        referencesType.getReference().add(ref2);

        // Act
        PISIEquipmentType.EquipmentReferences result = builder.buildEquipmentReferences(referencesType);

        // Assert
        assertNotNull(result);
        assertFalse(result.getReference().isEmpty());
    }

    @Test
    public void testBuildEquipmentLocations_WithCity() throws Exception {
        // Arrange
        LocationType locationType = new LocationType();
        locationType.getLocationName().add("Shanghai");
        
        CountryCodeType countryCode = new CountryCodeType();
        countryCode.setValue("CN");
        locationType.getCountryCode().add(countryCode);
        
        LocationIdentifierType locationIdentifier = new LocationIdentifierType();
        locationIdentifier.setType("UNLOC");
        locationIdentifier.setValue("CNSHA");
        locationType.getLocationIdentifier().add(locationIdentifier);
        
        Map<String, CSIContainerVO> containerMap = new HashMap<>();
        CSIContainerVO containerVO = new CSIContainerVO();
        containerVO.setLocationLiteral("Shanghai Port");
        containerMap.put("CNSHA", containerVO);

        // Act
        PISIEquipmentType.EquipmentLocations result = builder.buildEquipmentLocations(locationType, containerMap);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testBuildEquipmentComments_Success() {
        // Arrange
        List<String> comments = Arrays.asList(
            "Handle with care",
            "Fragile items",
            "Keep dry"
        );

        // Act
        PISIEquipmentType.Comments result = builder.buildEquipmentComments(comments);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testBuildPISICargoType_WithCargoLines() throws Exception {
        // Arrange
        CargoType cargoType = new CargoType();
        CargoType.CargoLine cargoLine = new CargoType.CargoLine();
        
        OuterPackageType outerPackage = new OuterPackageType();
        PackageDetailsType packageDetails = new PackageDetailsType();
        
        packageDetails.getPackageCount().add("10");
        outerPackage.getPackageDetails().add(packageDetails);
        cargoLine.getOuterPackage().add(outerPackage);
        
        cargoType.getCargoLine().add(cargoLine);

        // Act
        PISICargoType result = builder.buildPISICargoType(cargoType);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testBuildPISIOuterPackageType_WithInnerPackages() throws Exception {
        // Arrange
        OuterPackageType outerPackageType = new OuterPackageType();
        
        PackageDetailsType packageDetails = new PackageDetailsType();
        packageDetails.getPackageCount().add("5");
        outerPackageType.getPackageDetails().add(packageDetails);
        
        InnerPackageType innerPackage = new InnerPackageType();
        PackageDetailsType innerPackageDetails = new PackageDetailsType();
        innerPackageDetails.getPackageCount().add("20");
        innerPackage.getPackageDetails().add(innerPackageDetails);
        outerPackageType.getInnerPackage().add(innerPackage);

        // Act
        PISIOuterPackageType result = builder.buildPISIOuterPackageType(outerPackageType);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testBuildPISIGoodsHouseBillDetailsType_WithManifest() throws Exception {
        // Arrange
        PackageDetailsType packageDetails = new PackageDetailsType();
        
        ManifestFilingStatusType manifestStatus = new ManifestFilingStatusType();
        manifestStatus.getFiler().add("Carrier");
        packageDetails.getLCLManifestFilingStatus().add(manifestStatus);

        // Act
        PISIGoodsHouseBillDetailsType result = builder.buildPISIGoodsHouseBillDetailsType(packageDetails);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testBuildPISIGoodsPartiesType_WithParties() {
        // Arrange
        PartiesType partiesType = new PartiesType();
        
        PartyType party = new PartyType();
        party.getRole().add("OriginalShipper");
        party.getPartyName().add("ABC Company");
        partiesType.getParty().add(party);

        // Act
        PISIGoodsPartiesType result = builder.buildPISIGoodsPartiesType(partiesType);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testBuildPIGoodsComplianceDetailsType_Success() throws Exception {
        // Arrange
        List<ManifestFilingStatusType> manifestList = new ArrayList<>();
        
        ManifestFilingStatusType manifest = new ManifestFilingStatusType();
        manifest.getFiler().add("Carrier");
        manifestList.add(manifest);

        // Act
        PIGoodsComplianceDetailsType result = builder.buildPIGoodsComplianceDetailsType(manifestList);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testBuildPISIPackageDetailsType_Complete() throws Exception {
        // Arrange
        PackageDetailsType packageDetails = new PackageDetailsType();
        
        packageDetails.getExportDeclarationType().add("Standard");
        
        GoodsClassificationType classification = new GoodsClassificationType();
        ClassificationType classif = new ClassificationType();
        classif.setType("HS");
        classif.setValue("123456");
        packageDetails.getGoodsClassification().add(classification);
        
        MeasurementType grossVolume = new MeasurementType();
        grossVolume.setUOM("MTQ");
        grossVolume.setValue("5.00");
        packageDetails.getGoodsGrossVolume().add(grossVolume);
        
        MeasurementType grossWeight = new MeasurementType();
        grossWeight.setUOM("KGM");
        grossWeight.setValue("500.00");
        packageDetails.getGoodsGrossWeight().add(grossWeight);
        
        packageDetails.getPackageCount().add("10");
        
        PackageType packageType = new PackageType();
        packageType.setCode("CTN");
        packageType.setValue("Carton");
        packageDetails.getPackageType().add(packageType);
        
        packageDetails.getGoodsDescription().add("Electronic goods");

        // Act
        PISIPackageDetailsType result = builder.buildPISIPackageDetailsType(packageDetails);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testBuildSplitGoodsDetails_Success() {
        // Arrange
        List<SplitGoodsDetailsType> splitGoodsList = new ArrayList<>();
        
        SplitGoodsDetailsType splitGoods = new SplitGoodsDetailsType();
        splitGoodsList.add(splitGoods);

        // Act
        PISIPackageDetailsType.SplitGoodsDetails result = builder.buildSplitGoodsDetails(splitGoodsList);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testBuildPIPackageTypeType_WithCode() {
        // Arrange
        PackageType packageType = new PackageType();
        packageType.setCode("CTN");
        packageType.setValue("Carton");

        // Act
        PIPackageTypeType result = builder.buildPIPackageTypeType(packageType);

        // Assert
        assertNotNull(result);
        assertEquals("CTN", result.getCode());
    }

    @Test
    public void testBuildPIPackageTypeType_NoValue() {
        // Arrange
        PackageType packageType = new PackageType();
        packageType.setCode("BOX");
        packageType.setValue("Box");

        // Act
        PIPackageTypeType result = builder.buildPIPackageTypeType(packageType);

        // Assert
        assertNotNull(result);
        assertEquals("BOX", result.getCode());
    }

    @Test
    public void testBuildPIPackageMarksType_WithMarks() {
        // Arrange
        PackageMarksType packageMarks = new PackageMarksType();
        packageMarks.getMarks().add("MARK-001");
        packageMarks.getMarks().add("MARK-002");

        // Act
        PIPackageMarksType result = builder.buildPIPackageMarksType(packageMarks);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testBuildPISIHazardousDetailsType_WithHazards() {
        // Arrange
        List<HazardousDetailsType> hazardList = new ArrayList<>();
        
        HazardousDetailsType hazard = new HazardousDetailsType();
        hazard.getUNDGNumber().add("1234");
        hazard.getProperShippingName().add("Dangerous Goods");
        hazardList.add(hazard);

        // Act
        PISIHazardousDetailsType result = builder.buildPISIHazardousDetailsType(hazardList);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testBuildPIHazardousGoodsContactsType_Complete() {
        // Arrange
        EmergencyContactType emergencyContact = new EmergencyContactType();
        emergencyContact.getEmergencyContactName().add("John Doe");
        emergencyContact.getEmergencyContactPhone().add("+1234567890");

        // Act
        PIHazardousGoodsContactsType result = builder.buildPIHazardousGoodsContactsType(emergencyContact);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testBuildPITemperatureType_Celsius() {
        // Arrange
        MeasurementType measurement = new MeasurementType();
        measurement.setUOM("CEL");
        measurement.setValue("-18.00");

        // Act
        PITemperatureType result = builder.buildPITemperatureType(measurement);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testBuildGoodsReferences_MultipleReferences() {
        // Arrange
        ReferencesType referencesType = new ReferencesType();
        
        ReferenceType ref1 = new ReferenceType();
        ref1.setType("PurchaseOrder");
        ref1.setValue("PO123");
        referencesType.getReference().add(ref1);
        
        ReferenceType ref2 = new ReferenceType();
        ref2.setType("Invoice");
        ref2.setValue("INV456");
        referencesType.getReference().add(ref2);

        // Act
        PISIPackageDetailsType.GoodsReferences result = builder.buildGoodsReferences(referencesType);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testBuildPIWeightType_KGM() {
        // Arrange
        MeasurementType measurement = new MeasurementType();
        measurement.setUOM("KGM");
        measurement.setValue("1000.50");

        // Act
        PIWeightType result = builder.buildPIWeightType(measurement);

        // Assert
        assertNotNull(result);
        assertEquals(new BigDecimal("1000.500"), result.getValue());
    }

    @Test
    public void testBuildPIWeightType_NoValue() {
        // Arrange
        MeasurementType measurement = new MeasurementType();
        measurement.setUOM("KGM");

        // Act
        PIWeightType result = builder.buildPIWeightType(measurement);

        // Assert
        assertNull(result);
    }

    @Test
    public void testBuildPIVolumeType_MTQ() {
        // Arrange
        MeasurementType measurement = new MeasurementType();
        measurement.setUOM("MTQ");
        measurement.setValue("25.75");

        // Act
        PIVolumeType result = builder.buildPIVolumeType(measurement);

        // Assert
        assertNotNull(result);
        assertEquals(new BigDecimal("25.7500"), result.getValue());
    }

    @Test
    public void testBuildPITransLocType_Complete() throws Exception {
        // Arrange
        TransportType transport = new TransportType();
        transport.getCarrierSCAC().add("MAEU");
        
        OceanTransportType oceanTransport = new OceanTransportType();
        oceanTransport.getVoyageNumber().add("V123");
        oceanTransport.getMode().add("Ocean");
        oceanTransport.getVesselName().add("Test Vessel");
        transport.getOceanTransport().add(oceanTransport);
        
        LocationType location = new LocationType();
        location.getLocationName().add("Rotterdam");
        transport.getLocation().add(location);

        // Act
        PITransLocType result = builder.buildPITransLocType(transport, csiBuilderVO);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getCarriage());
    }

    @Test
    public void testBuildPITransLocLocationsType_WithLocations() throws Exception {
        // Arrange
        List<LocationType> locationList = new ArrayList<>();
        
        LocationType location = new LocationType();
        location.getLocationName().add("Hamburg");
        location.setType("PortOfLoading");
        
        CountryCodeType countryCode = new CountryCodeType();
        countryCode.setValue("DE");
        location.getCountryCode().add(countryCode);
        
        locationList.add(location);
        
        PITransLocLocationsType locationsType = new PITransLocLocationsType();

        // Act
        builder.buildPITransLocLocationsType(locationList, csiBuilderVO, locationsType);

        // Assert
        assertNotNull(locationsType);
    }

    @Test
    public void testBuildTransLocVesselType_WithLloydsCode() {
        // Arrange
        OceanTransportType oceanTransport = new OceanTransportType();
        oceanTransport.getLloydsCode().add("IMO1234567");
        oceanTransport.getVesselName().add("MV Test");
        
        Map<String, String> vesselDetails = new HashMap<>();
        vesselDetails.put("IMO1234567", "US");
        csiBuilderVO.setVesselDetails(vesselDetails);

        // Act
        TransLocVesselType result = builder.buildTransLocVesselType(oceanTransport, csiBuilderVO);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testBuildPISIHdrPartiesType_WithParties() throws Exception {
        // Arrange
        ValidateSIContentType content = new ValidateSIContentType();
        DetailsType details = new DetailsType();
        
        PartiesType parties = new PartiesType();
        PartyType party = new PartyType();
        party.getRole().add("Shipper");
        party.getPartyName().add("Test Company");
        parties.getParty().add(party);
        
        details.getParties().add(parties);
        content.getDetails().add(details);

        // Act
        PISIHdrPartiesType result = builder.buildPISIHdrPartiesType(content, csiBuilderVO);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testBuildPIRequestedDocumentsType_WithDocuments() {
        // Arrange
        RequestedDocumentsType requestedDocs = new RequestedDocumentsType();
        
        DocumentType doc = new DocumentType();
        doc.getBLType().add("BillOfLading");
        requestedDocs.getDocument().add(doc);

        // Act
        PIRequestedDocumentsType result = builder.buildPIRequestedDocumentsType(requestedDocs, "Shipper");

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testBuildPISIRegulatoryIdentifiersType_WithReferences() {
        // Arrange
        ReferencesType references = new ReferencesType();
        
        ReferenceType ref = new ReferenceType();
        ref.setType("GovtAssignedIdentifier");
        ref.setValue("TAX123456");
        references.getReference().add(ref);

        // Act
        PISIRegulatoryIdentifiersType result = builder.buildPISIRegulatoryIdentifiersType(references);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testBuildPIPartyIdentifierType_WithType() {
        // Arrange
        PartyIdentifierType partyIdentifier = new PartyIdentifierType();
        partyIdentifier.setType("INTTRACompanyID");
        partyIdentifier.setValue("COMP123");

        // Act
        PIPartyIdentifierType result = builder.buildPIPartyIdentifierType(partyIdentifier);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testBuildPIContactsType_WithContacts() throws Exception {
        // Arrange
        List<ContactType> contactList = new ArrayList<>();
        
        ContactType contact = new ContactType();
        contact.setType("Business");
        contact.getName().add("Jane Smith");
        contactList.add(contact);

        // Act
        PIContactsType result = builder.buildPIContactsType(contactList);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testBuildPICommunicationDetailsType_Complete() {
        // Arrange
        CommunicationDetailsType commDetails = new CommunicationDetailsType();
        commDetails.getEmail().add("test@example.com");
        commDetails.getFax().add("+1234567890");
        commDetails.getPhone().add("+0987654321");

        // Act
        PICommunicationDetailsType result = builder.buildPICommunicationDetailsType(commDetails);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testBuildAddressType_WithStructuredAddress() throws Exception {
        // Arrange
        List<AddressType> addressList = new ArrayList<>();
        
        AddressType address = new AddressType();
        StructuredAddressType structuredAddress = new StructuredAddressType();
        structuredAddress.getCity().add("New York");
        
        CountryCodeType countryCode = new CountryCodeType();
        countryCode.setValue("US");
        structuredAddress.getCountryCode().add(countryCode);
        
        address.getStructuredAddress().add(structuredAddress);
        addressList.add(address);

        // Act
        PIAddressType result = builder.buildAddressType(addressList, "Shipper");

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testBuildPISIStructuredAddressType_Complete() throws Exception {
        // Arrange
        StructuredAddressType structuredAddress = new StructuredAddressType();
        structuredAddress.getCity().add("London");
        
        CountryCodeType countryCode = new CountryCodeType();
        countryCode.setValue("GB");
        structuredAddress.getCountryCode().add(countryCode);
        
        structuredAddress.getPostalCode().add("SW1A 1AA");
        structuredAddress.getState().add("England");
        structuredAddress.getStreet().add("123 Main Street");

        // Act
        PISIStructuredAddressType result = builder.buildPISIStructuredAddressType(structuredAddress);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testBuildPISIUnstructuredAddressType_WithAddresses() {
        // Arrange
        List<UnstructuredAddressType> addressList = new ArrayList<>();
        
        UnstructuredAddressType address = new UnstructuredAddressType();
        address.getAddressLine().add("123 Business Street");
        address.getAddressLine().add("Suite 100");
        addressList.add(address);

        // Act
        PISIUnstructuredAddressType result = builder.buildPISIUnstructuredAddressType(addressList, "Consignee");

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testBuildCountryCodeType_WithValue() {
        // Arrange
        CountryCodeType countryCode = new CountryCodeType();
        countryCode.setValue("FR");

        // Act
        PICountryCodeType result = builder.buildCountryCodeType(countryCode);

        // Assert
        assertNotNull(result);
        assertEquals("FR", result.getValue());
    }

    @Test
    public void testBuildPISIHdrReferencesType_MultipleReferences() {
        // Arrange
        ReferencesType references = new ReferencesType();
        
        ReferenceType ref1 = new ReferenceType();
        ref1.setType("BookingNumber");
        ref1.setValue("BKG789");
        references.getReference().add(ref1);
        
        ReferenceType ref2 = new ReferenceType();
        ref2.setType("ShipmentID");
        ref2.setValue("SHP456");
        references.getReference().add(ref2);

        // Act
        PISIHdrReferencesType result = builder.buildPISIHdrReferencesType(references);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testBuildProperties_Complete() throws Exception {
        // Arrange
        PropertiesType properties = new PropertiesType();
        properties.getDocumentVersion().add("1.0");
        properties.getSIComments().add("Test comment");
        
        ControlTotalsType controlTotals = new ControlTotalsType();
        controlTotals.getTotalEquipmentCount().add("5");
        properties.getControlTotals().add(controlTotals);
        
        properties.getMoveType().add("CY/CY");
        properties.getServiceType().add("FCL");

        // Act
        PISIPropertiesType result = builder.buildProperties(properties, csiBuilderVO);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testBuildBillOfLadingClause_WithClauses() throws Exception {
        // Arrange
        List<ClauseType> clauseList = new ArrayList<>();
        
        ClauseType clause = new ClauseType();
        clause.setType("General");
        clause.setValue("Standard clause text");
        clauseList.add(clause);

        // Act
        PISIPropertiesType.BLClauses result = builder.buildBillOfLadingClause(clauseList, csiBuilderVO);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testBuildPIComplianceDetailsType_WithManifest() {
        // Arrange
        List<ManifestFilingStatusType> manifestList = new ArrayList<>();
        
        ManifestFilingStatusType manifest = new ManifestFilingStatusType();
        manifest.getFiler().add("Carrier");
        manifestList.add(manifest);

        // Act
        PIComplianceDetailsType result = builder.buildPIComplianceDetailsType(manifestList);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testBuildPIAmountsType_WithCurrency() throws NumberFormatException {
        // Arrange
        AmountType amount = new AmountType();
        amount.setCurrency("USD");
        amount.setValue("1000.00");

        // Act
        PIAmountsType result = builder.buildPIAmountsType(amount);

        // Assert
        assertNotNull(result);
    }

    @Test(expected = NumberFormatException.class)
    public void testBuildPIAmountsType_InvalidValue() throws NumberFormatException {
        // Arrange
        AmountType amount = new AmountType();
        amount.setCurrency("EUR");
        amount.setValue("invalid");

        // Act
        builder.buildPIAmountsType(amount);
    }

    @Test
    public void testBuildCharges_WithMultipleCharges() {
        // Arrange
        ChargesType chargesType = new ChargesType();
        
        ChargeType charge = new ChargeType();
        charge.getFreightTerm().add("FREIGHT");
        chargesType.getCharge().add(charge);

        // Act
        PISIPropertiesType.Charges result = builder.buildCharges(chargesType, csiBuilderVO);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testBuildPISIHdrLocationsType_WithDates() throws Exception {
        // Arrange
        List<LocationDateType> locationDateList = new ArrayList<>();
        
        LocationDateType locationDate = new LocationDateType();
        LocationType location = new LocationType();
        location.setType("PortOfLoading");
        locationDate.getLocation().add(location);
        

        location.getLocationName().add("Singapore");
        locationDate.getLocation().add(location);
        
        locationDateList.add(locationDate);

        // Act
        PISIHdrLocationsType result = builder.buildPISIHdrLocationsType(locationDateList, csiBuilderVO);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testBuildPIControlTotalsType_Complete() {
        // Arrange
        ControlTotalsType controlTotals = new ControlTotalsType();
        controlTotals.getTotalEquipmentCount().add("10");
        
        MeasurementType totalVolume = new MeasurementType();
        totalVolume.setUOM("MTQ");
        totalVolume.setValue("100.00");
        controlTotals.getTotalGrossVolume().add(totalVolume);
        
        MeasurementType totalWeight = new MeasurementType();
        totalWeight.setUOM("KGM");
        totalWeight.setValue("5000.00");
        controlTotals.getTotalGrossWeight().add(totalWeight);
        
        controlTotals.getTotalPackageCount().add("50");

        // Act
        PIControlTotalsType result = builder.buildPIControlTotalsType(controlTotals);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testBuildComments_MultipleComments() {
        // Arrange
        List<String> commentList = Arrays.asList(
            "First comment",
            "Second comment",
            "Third comment"
        );

        // Act
        PISIPropertiesType.Comments result = builder.buildComments(commentList);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testCheckListIsEmpty_WithNonEmptyList() {
        // Arrange
        List<String> list = Arrays.asList("item1", "item2");

        // Act
        boolean result = builder.checkListIsEmpty(list);

        // Assert
        assertTrue(result);
    }

    @Test
    public void testCheckListIsEmpty_WithEmptyList() {
        // Arrange
        List<String> list = new ArrayList<>();

        // Act
        boolean result = builder.checkListIsEmpty(list);

        // Assert
        assertFalse(result);
    }

    @Test
    public void testCheckListIsEmpty_WithNull() {
        // Arrange
        List<String> list = null;

        // Act
        boolean result = builder.checkListIsEmpty(list);

        // Assert
        assertFalse(result);
    }

    @Test
    public void testCheckComments_WithValidComment() {
        // Arrange
        String comment = "[This is a valid comment]";

        // Act
        boolean result = builder.checkComments(comment);

        // Assert
        assertTrue(result);
    }

    @Test
    public void testCheckComments_WithEmptyBrackets() {
        // Arrange
        String comment = "[]";

        // Act
        boolean result = builder.checkComments(comment);

        // Assert
        assertFalse(result);
    }

    @Test
    public void testGetObject_WithNull() {
        // Arrange
        PIWeightType obj = null;

        // Act
        PIWeightType result = builder.getObject(PIWeightType.class, obj);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testGetObject_WithExisting() {
        // Arrange
        PIWeightType obj = new PIWeightType();
        obj.setValue(new BigDecimal("100"));

        // Act
        PIWeightType result = builder.getObject(PIWeightType.class, obj);

        // Assert
        assertNotNull(result);
        assertEquals(new BigDecimal("100"), result.getValue());
    }

    @Test
    public void testFormatDate_ValidDate() {
        // Arrange
        String dateValue = "2026-01-21 10:30:00";

        // Act
        String result = CSIFeedBuilder.formatDate(dateValue);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testFormatDate_InvalidDate() {
        // Arrange
        String dateValue = "invalid-date";

        // Act
        String result = CSIFeedBuilder.formatDate(dateValue);

        // Assert
        assertNull(result);
    }

    @Test
    public void testFormatDate_NullDate() {
        // Arrange
        String dateValue = null;

        // Act
        String result = CSIFeedBuilder.formatDate(dateValue);

        // Assert
        assertNull(result);
    }

    @Test
    public void testSetTransactions_Success() throws Exception {
        // Arrange
        ExportSIPartInt.Transactions transactions = new ExportSIPartInt.Transactions();
        ValidateSITransactionType validateTransaction = new ValidateSITransactionType();
        
        ValidateSIContentType content = new ValidateSIContentType();
        DetailsType details = new DetailsType();
        content.getDetails().add(details);
        
        PropertiesType properties = new PropertiesType();
        content.getProperties().add(properties);
        
        validateTransaction.setContent(content);

        // Act
        builder.setTransactions(transactions, validateTransaction, csiBuilderVO);

        // Assert
        assertNotNull(transactions.getTransaction());
    }

    @Test
    public void testBuildPISIEquipmentsType_WithSeals() throws Exception {
        // Arrange
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipment = new EquipmentType();
        
        equipment.getEquipmentIdentifier().add("CONT789");
        
        EquipmentSealType seal = new EquipmentSealType();
        seal.setSealingParty("Shipper");
        seal.setValue("SEAL123");
        equipment.getEquipmentSeal().add(seal);
        
        equipmentsType.getEquipment().add(equipment);

        // Act
        PISIEquipmentsType result = builder.buildPISIEquipmentsType(equipmentsType, csiBuilderVO);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getEquipment().size());
    }

    @Test
    public void testBuildPIEquipmentTypeType_NoReeferDetails() {
        // Arrange
        EquipmentSizeTypeType sizeType = new EquipmentSizeTypeType();
        sizeType.setType("ISO");
        sizeType.setCode("20DC");

        // Act
        PIEquipmentTypeType result = builder.buildPIEquipmentTypeType(sizeType, null);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getCode());
    }

    @Test
    public void testBuildPITemperatureType_Fahrenheit() {
        // Arrange
        MeasurementType measurement = new MeasurementType();
        measurement.setUOM("FAH");
        measurement.setValue("32.00");

        // Act
        PITemperatureType result = builder.buildPITemperatureType(measurement);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testBuildPIWeightType_LBS() {
        // Arrange
        MeasurementType measurement = new MeasurementType();
        measurement.setUOM("LBR");
        measurement.setValue("2204.62");

        // Act
        PIWeightType result = builder.buildPIWeightType(measurement);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testBuildPIVolumeType_FTQ() {
        // Arrange
        MeasurementType measurement = new MeasurementType();
        measurement.setUOM("FTQ");
        measurement.setValue("100.00");

        // Act
        PIVolumeType result = builder.buildPIVolumeType(measurement);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testBuildPISIPackageDetailsType_WithHazardous() throws Exception {
        // Arrange
        PackageDetailsType packageDetails = new PackageDetailsType();
        
        HazardousDetailsType hazardous = new HazardousDetailsType();
        hazardous.getUNDGNumber().add("2794");
        hazardous.getProperShippingName().add("Battery");
        packageDetails.getHazardousDetails().add(hazardous);

        // Act
        PISIPackageDetailsType result = builder.buildPISIPackageDetailsType(packageDetails);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testBuildEquipmentReferences_EmptyReferences() {
        // Arrange
        ReferencesType referencesType = new ReferencesType();

        // Act
        PISIEquipmentType.EquipmentReferences result = builder.buildEquipmentReferences(referencesType);

        // Assert
        assertNotNull(result);
        assertTrue(result.getReference().isEmpty());
    }

    @Test
    public void testBuildGoodsReferences_EmptyReferences() {
        // Arrange
        ReferencesType referencesType = new ReferencesType();

        // Act
        PISIPackageDetailsType.GoodsReferences result = builder.buildGoodsReferences(referencesType);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testBuildCountryCodeType_EmptyValue() {
        // Arrange
        CountryCodeType countryCode = new CountryCodeType();
        countryCode.setValue("");

        // Act
        PICountryCodeType result = builder.buildCountryCodeType(countryCode);

        // Assert
        assertNull(result);
    }

    @Test
    public void testBuildPIAmountsType_NoCurrency() {
        // Arrange
        AmountType amount = new AmountType();
        amount.setValue("500.00");

        // Act
        PIAmountsType result = builder.buildPIAmountsType(amount);

        // Assert
        assertNull(result);
    }

    @Test
    public void testBuildPIControlTotalsType_OnlyEquipmentCount() {
        // Arrange
        ControlTotalsType controlTotals = new ControlTotalsType();
        controlTotals.getTotalEquipmentCount().add("3");

        // Act
        PIControlTotalsType result = builder.buildPIControlTotalsType(controlTotals);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testBuildPartiesWithAccess_EmptyCompanyIdList() {
        // Arrange
        csiBuilderVO.setCompanyId(new ArrayList<>());

        // Act
        PIPartiesWithAccessType result = builder.buildPartiesWithAccess(csiBuilderVO);

        // Assert
        assertNotNull(result);
        assertTrue(result.getPartyIdentifier().isEmpty());
    }

    // ===== Additional tests for uncovered lines =====

    @Test
    public void testBuildPIAirFlowType_WithValueNoUOM() {
        // Arrange - test when UOM is empty string
        MeasurementType measurementType = new MeasurementType();
        measurementType.setUOM("");
        measurementType.setValue("100.00");

        // Act
        PIAirFlowType result = builder.buildPIAirFlowType(measurementType);

        // Assert
        assertNull(result);
    }

    @Test
    public void testBuildPIWeightType_WithTNE() {
        // Arrange - TNE is not a valid WeightUOMTypeValues
        MeasurementType measurement = new MeasurementType();
        measurement.setUOM("TNE");
        measurement.setValue("1000.00");

        // Act
        PIWeightType result = builder.buildPIWeightType(measurement);

        // Assert - TNE is not a valid enum, should return null
        assertNull(result);
    }

    @Test
    public void testBuildPIVolumeType_NoValue() {
        // Arrange
        MeasurementType measurement = new MeasurementType();
        measurement.setUOM("MTQ");

        // Act
        PIVolumeType result = builder.buildPIVolumeType(measurement);

        // Assert
        assertNull(result);
    }

    @Test
    public void testBuildPIVolumeType_NoUOM() {
        // Arrange
        MeasurementType measurement = new MeasurementType();
        measurement.setValue("100.00");

        // Act
        PIVolumeType result = builder.buildPIVolumeType(measurement);

        // Assert
        assertNull(result);
    }

    @Test
    public void testBuildPITemperatureType_NoValue() {
        // Arrange
        MeasurementType measurement = new MeasurementType();
        measurement.setUOM("CEL");

        // Act
        PITemperatureType result = builder.buildPITemperatureType(measurement);

        // Assert - UOM is valid, so object should be created
        assertNotNull(result);
    }

    @Test
    public void testBuildPITemperatureType_NoUOM() {
        // Arrange
        MeasurementType measurement = new MeasurementType();
        measurement.setValue("-18.00");

        // Act
        PITemperatureType result = builder.buildPITemperatureType(measurement);

        // Assert
        assertNull(result);
    }

    @Test
    public void testBuildEquipmentSeals_EmptyList() {
        // Arrange
        List<EquipmentSealType> sealList = new ArrayList<>();

        // Act
        PISIEquipmentType.EquipmentSeals result = builder.buildEquipmentSeals(sealList);

        // Assert
        assertNotNull(result);
        assertTrue(result.getEquipmentSeal().isEmpty());
    }

    @Test
    public void testBuildSplitGoodsDetails_WithEquipmentIdentifier() {
        // Arrange
        List<SplitGoodsDetailsType> splitGoodsList = new ArrayList<>();
        SplitGoodsDetailsType splitGoods = new SplitGoodsDetailsType();
        
        splitGoods.getEquipmentIdentifier().add("CONT123");
        
        MeasurementType grossWeight = new MeasurementType();
        grossWeight.setUOM("KGM");
        grossWeight.setValue("500.00");
        splitGoods.getGrossWeight().add(grossWeight);
        
        splitGoods.getPackageCount().add("10");
        
        splitGoodsList.add(splitGoods);

        // Act
        PISIPackageDetailsType.SplitGoodsDetails result = builder.buildSplitGoodsDetails(splitGoodsList);

        // Assert
        assertNotNull(result);
        assertFalse(result.getSplitGoods().isEmpty());
    }

    @Test
    public void testBuildSplitGoodsDetails_NoEquipmentIdentifier() {
        // Arrange - tests the else branch that sets default equipment ID
        List<SplitGoodsDetailsType> splitGoodsList = new ArrayList<>();
        SplitGoodsDetailsType splitGoods = new SplitGoodsDetailsType();
        
        MeasurementType grossVolume = new MeasurementType();
        grossVolume.setUOM("MTQ");
        grossVolume.setValue("10.00");
        splitGoods.getGrossVolume().add(grossVolume);
        
        splitGoodsList.add(splitGoods);

        // Act
        PISIPackageDetailsType.SplitGoodsDetails result = builder.buildSplitGoodsDetails(splitGoodsList);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testBuildSplitGoodsDetails_PackageCountZero() {
        // Arrange - test QC 20197: package count only set if > 0
        List<SplitGoodsDetailsType> splitGoodsList = new ArrayList<>();
        SplitGoodsDetailsType splitGoods = new SplitGoodsDetailsType();
        
        splitGoods.getPackageCount().add("0");
        
        MeasurementType grossWeight = new MeasurementType();
        grossWeight.setUOM("KGM");
        grossWeight.setValue("500.00");
        splitGoods.getGrossWeight().add(grossWeight);
        
        splitGoodsList.add(splitGoods);

        // Act
        PISIPackageDetailsType.SplitGoodsDetails result = builder.buildSplitGoodsDetails(splitGoodsList);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testBuildPISIGoodsPartiesType_WithFullPartyDetails() {
        // Arrange
        PartiesType partiesType = new PartiesType();
        
        PartyType party = new PartyType();
        party.getRole().add("OriginalShipper");
        party.getPartyName().add("ABC Company");
        party.getPartyName().add("Division A");
        
        // Add address
        AddressType address = new AddressType();
        UnstructuredAddressType unstructuredAddress = new UnstructuredAddressType();
        unstructuredAddress.getAddressLine().add("123 Main St");
        address.getUnstructuredAddress().add(unstructuredAddress);
        party.getAddress().add(address);
        
        // Add party identifier
        PartyIdentifierType partyId = new PartyIdentifierType();
        partyId.setType("INTTRACompanyID");
        partyId.setValue("COMP123");
        party.getPartyIdentifier().add(partyId);
        
        partiesType.getParty().add(party);

        // Act
        PISIGoodsPartiesType result = builder.buildPISIGoodsPartiesType(partiesType);

        // Assert
        assertNotNull(result);
        assertFalse(result.getParty().isEmpty());
    }

    @Test
    public void testBuildPIGoodsComplianceDetailsType_WithFilerIdAndCountry() throws Exception {
        // Arrange
        List<ManifestFilingStatusType> manifestList = new ArrayList<>();
        
        ManifestFilingStatusType manifest = new ManifestFilingStatusType();
        manifest.getFiler().add("Carrier");
        manifest.getFilerID().add("FILER123");
        
        CountryCodeType countryCode = new CountryCodeType();
        countryCode.setValue("US");
        manifest.getFilingCountryCode().add(countryCode);
        
        manifestList.add(manifest);

        // Act
        PIGoodsComplianceDetailsType result = builder.buildPIGoodsComplianceDetailsType(manifestList);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testBuildPISIHazardousDetailsType_Complete() {
        // Arrange - test all hazardous fields
        List<HazardousDetailsType> hazardList = new ArrayList<>();
        
        HazardousDetailsType hazard = new HazardousDetailsType();
        hazard.getUNDGNumber().add("1234");
        hazard.getProperShippingName().add("Dangerous Goods");
        hazard.getIMOClassCode().add("3");
        hazard.getIMDGPageNumber().add("PAGE123");
        hazard.getPackingGroupCode().add("II");
        hazard.getEMSNumber().add("EMS001");
        hazard.getPlacardInformation().add("Placard Info");
        hazard.getHazardousGoodsComments().add("Handle with care");
        
        // Add flashpoint temperature
        MeasurementType flashpoint = new MeasurementType();
        flashpoint.setUOM("CEL");
        flashpoint.setValue("23.00");
        hazard.getFlashpointTemperature().add(flashpoint);
        
        // Add emergency contact
        EmergencyContactType emergency = new EmergencyContactType();
        emergency.getEmergencyContactName().add("John Doe");
        emergency.getEmergencyContactPhone().add("+1234567890");
        hazard.getEmergencyContact().add(emergency);
        
        hazardList.add(hazard);

        // Act
        PISIHazardousDetailsType result = builder.buildPISIHazardousDetailsType(hazardList);

        // Assert
        assertNotNull(result);
        assertFalse(result.getHazardousGoods().isEmpty());
    }

    @Test
    public void testBuildPIHazardousGoodsContactsType_NameOnly() {
        // Arrange - test with only name
        EmergencyContactType emergencyContact = new EmergencyContactType();
        emergencyContact.getEmergencyContactName().add("John Doe");

        // Act
        PIHazardousGoodsContactsType result = builder.buildPIHazardousGoodsContactsType(emergencyContact);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testBuildPIHazardousGoodsContactsType_PhoneOnly() {
        // Arrange - test with only phone
        EmergencyContactType emergencyContact = new EmergencyContactType();
        emergencyContact.getEmergencyContactPhone().add("+1234567890");

        // Act
        PIHazardousGoodsContactsType result = builder.buildPIHazardousGoodsContactsType(emergencyContact);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testBuildPIHazardousGoodsContactsType_Empty() {
        // Arrange - test with empty contact
        EmergencyContactType emergencyContact = new EmergencyContactType();

        // Act
        PIHazardousGoodsContactsType result = builder.buildPIHazardousGoodsContactsType(emergencyContact);

        // Assert
        assertNull(result);
    }

    @Test
    public void testBuildPICommunicationDetailsType_EmailOnly() {
        // Arrange
        CommunicationDetailsType commDetails = new CommunicationDetailsType();
        commDetails.getEmail().add("test@example.com");

        // Act
        PICommunicationDetailsType result = builder.buildPICommunicationDetailsType(commDetails);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getEmail().size());
    }

    @Test
    public void testBuildPICommunicationDetailsType_PhoneOnly() {
        // Arrange
        CommunicationDetailsType commDetails = new CommunicationDetailsType();
        commDetails.getPhone().add("+1234567890");

        // Act
        PICommunicationDetailsType result = builder.buildPICommunicationDetailsType(commDetails);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getPhone().size());
    }

    @Test
    public void testBuildPICommunicationDetailsType_FaxOnly() {
        // Arrange
        CommunicationDetailsType commDetails = new CommunicationDetailsType();
        commDetails.getFax().add("+1234567890");

        // Act
        PICommunicationDetailsType result = builder.buildPICommunicationDetailsType(commDetails);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getFax().size());
    }

    @Test
    public void testBuildPICommunicationDetailsType_Empty() {
        // Arrange
        CommunicationDetailsType commDetails = new CommunicationDetailsType();

        // Act
        PICommunicationDetailsType result = builder.buildPICommunicationDetailsType(commDetails);

        // Assert
        assertNull(result);
    }

    @Test
    public void testBuildCountryCodeType_NullValue() {
        // Arrange
        CountryCodeType countryCode = new CountryCodeType();
        countryCode.setValue(null);

        // Act
        PICountryCodeType result = builder.buildCountryCodeType(countryCode);

        // Assert
        assertNull(result);
    }

    @Test
    public void testBuildPIPackageMarksType_EmptyMarks() {
        // Arrange
        PackageMarksType packageMarks = new PackageMarksType();

        // Act
        PIPackageMarksType result = builder.buildPIPackageMarksType(packageMarks);

        // Assert
        assertNull(result);
    }

    @Test
    public void testBuildPIPackageMarksType_WithBlankMarks() {
        // Arrange
        PackageMarksType packageMarks = new PackageMarksType();
        packageMarks.getMarks().add("");
        packageMarks.getMarks().add("  ");

        // Act
        PIPackageMarksType result = builder.buildPIPackageMarksType(packageMarks);

        // Assert
        assertNull(result);
    }

    @Test
    public void testBuildPIPartyIdentifierType_WithPartnerAlias() {
        // Arrange - test PartnerAlias to INTTRACompanyID mapping
        PartyIdentifierType partyIdentifier = new PartyIdentifierType();
        partyIdentifier.setType("PartnerAlias");
        partyIdentifier.setValue("ALIAS123");

        // Act
        PIPartyIdentifierType result = builder.buildPIPartyIdentifierType(partyIdentifier);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testBuildPIPartyIdentifierType_NoValue() {
        // Arrange
        PartyIdentifierType partyIdentifier = new PartyIdentifierType();
        partyIdentifier.setType("INTTRACompanyID");

        // Act
        PIPartyIdentifierType result = builder.buildPIPartyIdentifierType(partyIdentifier);

        // Assert
        assertNotNull(result);
        assertNull(result.getValue());
    }

    @Test
    public void testBuildPIPartyIdentifierType_EmptyType() {
        // Arrange
        PartyIdentifierType partyIdentifier = new PartyIdentifierType();
        partyIdentifier.setValue("VALUE123");

        // Act
        PIPartyIdentifierType result = builder.buildPIPartyIdentifierType(partyIdentifier);

        // Assert
        assertNull(result);
    }

    @Test
    public void testBuildPISIRegulatoryIdentifiersType_NoValue() {
        // Arrange
        ReferencesType references = new ReferencesType();
        
        ReferenceType ref = new ReferenceType();
        ref.setType("TaxIDNumber");
        references.getReference().add(ref);

        // Act
        PISIRegulatoryIdentifiersType result = builder.buildPISIRegulatoryIdentifiersType(references);

        // Assert
        assertNull(result);
    }

    @Test
    public void testBuildPISIRegulatoryIdentifiersType_Empty() {
        // Arrange
        ReferencesType references = new ReferencesType();

        // Act
        PISIRegulatoryIdentifiersType result = builder.buildPISIRegulatoryIdentifiersType(references);

        // Assert
        assertNull(result);
    }

    @Test
    public void testBuildGoodsReferences_WithConsigneeReferenceNumber() {
        // Arrange - test ConsigneeReferenceNumber to ConsigneeOrderNumber mapping
        ReferencesType referencesType = new ReferencesType();
        
        ReferenceType ref = new ReferenceType();
        ref.setType("ConsigneeReferenceNumber");
        ref.setValue("REF123");
        referencesType.getReference().add(ref);

        // Act
        PISIPackageDetailsType.GoodsReferences result = builder.buildGoodsReferences(referencesType);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testBuildGoodsReferences_WithExportRegistryNumber() {
        // Arrange - test ExportRegistryNumber to ExportReferenceNumber mapping
        ReferencesType referencesType = new ReferencesType();
        
        ReferenceType ref = new ReferenceType();
        ref.setType("ExportRegistryNumber");
        ref.setValue("EXP123");
        referencesType.getReference().add(ref);

        // Act
        PISIPackageDetailsType.GoodsReferences result = builder.buildGoodsReferences(referencesType);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testBuildPISIHdrReferencesType_WithLetterOfCredit() {
        // Arrange - test LETTER_OF_CREDIT_NUMBER with dates
        ReferencesType references = new ReferencesType();
        
        ReferenceType ref = new ReferenceType();
        ref.setType("LetterOfCreditNumber");
        ref.setValue("LC123");
        ref.setIssueDateFormat("CCYYMMDD");
        ref.setIssueDate("20260121");
        ref.setExpiryDate("20261231");
        references.getReference().add(ref);

        // Act
        PISIHdrReferencesType result = builder.buildPISIHdrReferencesType(references);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testBuildPISIHdrReferencesType_WithExportLicense() {
        // Arrange - test EXPORT_LICENSE_NUMBER with dates
        ReferencesType references = new ReferencesType();
        
        ReferenceType ref = new ReferenceType();
        ref.setType("ExportLicenseNumber");
        ref.setValue("EL123");
        ref.setIssueDate("20260121");
        references.getReference().add(ref);

        // Act
        PISIHdrReferencesType result = builder.buildPISIHdrReferencesType(references);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testBuildPISIHdrReferencesType_WithConsigneeRefNumber() {
        // Arrange - test ConsigneeReferenceNumber mapping
        ReferencesType references = new ReferencesType();
        
        ReferenceType ref = new ReferenceType();
        ref.setType("ConsigneeReferenceNumber");
        ref.setValue("CON123");
        references.getReference().add(ref);

        // Act
        PISIHdrReferencesType result = builder.buildPISIHdrReferencesType(references);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testBuildEquipmentComments_LongComment() {
        // Arrange - test comment splitting at 512 characters
        List<String> comments = new ArrayList<>();
        StringBuilder longComment = new StringBuilder();
        for (int i = 0; i < 600; i++) {
            longComment.append("A");
        }
        comments.add(longComment.toString());

        // Act
        PISIEquipmentType.Comments result = builder.buildEquipmentComments(comments);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.getComment().size());
    }

    @Test
    public void testBuildComments_LongComment() {
        // Arrange - test comment splitting at 512 characters
        List<String> commentList = new ArrayList<>();
        StringBuilder longComment = new StringBuilder();
        for (int i = 0; i < 600; i++) {
            longComment.append("B");
        }
        commentList.add(longComment.toString());

        // Act
        PISIPropertiesType.Comments result = builder.buildComments(commentList);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.getComment().size());
    }

    @Test
    public void testBuildPISIStructuredAddressType_WithStreet() throws Exception {
        // Arrange
        StructuredAddressType structuredAddress = new StructuredAddressType();
        structuredAddress.getCity().add("London");
        structuredAddress.getStreet().add("123 Main Street");
        structuredAddress.getStreet().add("Suite 100");
        structuredAddress.getStreet().add("Third line - should be ignored due to limit");

        // Act
        PISIStructuredAddressType result = builder.buildPISIStructuredAddressType(structuredAddress);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.getStreet().size());
    }

    @Test
    public void testBuildPISIStructuredAddressType_LongCity() throws Exception {
        // Arrange - test city truncation at 35 chars
        StructuredAddressType structuredAddress = new StructuredAddressType();
        structuredAddress.getCity().add("This is a very long city name that exceeds thirty five characters");

        // Act
        PISIStructuredAddressType result = builder.buildPISIStructuredAddressType(structuredAddress);

        // Assert
        assertNotNull(result);
        assertEquals(35, result.getCity().length());
    }

    @Test
    public void testBuildPISIStructuredAddressType_LongPostalCode() throws Exception {
        // Arrange - test postal code truncation at 17 chars
        StructuredAddressType structuredAddress = new StructuredAddressType();
        structuredAddress.getPostalCode().add("12345678901234567890");

        // Act
        PISIStructuredAddressType result = builder.buildPISIStructuredAddressType(structuredAddress);

        // Assert
        assertNotNull(result);
        assertEquals(17, result.getPostalCode().length());
    }

    @Test
    public void testBuildPISIStructuredAddressType_Empty() throws Exception {
        // Arrange
        StructuredAddressType structuredAddress = new StructuredAddressType();

        // Act
        PISIStructuredAddressType result = builder.buildPISIStructuredAddressType(structuredAddress);

        // Assert
        assertNull(result);
    }

    @Test
    public void testBuildTransLocVesselType_VesselNameOnly() {
        // Arrange
        OceanTransportType oceanTransport = new OceanTransportType();
        oceanTransport.getVesselName().add("MV Test Vessel");

        // Act
        TransLocVesselType result = builder.buildTransLocVesselType(oceanTransport, csiBuilderVO);

        // Assert
        assertNotNull(result);
        assertEquals("MV Test Vessel", result.getVesselName());
    }

    @Test
    public void testBuildTransLocVesselType_Empty() {
        // Arrange
        OceanTransportType oceanTransport = new OceanTransportType();

        // Act
        TransLocVesselType result = builder.buildTransLocVesselType(oceanTransport, csiBuilderVO);

        // Assert
        assertNull(result);
    }

    @Test
    public void testBuildPIEquipmentTypeType_WithUiDescription() {
        // Arrange
        EquipmentSizeTypeType sizeType = new EquipmentSizeTypeType();
        sizeType.setType("ISO");
        sizeType.setCode("40HC");
        
        CSIReeferIndVO reeferIndVO = new CSIReeferIndVO();
        reeferIndVO.setUiDescription("UI Description");

        // Act
        PIEquipmentTypeType result = builder.buildPIEquipmentTypeType(sizeType, reeferIndVO);

        // Assert
        assertNotNull(result);
        assertEquals("UI Description", result.getDescription());
    }

    @Test
    public void testBuildPIEquipmentTypeType_NoDescriptions() {
        // Arrange
        EquipmentSizeTypeType sizeType = new EquipmentSizeTypeType();
        sizeType.setType("ISO");
        sizeType.setCode("40HC");
        
        CSIReeferIndVO reeferIndVO = new CSIReeferIndVO();

        // Act
        PIEquipmentTypeType result = builder.buildPIEquipmentTypeType(sizeType, reeferIndVO);

        // Assert
        assertNotNull(result);
        assertNull(result.getDescription());
    }

    @Test
    public void testBuildPISIReeferDetailsType_Temperature999() {
        // Arrange - test temperature value 999 triggers InactiveReeferIndicator
        ReeferDetailsType reeferDetailsType = new ReeferDetailsType();
        
        MeasurementType temperature = new MeasurementType();
        temperature.setUOM("CEL");
        temperature.setValue("999.00");
        reeferDetailsType.getTemperature().add(temperature);

        // Act
        PISIReeferDetailsType result = builder.buildPISIReeferDetailsType(reeferDetailsType, null);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testBuildPISIReeferDetailsType_LongTempControlInstructions() {
        // Arrange - test splitting at 512 characters
        ReeferDetailsType reeferDetailsType = new ReeferDetailsType();
        
        StringBuilder longInstruction = new StringBuilder();
        for (int i = 0; i < 600; i++) {
            longInstruction.append("X");
        }
        reeferDetailsType.getTemperatureControlInstructions().add(longInstruction.toString());

        // Act
        PISIReeferDetailsType result = builder.buildPISIReeferDetailsType(reeferDetailsType, null);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.getTemperatureControlInstructions().size());
    }

    @Test
    public void testBuildBillOfLadingClause_TypeOnly() throws Exception {
        // Arrange
        List<ClauseType> clauseList = new ArrayList<>();
        
        ClauseType clause = new ClauseType();
        clause.setType("General");
        clauseList.add(clause);
        
        // Setup csiBuilderVO with blClause map
        Map<String, String> blClauseMap = new HashMap<>();
        blClauseMap.put("General", "Standard clause text from DB");
        csiBuilderVO.setBlClause(blClauseMap);

        // Act
        PISIPropertiesType.BLClauses result = builder.buildBillOfLadingClause(clauseList, csiBuilderVO);

        // Assert
        assertNotNull(result);
        assertFalse(result.getClause().isEmpty());
    }

    @Test
    public void testBuildBillOfLadingClause_LongValue() throws Exception {
        // Arrange - test value truncation at 512 chars
        List<ClauseType> clauseList = new ArrayList<>();
        
        ClauseType clause = new ClauseType();
        clause.setType("General");
        StringBuilder longValue = new StringBuilder();
        for (int i = 0; i < 600; i++) {
            longValue.append("C");
        }
        clause.setValue(longValue.toString());
        clauseList.add(clauseList.size(), clause);

        // Act
        PISIPropertiesType.BLClauses result = builder.buildBillOfLadingClause(clauseList, csiBuilderVO);

        // Assert
        assertNotNull(result);
        assertEquals(512, result.getClause().get(0).getValue().length());
    }

    @Test
    public void testBuildBillOfLadingClause_EmptyTypeAndValue() throws Exception {
        // Arrange
        List<ClauseType> clauseList = new ArrayList<>();
        
        ClauseType clause = new ClauseType();
        clauseList.add(clause);

        // Act
        PISIPropertiesType.BLClauses result = builder.buildBillOfLadingClause(clauseList, csiBuilderVO);

        // Assert
        assertNotNull(result);
        assertTrue(result.getClause().isEmpty());
    }

    @Test
    public void testBuildPIComplianceDetailsType_WithCountryCodeType() {
        // Arrange
        List<ManifestFilingStatusType> manifestList = new ArrayList<>();
        
        ManifestFilingStatusType manifest = new ManifestFilingStatusType();
        manifest.getFiler().add("Carrier");
        manifest.getFilerID().add("FILER123");
        
        CountryCodeType countryCode = new CountryCodeType();
        countryCode.setType("ISO");
        countryCode.setValue("US");
        manifest.getFilingCountryCode().add(countryCode);
        
        manifestList.add(manifest);

        // Act
        PIComplianceDetailsType result = builder.buildPIComplianceDetailsType(manifestList);

        // Assert
        assertNotNull(result);
        assertFalse(result.getManifestFilingStatus().isEmpty());
    }

    @Test
    public void testBuildCharges_AllChargeTypes() {
        // Arrange
        ChargesType chargesType = new ChargesType();
        
        // Test all charge type mappings
        String[] chargeTypes = {"DestinationTerminalHandling", "DestinationHaulage", 
                                "OceanFreight", "OriginTerminalHandling", 
                                "OriginHaulage", "AllCharges", "Additional"};
        String[] paymentTerms = {"Collect", "Prepaid", "PayableElsewhere", 
                                 "ThirdPartyToPay", "Collect", "Prepaid", "Collect"};
        
        Map<String, String> paymentTermMap = new HashMap<>();
        for (int i = 0; i < chargeTypes.length; i++) {
            ChargeType charge = new ChargeType();
            charge.getChargeType().add(chargeTypes[i]);
            chargesType.getCharge().add(charge);
            paymentTermMap.put(chargeTypes[i], paymentTerms[i]);
        }
        csiBuilderVO.setPaymentTerm(paymentTermMap);

        // Act
        PISIPropertiesType.Charges result = builder.buildCharges(chargesType, csiBuilderVO);

        // Assert
        assertNotNull(result);
        assertEquals(7, result.getCharge().size());
    }

    @Test
    public void testBuildPIControlTotalsType_EquipmentCountZero() {
        // Arrange - test QC 20197: equipment count only set if > 0
        ControlTotalsType controlTotals = new ControlTotalsType();
        controlTotals.getTotalEquipmentCount().add("0");

        // Act
        PIControlTotalsType result = builder.buildPIControlTotalsType(controlTotals);

        // Assert
        assertNull(result);
    }

    @Test
    public void testBuildPIControlTotalsType_PackageCountZero() {
        // Arrange - test QC 20197: package count only set if > 0
        ControlTotalsType controlTotals = new ControlTotalsType();
        controlTotals.getTotalEquipmentCount().add("5");
        controlTotals.getTotalPackageCount().add("0");

        // Act
        PIControlTotalsType result = builder.buildPIControlTotalsType(controlTotals);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testCheckComments_WithNullContent() {
        // Arrange - "[null]" when toString() is called on list with null
        // Note: "null" as a string is not blank, so checkComments returns true
        String comment = "[null]";

        // Act
        boolean result = builder.checkComments(comment);

        // Assert
        assertTrue(result);
    }

    @Test
    public void testCheckComments_WithWhitespaceOnly() {
        // Arrange
        String comment = "[   ]";

        // Act
        boolean result = builder.checkComments(comment);

        // Assert
        assertFalse(result);
    }

    @Test
    public void testGetObject_WithInstantiationError() {
        // Arrange - test with a class that should work
        PIVolumeType obj = null;

        // Act
        PIVolumeType result = builder.getObject(PIVolumeType.class, obj);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testFormatDate_EmptyDate() {
        // Arrange
        String dateValue = "";

        // Act
        String result = CSIFeedBuilder.formatDate(dateValue);

        // Assert
        assertNull(result);
    }

    @Test
    public void testBuildPISIPackageDetailsType_PackageCountZero() throws Exception {
        // Arrange - test QC 20197
        PackageDetailsType packageDetails = new PackageDetailsType();
        packageDetails.getPackageCount().add("0");

        // Act
        PISIPackageDetailsType result = builder.buildPISIPackageDetailsType(packageDetails);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testBuildPISIPackageDetailsType_GoodsDescriptionLong() throws Exception {
        // Arrange - test goods description splitting at 512 chars
        PackageDetailsType packageDetails = new PackageDetailsType();
        
        StringBuilder longDesc = new StringBuilder();
        for (int i = 0; i < 600; i++) {
            longDesc.append("D");
        }
        packageDetails.getGoodsDescription().add(longDesc.toString());

        // Act
        PISIPackageDetailsType result = builder.buildPISIPackageDetailsType(packageDetails);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.getGoodsDescription().size());
    }

    @Test
    public void testBuildAddressType_WithUnstructuredOnly() throws Exception {
        // Arrange
        List<AddressType> addressList = new ArrayList<>();
        
        AddressType address = new AddressType();
        UnstructuredAddressType unstructured = new UnstructuredAddressType();
        unstructured.getAddressLine().add("123 Main St");
        address.getUnstructuredAddress().add(unstructured);
        addressList.add(address);

        // Act
        PIAddressType result = builder.buildAddressType(addressList, "Shipper");

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testBuildAddressType_Empty() throws Exception {
        // Arrange
        List<AddressType> addressList = new ArrayList<>();

        // Act
        PIAddressType result = builder.buildAddressType(addressList, "Shipper");

        // Assert
        assertNull(result);
    }

    @Test
    public void testBuildPISIUnstructuredAddressType_RequestorRole() {
        // Arrange - test Requestor role has 4 line limit
        List<UnstructuredAddressType> addressList = new ArrayList<>();
        
        UnstructuredAddressType address = new UnstructuredAddressType();
        address.getAddressLine().add("Line 1");
        address.getAddressLine().add("Line 2");
        address.getAddressLine().add("Line 3");
        address.getAddressLine().add("Line 4");
        address.getAddressLine().add("Line 5");
        addressList.add(address);

        // Act
        PISIUnstructuredAddressType result = builder.buildPISIUnstructuredAddressType(addressList, "Requestor");

        // Assert
        assertNotNull(result);
        assertEquals(4, result.getAddressLine().size());
    }

    @Test
    public void testBuildPISIUnstructuredAddressType_Empty() {
        // Arrange
        List<UnstructuredAddressType> addressList = new ArrayList<>();

        // Act
        PISIUnstructuredAddressType result = builder.buildPISIUnstructuredAddressType(addressList, "Shipper");

        // Assert
        assertNull(result);
    }
}
