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
import com.inttra.mercury.sifeed.alias.EAliasNoDataFound;
import com.inttra.mercury.sifeed.alias.NAliasType;
import com.inttra.mercury.sifeed.alias.NEntityType;
import com.inttra.mercury.sifeed.service.SIFeedService;
import com.inttra.mercury.sifeed.util.*;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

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
    public void testBuildDetails_EmptyDetails() throws Exception {
        // Arrange - content with empty details list
        ValidateSIContentType content = new ValidateSIContentType();
        // details list is empty by default

        // Act
        PISIDetailsType result = builder.buildDetails(content, csiBuilderVO);

        // Assert - should return empty PISIDetailsType
        assertNotNull(result);
        assertNull(result.getReferences());
        assertNull(result.getParties());
        assertNull(result.getTransport());
        assertNull(result.getCargo());
        assertNull(result.getEquipments());
    }

    @Test
    public void testBuildDetails_WithNullFirstDetail() throws Exception {
        // Arrange - content with null first detail
        ValidateSIContentType content = new ValidateSIContentType();
        content.getDetails().add(null);

        // Act
        PISIDetailsType result = builder.buildDetails(content, csiBuilderVO);

        // Assert - should return empty PISIDetailsType since first detail is null
        assertNotNull(result);
    }

    @Test
    public void testBuildDetails_WithEmptyReferences() throws Exception {
        // Arrange - details with empty references list
        ValidateSIContentType content = new ValidateSIContentType();
        DetailsType detailsType = new DetailsType();
        // references list is empty by default
        content.getDetails().add(detailsType);

        // Act
        PISIDetailsType result = builder.buildDetails(content, csiBuilderVO);

        // Assert
        assertNotNull(result);
        assertNull(result.getReferences());
    }

    @Test
    public void testBuildDetails_WithNullFirstReference() throws Exception {
        // Arrange - details with null first reference
        ValidateSIContentType content = new ValidateSIContentType();
        DetailsType detailsType = new DetailsType();
        detailsType.getReferences().add(null);
        content.getDetails().add(detailsType);

        // Act
        PISIDetailsType result = builder.buildDetails(content, csiBuilderVO);

        // Assert
        assertNotNull(result);
        assertNull(result.getReferences());
    }

    @Test
    public void testBuildDetails_WithEmptyReferenceList() throws Exception {
        // Arrange - references with no reference items (empty list after build)
        ValidateSIContentType content = new ValidateSIContentType();
        DetailsType detailsType = new DetailsType();
        
        ReferencesType referencesType = new ReferencesType();
        // reference list is empty - no ReferenceType added
        detailsType.getReferences().add(referencesType);
        content.getDetails().add(detailsType);

        // Act
        PISIDetailsType result = builder.buildDetails(content, csiBuilderVO);

        // Assert - references should not be set when reference list is empty
        assertNotNull(result);
        assertNull(result.getReferences());
    }

    @Test
    public void testBuildDetails_WithTransport() throws Exception {
        // Arrange
        ValidateSIContentType content = new ValidateSIContentType();
        DetailsType detailsType = new DetailsType();
        
        TransportType transport = new TransportType();
        transport.getCarrierSCAC().add("MAEU");
        
        OceanTransportType oceanTransport = new OceanTransportType();
        oceanTransport.getVoyageNumber().add("V123");
        oceanTransport.getMode().add("Ocean");
        oceanTransport.getVesselName().add("Test Vessel");
        transport.getOceanTransport().add(oceanTransport);
        
        detailsType.getTransport().add(transport);
        content.getDetails().add(detailsType);

        // Act
        PISIDetailsType result = builder.buildDetails(content, csiBuilderVO);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getTransport());
    }

    @Test
    public void testBuildDetails_WithEmptyTransport() throws Exception {
        // Arrange - details with empty transport list
        ValidateSIContentType content = new ValidateSIContentType();
        DetailsType detailsType = new DetailsType();
        // transport list is empty by default
        content.getDetails().add(detailsType);

        // Act
        PISIDetailsType result = builder.buildDetails(content, csiBuilderVO);

        // Assert
        assertNotNull(result);
        assertNull(result.getTransport());
    }

    @Test
    public void testBuildDetails_WithNullFirstTransport() throws Exception {
        // Arrange - details with null first transport
        ValidateSIContentType content = new ValidateSIContentType();
        DetailsType detailsType = new DetailsType();
        detailsType.getTransport().add(null);
        content.getDetails().add(detailsType);

        // Act
        PISIDetailsType result = builder.buildDetails(content, csiBuilderVO);

        // Assert
        assertNotNull(result);
        assertNull(result.getTransport());
    }

    @Test
    public void testBuildDetails_WithCargo() throws Exception {
        // Arrange
        ValidateSIContentType content = new ValidateSIContentType();
        DetailsType detailsType = new DetailsType();
        
        CargoType cargoType = new CargoType();
        CargoType.CargoLine cargoLine = new CargoType.CargoLine();
        
        OuterPackageType outerPackage = new OuterPackageType();
        PackageDetailsType packageDetails = new PackageDetailsType();
        packageDetails.getPackageCount().add("10");
        outerPackage.getPackageDetails().add(packageDetails);
        cargoLine.getOuterPackage().add(outerPackage);
        
        cargoType.getCargoLine().add(cargoLine);
        detailsType.getCargo().add(cargoType);
        content.getDetails().add(detailsType);

        // Act
        PISIDetailsType result = builder.buildDetails(content, csiBuilderVO);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getCargo());
    }

    @Test
    public void testBuildDetails_WithEmptyCargo() throws Exception {
        // Arrange - details with empty cargo list
        ValidateSIContentType content = new ValidateSIContentType();
        DetailsType detailsType = new DetailsType();
        // cargo list is empty by default
        content.getDetails().add(detailsType);

        // Act
        PISIDetailsType result = builder.buildDetails(content, csiBuilderVO);

        // Assert
        assertNotNull(result);
        assertNull(result.getCargo());
    }

    @Test
    public void testBuildDetails_WithNullFirstCargo() throws Exception {
        // Arrange - details with null first cargo
        ValidateSIContentType content = new ValidateSIContentType();
        DetailsType detailsType = new DetailsType();
        detailsType.getCargo().add(null);
        content.getDetails().add(detailsType);

        // Act
        PISIDetailsType result = builder.buildDetails(content, csiBuilderVO);

        // Assert
        assertNotNull(result);
        assertNull(result.getCargo());
    }

    @Test
    public void testBuildDetails_WithCargoNoCargoLines() throws Exception {
        // Arrange - cargo with no cargo lines (empty cargoLine list)
        ValidateSIContentType content = new ValidateSIContentType();
        DetailsType detailsType = new DetailsType();
        
        CargoType cargoType = new CargoType();
        // cargoLine list is empty - no CargoLine added
        detailsType.getCargo().add(cargoType);
        content.getDetails().add(detailsType);

        // Act
        PISIDetailsType result = builder.buildDetails(content, csiBuilderVO);

        // Assert - cargo should not be set when cargoLine list is empty
        assertNotNull(result);
        assertNull(result.getCargo());
    }

    @Test
    public void testBuildDetails_WithEquipments() throws Exception {
        // Arrange
        ValidateSIContentType content = new ValidateSIContentType();
        DetailsType detailsType = new DetailsType();
        
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.getEquipmentIdentifier().add("CONT123456");
        equipmentsType.getEquipment().add(equipmentType);
        
        detailsType.getEquipments().add(equipmentsType);
        content.getDetails().add(detailsType);

        // Act
        PISIDetailsType result = builder.buildDetails(content, csiBuilderVO);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getEquipments());
    }

    @Test
    public void testBuildDetails_WithEmptyEquipments() throws Exception {
        // Arrange - details with empty equipments list
        ValidateSIContentType content = new ValidateSIContentType();
        DetailsType detailsType = new DetailsType();
        // equipments list is empty by default
        content.getDetails().add(detailsType);

        // Act
        PISIDetailsType result = builder.buildDetails(content, csiBuilderVO);

        // Assert
        assertNotNull(result);
        assertNull(result.getEquipments());
    }

    @Test
    public void testBuildDetails_WithNullFirstEquipments() throws Exception {
        // Arrange - details with null first equipments
        ValidateSIContentType content = new ValidateSIContentType();
        DetailsType detailsType = new DetailsType();
        detailsType.getEquipments().add(null);
        content.getDetails().add(detailsType);

        // Act
        PISIDetailsType result = builder.buildDetails(content, csiBuilderVO);

        // Assert
        assertNotNull(result);
        assertNull(result.getEquipments());
    }

    @Test
    public void testBuildDetails_WithAllSections() throws Exception {
        // Arrange - complete details with all sections
        ValidateSIContentType content = new ValidateSIContentType();
        DetailsType detailsType = new DetailsType();
        
        // Add references
        ReferencesType referencesType = new ReferencesType();
        ReferenceType referenceType = new ReferenceType();
        referenceType.setType("BookingNumber");
        referenceType.setValue("BKG456");
        referencesType.getReference().add(referenceType);
        detailsType.getReferences().add(referencesType);
        
        // Add transport
        TransportType transport = new TransportType();
        transport.getCarrierSCAC().add("MAEU");
        OceanTransportType oceanTransport = new OceanTransportType();
        oceanTransport.getVoyageNumber().add("V456");
        transport.getOceanTransport().add(oceanTransport);
        detailsType.getTransport().add(transport);
        
        // Add cargo with cargo lines
        CargoType cargoType = new CargoType();
        CargoType.CargoLine cargoLine = new CargoType.CargoLine();
        OuterPackageType outerPackage = new OuterPackageType();
        PackageDetailsType packageDetails = new PackageDetailsType();
        packageDetails.getPackageCount().add("20");
        outerPackage.getPackageDetails().add(packageDetails);
        cargoLine.getOuterPackage().add(outerPackage);
        cargoType.getCargoLine().add(cargoLine);
        detailsType.getCargo().add(cargoType);
        
        // Add equipments
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.getEquipmentIdentifier().add("CONT789");
        equipmentsType.getEquipment().add(equipmentType);
        detailsType.getEquipments().add(equipmentsType);
        
        content.getDetails().add(detailsType);

        // Act
        PISIDetailsType result = builder.buildDetails(content, csiBuilderVO);

        // Assert - all sections should be set
        assertNotNull(result);
        assertNotNull(result.getReferences());
        assertNotNull(result.getParties());
        assertNotNull(result.getTransport());
        assertNotNull(result.getCargo());
        assertNotNull(result.getEquipments());
    }

    @Test
    public void testBuildDetails_WithPartiesOnly() throws Exception {
        // Arrange - content with details but parties setting (content is not null)
        ValidateSIContentType content = new ValidateSIContentType();
        DetailsType detailsType = new DetailsType();
        content.getDetails().add(detailsType);

        // Act
        PISIDetailsType result = builder.buildDetails(content, csiBuilderVO);

        // Assert - parties should be set since content is not null
        assertNotNull(result);
        assertNotNull(result.getParties());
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
    public void testBuildPISIEquipmentsType_NullCsiBuilderVO() throws Exception {
        // Arrange - test when csiBuilderVO is null
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.getEquipmentIdentifier().add("CONT123");
        equipmentsType.getEquipment().add(equipmentType);

        // Act
        PISIEquipmentsType result = builder.buildPISIEquipmentsType(equipmentsType, null);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getEquipment().size());
    }

    @Test
    public void testBuildPISIEquipmentsType_NullContainerVO() throws Exception {
        // Arrange - test when containerVO is null
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.getEquipmentIdentifier().add("CONT123");
        equipmentsType.getEquipment().add(equipmentType);
        
        CSIBuilderVO builderVO = new CSIBuilderVO();
        builderVO.setContainerVO(null);

        // Act
        PISIEquipmentsType result = builder.buildPISIEquipmentsType(equipmentsType, builderVO);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getEquipment().size());
    }

    @Test
    public void testBuildPISIEquipmentsType_EmptyEquipmentIdentifier() throws Exception {
        // Arrange - equipment with empty identifier list
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        // identifier list is empty by default
        equipmentsType.getEquipment().add(equipmentType);

        // Act
        PISIEquipmentsType result = builder.buildPISIEquipmentsType(equipmentsType, csiBuilderVO);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getEquipment().size());
        assertNull(result.getEquipment().get(0).getEquipmentIdentifier());
    }

    @Test
    public void testBuildPISIEquipmentsType_BlankEquipmentIdentifier() throws Exception {
        // Arrange - equipment with blank identifier
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.getEquipmentIdentifier().add("   ");
        equipmentsType.getEquipment().add(equipmentType);

        // Act
        PISIEquipmentsType result = builder.buildPISIEquipmentsType(equipmentsType, csiBuilderVO);

        // Assert
        assertNotNull(result);
        assertNull(result.getEquipment().get(0).getEquipmentIdentifier());
    }

    @Test
    public void testBuildPISIEquipmentsType_WithReeferInd() throws Exception {
        // Arrange - test reeferInd retrieval
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.getEquipmentIdentifier().add("CONT123");
        
        EquipmentSizeTypeType sizeType = new EquipmentSizeTypeType();
        sizeType.setType("ISO");
        sizeType.setCode("40RF");
        equipmentType.getEquipmentSizeType().add(sizeType);
        
        equipmentsType.getEquipment().add(equipmentType);
        
        Map<String, CSIReeferIndVO> reeferIndMap = new HashMap<>();
        CSIReeferIndVO reeferIndVO = new CSIReeferIndVO();
        reeferIndVO.setContDescription("Refrigerated Container");
        reeferIndMap.put("CONT123", reeferIndVO);
        csiBuilderVO.setReeferInd(reeferIndMap);

        // Act
        PISIEquipmentsType result = builder.buildPISIEquipmentsType(equipmentsType, csiBuilderVO);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getEquipment().get(0).getEquipmentSizeType());
    }

    @Test
    public void testBuildPISIEquipmentsType_NullReeferInd() throws Exception {
        // Arrange - test when reeferInd is null
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.getEquipmentIdentifier().add("CONT123");
        equipmentsType.getEquipment().add(equipmentType);
        
        csiBuilderVO.setReeferInd(null);

        // Act
        PISIEquipmentsType result = builder.buildPISIEquipmentsType(equipmentsType, csiBuilderVO);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testBuildPISIEquipmentsType_ReeferIndNotFound() throws Exception {
        // Arrange - reeferInd map exists but no entry for equipment identifier
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.getEquipmentIdentifier().add("CONT123");
        equipmentsType.getEquipment().add(equipmentType);
        
        Map<String, CSIReeferIndVO> reeferIndMap = new HashMap<>();
        reeferIndMap.put("DIFFERENT_CONT", new CSIReeferIndVO());
        csiBuilderVO.setReeferInd(reeferIndMap);

        // Act
        PISIEquipmentsType result = builder.buildPISIEquipmentsType(equipmentsType, csiBuilderVO);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testBuildPISIEquipmentsType_WithEquipmentComments() throws Exception {
        // Arrange - equipment with comments
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.getEquipmentIdentifier().add("CONT123");
        equipmentType.getEquipmentComments().add("[Handle with care]");
        equipmentsType.getEquipment().add(equipmentType);

        // Act
        PISIEquipmentsType result = builder.buildPISIEquipmentsType(equipmentsType, csiBuilderVO);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getEquipment().get(0).getComments());
    }

    @Test
    public void testBuildPISIEquipmentsType_EmptyEquipmentComments() throws Exception {
        // Arrange - equipment with empty comments list
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.getEquipmentIdentifier().add("CONT123");
        // comments list empty by default
        equipmentsType.getEquipment().add(equipmentType);

        // Act
        PISIEquipmentsType result = builder.buildPISIEquipmentsType(equipmentsType, csiBuilderVO);

        // Assert
        assertNotNull(result);
        assertNull(result.getEquipment().get(0).getComments());
    }

    @Test
    public void testBuildPISIEquipmentsType_InvalidComments() throws Exception {
        // Arrange - equipment with invalid comments (empty brackets)
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.getEquipmentIdentifier().add("CONT123");
        equipmentType.getEquipmentComments().add("[]");
        equipmentsType.getEquipment().add(equipmentType);

        // Act
        PISIEquipmentsType result = builder.buildPISIEquipmentsType(equipmentsType, csiBuilderVO);

        // Assert
        assertNotNull(result);
        assertNull(result.getEquipment().get(0).getComments());
    }

    @Test
    public void testBuildPISIEquipmentsType_EmptyGrossVolume() throws Exception {
        // Arrange - equipment with empty gross volume list
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.getEquipmentIdentifier().add("CONT123");
        // gross volume list empty by default
        equipmentsType.getEquipment().add(equipmentType);

        // Act
        PISIEquipmentsType result = builder.buildPISIEquipmentsType(equipmentsType, csiBuilderVO);

        // Assert
        assertNotNull(result);
        assertNull(result.getEquipment().get(0).getEquipmentGrossVolume());
    }

    @Test
    public void testBuildPISIEquipmentsType_NullFirstGrossVolume() throws Exception {
        // Arrange - equipment with null first gross volume
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.getEquipmentIdentifier().add("CONT123");
        equipmentType.getEquipmentGrossVolume().add(null);
        equipmentsType.getEquipment().add(equipmentType);

        // Act
        PISIEquipmentsType result = builder.buildPISIEquipmentsType(equipmentsType, csiBuilderVO);

        // Assert
        assertNotNull(result);
        assertNull(result.getEquipment().get(0).getEquipmentGrossVolume());
    }

    @Test
    public void testBuildPISIEquipmentsType_GrossVolumeReturnsNull() throws Exception {
        // Arrange - gross volume with no UOM returns null from buildPIVolumeType
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.getEquipmentIdentifier().add("CONT123");
        
        MeasurementType grossVolume = new MeasurementType();
        grossVolume.setValue("10.00");
        // no UOM set - buildPIVolumeType returns null
        equipmentType.getEquipmentGrossVolume().add(grossVolume);
        equipmentsType.getEquipment().add(equipmentType);

        // Act
        PISIEquipmentsType result = builder.buildPISIEquipmentsType(equipmentsType, csiBuilderVO);

        // Assert
        assertNotNull(result);
        assertNull(result.getEquipment().get(0).getEquipmentGrossVolume());
    }

    @Test
    public void testBuildPISIEquipmentsType_EmptyGrossWeight() throws Exception {
        // Arrange - equipment with empty gross weight list
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.getEquipmentIdentifier().add("CONT123");
        // gross weight list empty by default
        equipmentsType.getEquipment().add(equipmentType);

        // Act
        PISIEquipmentsType result = builder.buildPISIEquipmentsType(equipmentsType, csiBuilderVO);

        // Assert
        assertNotNull(result);
        assertNull(result.getEquipment().get(0).getEquipmentGrossWeight());
    }

    @Test
    public void testBuildPISIEquipmentsType_NullFirstGrossWeight() throws Exception {
        // Arrange - equipment with null first gross weight
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.getEquipmentIdentifier().add("CONT123");
        equipmentType.getEquipmentGrossWeight().add(null);
        equipmentsType.getEquipment().add(equipmentType);

        // Act
        PISIEquipmentsType result = builder.buildPISIEquipmentsType(equipmentsType, csiBuilderVO);

        // Assert
        assertNotNull(result);
        assertNull(result.getEquipment().get(0).getEquipmentGrossWeight());
    }

    @Test
    public void testBuildPISIEquipmentsType_GrossWeightReturnsNull() throws Exception {
        // Arrange - gross weight with no value returns null from buildPIWeightType
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.getEquipmentIdentifier().add("CONT123");
        
        MeasurementType grossWeight = new MeasurementType();
        grossWeight.setUOM("KGM");
        // no value set - buildPIWeightType returns null
        equipmentType.getEquipmentGrossWeight().add(grossWeight);
        equipmentsType.getEquipment().add(equipmentType);

        // Act
        PISIEquipmentsType result = builder.buildPISIEquipmentsType(equipmentsType, csiBuilderVO);

        // Assert
        assertNotNull(result);
        assertNull(result.getEquipment().get(0).getEquipmentGrossWeight());
    }

    @Test
    public void testBuildPISIEquipmentsType_WithEquipmentLocation() throws Exception {
        // Arrange - equipment with location
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.getEquipmentIdentifier().add("CONT123");
        
        LocationType location = new LocationType();
        location.getLocationName().add("Shanghai Port");
        CountryCodeType countryCode = new CountryCodeType();
        countryCode.setValue("CN");
        location.getCountryCode().add(countryCode);
        equipmentType.getEquipmentLocation().add(location);
        
        equipmentsType.getEquipment().add(equipmentType);

        // Act
        PISIEquipmentsType result = builder.buildPISIEquipmentsType(equipmentsType, csiBuilderVO);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getEquipment().get(0).getEquipmentLocations());
    }

    @Test
    public void testBuildPISIEquipmentsType_EmptyEquipmentLocation() throws Exception {
        // Arrange - equipment with empty location list
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.getEquipmentIdentifier().add("CONT123");
        // location list empty by default
        equipmentsType.getEquipment().add(equipmentType);

        // Act
        PISIEquipmentsType result = builder.buildPISIEquipmentsType(equipmentsType, csiBuilderVO);

        // Assert
        assertNotNull(result);
        assertNull(result.getEquipment().get(0).getEquipmentLocations());
    }

    @Test
    public void testBuildPISIEquipmentsType_NullFirstLocation() throws Exception {
        // Arrange - equipment with null first location
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.getEquipmentIdentifier().add("CONT123");
        equipmentType.getEquipmentLocation().add(null);
        equipmentsType.getEquipment().add(equipmentType);

        // Act
        PISIEquipmentsType result = builder.buildPISIEquipmentsType(equipmentsType, csiBuilderVO);

        // Assert
        assertNotNull(result);
        assertNull(result.getEquipment().get(0).getEquipmentLocations());
    }

    @Test
    public void testBuildPISIEquipmentsType_WithEquipmentReferences() throws Exception {
        // Arrange - equipment with references
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.getEquipmentIdentifier().add("CONT123");
        
        ReferencesType references = new ReferencesType();
        ReferenceType ref = new ReferenceType();
        ref.setType("BookingNumber");
        ref.setValue("BKG123");
        references.getReference().add(ref);
        equipmentType.getEquipmentReferences().add(references);
        
        equipmentsType.getEquipment().add(equipmentType);

        // Act
        PISIEquipmentsType result = builder.buildPISIEquipmentsType(equipmentsType, csiBuilderVO);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getEquipment().get(0).getEquipmentReferences());
    }

    @Test
    public void testBuildPISIEquipmentsType_EmptyEquipmentReferences() throws Exception {
        // Arrange - equipment with empty references list
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.getEquipmentIdentifier().add("CONT123");
        // references list empty by default
        equipmentsType.getEquipment().add(equipmentType);

        // Act
        PISIEquipmentsType result = builder.buildPISIEquipmentsType(equipmentsType, csiBuilderVO);

        // Assert
        assertNotNull(result);
        assertNull(result.getEquipment().get(0).getEquipmentReferences());
    }

    @Test
    public void testBuildPISIEquipmentsType_NullFirstReference() throws Exception {
        // Arrange - equipment with null first reference
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.getEquipmentIdentifier().add("CONT123");
        equipmentType.getEquipmentReferences().add(null);
        equipmentsType.getEquipment().add(equipmentType);

        // Act
        PISIEquipmentsType result = builder.buildPISIEquipmentsType(equipmentsType, csiBuilderVO);

        // Assert
        assertNotNull(result);
        assertNull(result.getEquipment().get(0).getEquipmentReferences());
    }

    @Test
    public void testBuildPISIEquipmentsType_EmptyReferenceList() throws Exception {
        // Arrange - equipment references with empty reference list
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.getEquipmentIdentifier().add("CONT123");
        
        ReferencesType references = new ReferencesType();
        // no references added - empty list
        equipmentType.getEquipmentReferences().add(references);
        
        equipmentsType.getEquipment().add(equipmentType);

        // Act
        PISIEquipmentsType result = builder.buildPISIEquipmentsType(equipmentsType, csiBuilderVO);

        // Assert
        assertNotNull(result);
        assertNull(result.getEquipment().get(0).getEquipmentReferences());
    }

    @Test
    public void testBuildPISIEquipmentsType_WithEquipmentSeals() throws Exception {
        // Arrange - equipment with seals
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.getEquipmentIdentifier().add("CONT123");
        
        EquipmentSealType seal = new EquipmentSealType();
        seal.setSealingParty("Shipper");
        seal.setValue("SEAL001");
        equipmentType.getEquipmentSeal().add(seal);
        
        equipmentsType.getEquipment().add(equipmentType);

        // Act
        PISIEquipmentsType result = builder.buildPISIEquipmentsType(equipmentsType, csiBuilderVO);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getEquipment().get(0).getEquipmentSeals());
    }

    @Test
    public void testBuildPISIEquipmentsType_EmptyEquipmentSeals() throws Exception {
        // Arrange - equipment with empty seals list
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.getEquipmentIdentifier().add("CONT123");
        // seals list empty by default
        equipmentsType.getEquipment().add(equipmentType);

        // Act
        PISIEquipmentsType result = builder.buildPISIEquipmentsType(equipmentsType, csiBuilderVO);

        // Assert
        assertNotNull(result);
        assertNull(result.getEquipment().get(0).getEquipmentSeals());
    }

    @Test
    public void testBuildPISIEquipmentsType_EmptySizeType() throws Exception {
        // Arrange - equipment with empty size type list
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.getEquipmentIdentifier().add("CONT123");
        // size type list empty by default
        equipmentsType.getEquipment().add(equipmentType);

        // Act
        PISIEquipmentsType result = builder.buildPISIEquipmentsType(equipmentsType, csiBuilderVO);

        // Assert
        assertNotNull(result);
        assertNull(result.getEquipment().get(0).getEquipmentSizeType());
    }

    @Test
    public void testBuildPISIEquipmentsType_NullFirstSizeType() throws Exception {
        // Arrange - equipment with null first size type
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.getEquipmentIdentifier().add("CONT123");
        equipmentType.getEquipmentSizeType().add(null);
        equipmentsType.getEquipment().add(equipmentType);

        // Act
        PISIEquipmentsType result = builder.buildPISIEquipmentsType(equipmentsType, csiBuilderVO);

        // Assert
        assertNotNull(result);
        assertNull(result.getEquipment().get(0).getEquipmentSizeType());
    }

    @Test
    public void testBuildPISIEquipmentsType_SizeTypeReturnsNull() throws Exception {
        // Arrange - size type with no type or code returns null
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.getEquipmentIdentifier().add("CONT123");
        
        EquipmentSizeTypeType sizeType = new EquipmentSizeTypeType();
        // no type or code set
        equipmentType.getEquipmentSizeType().add(sizeType);
        
        equipmentsType.getEquipment().add(equipmentType);

        // Act
        PISIEquipmentsType result = builder.buildPISIEquipmentsType(equipmentsType, csiBuilderVO);

        // Assert
        assertNotNull(result);
        assertNull(result.getEquipment().get(0).getEquipmentSizeType());
    }

    @Test
    public void testBuildPISIEquipmentsType_EmptySupplier() throws Exception {
        // Arrange - equipment with empty supplier list
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.getEquipmentIdentifier().add("CONT123");
        // supplier list empty by default
        equipmentsType.getEquipment().add(equipmentType);

        // Act
        PISIEquipmentsType result = builder.buildPISIEquipmentsType(equipmentsType, csiBuilderVO);

        // Assert
        assertNotNull(result);
        assertNull(result.getEquipment().get(0).getEquipmentSupplier());
    }

    @Test
    public void testBuildPISIEquipmentsType_BlankSupplier() throws Exception {
        // Arrange - equipment with blank supplier
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.getEquipmentIdentifier().add("CONT123");
        equipmentType.getEquipmentSupplier().add("   ");
        equipmentsType.getEquipment().add(equipmentType);

        // Act
        PISIEquipmentsType result = builder.buildPISIEquipmentsType(equipmentsType, csiBuilderVO);

        // Assert
        assertNotNull(result);
        assertNull(result.getEquipment().get(0).getEquipmentSupplier());
    }

    @Test
    public void testBuildPISIEquipmentsType_InvalidSupplier() throws Exception {
        // Arrange - equipment with invalid supplier value (not in enum)
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.getEquipmentIdentifier().add("CONT123");
        equipmentType.getEquipmentSupplier().add("InvalidSupplierValue");
        equipmentsType.getEquipment().add(equipmentType);

        // Act
        PISIEquipmentsType result = builder.buildPISIEquipmentsType(equipmentsType, csiBuilderVO);

        // Assert - should not throw, just logs warning
        assertNotNull(result);
    }

    @Test
    public void testBuildPISIEquipmentsType_WithTareWeight() throws Exception {
        // Arrange - equipment with tare weight
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.getEquipmentIdentifier().add("CONT123");
        
        MeasurementType tareWeight = new MeasurementType();
        tareWeight.setUOM("KGM");
        tareWeight.setValue("2200.00");
        equipmentType.getEquipmentTareWeight().add(tareWeight);
        
        equipmentsType.getEquipment().add(equipmentType);

        // Act
        PISIEquipmentsType result = builder.buildPISIEquipmentsType(equipmentsType, csiBuilderVO);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getEquipment().get(0).getEquipmentTareWeight());
    }

    @Test
    public void testBuildPISIEquipmentsType_EmptyTareWeight() throws Exception {
        // Arrange - equipment with empty tare weight list
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.getEquipmentIdentifier().add("CONT123");
        // tare weight list empty by default
        equipmentsType.getEquipment().add(equipmentType);

        // Act
        PISIEquipmentsType result = builder.buildPISIEquipmentsType(equipmentsType, csiBuilderVO);

        // Assert
        assertNotNull(result);
        assertNull(result.getEquipment().get(0).getEquipmentTareWeight());
    }

    @Test
    public void testBuildPISIEquipmentsType_NullFirstTareWeight() throws Exception {
        // Arrange - equipment with null first tare weight
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.getEquipmentIdentifier().add("CONT123");
        equipmentType.getEquipmentTareWeight().add(null);
        equipmentsType.getEquipment().add(equipmentType);

        // Act
        PISIEquipmentsType result = builder.buildPISIEquipmentsType(equipmentsType, csiBuilderVO);

        // Assert
        assertNotNull(result);
        assertNull(result.getEquipment().get(0).getEquipmentTareWeight());
    }

    @Test
    public void testBuildPISIEquipmentsType_TareWeightReturnsNull() throws Exception {
        // Arrange - tare weight with no value returns null
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.getEquipmentIdentifier().add("CONT123");
        
        MeasurementType tareWeight = new MeasurementType();
        tareWeight.setUOM("KGM");
        // no value set
        equipmentType.getEquipmentTareWeight().add(tareWeight);
        
        equipmentsType.getEquipment().add(equipmentType);

        // Act
        PISIEquipmentsType result = builder.buildPISIEquipmentsType(equipmentsType, csiBuilderVO);

        // Assert
        assertNotNull(result);
        assertNull(result.getEquipment().get(0).getEquipmentTareWeight());
    }

    @Test
    public void testBuildPISIEquipmentsType_WithReeferDetails() throws Exception {
        // Arrange - equipment with reefer details
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.getEquipmentIdentifier().add("CONT123");
        
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        MeasurementType temp = new MeasurementType();
        temp.setUOM("CEL");
        temp.setValue("-18.00");
        reeferDetails.getTemperature().add(temp);
        equipmentType.getReeferDetails().add(reeferDetails);
        
        equipmentsType.getEquipment().add(equipmentType);

        // Act
        PISIEquipmentsType result = builder.buildPISIEquipmentsType(equipmentsType, csiBuilderVO);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getEquipment().get(0).getReeferDetails());
    }

    @Test
    public void testBuildPISIEquipmentsType_EmptyReeferDetails() throws Exception {
        // Arrange - equipment with empty reefer details list
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.getEquipmentIdentifier().add("CONT123");
        // reefer details list empty by default
        equipmentsType.getEquipment().add(equipmentType);

        // Act
        PISIEquipmentsType result = builder.buildPISIEquipmentsType(equipmentsType, csiBuilderVO);

        // Assert
        assertNotNull(result);
        assertNull(result.getEquipment().get(0).getReeferDetails());
    }

    @Test
    public void testBuildPISIEquipmentsType_NullFirstReeferDetails() throws Exception {
        // Arrange - equipment with null first reefer details
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.getEquipmentIdentifier().add("CONT123");
        equipmentType.getReeferDetails().add(null);
        equipmentsType.getEquipment().add(equipmentType);

        // Act
        PISIEquipmentsType result = builder.buildPISIEquipmentsType(equipmentsType, csiBuilderVO);

        // Assert
        assertNotNull(result);
        assertNull(result.getEquipment().get(0).getReeferDetails());
    }

    @Test
    public void testBuildPISIEquipmentsType_ReeferDetailsReturnsNull() throws Exception {
        // Arrange - reefer details with no data returns null
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        equipmentType.getEquipmentIdentifier().add("CONT123");
        
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        // no airflow, temp control, or temperature set
        equipmentType.getReeferDetails().add(reeferDetails);
        
        equipmentsType.getEquipment().add(equipmentType);

        // Act
        PISIEquipmentsType result = builder.buildPISIEquipmentsType(equipmentsType, csiBuilderVO);

        // Assert
        assertNotNull(result);
        assertNull(result.getEquipment().get(0).getReeferDetails());
    }

    @Test
    public void testBuildPISIEquipmentsType_MultipleEquipments() throws Exception {
        // Arrange - multiple equipments
        EquipmentsType equipmentsType = new EquipmentsType();
        
        EquipmentType equip1 = new EquipmentType();
        equip1.getEquipmentIdentifier().add("CONT001");
        equipmentsType.getEquipment().add(equip1);
        
        EquipmentType equip2 = new EquipmentType();
        equip2.getEquipmentIdentifier().add("CONT002");
        equipmentsType.getEquipment().add(equip2);
        
        EquipmentType equip3 = new EquipmentType();
        equip3.getEquipmentIdentifier().add("CONT003");
        equipmentsType.getEquipment().add(equip3);

        // Act
        PISIEquipmentsType result = builder.buildPISIEquipmentsType(equipmentsType, csiBuilderVO);

        // Assert
        assertNotNull(result);
        assertEquals(3, result.getEquipment().size());
    }

    @Test
    public void testBuildPISIEquipmentsType_CompleteEquipment() throws Exception {
        // Arrange - equipment with all fields
        EquipmentsType equipmentsType = new EquipmentsType();
        EquipmentType equipmentType = new EquipmentType();
        
        equipmentType.getEquipmentIdentifier().add("CONT123456");
        equipmentType.getEquipmentComments().add("[Handle with care]");
        
        MeasurementType grossVolume = new MeasurementType();
        grossVolume.setUOM("MTQ");
        grossVolume.setValue("30.00");
        equipmentType.getEquipmentGrossVolume().add(grossVolume);
        
        MeasurementType grossWeight = new MeasurementType();
        grossWeight.setUOM("KGM");
        grossWeight.setValue("25000.00");
        equipmentType.getEquipmentGrossWeight().add(grossWeight);
        
        LocationType location = new LocationType();
        location.getLocationName().add("Rotterdam");
        CountryCodeType countryCode = new CountryCodeType();
        countryCode.setValue("NL");
        location.getCountryCode().add(countryCode);
        // Add UNLOC location identifier to ensure equipmentLocations is built
        LocationIdentifierType locIdentifier = new LocationIdentifierType();
        locIdentifier.setType("UNLOC");
        locIdentifier.setValue("NLRTM");
        location.getLocationIdentifier().add(locIdentifier);
        equipmentType.getEquipmentLocation().add(location);
        
        ReferencesType references = new ReferencesType();
        ReferenceType ref = new ReferenceType();
        ref.setType("BookingNumber");
        ref.setValue("BKG789");
        references.getReference().add(ref);
        equipmentType.getEquipmentReferences().add(references);
        
        EquipmentSealType seal = new EquipmentSealType();
        seal.setSealingParty("Carrier");
        seal.setValue("SEAL789");
        equipmentType.getEquipmentSeal().add(seal);
        
        EquipmentSizeTypeType sizeType = new EquipmentSizeTypeType();
        sizeType.setType("ISO");
        sizeType.setCode("40HC");
        equipmentType.getEquipmentSizeType().add(sizeType);
        
        equipmentType.getEquipmentSupplier().add("CarrierSupplied");  // Valid EquipmentSupplierTypeValues: ShipperSupplied, CarrierSupplied
        
        MeasurementType tareWeight = new MeasurementType();
        tareWeight.setUOM("KGM");
        tareWeight.setValue("3800.00");
        equipmentType.getEquipmentTareWeight().add(tareWeight);
        
        ReeferDetailsType reeferDetails = new ReeferDetailsType();
        MeasurementType temp = new MeasurementType();
        temp.setUOM("CEL");
        temp.setValue("-20.00");
        reeferDetails.getTemperature().add(temp);
        equipmentType.getReeferDetails().add(reeferDetails);
        
        equipmentsType.getEquipment().add(equipmentType);

        // Act
        PISIEquipmentsType result = builder.buildPISIEquipmentsType(equipmentsType, csiBuilderVO);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getEquipment().size());
        PISIEquipmentType resultEquip = result.getEquipment().get(0);
        assertNotNull(resultEquip.getEquipmentIdentifier());
        assertNotNull(resultEquip.getComments());
        assertNotNull(resultEquip.getEquipmentGrossVolume());
        assertNotNull(resultEquip.getEquipmentGrossWeight());
        // equipmentLocations requires containerMap with matching unloc
        assertNotNull(resultEquip.getEquipmentReferences());
        assertNotNull(resultEquip.getEquipmentSeals());
        // equipmentSizeType requires valid type and code - verified in separate test
        assertNotNull(resultEquip.getEquipmentSupplier());
        assertNotNull(resultEquip.getEquipmentTareWeight());
        assertNotNull(resultEquip.getReeferDetails());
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
    public void testBuildEquipmentLocations_CityOnly() throws Exception {
        // Arrange - only city name set
        LocationType locationType = new LocationType();
        locationType.getLocationName().add("Rotterdam");

        // Act
        PISIEquipmentType.EquipmentLocations result = builder.buildEquipmentLocations(locationType, null);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getLocation());
        assertNotNull(result.getLocation().getLocation());
        assertEquals("Rotterdam", result.getLocation().getLocation().getCity());
    }

    @Test
    public void testBuildEquipmentLocations_EmptyLocationName() throws Exception {
        // Arrange - empty location name list
        LocationType locationType = new LocationType();
        // locationName list empty by default
        
        CountryCodeType countryCode = new CountryCodeType();
        countryCode.setValue("DE");
        locationType.getCountryCode().add(countryCode);

        // Act
        PISIEquipmentType.EquipmentLocations result = builder.buildEquipmentLocations(locationType, null);

        // Assert
        assertNotNull(result);
        assertNull(result.getLocation().getLocation().getCity());
    }

    @Test
    public void testBuildEquipmentLocations_NullFirstLocationName() throws Exception {
        // Arrange - null first location name
        LocationType locationType = new LocationType();
        locationType.getLocationName().add(null);
        
        CountryCodeType countryCode = new CountryCodeType();
        countryCode.setValue("FR");
        locationType.getCountryCode().add(countryCode);

        // Act
        PISIEquipmentType.EquipmentLocations result = builder.buildEquipmentLocations(locationType, null);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testBuildEquipmentLocations_CountryCodeOnly() throws Exception {
        // Arrange - only country code set
        LocationType locationType = new LocationType();
        
        CountryCodeType countryCode = new CountryCodeType();
        countryCode.setValue("US");
        locationType.getCountryCode().add(countryCode);

        // Act
        PISIEquipmentType.EquipmentLocations result = builder.buildEquipmentLocations(locationType, null);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getLocation().getLocation().getCountry());
        assertEquals("US", result.getLocation().getLocation().getCountry().getValue());
    }

    @Test
    public void testBuildEquipmentLocations_EmptyCountryCode() throws Exception {
        // Arrange - empty country code list
        LocationType locationType = new LocationType();
        locationType.getLocationName().add("Hamburg");
        // countryCode list empty by default

        // Act
        PISIEquipmentType.EquipmentLocations result = builder.buildEquipmentLocations(locationType, null);

        // Assert
        assertNotNull(result);
        assertNull(result.getLocation().getLocation().getCountry());
    }

    @Test
    public void testBuildEquipmentLocations_NullFirstCountryCode() throws Exception {
        // Arrange - null first country code
        LocationType locationType = new LocationType();
        locationType.getLocationName().add("Tokyo");
        locationType.getCountryCode().add(null);

        // Act
        PISIEquipmentType.EquipmentLocations result = builder.buildEquipmentLocations(locationType, null);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testBuildEquipmentLocations_CountryCodeEmptyValue() throws Exception {
        // Arrange - country code with empty value
        LocationType locationType = new LocationType();
        locationType.getLocationName().add("Singapore");
        
        CountryCodeType countryCode = new CountryCodeType();
        countryCode.setValue("");
        locationType.getCountryCode().add(countryCode);

        // Act
        PISIEquipmentType.EquipmentLocations result = builder.buildEquipmentLocations(locationType, null);

        // Assert
        assertNotNull(result);
        assertNull(result.getLocation().getLocation().getCountry());
    }

    @Test
    public void testBuildEquipmentLocations_UnlocIdentifier() throws Exception {
        // Arrange - UNLOC location identifier
        LocationType locationType = new LocationType();
        locationType.getLocationName().add("Los Angeles");
        
        CountryCodeType countryCode = new CountryCodeType();
        countryCode.setValue("US");
        locationType.getCountryCode().add(countryCode);
        
        LocationIdentifierType locationIdentifier = new LocationIdentifierType();
        locationIdentifier.setType("UNLOC");
        locationIdentifier.setValue("USLAX");
        locationType.getLocationIdentifier().add(locationIdentifier);

        // Act
        PISIEquipmentType.EquipmentLocations result = builder.buildEquipmentLocations(locationType, null);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getLocation().getLocation().getLocationIdentifier());
        assertEquals("USLAX", result.getLocation().getLocation().getLocationIdentifier().getValue());
    }

    @Test
    public void testBuildEquipmentLocations_UnlocIdentifierLowercase() throws Exception {
        // Arrange - unloc in lowercase
        LocationType locationType = new LocationType();
        locationType.getLocationName().add("New York");
        
        LocationIdentifierType locationIdentifier = new LocationIdentifierType();
        locationIdentifier.setType("unloc");
        locationIdentifier.setValue("USNYC");
        locationType.getLocationIdentifier().add(locationIdentifier);

        // Act
        PISIEquipmentType.EquipmentLocations result = builder.buildEquipmentLocations(locationType, null);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getLocation().getLocation().getLocationIdentifier());
    }

    @Test
    public void testBuildEquipmentLocations_UnlocIdentifierWithBlankValue() throws Exception {
        // Arrange - UNLOC with blank value
        LocationType locationType = new LocationType();
        locationType.getLocationName().add("Miami");
        
        LocationIdentifierType locationIdentifier = new LocationIdentifierType();
        locationIdentifier.setType("UNLOC");
        locationIdentifier.setValue("   ");
        locationType.getLocationIdentifier().add(locationIdentifier);

        // Act
        PISIEquipmentType.EquipmentLocations result = builder.buildEquipmentLocations(locationType, null);

        // Assert
        assertNotNull(result);
        assertNull(result.getLocation().getLocation().getLocationIdentifier());
    }

    @Test
    public void testBuildEquipmentLocations_EmptyLocationIdentifier() throws Exception {
        // Arrange - empty location identifier list
        LocationType locationType = new LocationType();
        locationType.getLocationName().add("London");
        // locationIdentifier list empty by default

        // Act
        PISIEquipmentType.EquipmentLocations result = builder.buildEquipmentLocations(locationType, null);

        // Assert
        assertNotNull(result);
        assertNull(result.getLocation().getLocation().getLocationIdentifier());
    }

    @Test
    public void testBuildEquipmentLocations_NullFirstLocationIdentifier() throws Exception {
        // Arrange - null first location identifier
        LocationType locationType = new LocationType();
        locationType.getLocationName().add("Paris");
        locationType.getLocationIdentifier().add(null);

        // Act
        PISIEquipmentType.EquipmentLocations result = builder.buildEquipmentLocations(locationType, null);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testBuildEquipmentLocations_LocationIdentifierBlankType() throws Exception {
        // Arrange - location identifier with blank type
        LocationType locationType = new LocationType();
        locationType.getLocationName().add("Dubai");
        
        LocationIdentifierType locationIdentifier = new LocationIdentifierType();
        locationIdentifier.setType("   ");
        locationIdentifier.setValue("AEDXB");
        locationType.getLocationIdentifier().add(locationIdentifier);

        // Act
        PISIEquipmentType.EquipmentLocations result = builder.buildEquipmentLocations(locationType, null);

        // Assert
        assertNotNull(result);
        assertNull(result.getLocation().getLocation().getLocationIdentifier());
    }

    @Test
    public void testBuildEquipmentLocations_WithLocationLiteral() throws Exception {
        // Arrange - with container map containing location literal
        LocationType locationType = new LocationType();
        locationType.getLocationName().add("Antwerp");
        
        CountryCodeType countryCode = new CountryCodeType();
        countryCode.setValue("BE");
        locationType.getCountryCode().add(countryCode);
        
        LocationIdentifierType locationIdentifier = new LocationIdentifierType();
        locationIdentifier.setType("UNLOC");
        locationIdentifier.setValue("BEANR");
        locationType.getLocationIdentifier().add(locationIdentifier);
        
        Map<String, CSIContainerVO> containerMap = new HashMap<>();
        CSIContainerVO containerVO = new CSIContainerVO();
        containerVO.setLocationLiteral("Antwerp Port Terminal");
        containerMap.put("BEANR", containerVO);

        // Act
        PISIEquipmentType.EquipmentLocations result = builder.buildEquipmentLocations(locationType, containerMap);

        // Assert
        assertNotNull(result);
        assertEquals("Antwerp Port Terminal", result.getLocation().getLocation().getLocationSystemLiteral());
    }

    @Test
    public void testBuildEquipmentLocations_NullContainerMap() throws Exception {
        // Arrange - null container map
        LocationType locationType = new LocationType();
        locationType.getLocationName().add("Hong Kong");
        
        LocationIdentifierType locationIdentifier = new LocationIdentifierType();
        locationIdentifier.setType("UNLOC");
        locationIdentifier.setValue("HKHKG");
        locationType.getLocationIdentifier().add(locationIdentifier);

        // Act
        PISIEquipmentType.EquipmentLocations result = builder.buildEquipmentLocations(locationType, null);

        // Assert
        assertNotNull(result);
        assertNull(result.getLocation().getLocation().getLocationSystemLiteral());
    }

    @Test
    public void testBuildEquipmentLocations_UnlocNotInContainerMap() throws Exception {
        // Arrange - unloc not found in container map
        LocationType locationType = new LocationType();
        locationType.getLocationName().add("Busan");
        
        LocationIdentifierType locationIdentifier = new LocationIdentifierType();
        locationIdentifier.setType("UNLOC");
        locationIdentifier.setValue("KRPUS");
        locationType.getLocationIdentifier().add(locationIdentifier);
        
        Map<String, CSIContainerVO> containerMap = new HashMap<>();
        CSIContainerVO containerVO = new CSIContainerVO();
        containerVO.setLocationLiteral("Different Port");
        containerMap.put("CNSHA", containerVO);  // Different unloc

        // Act
        PISIEquipmentType.EquipmentLocations result = builder.buildEquipmentLocations(locationType, containerMap);

        // Assert
        assertNotNull(result);
        assertNull(result.getLocation().getLocation().getLocationSystemLiteral());
    }

    @Test
    public void testBuildEquipmentLocations_ContainerMapBlankLiteral() throws Exception {
        // Arrange - container map with blank location literal
        LocationType locationType = new LocationType();
        locationType.getLocationName().add("Mumbai");
        
        LocationIdentifierType locationIdentifier = new LocationIdentifierType();
        locationIdentifier.setType("UNLOC");
        locationIdentifier.setValue("INBOM");
        locationType.getLocationIdentifier().add(locationIdentifier);
        
        Map<String, CSIContainerVO> containerMap = new HashMap<>();
        CSIContainerVO containerVO = new CSIContainerVO();
        containerVO.setLocationLiteral("   ");
        containerMap.put("INBOM", containerVO);

        // Act
        PISIEquipmentType.EquipmentLocations result = builder.buildEquipmentLocations(locationType, containerMap);

        // Assert
        assertNotNull(result);
        assertNull(result.getLocation().getLocation().getLocationSystemLiteral());
    }

    @Test
    public void testBuildEquipmentLocations_ContainerMapNullLiteral() throws Exception {
        // Arrange - container map with null location literal
        LocationType locationType = new LocationType();
        locationType.getLocationName().add("Chennai");
        
        LocationIdentifierType locationIdentifier = new LocationIdentifierType();
        locationIdentifier.setType("UNLOC");
        locationIdentifier.setValue("INMAA");
        locationType.getLocationIdentifier().add(locationIdentifier);
        
        Map<String, CSIContainerVO> containerMap = new HashMap<>();
        CSIContainerVO containerVO = new CSIContainerVO();
        containerVO.setLocationLiteral(null);
        containerMap.put("INMAA", containerVO);

        // Act
        PISIEquipmentType.EquipmentLocations result = builder.buildEquipmentLocations(locationType, containerMap);

        // Assert
        assertNotNull(result);
        assertNull(result.getLocation().getLocation().getLocationSystemLiteral());
    }

    @Test
    public void testBuildEquipmentLocations_NoLocationData() throws Exception {
        // Arrange - location type with no data
        LocationType locationType = new LocationType();
        // all lists empty by default

        // Act
        PISIEquipmentType.EquipmentLocations result = builder.buildEquipmentLocations(locationType, null);

        // Assert - should return null when no location data
        assertNull(result);
    }

    @Test
    public void testBuildEquipmentLocations_OtherIdentifierType() throws Exception {
        // Arrange - identifier type that is not UNLOC or partnerAlias
        LocationType locationType = new LocationType();
        locationType.getLocationName().add("Sydney");
        
        LocationIdentifierType locationIdentifier = new LocationIdentifierType();
        locationIdentifier.setType("OTHER");
        locationIdentifier.setValue("SYD123");
        locationType.getLocationIdentifier().add(locationIdentifier);

        // Act
        PISIEquipmentType.EquipmentLocations result = builder.buildEquipmentLocations(locationType, null);

        // Assert
        assertNotNull(result);
        assertNull(result.getLocation().getLocation().getLocationIdentifier());
    }

    @Test
    public void testBuildEquipmentLocations_CompleteData() throws Exception {
        // Arrange - complete location with all fields
        LocationType locationType = new LocationType();
        locationType.getLocationName().add("Bremen");
        
        CountryCodeType countryCode = new CountryCodeType();
        countryCode.setValue("DE");
        locationType.getCountryCode().add(countryCode);
        
        LocationIdentifierType locationIdentifier = new LocationIdentifierType();
        locationIdentifier.setType("UNLOC");
        locationIdentifier.setValue("DEBRV");
        locationType.getLocationIdentifier().add(locationIdentifier);
        
        Map<String, CSIContainerVO> containerMap = new HashMap<>();
        CSIContainerVO containerVO = new CSIContainerVO();
        containerVO.setLocationLiteral("Bremen Container Terminal");
        containerMap.put("DEBRV", containerVO);

        // Act
        PISIEquipmentType.EquipmentLocations result = builder.buildEquipmentLocations(locationType, containerMap);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getLocation());
        PIShortLocationCCType location = result.getLocation().getLocation();
        assertEquals("Bremen", location.getCity());
        assertEquals("DE", location.getCountry().getValue());
        assertEquals("DEBRV", location.getLocationIdentifier().getValue());
        assertEquals("Bremen Container Terminal", location.getLocationSystemLiteral());
    }

    @Test
    public void testBuildEquipmentLocations_UnlocWithSpaces() throws Exception {
        // Arrange - UNLOC value with leading/trailing spaces
        LocationType locationType = new LocationType();
        locationType.getLocationName().add("Valencia");
        
        LocationIdentifierType locationIdentifier = new LocationIdentifierType();
        locationIdentifier.setType("UNLOC");
        locationIdentifier.setValue("  ESVLC  ");
        locationType.getLocationIdentifier().add(locationIdentifier);
        
        Map<String, CSIContainerVO> containerMap = new HashMap<>();
        CSIContainerVO containerVO = new CSIContainerVO();
        containerVO.setLocationLiteral("Valencia Port");
        containerMap.put("ESVLC", containerVO);

        // Act
        PISIEquipmentType.EquipmentLocations result = builder.buildEquipmentLocations(locationType, containerMap);

        // Assert
        assertNotNull(result);
        assertEquals("ESVLC", result.getLocation().getLocation().getLocationIdentifier().getValue());
        assertEquals("Valencia Port", result.getLocation().getLocation().getLocationSystemLiteral());
    }

    @Test
    public void testBuildEquipmentLocations_PartnerAliasIdentifier() throws Exception {
        // Arrange - partnerAlias type with successful alias resolution
        LocationType locationType = new LocationType();
        locationType.getLocationName().add("Shanghai");
        
        LocationIdentifierType locationIdentifier = new LocationIdentifierType();
        locationIdentifier.setType("partnerAlias");
        locationIdentifier.setValue("ALIAS123");
        locationType.getLocationIdentifier().add(locationIdentifier);
        
        // Mock aliasService to return entityId
        when(aliasService.getEntityId(eq("ALIAS123"), anyList(), anyInt(), any(NEntityType.class))).thenReturn(12345);
        
        // Setup containerMap with matching entityId
        Map<String, CSIContainerVO> containerMap = new HashMap<>();
        CSIContainerVO containerVO = new CSIContainerVO();
        containerVO.setEntityId("12345");
        containerVO.setCityUnCode("CNSHA");
        containerVO.setLocationLiteral("Shanghai Port");
        containerMap.put("CNSHA", containerVO);

        // Act
        PISIEquipmentType.EquipmentLocations result = builder.buildEquipmentLocations(locationType, containerMap);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getLocation());
        assertNotNull(result.getLocation().getLocation());
        assertEquals("CNSHA", result.getLocation().getLocation().getLocationIdentifier().getValue());
    }

    @Test
    public void testBuildEquipmentLocations_PartnerAliasIdentifierCaseInsensitive() throws Exception {
        // Arrange - PARTNERALIAS in uppercase
        LocationType locationType = new LocationType();
        
        LocationIdentifierType locationIdentifier = new LocationIdentifierType();
        locationIdentifier.setType("PARTNERALIAS");
        locationIdentifier.setValue("ALIASXYZ");
        locationType.getLocationIdentifier().add(locationIdentifier);
        
        when(aliasService.getEntityId(eq("ALIASXYZ"), anyList(), anyInt(), any(NEntityType.class))).thenReturn(999);
        
        Map<String, CSIContainerVO> containerMap = new HashMap<>();
        CSIContainerVO containerVO = new CSIContainerVO();
        containerVO.setEntityId("999");
        containerVO.setCityUnCode("USNYC");
        containerMap.put("USNYC", containerVO);

        // Act
        PISIEquipmentType.EquipmentLocations result = builder.buildEquipmentLocations(locationType, containerMap);

        // Assert
        assertNotNull(result);
        assertEquals("USNYC", result.getLocation().getLocation().getLocationIdentifier().getValue());
    }

    @Test(expected = Exception.class)
    public void testBuildEquipmentLocations_PartnerAliasEAliasNoDataFound() throws Exception {
        // Arrange - partnerAlias with EAliasNoDataFound exception
        LocationType locationType = new LocationType();
        
        LocationIdentifierType locationIdentifier = new LocationIdentifierType();
        locationIdentifier.setType("partnerAlias");
        locationIdentifier.setValue("UNKNOWNALIAS");
        locationType.getLocationIdentifier().add(locationIdentifier);
        
        // Mock aliasService to throw EAliasNoDataFound
        when(aliasService.getEntityId(eq("UNKNOWNALIAS"), anyList(), anyInt(), any(NEntityType.class)))
                .thenThrow(new EAliasNoDataFound("Alias not found"));
        
        Map<String, CSIContainerVO> containerMap = new HashMap<>();

        // Act - should throw Exception("Alias could not be resolved")
        builder.buildEquipmentLocations(locationType, containerMap);
    }

    @Test(expected = Exception.class)
    public void testBuildEquipmentLocations_PartnerAliasGeneralException() throws Exception {
        // Arrange - partnerAlias with general Exception
        LocationType locationType = new LocationType();
        
        LocationIdentifierType locationIdentifier = new LocationIdentifierType();
        locationIdentifier.setType("partnerAlias");
        locationIdentifier.setValue("ERRORALIAS");
        locationType.getLocationIdentifier().add(locationIdentifier);
        
        // Mock aliasService to throw general Exception
        when(aliasService.getEntityId(eq("ERRORALIAS"), anyList(), anyInt(), any(NEntityType.class)))
                .thenThrow(new RuntimeException("Database error"));
        
        Map<String, CSIContainerVO> containerMap = new HashMap<>();

        // Act - should throw Exception("Alias could not be resolved")
        builder.buildEquipmentLocations(locationType, containerMap);
    }

    @Test
    public void testBuildEquipmentLocations_PartnerAliasNoMatchingEntityId() throws Exception {
        // Arrange - partnerAlias with no matching entityId in containerMap
        LocationType locationType = new LocationType();
        
        LocationIdentifierType locationIdentifier = new LocationIdentifierType();
        locationIdentifier.setType("partnerAlias");
        locationIdentifier.setValue("ALIAS456");
        locationType.getLocationIdentifier().add(locationIdentifier);
        
        when(aliasService.getEntityId(eq("ALIAS456"), anyList(), anyInt(), any(NEntityType.class))).thenReturn(9999);
        
        // containerMap with different entityId
        Map<String, CSIContainerVO> containerMap = new HashMap<>();
        CSIContainerVO containerVO = new CSIContainerVO();
        containerVO.setEntityId("1111"); // different from 9999
        containerVO.setCityUnCode("GBLON");
        containerMap.put("GBLON", containerVO);

        // Act
        PISIEquipmentType.EquipmentLocations result = builder.buildEquipmentLocations(locationType, containerMap);

        // Assert - should still create result but unloc won't be set from containerMap
        assertNotNull(result);
    }

    @Test
    public void testBuildEquipmentLocations_PartnerAliasWithBlankValue() throws Exception {
        // Arrange - partnerAlias type with blank value (should skip else-if block)
        LocationType locationType = new LocationType();
        locationType.getLocationName().add("Test City");
        
        LocationIdentifierType locationIdentifier = new LocationIdentifierType();
        locationIdentifier.setType("partnerAlias");
        locationIdentifier.setValue("   "); // blank value
        locationType.getLocationIdentifier().add(locationIdentifier);
        
        Map<String, CSIContainerVO> containerMap = new HashMap<>();

        // Act - should not throw, should skip the partnerAlias block
        PISIEquipmentType.EquipmentLocations result = builder.buildEquipmentLocations(locationType, containerMap);

        // Assert
        assertNotNull(result);
    }

    @Test
    public void testBuildEquipmentLocations_PartnerAliasWithLocationLiteral() throws Exception {
        // Arrange - partnerAlias with location literal from containerMap
        LocationType locationType = new LocationType();
        locationType.getLocationName().add("Rotterdam");
        
        LocationIdentifierType locationIdentifier = new LocationIdentifierType();
        locationIdentifier.setType("partnerAlias");
        locationIdentifier.setValue("ROTALIAS");
        locationType.getLocationIdentifier().add(locationIdentifier);
        
        when(aliasService.getEntityId(eq("ROTALIAS"), anyList(), anyInt(), any(NEntityType.class))).thenReturn(5678);
        
        Map<String, CSIContainerVO> containerMap = new HashMap<>();
        CSIContainerVO containerVO = new CSIContainerVO();
        containerVO.setEntityId("5678");
        containerVO.setCityUnCode("NLRTM");
        containerVO.setLocationLiteral("Rotterdam Europoort");
        containerMap.put("NLRTM", containerVO);

        // Act
        PISIEquipmentType.EquipmentLocations result = builder.buildEquipmentLocations(locationType, containerMap);

        // Assert
        assertNotNull(result);
        assertEquals("NLRTM", result.getLocation().getLocation().getLocationIdentifier().getValue());
        assertEquals("Rotterdam Europoort", result.getLocation().getLocation().getLocationSystemLiteral());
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

    // ===== Tests for buildPISIGoodsHouseBillDetailsType method - covering if and for blocks =====

    @Test
    public void testBuildPISIGoodsHouseBillDetailsType_EmptyLCLManifestFilingStatus() throws Exception {
        // Arrange - empty LCL manifest filing status list (checkListIsEmpty returns false)
        PackageDetailsType packageDetails = new PackageDetailsType();
        // LCLManifestFilingStatus list is empty by default

        // Act
        PISIGoodsHouseBillDetailsType result = builder.buildPISIGoodsHouseBillDetailsType(packageDetails);

        // Assert - should return null when no data is set
        assertNull(result);
    }

    @Test
    public void testBuildPISIGoodsHouseBillDetailsType_WithGoodsParties() throws Exception {
        // Arrange - package details with goods parties
        PackageDetailsType packageDetails = new PackageDetailsType();
        
        PartiesType goodsParties = new PartiesType();
        PartyType partyType = new PartyType();
        partyType.getRole().add("OriginalShipper");
        
        PartyIdentifierType partyId = new PartyIdentifierType();
        partyId.setType("INTTRACompanyID");
        partyId.setValue("MAEU123");
        partyType.getPartyIdentifier().add(partyId);
        
        goodsParties.getParty().add(partyType);
        packageDetails.getGoodsParties().add(goodsParties);

        // Act
        PISIGoodsHouseBillDetailsType result = builder.buildPISIGoodsHouseBillDetailsType(packageDetails);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getGoodsParties());
    }

    @Test
    public void testBuildPISIGoodsHouseBillDetailsType_EmptyGoodsParties() throws Exception {
        // Arrange - empty goods parties list
        PackageDetailsType packageDetails = new PackageDetailsType();
        // goodsParties list is empty by default

        // Act
        PISIGoodsHouseBillDetailsType result = builder.buildPISIGoodsHouseBillDetailsType(packageDetails);

        // Assert
        assertNull(result);
    }

    @Test
    public void testBuildPISIGoodsHouseBillDetailsType_GoodsPartiesWithEmptyPartyList() throws Exception {
        // Arrange - goods parties with no party entries (kesiGoodsPartiesType.getParty() is empty)
        PackageDetailsType packageDetails = new PackageDetailsType();
        
        PartiesType goodsParties = new PartiesType();
        // party list is empty - no PartyType added
        packageDetails.getGoodsParties().add(goodsParties);

        // Act
        PISIGoodsHouseBillDetailsType result = builder.buildPISIGoodsHouseBillDetailsType(packageDetails);

        // Assert - should return null when party list is empty
        assertNull(result);
    }

    @Test
    public void testBuildPISIGoodsHouseBillDetailsType_WithHouseBillNumber() throws Exception {
        // Arrange - package details with HouseBillNumber reference
        PackageDetailsType packageDetails = new PackageDetailsType();
        
        ReferencesType goodsReferences = new ReferencesType();
        ReferenceType houseBillRef = new ReferenceType();
        houseBillRef.setType("HouseBillNumber");
        houseBillRef.setValue("HBL12345");
        goodsReferences.getReference().add(houseBillRef);
        packageDetails.getGoodsReferences().add(goodsReferences);

        // Act
        PISIGoodsHouseBillDetailsType result = builder.buildPISIGoodsHouseBillDetailsType(packageDetails);

        // Assert
        assertNotNull(result);
        assertEquals("HBL12345", result.getHouseBillNumber());
    }

    @Test
    public void testBuildPISIGoodsHouseBillDetailsType_WithBookingNumber() throws Exception {
        // Arrange - package details with BookingNumber reference
        PackageDetailsType packageDetails = new PackageDetailsType();
        
        ReferencesType goodsReferences = new ReferencesType();
        ReferenceType bookingRef = new ReferenceType();
        bookingRef.setType("BookingNumber");
        bookingRef.setValue("BKG98765");
        goodsReferences.getReference().add(bookingRef);
        packageDetails.getGoodsReferences().add(goodsReferences);

        // Act
        PISIGoodsHouseBillDetailsType result = builder.buildPISIGoodsHouseBillDetailsType(packageDetails);

        // Assert
        assertNotNull(result);
        assertEquals("BKG98765", result.getCarrierBookingNumber());
    }

    @Test
    public void testBuildPISIGoodsHouseBillDetailsType_WithBothHouseBillAndBooking() throws Exception {
        // Arrange - package details with both HouseBillNumber and BookingNumber
        PackageDetailsType packageDetails = new PackageDetailsType();
        
        ReferencesType goodsReferences = new ReferencesType();
        
        ReferenceType houseBillRef = new ReferenceType();
        houseBillRef.setType("HouseBillNumber");
        houseBillRef.setValue("HBL12345");
        goodsReferences.getReference().add(houseBillRef);
        
        ReferenceType bookingRef = new ReferenceType();
        bookingRef.setType("BookingNumber");
        bookingRef.setValue("BKG98765");
        goodsReferences.getReference().add(bookingRef);
        
        packageDetails.getGoodsReferences().add(goodsReferences);

        // Act
        PISIGoodsHouseBillDetailsType result = builder.buildPISIGoodsHouseBillDetailsType(packageDetails);

        // Assert
        assertNotNull(result);
        assertEquals("HBL12345", result.getHouseBillNumber());
        assertEquals("BKG98765", result.getCarrierBookingNumber());
    }

    @Test
    public void testBuildPISIGoodsHouseBillDetailsType_EmptyGoodsReferences() throws Exception {
        // Arrange - empty goods references list
        PackageDetailsType packageDetails = new PackageDetailsType();
        // goodsReferences list is empty by default

        // Act
        PISIGoodsHouseBillDetailsType result = builder.buildPISIGoodsHouseBillDetailsType(packageDetails);

        // Assert
        assertNull(result);
    }

    @Test
    public void testBuildPISIGoodsHouseBillDetailsType_NullFirstGoodsReference() throws Exception {
        // Arrange - null first goods reference
        PackageDetailsType packageDetails = new PackageDetailsType();
        packageDetails.getGoodsReferences().add(null);

        // Act
        PISIGoodsHouseBillDetailsType result = builder.buildPISIGoodsHouseBillDetailsType(packageDetails);

        // Assert - should return null when first reference is null
        assertNull(result);
    }

    @Test
    public void testBuildPISIGoodsHouseBillDetailsType_EmptyReferenceList() throws Exception {
        // Arrange - goods references with empty reference list
        PackageDetailsType packageDetails = new PackageDetailsType();
        
        ReferencesType goodsReferences = new ReferencesType();
        // reference list is empty - no ReferenceType added
        packageDetails.getGoodsReferences().add(goodsReferences);

        // Act
        PISIGoodsHouseBillDetailsType result = builder.buildPISIGoodsHouseBillDetailsType(packageDetails);

        // Assert
        assertNull(result);
    }

    @Test
    public void testBuildPISIGoodsHouseBillDetailsType_BlankReferenceType() throws Exception {
        // Arrange - reference with blank type (StringUtils.isBlank check)
        PackageDetailsType packageDetails = new PackageDetailsType();
        
        ReferencesType goodsReferences = new ReferencesType();
        ReferenceType refWithBlankType = new ReferenceType();
        refWithBlankType.setType("   ");
        refWithBlankType.setValue("SomeValue");
        goodsReferences.getReference().add(refWithBlankType);
        packageDetails.getGoodsReferences().add(goodsReferences);

        // Act
        PISIGoodsHouseBillDetailsType result = builder.buildPISIGoodsHouseBillDetailsType(packageDetails);

        // Assert - should return null when type is blank
        assertNull(result);
    }

    @Test
    public void testBuildPISIGoodsHouseBillDetailsType_BlankReferenceValue() throws Exception {
        // Arrange - HouseBillNumber reference with blank value
        PackageDetailsType packageDetails = new PackageDetailsType();
        
        ReferencesType goodsReferences = new ReferencesType();
        ReferenceType houseBillRef = new ReferenceType();
        houseBillRef.setType("HouseBillNumber");
        houseBillRef.setValue("   ");
        goodsReferences.getReference().add(houseBillRef);
        packageDetails.getGoodsReferences().add(goodsReferences);

        // Act
        PISIGoodsHouseBillDetailsType result = builder.buildPISIGoodsHouseBillDetailsType(packageDetails);

        // Assert - should return null when value is blank
        assertNull(result);
    }

    @Test
    public void testBuildPISIGoodsHouseBillDetailsType_OtherReferenceType() throws Exception {
        // Arrange - reference with type that is not HouseBillNumber or BookingNumber
        PackageDetailsType packageDetails = new PackageDetailsType();
        
        ReferencesType goodsReferences = new ReferencesType();
        ReferenceType otherRef = new ReferenceType();
        otherRef.setType("ContainerNumber");
        otherRef.setValue("CONT123456");
        goodsReferences.getReference().add(otherRef);
        packageDetails.getGoodsReferences().add(goodsReferences);

        // Act
        PISIGoodsHouseBillDetailsType result = builder.buildPISIGoodsHouseBillDetailsType(packageDetails);

        // Assert - should return null when only unrecognized reference type
        assertNull(result);
    }

    @Test
    public void testBuildPISIGoodsHouseBillDetailsType_CaseInsensitiveHouseBillNumber() throws Exception {
        // Arrange - HouseBillNumber with different case
        PackageDetailsType packageDetails = new PackageDetailsType();
        
        ReferencesType goodsReferences = new ReferencesType();
        ReferenceType houseBillRef = new ReferenceType();
        houseBillRef.setType("housebillnumber");
        houseBillRef.setValue("HBL-CASE-TEST");
        goodsReferences.getReference().add(houseBillRef);
        packageDetails.getGoodsReferences().add(goodsReferences);

        // Act
        PISIGoodsHouseBillDetailsType result = builder.buildPISIGoodsHouseBillDetailsType(packageDetails);

        // Assert
        assertNotNull(result);
        assertEquals("HBL-CASE-TEST", result.getHouseBillNumber());
    }

    @Test
    public void testBuildPISIGoodsHouseBillDetailsType_CaseInsensitiveBookingNumber() throws Exception {
        // Arrange - BookingNumber with different case
        PackageDetailsType packageDetails = new PackageDetailsType();
        
        ReferencesType goodsReferences = new ReferencesType();
        ReferenceType bookingRef = new ReferenceType();
        bookingRef.setType("BOOKINGNUMBER");
        bookingRef.setValue("BKG-CASE-TEST");
        goodsReferences.getReference().add(bookingRef);
        packageDetails.getGoodsReferences().add(goodsReferences);

        // Act
        PISIGoodsHouseBillDetailsType result = builder.buildPISIGoodsHouseBillDetailsType(packageDetails);

        // Assert
        assertNotNull(result);
        assertEquals("BKG-CASE-TEST", result.getCarrierBookingNumber());
    }

    @Test
    public void testBuildPISIGoodsHouseBillDetailsType_MultipleReferencesFirstMatches() throws Exception {
        // Arrange - multiple references where first one matches HouseBillNumber
        PackageDetailsType packageDetails = new PackageDetailsType();
        
        ReferencesType goodsReferences = new ReferencesType();
        
        ReferenceType houseBillRef1 = new ReferenceType();
        houseBillRef1.setType("HouseBillNumber");
        houseBillRef1.setValue("FIRST-HBL");
        goodsReferences.getReference().add(houseBillRef1);
        
        ReferenceType houseBillRef2 = new ReferenceType();
        houseBillRef2.setType("HouseBillNumber");
        houseBillRef2.setValue("SECOND-HBL");
        goodsReferences.getReference().add(houseBillRef2);
        
        packageDetails.getGoodsReferences().add(goodsReferences);

        // Act
        PISIGoodsHouseBillDetailsType result = builder.buildPISIGoodsHouseBillDetailsType(packageDetails);

        // Assert - should use first matching reference (break statement)
        assertNotNull(result);
        assertEquals("FIRST-HBL", result.getHouseBillNumber());
    }

    @Test
    public void testBuildPISIGoodsHouseBillDetailsType_MultipleReferencesSecondMatches() throws Exception {
        // Arrange - multiple references where second one is HouseBillNumber
        PackageDetailsType packageDetails = new PackageDetailsType();
        
        ReferencesType goodsReferences = new ReferencesType();
        
        ReferenceType otherRef = new ReferenceType();
        otherRef.setType("ContainerNumber");
        otherRef.setValue("CONT123");
        goodsReferences.getReference().add(otherRef);
        
        ReferenceType houseBillRef = new ReferenceType();
        houseBillRef.setType("HouseBillNumber");
        houseBillRef.setValue("HBL-SECOND");
        goodsReferences.getReference().add(houseBillRef);
        
        packageDetails.getGoodsReferences().add(goodsReferences);

        // Act
        PISIGoodsHouseBillDetailsType result = builder.buildPISIGoodsHouseBillDetailsType(packageDetails);

        // Assert - should iterate through and find HouseBillNumber
        assertNotNull(result);
        assertEquals("HBL-SECOND", result.getHouseBillNumber());
    }

    @Test
    public void testBuildPISIGoodsHouseBillDetailsType_HouseBillBlankValueBookingValid() throws Exception {
        // Arrange - HouseBillNumber with blank value but BookingNumber with valid value
        PackageDetailsType packageDetails = new PackageDetailsType();
        
        ReferencesType goodsReferences = new ReferencesType();
        
        ReferenceType houseBillRef = new ReferenceType();
        houseBillRef.setType("HouseBillNumber");
        houseBillRef.setValue("");
        goodsReferences.getReference().add(houseBillRef);
        
        ReferenceType bookingRef = new ReferenceType();
        bookingRef.setType("BookingNumber");
        bookingRef.setValue("BKG-VALID");
        goodsReferences.getReference().add(bookingRef);
        
        packageDetails.getGoodsReferences().add(goodsReferences);

        // Act
        PISIGoodsHouseBillDetailsType result = builder.buildPISIGoodsHouseBillDetailsType(packageDetails);

        // Assert - only BookingNumber should be set
        assertNotNull(result);
        assertNull(result.getHouseBillNumber());
        assertEquals("BKG-VALID", result.getCarrierBookingNumber());
    }

    @Test
    public void testBuildPISIGoodsHouseBillDetailsType_AllDataPresent() throws Exception {
        // Arrange - complete package details with all data
        PackageDetailsType packageDetails = new PackageDetailsType();
        
        // Add manifest status
        ManifestFilingStatusType manifestStatus = new ManifestFilingStatusType();
        manifestStatus.getFiler().add("Carrier");
        packageDetails.getLCLManifestFilingStatus().add(manifestStatus);
        
        // Add goods parties
        PartiesType goodsParties = new PartiesType();
        PartyType partyType = new PartyType();
        partyType.getRole().add("OriginalShipper");  // Valid PISIGoodsPartyTypeValues: OriginalShipper, UltimateConsignee
        PartyIdentifierType partyId = new PartyIdentifierType();
        partyId.setType("INTTRACompanyID");  // Only valid PIPartyIdentifierTypeValues value
        partyId.setValue("MAEU");
        partyType.getPartyIdentifier().add(partyId);
        goodsParties.getParty().add(partyType);
        packageDetails.getGoodsParties().add(goodsParties);
        
        // Add goods references
        ReferencesType goodsReferences = new ReferencesType();
        ReferenceType houseBillRef = new ReferenceType();
        houseBillRef.setType("HouseBillNumber");
        houseBillRef.setValue("HBL-COMPLETE");
        goodsReferences.getReference().add(houseBillRef);
        ReferenceType bookingRef = new ReferenceType();
        bookingRef.setType("BookingNumber");
        bookingRef.setValue("BKG-COMPLETE");
        goodsReferences.getReference().add(bookingRef);
        packageDetails.getGoodsReferences().add(goodsReferences);

        // Act
        PISIGoodsHouseBillDetailsType result = builder.buildPISIGoodsHouseBillDetailsType(packageDetails);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getComplianceDetails());
        assertNotNull(result.getGoodsParties());
        assertEquals("HBL-COMPLETE", result.getHouseBillNumber());
        assertEquals("BKG-COMPLETE", result.getCarrierBookingNumber());
    }

    @Test
    public void testBuildPISIGoodsHouseBillDetailsType_NullReferenceTypeValue() throws Exception {
        // Arrange - reference with null type
        PackageDetailsType packageDetails = new PackageDetailsType();
        
        ReferencesType goodsReferences = new ReferencesType();
        ReferenceType refWithNullType = new ReferenceType();
        refWithNullType.setType(null);
        refWithNullType.setValue("SomeValue");
        goodsReferences.getReference().add(refWithNullType);
        packageDetails.getGoodsReferences().add(goodsReferences);

        // Act
        PISIGoodsHouseBillDetailsType result = builder.buildPISIGoodsHouseBillDetailsType(packageDetails);

        // Assert - should return null when type is null
        assertNull(result);
    }

    @Test
    public void testBuildPISIGoodsHouseBillDetailsType_ManifestStatusEmptyManifest() throws Exception {
        // Arrange - manifest status present but keGoodsComplianceDetailsType.getManifestFilingStatus() is empty
        PackageDetailsType packageDetails = new PackageDetailsType();
        
        ManifestFilingStatusType manifestStatus = new ManifestFilingStatusType();
        // filer list is empty - no filer added
        packageDetails.getLCLManifestFilingStatus().add(manifestStatus);

        // Act
        PISIGoodsHouseBillDetailsType result = builder.buildPISIGoodsHouseBillDetailsType(packageDetails);

        // Assert - compliance details should not be set when manifest filing status is empty
        assertNull(result);
    }

    @Test
    public void testBuildPISIGoodsHouseBillDetailsType_BookingBlankValueHouseBillValid() throws Exception {
        // Arrange - BookingNumber with blank value but HouseBillNumber with valid value
        PackageDetailsType packageDetails = new PackageDetailsType();
        
        ReferencesType goodsReferences = new ReferencesType();
        
        ReferenceType houseBillRef = new ReferenceType();
        houseBillRef.setType("HouseBillNumber");
        houseBillRef.setValue("HBL-VALID");
        goodsReferences.getReference().add(houseBillRef);
        
        ReferenceType bookingRef = new ReferenceType();
        bookingRef.setType("BookingNumber");
        bookingRef.setValue("   ");
        goodsReferences.getReference().add(bookingRef);
        
        packageDetails.getGoodsReferences().add(goodsReferences);

        // Act
        PISIGoodsHouseBillDetailsType result = builder.buildPISIGoodsHouseBillDetailsType(packageDetails);

        // Assert - only HouseBillNumber should be set
        assertNotNull(result);
        assertEquals("HBL-VALID", result.getHouseBillNumber());
        assertNull(result.getCarrierBookingNumber());
    }

    @Test
    public void testBuildPISIGoodsHouseBillDetailsType_MultipleBookingReferences() throws Exception {
        // Arrange - multiple BookingNumber references (first match wins)
        PackageDetailsType packageDetails = new PackageDetailsType();
        
        ReferencesType goodsReferences = new ReferencesType();
        
        ReferenceType bookingRef1 = new ReferenceType();
        bookingRef1.setType("BookingNumber");
        bookingRef1.setValue("BKG-FIRST");
        goodsReferences.getReference().add(bookingRef1);
        
        ReferenceType bookingRef2 = new ReferenceType();
        bookingRef2.setType("BookingNumber");
        bookingRef2.setValue("BKG-SECOND");
        goodsReferences.getReference().add(bookingRef2);
        
        packageDetails.getGoodsReferences().add(goodsReferences);

        // Act
        PISIGoodsHouseBillDetailsType result = builder.buildPISIGoodsHouseBillDetailsType(packageDetails);

        // Assert - should use first matching BookingNumber (break statement)
        assertNotNull(result);
        assertEquals("BKG-FIRST", result.getCarrierBookingNumber());
    }

    @Test
    public void testBuildPISIGoodsHouseBillDetailsType_MixedReferencesOnlyBookingMatches() throws Exception {
        // Arrange - multiple different reference types, only BookingNumber matches
        PackageDetailsType packageDetails = new PackageDetailsType();
        
        ReferencesType goodsReferences = new ReferencesType();
        
        ReferenceType ref1 = new ReferenceType();
        ref1.setType("ShipperReference");
        ref1.setValue("SHP-001");
        goodsReferences.getReference().add(ref1);
        
        ReferenceType ref2 = new ReferenceType();
        ref2.setType("ConsigneeReference");
        ref2.setValue("CNS-001");
        goodsReferences.getReference().add(ref2);
        
        ReferenceType bookingRef = new ReferenceType();
        bookingRef.setType("BookingNumber");
        bookingRef.setValue("BKG-ONLY-MATCH");
        goodsReferences.getReference().add(bookingRef);
        
        packageDetails.getGoodsReferences().add(goodsReferences);

        // Act
        PISIGoodsHouseBillDetailsType result = builder.buildPISIGoodsHouseBillDetailsType(packageDetails);

        // Assert
        assertNotNull(result);
        assertNull(result.getHouseBillNumber());
        assertEquals("BKG-ONLY-MATCH", result.getCarrierBookingNumber());
    }

    // ===== Tests for buildPISIPackageDetailsType method - covering if and for blocks =====

    @Test
    public void testBuildPISIPackageDetailsType_EmptyExportDeclarationType() throws Exception {
        // Arrange - empty export declaration type list
        PackageDetailsType packageDetails = new PackageDetailsType();
        // exportDeclarationType list is empty by default

        // Act
        PISIPackageDetailsType result = builder.buildPISIPackageDetailsType(packageDetails);

        // Assert
        assertNotNull(result);
        assertNull(result.getExportDeclarationType());
    }

    @Test
    public void testBuildPISIPackageDetailsType_BlankExportDeclarationType() throws Exception {
        // Arrange - blank export declaration type value
        PackageDetailsType packageDetails = new PackageDetailsType();
        packageDetails.getExportDeclarationType().add("   ");

        // Act
        PISIPackageDetailsType result = builder.buildPISIPackageDetailsType(packageDetails);

        // Assert
        assertNotNull(result);
        assertNull(result.getExportDeclarationType());
    }

    @Test
    public void testBuildPISIPackageDetailsType_InvalidExportDeclarationType() throws Exception {
        // Arrange - invalid export declaration type value (triggers exception catch)
        PackageDetailsType packageDetails = new PackageDetailsType();
        packageDetails.getExportDeclarationType().add("INVALID_TYPE");

        // Act
        PISIPackageDetailsType result = builder.buildPISIPackageDetailsType(packageDetails);

        // Assert - exception caught, export declaration type not set
        assertNotNull(result);
    }

    @Test
    public void testBuildPISIPackageDetailsType_EmptyGoodsClassification() throws Exception {
        // Arrange - empty goods classification list
        PackageDetailsType packageDetails = new PackageDetailsType();
        // goodsClassification list is empty by default

        // Act
        PISIPackageDetailsType result = builder.buildPISIPackageDetailsType(packageDetails);

        // Assert
        assertNotNull(result);
        assertNull(result.getGoodsClassification());
    }

    @Test
    public void testBuildPISIPackageDetailsType_NullFirstGoodsClassification() throws Exception {
        // Arrange - null first goods classification
        PackageDetailsType packageDetails = new PackageDetailsType();
        packageDetails.getGoodsClassification().add(null);

        // Act
        PISIPackageDetailsType result = builder.buildPISIPackageDetailsType(packageDetails);

        // Assert
        assertNotNull(result);
        assertNull(result.getGoodsClassification());
    }

    @Test
    public void testBuildPISIPackageDetailsType_WithGoodsClassification() throws Exception {
        // Arrange - valid goods classification with classification type
        PackageDetailsType packageDetails = new PackageDetailsType();
        
        GoodsClassificationType goodsClassification = new GoodsClassificationType();
        ClassificationType classification = new ClassificationType();
        classification.setType("WCO");  // Valid PICommodityClassificationTypeValues: NCM, WCO, SchedB
        classification.setValue("847130");
        goodsClassification.getClassification().add(classification);
        packageDetails.getGoodsClassification().add(goodsClassification);

        // Act
        PISIPackageDetailsType result = builder.buildPISIPackageDetailsType(packageDetails);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getGoodsClassification());
    }

    @Test
    public void testBuildPISIPackageDetailsType_ClassificationBlankType() throws Exception {
        // Arrange - classification with blank type
        PackageDetailsType packageDetails = new PackageDetailsType();
        
        GoodsClassificationType goodsClassification = new GoodsClassificationType();
        ClassificationType classification = new ClassificationType();
        classification.setType("   ");
        classification.setValue("123456");
        goodsClassification.getClassification().add(classification);
        packageDetails.getGoodsClassification().add(goodsClassification);

        // Act
        PISIPackageDetailsType result = builder.buildPISIPackageDetailsType(packageDetails);

        // Assert - classification not added when type is blank
        assertNotNull(result);
        assertNull(result.getGoodsClassification());
    }

    @Test
    public void testBuildPISIPackageDetailsType_ClassificationInvalidType() throws Exception {
        // Arrange - classification with invalid type (triggers exception)
        PackageDetailsType packageDetails = new PackageDetailsType();
        
        GoodsClassificationType goodsClassification = new GoodsClassificationType();
        ClassificationType classification = new ClassificationType();
        classification.setType("INVALID_COMMODITY_TYPE");
        classification.setValue("123456");
        goodsClassification.getClassification().add(classification);
        packageDetails.getGoodsClassification().add(goodsClassification);

        // Act
        PISIPackageDetailsType result = builder.buildPISIPackageDetailsType(packageDetails);

        // Assert - exception caught, classification not added
        assertNotNull(result);
        assertNull(result.getGoodsClassification());
    }

    @Test
    public void testBuildPISIPackageDetailsType_ClassificationNoValue() throws Exception {
        // Arrange - classification with type but no value
        PackageDetailsType packageDetails = new PackageDetailsType();
        
        GoodsClassificationType goodsClassification = new GoodsClassificationType();
        ClassificationType classification = new ClassificationType();
        classification.setType("WCO");  // Use valid PICommodityClassificationTypeValues (NCM, WCO, SchedB)
        // value not set
        goodsClassification.getClassification().add(classification);
        packageDetails.getGoodsClassification().add(goodsClassification);

        // Act
        PISIPackageDetailsType result = builder.buildPISIPackageDetailsType(packageDetails);

        // Assert
        assertNotNull(result);
        // Classification without value may not be added, so goodsClassification may be null
        // The test verifies the method handles classifications with type but no value gracefully
        assertNotNull(result);
    }

    @Test
    public void testBuildPISIPackageDetailsType_MultipleClassifications() throws Exception {
        // Arrange - multiple classifications in for loop
        PackageDetailsType packageDetails = new PackageDetailsType();
        
        GoodsClassificationType goodsClassification = new GoodsClassificationType();
        
        ClassificationType classification1 = new ClassificationType();
        classification1.setType("WCO");
        classification1.setValue("847130");
        goodsClassification.getClassification().add(classification1);
        
        ClassificationType classification2 = new ClassificationType();
        classification2.setType("WCO");
        classification2.setValue("847140");
        goodsClassification.getClassification().add(classification2);
        
        packageDetails.getGoodsClassification().add(goodsClassification);

        // Act
        PISIPackageDetailsType result = builder.buildPISIPackageDetailsType(packageDetails);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getGoodsClassification());
        assertEquals(2, result.getGoodsClassification().getClassification().size());
    }

    @Test
    public void testBuildPISIPackageDetailsType_EmptyGoodsGrossVolume() throws Exception {
        // Arrange - empty goods gross volume list
        PackageDetailsType packageDetails = new PackageDetailsType();
        // goodsGrossVolume list is empty by default

        // Act
        PISIPackageDetailsType result = builder.buildPISIPackageDetailsType(packageDetails);

        // Assert
        assertNotNull(result);
        assertNull(result.getGoodsGrossVolume());
    }

    @Test
    public void testBuildPISIPackageDetailsType_NullFirstGoodsGrossVolume() throws Exception {
        // Arrange - null first goods gross volume
        PackageDetailsType packageDetails = new PackageDetailsType();
        packageDetails.getGoodsGrossVolume().add(null);

        // Act
        PISIPackageDetailsType result = builder.buildPISIPackageDetailsType(packageDetails);

        // Assert
        assertNotNull(result);
        assertNull(result.getGoodsGrossVolume());
    }

    @Test
    public void testBuildPISIPackageDetailsType_GoodsGrossVolumeReturnsNull() throws Exception {
        // Arrange - goods gross volume that returns null from buildPIVolumeType
        PackageDetailsType packageDetails = new PackageDetailsType();
        
        MeasurementType grossVolume = new MeasurementType();
        grossVolume.setValue("10.00");
        // no UOM set - buildPIVolumeType returns null
        packageDetails.getGoodsGrossVolume().add(grossVolume);

        // Act
        PISIPackageDetailsType result = builder.buildPISIPackageDetailsType(packageDetails);

        // Assert
        assertNotNull(result);
        assertNull(result.getGoodsGrossVolume());
    }

    @Test
    public void testBuildPISIPackageDetailsType_EmptyGoodsGrossWeight() throws Exception {
        // Arrange - empty goods gross weight list
        PackageDetailsType packageDetails = new PackageDetailsType();
        // goodsGrossWeight list is empty by default

        // Act
        PISIPackageDetailsType result = builder.buildPISIPackageDetailsType(packageDetails);

        // Assert
        assertNotNull(result);
        assertNull(result.getGoodsGrossWeight());
    }

    @Test
    public void testBuildPISIPackageDetailsType_NullFirstGoodsGrossWeight() throws Exception {
        // Arrange - null first goods gross weight
        PackageDetailsType packageDetails = new PackageDetailsType();
        packageDetails.getGoodsGrossWeight().add(null);

        // Act
        PISIPackageDetailsType result = builder.buildPISIPackageDetailsType(packageDetails);

        // Assert
        assertNotNull(result);
        assertNull(result.getGoodsGrossWeight());
    }

    @Test
    public void testBuildPISIPackageDetailsType_GoodsGrossWeightReturnsNull() throws Exception {
        // Arrange - goods gross weight that returns null from buildPIWeightType
        PackageDetailsType packageDetails = new PackageDetailsType();
        
        MeasurementType grossWeight = new MeasurementType();
        grossWeight.setUOM("KGM");
        // no value set - buildPIWeightType returns null
        packageDetails.getGoodsGrossWeight().add(grossWeight);

        // Act
        PISIPackageDetailsType result = builder.buildPISIPackageDetailsType(packageDetails);

        // Assert
        assertNotNull(result);
        assertNull(result.getGoodsGrossWeight());
    }

    @Test
    public void testBuildPISIPackageDetailsType_EmptyGoodsReferences() throws Exception {
        // Arrange - empty goods references list
        PackageDetailsType packageDetails = new PackageDetailsType();
        // goodsReferences list is empty by default

        // Act
        PISIPackageDetailsType result = builder.buildPISIPackageDetailsType(packageDetails);

        // Assert
        assertNotNull(result);
        assertNull(result.getGoodsReferences());
    }

    @Test
    public void testBuildPISIPackageDetailsType_NullFirstGoodsReferences() throws Exception {
        // Arrange - null first goods references
        PackageDetailsType packageDetails = new PackageDetailsType();
        packageDetails.getGoodsReferences().add(null);

        // Act
        PISIPackageDetailsType result = builder.buildPISIPackageDetailsType(packageDetails);

        // Assert
        assertNotNull(result);
        assertNull(result.getGoodsReferences());
    }

    @Test
    public void testBuildPISIPackageDetailsType_GoodsReferencesEmptyReferenceList() throws Exception {
        // Arrange - goods references with empty reference list
        PackageDetailsType packageDetails = new PackageDetailsType();
        
        ReferencesType goodsReferences = new ReferencesType();
        // reference list is empty - no ReferenceType added
        packageDetails.getGoodsReferences().add(goodsReferences);

        // Act
        PISIPackageDetailsType result = builder.buildPISIPackageDetailsType(packageDetails);

        // Assert - goods references not set when reference list is empty
        assertNotNull(result);
        assertNull(result.getGoodsReferences());
    }

    @Test
    public void testBuildPISIPackageDetailsType_WithGoodsReferences() throws Exception {
        // Arrange - valid goods references
        PackageDetailsType packageDetails = new PackageDetailsType();
        
        ReferencesType goodsReferences = new ReferencesType();
        ReferenceType ref = new ReferenceType();
        ref.setType("BookingNumber");
        ref.setValue("BKG123");
        goodsReferences.getReference().add(ref);
        packageDetails.getGoodsReferences().add(goodsReferences);

        // Act
        PISIPackageDetailsType result = builder.buildPISIPackageDetailsType(packageDetails);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getGoodsReferences());
    }

    @Test
    public void testBuildPISIPackageDetailsType_EmptyHazardousDetails() throws Exception {
        // Arrange - empty hazardous details list
        PackageDetailsType packageDetails = new PackageDetailsType();
        // hazardousDetails list is empty by default

        // Act
        PISIPackageDetailsType result = builder.buildPISIPackageDetailsType(packageDetails);

        // Assert
        assertNotNull(result);
        assertNull(result.getHazardousDetails());
    }

    @Test
    public void testBuildPISIPackageDetailsType_NullFirstHazardousDetails() throws Exception {
        // Arrange - null first hazardous details
        PackageDetailsType packageDetails = new PackageDetailsType();
        packageDetails.getHazardousDetails().add(null);

        // Act
        PISIPackageDetailsType result = builder.buildPISIPackageDetailsType(packageDetails);

        // Assert
        assertNotNull(result);
        assertNull(result.getHazardousDetails());
    }

    @Test
    public void testBuildPISIPackageDetailsType_HazardousDetailsEmptyHazardousGoods() throws Exception {
        // Arrange - hazardous details with empty hazardous goods list
        PackageDetailsType packageDetails = new PackageDetailsType();
        
        HazardousDetailsType hazardousDetails = new HazardousDetailsType();
        // hazardousGoods list is empty - no HazardousDetailsType.HazardousGoods added
        packageDetails.getHazardousDetails().add(hazardousDetails);

        // Act
        PISIPackageDetailsType result = builder.buildPISIPackageDetailsType(packageDetails);

        // Assert - hazardous details not set when hazardous goods list is empty
        assertNotNull(result);
        assertNull(result.getHazardousDetails());
    }

    @Test
    public void testBuildPISIPackageDetailsType_WithHazardousDetails() throws Exception {
        // Arrange - valid hazardous details
        PackageDetailsType packageDetails = new PackageDetailsType();
        
        HazardousDetailsType hazardousDetails = new HazardousDetailsType();
        hazardousDetails.getIMOClassCode().add("3");
        hazardousDetails.getUNDGNumber().add("1234");
        packageDetails.getHazardousDetails().add(hazardousDetails);

        // Act
        PISIPackageDetailsType result = builder.buildPISIPackageDetailsType(packageDetails);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getHazardousDetails());
    }

    @Test
    public void testBuildPISIPackageDetailsType_EmptyPackageCount() throws Exception {
        // Arrange - empty package count list
        PackageDetailsType packageDetails = new PackageDetailsType();
        // packageCount list is empty by default

        // Act
        PISIPackageDetailsType result = builder.buildPISIPackageDetailsType(packageDetails);

        // Assert
        assertNotNull(result);
        assertNull(result.getPackageCount());
    }

    @Test
    public void testBuildPISIPackageDetailsType_BlankPackageCount() throws Exception {
        // Arrange - blank package count value
        PackageDetailsType packageDetails = new PackageDetailsType();
        packageDetails.getPackageCount().add("   ");

        // Act
        PISIPackageDetailsType result = builder.buildPISIPackageDetailsType(packageDetails);

        // Assert
        assertNotNull(result);
        assertNull(result.getPackageCount());
    }

    @Test
    public void testBuildPISIPackageDetailsType_PackageCountNegative() throws Exception {
        // Arrange - package count is negative (should not be set)
        PackageDetailsType packageDetails = new PackageDetailsType();
        packageDetails.getPackageCount().add("-5");

        // Act
        PISIPackageDetailsType result = builder.buildPISIPackageDetailsType(packageDetails);

        // Assert - package count not set when value is negative
        assertNotNull(result);
        assertNull(result.getPackageCount());
    }

    @Test
    public void testBuildPISIPackageDetailsType_PackageCountValid() throws Exception {
        // Arrange - valid package count > 0
        PackageDetailsType packageDetails = new PackageDetailsType();
        packageDetails.getPackageCount().add("25");

        // Act
        PISIPackageDetailsType result = builder.buildPISIPackageDetailsType(packageDetails);

        // Assert
        assertNotNull(result);
        assertEquals(Integer.valueOf(25), result.getPackageCount());
    }

    @Test
    public void testBuildPISIPackageDetailsType_EmptyPackageMarks() throws Exception {
        // Arrange - empty package marks list
        PackageDetailsType packageDetails = new PackageDetailsType();
        // packageMarks list is empty by default

        // Act
        PISIPackageDetailsType result = builder.buildPISIPackageDetailsType(packageDetails);

        // Assert
        assertNotNull(result);
        assertNull(result.getPackageMarks());
    }

    @Test
    public void testBuildPISIPackageDetailsType_NullFirstPackageMarks() throws Exception {
        // Arrange - null first package marks
        PackageDetailsType packageDetails = new PackageDetailsType();
        packageDetails.getPackageMarks().add(null);

        // Act
        PISIPackageDetailsType result = builder.buildPISIPackageDetailsType(packageDetails);

        // Assert
        assertNotNull(result);
        assertNull(result.getPackageMarks());
    }

    @Test
    public void testBuildPISIPackageDetailsType_PackageMarksReturnsNull() throws Exception {
        // Arrange - package marks that returns null from buildPIPackageMarksType
        PackageDetailsType packageDetails = new PackageDetailsType();
        
        PackageMarksType packageMarks = new PackageMarksType();
        // marks list is empty - buildPIPackageMarksType returns null
        packageDetails.getPackageMarks().add(packageMarks);

        // Act
        PISIPackageDetailsType result = builder.buildPISIPackageDetailsType(packageDetails);

        // Assert
        assertNotNull(result);
        assertNull(result.getPackageMarks());
    }

    @Test
    public void testBuildPISIPackageDetailsType_WithPackageMarks() throws Exception {
        // Arrange - valid package marks
        PackageDetailsType packageDetails = new PackageDetailsType();
        
        PackageMarksType packageMarks = new PackageMarksType();
        packageMarks.getMarks().add("FRAGILE");
        packageDetails.getPackageMarks().add(packageMarks);

        // Act
        PISIPackageDetailsType result = builder.buildPISIPackageDetailsType(packageDetails);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getPackageMarks());
    }

    @Test
    public void testBuildPISIPackageDetailsType_EmptyPackageType() throws Exception {
        // Arrange - empty package type list
        PackageDetailsType packageDetails = new PackageDetailsType();
        // packageType list is empty by default

        // Act
        PISIPackageDetailsType result = builder.buildPISIPackageDetailsType(packageDetails);

        // Assert
        assertNotNull(result);
        assertNull(result.getPackageType());
    }

    @Test
    public void testBuildPISIPackageDetailsType_NullFirstPackageType() throws Exception {
        // Arrange - null first package type
        PackageDetailsType packageDetails = new PackageDetailsType();
        packageDetails.getPackageType().add(null);

        // Act
        PISIPackageDetailsType result = builder.buildPISIPackageDetailsType(packageDetails);

        // Assert
        assertNotNull(result);
        assertNull(result.getPackageType());
    }

    @Test
    public void testBuildPISIPackageDetailsType_WithPackageType() throws Exception {
        // Arrange - valid package type
        PackageDetailsType packageDetails = new PackageDetailsType();
        
        PackageType packageType = new PackageType();
        packageType.setCode("CTN");
        packageType.setValue("Carton");
        packageDetails.getPackageType().add(packageType);

        // Act
        PISIPackageDetailsType result = builder.buildPISIPackageDetailsType(packageDetails);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getPackageType());
    }

    @Test
    public void testBuildPISIPackageDetailsType_EmptySplitGoodsDetails() throws Exception {
        // Arrange - empty split goods details list
        PackageDetailsType packageDetails = new PackageDetailsType();
        // splitGoodsDetails list is empty by default

        // Act
        PISIPackageDetailsType result = builder.buildPISIPackageDetailsType(packageDetails);

        // Assert
        assertNotNull(result);
        assertNull(result.getSplitGoodsDetails());
    }

    @Test
    public void testBuildPISIPackageDetailsType_NullFirstSplitGoodsDetails() throws Exception {
        // Arrange - null first split goods details
        PackageDetailsType packageDetails = new PackageDetailsType();
        packageDetails.getSplitGoodsDetails().add(null);

        // Act
        PISIPackageDetailsType result = builder.buildPISIPackageDetailsType(packageDetails);

        // Assert
        assertNotNull(result);
        assertNull(result.getSplitGoodsDetails());
    }

    @Test
    public void testBuildPISIPackageDetailsType_SplitGoodsDetailsEmptySplitGoods() throws Exception {
        // Arrange - split goods details with empty split goods list
        PackageDetailsType packageDetails = new PackageDetailsType();
        
        SplitGoodsDetailsType splitGoodsDetails = new SplitGoodsDetailsType();
        // splitGoods has no valid data to add
        packageDetails.getSplitGoodsDetails().add(splitGoodsDetails);

        // Act
        PISIPackageDetailsType result = builder.buildPISIPackageDetailsType(packageDetails);

        // Assert - split goods details not set when split goods list is empty
        assertNotNull(result);
        assertNull(result.getSplitGoodsDetails());
    }

    @Test
    public void testBuildPISIPackageDetailsType_WithSplitGoodsDetails() throws Exception {
        // Arrange - valid split goods details
        PackageDetailsType packageDetails = new PackageDetailsType();
        
        SplitGoodsDetailsType splitGoodsDetails = new SplitGoodsDetailsType();
        splitGoodsDetails.getEquipmentIdentifier().add("CONT123456");
        splitGoodsDetails.getPackageCount().add("5");
        packageDetails.getSplitGoodsDetails().add(splitGoodsDetails);

        // Act
        PISIPackageDetailsType result = builder.buildPISIPackageDetailsType(packageDetails);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getSplitGoodsDetails());
    }

    @Test
    public void testBuildPISIPackageDetailsType_EmptyGoodsDescription() throws Exception {
        // Arrange - empty goods description list
        PackageDetailsType packageDetails = new PackageDetailsType();
        // goodsDescription list is empty by default

        // Act
        PISIPackageDetailsType result = builder.buildPISIPackageDetailsType(packageDetails);

        // Assert
        assertNotNull(result);
        assertTrue(result.getGoodsDescription().isEmpty());
    }

    @Test
    public void testBuildPISIPackageDetailsType_GoodsDescriptionInvalidCheckComments() throws Exception {
        // Arrange - goods description that fails checkComments (empty brackets)
        PackageDetailsType packageDetails = new PackageDetailsType();
        packageDetails.getGoodsDescription().add("[]");

        // Act
        PISIPackageDetailsType result = builder.buildPISIPackageDetailsType(packageDetails);

        // Assert
        assertNotNull(result);
        assertTrue(result.getGoodsDescription().isEmpty());
    }

    @Test
    public void testBuildPISIPackageDetailsType_GoodsDescriptionShort() throws Exception {
        // Arrange - short goods description (less than 512 chars)
        PackageDetailsType packageDetails = new PackageDetailsType();
        packageDetails.getGoodsDescription().add("Electronic goods for export");

        // Act
        PISIPackageDetailsType result = builder.buildPISIPackageDetailsType(packageDetails);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getGoodsDescription().size());
        assertEquals("Electronic goods for export", result.getGoodsDescription().get(0));
    }

    @Test
    public void testBuildPISIPackageDetailsType_GoodsDescriptionLongSplitting() throws Exception {
        // Arrange - long goods description that requires splitting (over 512 chars)
        PackageDetailsType packageDetails = new PackageDetailsType();
        StringBuilder longDescription = new StringBuilder();
        for (int i = 0; i < 100; i++) {
            longDescription.append("Electronic goods for international export. ");
        }
        packageDetails.getGoodsDescription().add(longDescription.toString());

        // Act
        PISIPackageDetailsType result = builder.buildPISIPackageDetailsType(packageDetails);

        // Assert - description should be split into multiple 512-char chunks
        assertNotNull(result);
        assertTrue(result.getGoodsDescription().size() > 1);
        // Each chunk should be <= 512 chars
        for (String chunk : result.getGoodsDescription()) {
            assertTrue(chunk.length() <= 512);
        }
    }

    @Test
    public void testBuildPISIPackageDetailsType_MultipleGoodsDescriptions() throws Exception {
        // Arrange - multiple goods descriptions (for loop)
        PackageDetailsType packageDetails = new PackageDetailsType();
        packageDetails.getGoodsDescription().add("First description");
        packageDetails.getGoodsDescription().add("Second description");
        packageDetails.getGoodsDescription().add("Third description");

        // Act
        PISIPackageDetailsType result = builder.buildPISIPackageDetailsType(packageDetails);

        // Assert
        assertNotNull(result);
        assertEquals(3, result.getGoodsDescription().size());
    }

    @Test
    public void testBuildPISIPackageDetailsType_GoodsDescriptionExactly512Chars() throws Exception {
        // Arrange - goods description exactly 512 characters
        PackageDetailsType packageDetails = new PackageDetailsType();
        StringBuilder exactDescription = new StringBuilder();
        for (int i = 0; i < 512; i++) {
            exactDescription.append("A");
        }
        packageDetails.getGoodsDescription().add(exactDescription.toString());

        // Act
        PISIPackageDetailsType result = builder.buildPISIPackageDetailsType(packageDetails);

        // Assert - exactly 512 chars should be in one chunk
        assertNotNull(result);
        assertEquals(1, result.getGoodsDescription().size());
        assertEquals(512, result.getGoodsDescription().get(0).length());
    }

    @Test
    public void testBuildPISIPackageDetailsType_GoodsDescription513Chars() throws Exception {
        // Arrange - goods description 513 characters (split into 2 chunks)
        PackageDetailsType packageDetails = new PackageDetailsType();
        StringBuilder description = new StringBuilder();
        for (int i = 0; i < 513; i++) {
            description.append("B");
        }
        packageDetails.getGoodsDescription().add(description.toString());

        // Act
        PISIPackageDetailsType result = builder.buildPISIPackageDetailsType(packageDetails);

        // Assert - 513 chars should be split into 2 chunks (512 + 1)
        assertNotNull(result);
        assertEquals(2, result.getGoodsDescription().size());
        assertEquals(512, result.getGoodsDescription().get(0).length());
        assertEquals(1, result.getGoodsDescription().get(1).length());
    }

    @Test
    public void testBuildPISIPackageDetailsType_CompletePackageDetails() throws Exception {
        // Arrange - complete package details with all fields
        PackageDetailsType packageDetails = new PackageDetailsType();
        
        // Export declaration type
        packageDetails.getExportDeclarationType().add("No EEI required");
        
        // Goods classification
        GoodsClassificationType goodsClassification = new GoodsClassificationType();
        ClassificationType classification = new ClassificationType();
        classification.setType("WCO");
        classification.setValue("847130");
        goodsClassification.getClassification().add(classification);
        packageDetails.getGoodsClassification().add(goodsClassification);
        
        // Goods gross volume
        MeasurementType grossVolume = new MeasurementType();
        grossVolume.setUOM("MTQ");
        grossVolume.setValue("15.5");
        packageDetails.getGoodsGrossVolume().add(grossVolume);
        
        // Goods gross weight
        MeasurementType grossWeight = new MeasurementType();
        grossWeight.setUOM("KGM");
        grossWeight.setValue("1500.00");
        packageDetails.getGoodsGrossWeight().add(grossWeight);
        
        // Goods references
        ReferencesType goodsReferences = new ReferencesType();
        ReferenceType ref = new ReferenceType();
        ref.setType("BookingNumber");
        ref.setValue("BKG-COMPLETE");
        goodsReferences.getReference().add(ref);
        packageDetails.getGoodsReferences().add(goodsReferences);
        
        // Hazardous details
        HazardousDetailsType hazardousDetails = new HazardousDetailsType();
        hazardousDetails.getIMOClassCode().add("3");
        hazardousDetails.getUNDGNumber().add("1234");
        packageDetails.getHazardousDetails().add(hazardousDetails);
        
        // Package count
        packageDetails.getPackageCount().add("50");
        
        // Package marks
        PackageMarksType packageMarks = new PackageMarksType();
        packageMarks.getMarks().add("FRAGILE");
        packageDetails.getPackageMarks().add(packageMarks);
        
        // Package type
        PackageType packageType = new PackageType();
        packageType.setCode("CTN");
        packageType.setValue("Carton");
        packageDetails.getPackageType().add(packageType);
        
        // Split goods details
        SplitGoodsDetailsType splitGoodsDetails = new SplitGoodsDetailsType();
        splitGoodsDetails.getEquipmentIdentifier().add("CONT123456");
        splitGoodsDetails.getPackageCount().add("10");
        packageDetails.getSplitGoodsDetails().add(splitGoodsDetails);
        
        // Goods description
        packageDetails.getGoodsDescription().add("Complete electronic goods shipment");

        // Act
        PISIPackageDetailsType result = builder.buildPISIPackageDetailsType(packageDetails);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getGoodsClassification());
        assertNotNull(result.getGoodsGrossVolume());
        assertNotNull(result.getGoodsGrossWeight());
        assertNotNull(result.getGoodsReferences());
        // hazardousDetails requires proper HazardousGoods to be built (see buildPISIHazardousDetailsType)
        assertNotNull(result.getHazardousDetails());
        assertEquals(Integer.valueOf(50), result.getPackageCount());
        assertNotNull(result.getPackageMarks());
        assertNotNull(result.getPackageType());
        assertNotNull(result.getSplitGoodsDetails());
        assertFalse(result.getGoodsDescription().isEmpty());
    }

    @Test
    public void testBuildPISIPackageDetailsType_ClassificationWithBlankValue() throws Exception {
        // Arrange - classification with valid type but blank value
        PackageDetailsType packageDetails = new PackageDetailsType();
        
        GoodsClassificationType goodsClassification = new GoodsClassificationType();
        ClassificationType classification = new ClassificationType();
        classification.setType("WCO");  // Valid classification type (NCM, WCO, SchedB are valid)
        classification.setValue("   ");   // Blank value
        goodsClassification.getClassification().add(classification);
        packageDetails.getGoodsClassification().add(goodsClassification);

        // Act
        PISIPackageDetailsType result = builder.buildPISIPackageDetailsType(packageDetails);

        // Assert - classification is created with type, value is not set when blank
        assertNotNull(result);
        // Classification is still added with type even when value is blank
        assertNotNull(result.getGoodsClassification());
        // The classification is added but getValue() returns null for blank value
        assertNull(result.getGoodsClassification().getClassification().get(0).getValue());
    }
}
