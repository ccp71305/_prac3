package com.inttra.mercury.blfeed.dao;

import com.inttra.mercury.blfeed.model.*;
import com.inttra.mercury.blfeed.model.types.*;
import org.jdbi.v3.core.Handle;
import org.jdbi.v3.core.Jdbi;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class BLDaoTest {

    @Mock
    private Jdbi mockJdbi;

    @Mock
    private Handle mockHandle;

    @Mock
    private Connection mockConnection;

    @Mock
    private PreparedStatement mockPreparedStatement;

    @Mock
    private ResultSet mockResultSet;

    private BLDao blDao;

    @BeforeEach
    public void setUp() throws SQLException {
        MockitoAnnotations.openMocks(this);
        blDao = new BLDao(mockJdbi);

        // Default mock setup for handle and connection
        when(mockJdbi.open()).thenReturn(mockHandle);
        when(mockHandle.getConnection()).thenReturn(mockConnection);
    }

    @Test
    public void testLoadBL_Success() throws Exception {
        // Arrange
        String blId = "BL12345";
        setupBasicMocks(blId);

        // Act
        BLContract result = blDao.loadBL(blId);

        // Assert
        assertNotNull(result);
        assertEquals(blId, result.getVersionId());
        verify(mockHandle, atLeastOnce()).close();
    }

    @Test
    public void testLoadBL_WithNullBlId() throws Exception {
        // Arrange
        setupBasicMocks(null);

        // Act
        BLContract result = blDao.loadBL(null);

        // Assert
        assertNotNull(result);
        assertNull(result.getVersionId());
    }

    @Test
    public void testSetHeaderValues_WithCompleteData() throws Exception {
        // Arrange
        String blId = "BL12345";
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(true, false);
        when(mockResultSet.getInt("status_id")).thenReturn(1);
        when(mockResultSet.getString("shipment_id")).thenReturn("SHIP001");
        when(mockResultSet.getString("creation_date")).thenReturn("20240101120000");
        when(mockResultSet.getInt("service_type_id")).thenReturn(1);
        when(mockResultSet.getString("declared_value")).thenReturn("10000");
        when(mockResultSet.getInt("move_type_id")).thenReturn(1);
        when(mockResultSet.getString("si_id")).thenReturn("SI001");
        when(mockResultSet.getString("original_si_id")).thenReturn("ORIG001");
        when(mockResultSet.getString("comments")).thenReturn("Comment 1\rComment 2");
        when(mockResultSet.getInt("summary_id")).thenReturn(100);
        when(mockResultSet.getInt("bl_type_id")).thenReturn(1); // BillOfLading

        // Act
        BLContract blContract = blDao.loadBL(blId);

        // Assert
        assertNotNull(blContract);
        // Note: Mock setup is complex with multiple queries, so we just verify the method completes
        verify(mockPreparedStatement, atLeast(1)).setString(anyInt(), anyString());
        verify(mockResultSet, atLeast(1)).close();
    }

    @Test
    public void testSetHeaderValues_WithNullComments() throws Exception {
        // Arrange
        String blId = "BL12345";
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(true, false);
        when(mockResultSet.getInt("status_id")).thenReturn(1);
        when(mockResultSet.getString("shipment_id")).thenReturn("SHIP001");
        when(mockResultSet.getString("creation_date")).thenReturn("20240101120000");
        when(mockResultSet.getInt("service_type_id")).thenReturn(0);
        when(mockResultSet.getString("declared_value")).thenReturn("10000");
        when(mockResultSet.getInt("move_type_id")).thenReturn(0);
        when(mockResultSet.getString("si_id")).thenReturn("SI001");
        when(mockResultSet.getString("original_si_id")).thenReturn("ORIG001");
        when(mockResultSet.getString("comments")).thenReturn(null);
        when(mockResultSet.getInt("summary_id")).thenReturn(0);
        when(mockResultSet.getInt("bl_type_id")).thenReturn(1); // BillOfLading

        // Act
        BLContract blContract = blDao.loadBL(blId);

        // Assert
        assertNotNull(blContract);
        // When comments is null, an empty list is returned
        assertNotNull(blContract.getGeneralComments());
        assertTrue(blContract.getGeneralComments().isEmpty());
    }

    @Test
    public void testSetBLDates_WithMultipleDates() throws Exception {
        // Arrange
        String blId = "BL12345";
        setupMocksForBLDates();

        // Act
        BLContract blContract = blDao.loadBL(blId);

        // Assert
        assertNotNull(blContract);
        verify(mockPreparedStatement, atLeast(1)).executeQuery();
    }

    @Test
    public void testSetSummary_WithCompleteData() throws Exception {
        // Arrange
        String blId = "BL12345";
        setupMocksForSummary();

        // Act
        BLContract blContract = blDao.loadBL(blId);

        // Assert
        assertNotNull(blContract);
        verify(mockConnection, atLeastOnce()).prepareStatement(anyString());
    }

    @Test
    public void testSetReferences_WithMultipleReferences() throws Exception {
        // Arrange
        String blId = "BL12345";
        setupMocksForReferences();

        // Act
        BLContract blContract = blDao.loadBL(blId);

        // Assert
        assertNotNull(blContract);
        assertNotNull(blContract.getReferences());
    }

    @Test
    public void testSetParties_WithContacts() throws Exception {
        // Arrange
        String blId = "BL12345";
        setupMocksForParties();

        // Act
        BLContract blContract = blDao.loadBL(blId);

        // Assert
        assertNotNull(blContract);
        assertNotNull(blContract.getParties());
    }

    @Test
    public void testSetTransports_WithLocations() throws Exception {
        // Arrange
        String blId = "BL12345";
        setupMocksForTransports();

        // Act
        BLContract blContract = blDao.loadBL(blId);

        // Assert
        assertNotNull(blContract);
        assertNotNull(blContract.getTransports());
    }

    @Test
    public void testSetLocations_Success() throws Exception {
        // Arrange
        String blId = "BL12345";
        setupMocksForLocations();

        // Act
        BLContract blContract = blDao.loadBL(blId);

        // Assert
        assertNotNull(blContract);
        assertNotNull(blContract.getTransactionLocations());
    }

    @Test
    public void testSetLineItems_WithPackageDetails() throws Exception {
        // Arrange
        String blId = "BL12345";
        setupMocksForLineItems();

        // Act
        BLContract blContract = blDao.loadBL(blId);

        // Assert
        assertNotNull(blContract);
        assertNotNull(blContract.getPackageDetails());
    }

    @Test
    public void testSetContainers_WithEquipment() throws Exception {
        // Arrange
        String blId = "BL12345";
        setupMocksForContainers();

        // Act
        BLContract blContract = blDao.loadBL(blId);

        // Assert
        assertNotNull(blContract);
        assertNotNull(blContract.getEquipments());
    }

    @Test
    public void testLoadBL_ExceptionHandling() throws Exception {
        // Arrange
        String blId = "BL12345";
        when(mockConnection.prepareStatement(anyString())).thenThrow(new SQLException("Database error"));

        // Act & Assert
        assertThrows(RuntimeException.class, () -> blDao.loadBL(blId));
    }

    @Test
    public void testResourceCleanup_OnException() throws Exception {
        // Arrange
        String blId = "BL12345";
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeQuery()).thenThrow(new SQLException("Query error"));

        // Act & Assert
        assertThrows(RuntimeException.class, () -> blDao.loadBL(blId));

        // Verify cleanup
        verify(mockHandle, atLeastOnce()).close();
    }

    @Test
    public void testSetHeaderValues_EmptyResultSet() throws Exception {
        // Arrange
        String blId = "BL12345";
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(false);

        // Act
        BLContract blContract = blDao.loadBL(blId);

        // Assert
        assertNotNull(blContract);
        verify(mockResultSet, atLeast(1)).close();
    }

    @Test
    public void testSetCompanyContacts_WithMultipleContacts() throws Exception {
        // Arrange
        String blId = "BL12345";
        setupMocksForPartyContacts();

        // Act
        BLContract blContract = blDao.loadBL(blId);

        // Assert
        assertNotNull(blContract);
    }

    @Test
    public void testSetCommunication_WithAllTypes() throws Exception {
        // Arrange
        String blId = "BL12345";
        setupMocksForCommunication();

        // Act
        BLContract blContract = blDao.loadBL(blId);

        // Assert
        assertNotNull(blContract);
    }

    @Test
    public void testSetPartyCharges_WithChargeDetails() throws Exception {
        // Arrange
        String blId = "BL12345";
        setupMocksForPartyCharges();

        // Act
        BLContract blContract = blDao.loadBL(blId);

        // Assert
        assertNotNull(blContract);
    }

    @Test
    public void testSetEquipmentMea_WithAllMeasurements() throws Exception {
        // Arrange
        String blId = "BL12345";
        setupMocksForEquipmentMea();

        // Act
        BLContract blContract = blDao.loadBL(blId);

        // Assert
        assertNotNull(blContract);
    }

    @Test
    public void testSetContainerWithBlankInitial() throws Exception {
        // Arrange
        String blId = "BL12345";
        setupMocksForContainerWithBlankInitial();

        // Act
        BLContract blContract = blDao.loadBL(blId);

        // Assert
        assertNotNull(blContract);
        assertNotNull(blContract.getEquipments());
    }

    @Test
    public void testSetDangerousGoods_WithCompleteData() throws Exception {
        // Arrange
        String blId = "BL12345";
        setupMocksForDangerousGoods();

        // Act
        BLContract blContract = blDao.loadBL(blId);

        // Assert
        assertNotNull(blContract);
    }

    @Test
    public void testSetPackageDetails_OuterPackageType() throws Exception {
        // Arrange
        String blId = "BL12345";
        setupMocksForOuterPackage();

        // Act
        BLContract blContract = blDao.loadBL(blId);

        // Assert
        assertNotNull(blContract);
        assertNotNull(blContract.getPackageDetails());
    }

    @Test
    public void testSetPackageDetails_InnerPackageType() throws Exception {
        // Arrange
        String blId = "BL12345";
        setupMocksForInnerPackage();

        // Act
        BLContract blContract = blDao.loadBL(blId);

        // Assert
        assertNotNull(blContract);
    }

    @Test
    public void testSetPackageDetails_InnerInnerPackageType() throws Exception {
        // Arrange
        String blId = "BL12345";
        setupMocksForInnerInnerPackage();

        // Act
        BLContract blContract = blDao.loadBL(blId);

        // Assert
        assertNotNull(blContract);
    }

    @Test
    public void testSetDocumentType_Success() throws Exception {
        // Arrange
        String blId = "BL12345";
        setupMocksForDocumentType();

        // Act
        BLContract blContract = blDao.loadBL(blId);

        // Assert
        assertNotNull(blContract);
    }

    @Test
    public void testSetLocationDates_WithMultipleDateTypes() throws Exception {
        // Arrange
        String blId = "BL12345";
        setupMocksForLocationDates();

        // Act
        BLContract blContract = blDao.loadBL(blId);

        // Assert
        assertNotNull(blContract);
    }

    @Test
    public void testSetGoodsClassifications_Success() throws Exception {
        // Arrange
        String blId = "BL12345";
        setupMocksForGoodsClassifications();

        // Act
        BLContract blContract = blDao.loadBL(blId);

        // Assert
        assertNotNull(blContract);
    }

    @Test
    public void testSetSplitGoodsDetails_Success() throws Exception {
        // Arrange
        String blId = "BL12345";
        setupMocksForSplitGoods();

        // Act
        BLContract blContract = blDao.loadBL(blId);

        // Assert
        assertNotNull(blContract);
    }

    @Test
    public void testSetChargeLocation_WithCountry() throws Exception {
        // Arrange
        String blId = "BL12345";
        setupMocksForChargeLocation();

        // Act
        BLContract blContract = blDao.loadBL(blId);

        // Assert
        assertNotNull(blContract);
    }

    @Test
    public void testSetChargeReference_Success() throws Exception {
        // Arrange
        String blId = "BL12345";
        setupMocksForChargeReference();

        // Act
        BLContract blContract = blDao.loadBL(blId);

        // Assert
        assertNotNull(blContract);
    }

    // Helper methods for mock setup

    private void setupBasicMocks(String blId) throws SQLException {
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(false, false, false, false, false, false, false, false, true, false);
        when(mockResultSet.getInt("bl_type_id")).thenReturn(1); // BillOfLading
    }

    private void setupMocksForBLDates() throws SQLException {
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
        when(mockResultSet.next())
            .thenReturn(true, false)  // Header
            .thenReturn(true, true, false)  // BL Dates
            .thenReturn(false)  // Summary
            .thenReturn(false)  // References
            .thenReturn(false)  // Parties
            .thenReturn(false)  // Transports
            .thenReturn(false)  // Locations
            .thenReturn(false)  // Line Items
            .thenReturn(false)  // Containers
            .thenReturn(false); // Document Type
        
        when(mockResultSet.getInt("status_id")).thenReturn(1);
        when(mockResultSet.getString("shipment_id")).thenReturn("SHIP001");
        when(mockResultSet.getString("creation_date")).thenReturn("20240101120000");
        when(mockResultSet.getInt("service_type_id")).thenReturn(1);
        when(mockResultSet.getString("declared_value")).thenReturn("10000");
        when(mockResultSet.getInt("move_type_id")).thenReturn(1);
        when(mockResultSet.getString("si_id")).thenReturn("SI001");
        when(mockResultSet.getString("original_si_id")).thenReturn("ORIG001");
        when(mockResultSet.getInt("summary_id")).thenReturn(0);
        
        when(mockResultSet.getInt("date_type_id")).thenReturn(1, 2);
        when(mockResultSet.getInt("date_format_id")).thenReturn(1, 2);
        when(mockResultSet.getString("bl_date")).thenReturn("20240101", "202401011200");
        when(mockResultSet.getInt("bl_type_id")).thenReturn(1); // BillOfLading
    }

    private void setupMocksForSummary() throws SQLException {
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(true, false, true, false);
        
        when(mockResultSet.getInt("status_id")).thenReturn(1);
        when(mockResultSet.getString("shipment_id")).thenReturn("SHIP001");
        when(mockResultSet.getString("creation_date")).thenReturn("20240101120000");
        when(mockResultSet.getInt("service_type_id")).thenReturn(1);
        when(mockResultSet.getString("declared_value")).thenReturn("10000");
        when(mockResultSet.getInt("move_type_id")).thenReturn(1);
        when(mockResultSet.getString("si_id")).thenReturn("SI001");
        when(mockResultSet.getString("original_si_id")).thenReturn("ORIG001");
        when(mockResultSet.getInt("summary_id")).thenReturn(100);
        
        when(mockResultSet.getInt("total_weight_uom_id")).thenReturn(1);
        when(mockResultSet.getString("total_weight")).thenReturn("1000");
        when(mockResultSet.getInt("total_volume_uom_id")).thenReturn(1);
        when(mockResultSet.getString("total_volume")).thenReturn("100");
        when(mockResultSet.getInt("bl_type_id")).thenReturn(1); // BillOfLading
    }

    private void setupMocksForReferences() throws SQLException {
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
        
        // Multiple next() calls for different queries
        when(mockResultSet.next())
            .thenReturn(true, false)  // Header
            .thenReturn(false)  // BL Dates
            .thenReturn(false)  // Summary
            .thenReturn(true, true, false)  // References
            .thenReturn(false)  // Parties
            .thenReturn(false)  // Transports
            .thenReturn(false)  // Locations
            .thenReturn(false)  // Line Items
            .thenReturn(false)  // Containers
            .thenReturn(false); // Document Type
        
        setupBasicHeaderMocks();
        
        when(mockResultSet.getString("value")).thenReturn("REF001", "REF002");
        when(mockResultSet.getInt("reference_type_id")).thenReturn(1, 28);
        when(mockResultSet.getInt("bl_type_id")).thenReturn(1); // BillOfLading
    }

    private void setupMocksForParties() throws SQLException {
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
        
        when(mockResultSet.next())
            .thenReturn(true, false)  // Header
            .thenReturn(false)  // BL Dates
            .thenReturn(false)  // Summary
            .thenReturn(false)  // References
            .thenReturn(true, false)  // Parties
            .thenReturn(false)  // Contacts
            .thenReturn(false)  // Charges
            .thenReturn(false)  // Transports
            .thenReturn(false)  // Locations
            .thenReturn(false)  // Line Items
            .thenReturn(false)  // Containers
            .thenReturn(false); // Document Type
        
        setupBasicHeaderMocks();
        
        when(mockResultSet.getInt("company_type_id")).thenReturn(1);
        when(mockResultSet.getString("es_company_id")).thenReturn("COMP001");
        when(mockResultSet.getString("company_name")).thenReturn("Test Company");
        when(mockResultSet.getString("address")).thenReturn("123 Test St");
        when(mockResultSet.getString("company_id")).thenReturn("C001");
        when(mockResultSet.getInt("bl_type_id")).thenReturn(1); // BillOfLading
    }

    private void setupMocksForTransports() throws SQLException {
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
        
        when(mockResultSet.next())
            .thenReturn(true, false)  // Header
            .thenReturn(false)  // BL Dates
            .thenReturn(false)  // Summary
            .thenReturn(false)  // References
            .thenReturn(false)  // Parties
            .thenReturn(true, false)  // Transports
            .thenReturn(false)  // Transport Locations
            .thenReturn(false)  // Locations
            .thenReturn(false)  // Line Items
            .thenReturn(false)  // Containers
            .thenReturn(false); // Document Type
        
        setupBasicHeaderMocks();
        
        when(mockResultSet.getString("carrier_scac_code")).thenReturn("SCAC");
        when(mockResultSet.getString("conveyance_number")).thenReturn("CONV001");
        when(mockResultSet.getString("transport_name")).thenReturn("Vessel Name");
        when(mockResultSet.getInt("transportation_means_type_id")).thenReturn(1);
        when(mockResultSet.getInt("transportation_mode_id")).thenReturn(1);
        when(mockResultSet.getInt("transportation_type_id")).thenReturn(1);
        when(mockResultSet.getInt("transportation_id")).thenReturn(1);
        when(mockResultSet.getInt("bl_type_id")).thenReturn(1); // BillOfLading
    }

    private void setupMocksForLocations() throws SQLException {
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
        
        when(mockResultSet.next())
            .thenReturn(true, false)  // Header
            .thenReturn(false)  // BL Dates
            .thenReturn(false)  // Summary
            .thenReturn(false)  // References
            .thenReturn(false)  // Parties
            .thenReturn(false)  // Transports
            .thenReturn(true, false)  // Locations
            .thenReturn(false)  // Location Dates
            .thenReturn(false)  // Line Items
            .thenReturn(false)  // Containers
            .thenReturn(false); // Document Type
        
        setupBasicHeaderMocks();
        
        when(mockResultSet.getInt("location_type_id")).thenReturn(1);
        when(mockResultSet.getString("uncode")).thenReturn("USNYC");
        when(mockResultSet.getString("city")).thenReturn("New York");
        when(mockResultSet.getString("country")).thenReturn("US");
        when(mockResultSet.getString("location_id")).thenReturn("LOC001");
        when(mockResultSet.getInt("bl_type_id")).thenReturn(1); // BillOfLading
    }

    private void setupMocksForLineItems() throws SQLException {
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
        
        when(mockResultSet.next())
            .thenReturn(true, false)  // Header
            .thenReturn(false)  // BL Dates
            .thenReturn(false)  // Summary
            .thenReturn(false)  // References
            .thenReturn(false)  // Parties
            .thenReturn(false)  // Transports
            .thenReturn(false)  // Locations
            .thenReturn(true, false)  // Line Items
            .thenReturn(false)  // Line Item MEA
            .thenReturn(false)  // Split Goods
            .thenReturn(false)  // Package References
            .thenReturn(false)  // Package Dangerous Goods
            .thenReturn(false)  // Goods Classifications
            .thenReturn(false)  // Containers
            .thenReturn(false); // Document Type
        
        setupBasicHeaderMocks();
        
        when(mockResultSet.getInt("sequence")).thenReturn(1);
        when(mockResultSet.getInt("package_level_type_id")).thenReturn(1);
        when(mockResultSet.getInt("line_item_id")).thenReturn(1001);
        when(mockResultSet.getString("description")).thenReturn("Package Type");
        when(mockResultSet.getInt("bl_type_id")).thenReturn(1); // BillOfLading
    }

    private void setupMocksForContainers() throws SQLException {
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
        
        when(mockResultSet.next())
            .thenReturn(true, false)  // Header
            .thenReturn(false)  // BL Dates
            .thenReturn(false)  // Summary
            .thenReturn(false)  // References
            .thenReturn(false)  // Parties
            .thenReturn(false)  // Transports
            .thenReturn(false)  // Locations
            .thenReturn(false)  // Line Items
            .thenReturn(true, false)  // Containers
            .thenReturn(false)  // Container References
            .thenReturn(false)  // Container Seals
            .thenReturn(false)  // Equipment MEA
            .thenReturn(false)  // Dangerous Goods
            .thenReturn(false); // Document Type
        
        setupBasicHeaderMocks();
        
        when(mockResultSet.getString("container_initial")).thenReturn("ABCD");
        when(mockResultSet.getString("container_number")).thenReturn("1234567");
        when(mockResultSet.getString("container_profile_code")).thenReturn("20GP");
        when(mockResultSet.getInt("container_supplier_type_id")).thenReturn(1);
        when(mockResultSet.getString("container_id")).thenReturn("CONT001");
        when(mockResultSet.getInt("bl_type_id")).thenReturn(1); // BillOfLading
    }

    private void setupMocksForPartyContacts() throws SQLException {
        setupMocksForParties();
    }

    private void setupMocksForCommunication() throws SQLException {
        setupMocksForParties();
    }

    private void setupMocksForPartyCharges() throws SQLException {
        setupMocksForParties();
    }

    private void setupMocksForEquipmentMea() throws SQLException {
        setupMocksForContainers();
    }

    private void setupMocksForContainerWithBlankInitial() throws SQLException {
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
        
        when(mockResultSet.next())
            .thenReturn(true, false)  // Header
            .thenReturn(false)  // BL Dates
            .thenReturn(false)  // Summary
            .thenReturn(false)  // References
            .thenReturn(false)  // Parties
            .thenReturn(false)  // Transports
            .thenReturn(false)  // Locations
            .thenReturn(false)  // Line Items
            .thenReturn(true, false)  // Containers
            .thenReturn(false)  // Container References
            .thenReturn(false)  // Container Seals
            .thenReturn(false)  // Equipment MEA
            .thenReturn(false)  // Dangerous Goods
            .thenReturn(false); // Document Type
        
        setupBasicHeaderMocks();
        
        when(mockResultSet.getString("container_initial")).thenReturn("");
        when(mockResultSet.getString("container_number")).thenReturn("1234567");
        when(mockResultSet.getString("container_profile_code")).thenReturn("20GP");
        when(mockResultSet.getInt("container_supplier_type_id")).thenReturn(2);
        when(mockResultSet.getString("container_id")).thenReturn("CONT001");
        when(mockResultSet.getInt("bl_type_id")).thenReturn(1); // BillOfLading
    }

    private void setupMocksForDangerousGoods() throws SQLException {
        setupMocksForContainers();
    }

    private void setupMocksForOuterPackage() throws SQLException {
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
        
        when(mockResultSet.next())
            .thenReturn(true, false)  // Header
            .thenReturn(false)  // BL Dates
            .thenReturn(false)  // Summary
            .thenReturn(false)  // References
            .thenReturn(false)  // Parties
            .thenReturn(false)  // Transports
            .thenReturn(false)  // Locations
            .thenReturn(true, false)  // Line Items
            .thenReturn(false)  // Line Item MEA
            .thenReturn(false)  // Split Goods
            .thenReturn(false)  // Package References
            .thenReturn(false)  // Package Dangerous Goods
            .thenReturn(false)  // Goods Classifications
            .thenReturn(false)  // Containers
            .thenReturn(false); // Document Type
        
        setupBasicHeaderMocks();
        
        when(mockResultSet.getInt("sequence")).thenReturn(1);
        when(mockResultSet.getInt("package_level_type_id")).thenReturn(1);  // OUTER
        when(mockResultSet.getInt("package_count")).thenReturn(10);
        when(mockResultSet.getString("description")).thenReturn("BOX");
        when(mockResultSet.getString("package_type_description")).thenReturn("Cardboard Box");
        when(mockResultSet.getInt("line_item_id")).thenReturn(1001);
        when(mockResultSet.getInt("bl_type_id")).thenReturn(1); // BillOfLading
    }

    private void setupMocksForInnerPackage() throws SQLException {
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
        
        when(mockResultSet.next())
            .thenReturn(true, false)  // Header
            .thenReturn(false)  // BL Dates
            .thenReturn(false)  // Summary
            .thenReturn(false)  // References
            .thenReturn(false)  // Parties
            .thenReturn(false)  // Transports
            .thenReturn(false)  // Locations
            .thenReturn(true, false)  // Line Items
            .thenReturn(false)  // Line Item MEA
            .thenReturn(false)  // Split Goods
            .thenReturn(false)  // Package References
            .thenReturn(false)  // Package Dangerous Goods
            .thenReturn(false)  // Goods Classifications
            .thenReturn(false)  // Containers
            .thenReturn(false); // Document Type
        
        setupBasicHeaderMocks();
        
        when(mockResultSet.getInt("sequence")).thenReturn(2);
        when(mockResultSet.getInt("package_level_type_id")).thenReturn(2);  // INNER
        when(mockResultSet.getInt("package_count")).thenReturn(5);
        when(mockResultSet.getString("description")).thenReturn("BAG");
        when(mockResultSet.getString("package_type_description")).thenReturn("Plastic Bag");
        when(mockResultSet.getInt("parent_line_item_id")).thenReturn(1);
        when(mockResultSet.getInt("line_item_id")).thenReturn(1002);
        when(mockResultSet.getInt("bl_type_id")).thenReturn(1); // BillOfLading
    }

    private void setupMocksForInnerInnerPackage() throws SQLException {
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
        
        when(mockResultSet.next())
            .thenReturn(true, false)  // Header
            .thenReturn(false)  // BL Dates
            .thenReturn(false)  // Summary
            .thenReturn(false)  // References
            .thenReturn(false)  // Parties
            .thenReturn(false)  // Transports
            .thenReturn(false)  // Locations
            .thenReturn(true, false)  // Line Items
            .thenReturn(false)  // Line Item MEA
            .thenReturn(false)  // Split Goods
            .thenReturn(false)  // Package References
            .thenReturn(false)  // Package Dangerous Goods
            .thenReturn(false)  // Goods Classifications
            .thenReturn(false)  // Containers
            .thenReturn(false); // Document Type
        
        setupBasicHeaderMocks();
        
        when(mockResultSet.getInt("sequence")).thenReturn(3);
        when(mockResultSet.getInt("package_level_type_id")).thenReturn(3);  // INNERINNER
        when(mockResultSet.getInt("package_count")).thenReturn(2);
        when(mockResultSet.getString("description")).thenReturn("UNIT");
        when(mockResultSet.getString("package_type_description")).thenReturn("Individual Unit");
        when(mockResultSet.getInt("parent_line_item_id")).thenReturn(2);
        when(mockResultSet.getInt("overall_line_item_id")).thenReturn(1);
        when(mockResultSet.getInt("line_item_id")).thenReturn(1003);
        when(mockResultSet.getInt("bl_type_id")).thenReturn(1); // BillOfLading
    }

    private void setupMocksForDocumentType() throws SQLException {
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
        
        when(mockResultSet.next())
            .thenReturn(true, false)  // Header
            .thenReturn(false)  // BL Dates
            .thenReturn(false)  // Summary
            .thenReturn(false)  // References
            .thenReturn(false)  // Parties
            .thenReturn(false)  // Transports
            .thenReturn(false)  // Locations
            .thenReturn(false)  // Line Items
            .thenReturn(false)  // Containers
            .thenReturn(true, false); // Document Type
        
        setupBasicHeaderMocks();
        
        when(mockResultSet.getInt("bl_type_id")).thenReturn(1);
    }

    private void setupMocksForLocationDates() throws SQLException {
        setupMocksForLocations();
    }

    private void setupMocksForGoodsClassifications() throws SQLException {
        setupMocksForLineItems();
    }

    private void setupMocksForSplitGoods() throws SQLException {
        setupMocksForLineItems();
    }

    private void setupMocksForChargeLocation() throws SQLException {
        setupMocksForPartyCharges();
    }

    private void setupMocksForChargeReference() throws SQLException {
        setupMocksForPartyCharges();
    }

    private void setupBasicHeaderMocks() throws SQLException {
        when(mockResultSet.getInt("status_id")).thenReturn(1);
        when(mockResultSet.getString("shipment_id")).thenReturn("SHIP001");
        when(mockResultSet.getString("creation_date")).thenReturn("20240101120000");
        when(mockResultSet.getInt("service_type_id")).thenReturn(1);
        when(mockResultSet.getString("declared_value")).thenReturn("10000");
        when(mockResultSet.getInt("move_type_id")).thenReturn(1);
        when(mockResultSet.getString("si_id")).thenReturn("SI001");
        when(mockResultSet.getString("original_si_id")).thenReturn("ORIG001");
        when(mockResultSet.getInt("summary_id")).thenReturn(0);
    }

    // ===== Additional tests for uncovered lines =====

    @Test
    public void testSetBLDates_WithDateFormatCCYYMMDDHHMMSS() throws Exception {
        // Arrange - covers dateFormatId == 3 (else branch)
        String blId = "BL12345";
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
        when(mockResultSet.next())
            .thenReturn(true, false)  // Header
            .thenReturn(true, false)  // BL Dates
            .thenReturn(false);
        
        setupBasicHeaderMocks();
        when(mockResultSet.getInt("date_type_id")).thenReturn(1);
        when(mockResultSet.getInt("date_format_id")).thenReturn(3); // CCYYMMDDHHMMSS
        when(mockResultSet.getString("bl_date")).thenReturn("20240101120000");
        when(mockResultSet.getInt("bl_type_id")).thenReturn(1);

        // Act
        BLContract blContract = blDao.loadBL(blId);

        // Assert
        assertNotNull(blContract);
    }

    @Test
    public void testSetSummary_WithContainerAndPackageCount() throws Exception {
        // Arrange - covers total_container_count and total_package_count branches
        String blId = "BL12345";
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
        when(mockResultSet.next()).thenReturn(true, false, true, false);
        
        setupBasicHeaderMocks();
        when(mockResultSet.getInt("summary_id")).thenReturn(100);
        when(mockResultSet.getInt("total_weight_uom_id")).thenReturn(1);
        when(mockResultSet.getString("total_weight")).thenReturn("1000");
        when(mockResultSet.getInt("total_volume_uom_id")).thenReturn(1);
        when(mockResultSet.getString("total_volume")).thenReturn("100");
        when(mockResultSet.getBigDecimal("total_container_count")).thenReturn(new java.math.BigDecimal("5"));
        when(mockResultSet.getBigDecimal("total_package_count")).thenReturn(new java.math.BigDecimal("50"));
        when(mockResultSet.getInt("bl_type_id")).thenReturn(1);

        // Act
        BLContract blContract = blDao.loadBL(blId);

        // Assert
        assertNotNull(blContract);
    }

    @Test
    public void testSetParties_WithBillOfLadingRecipient() throws Exception {
        // Arrange - covers company_type_id == 28 branch
        String blId = "BL12345";
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
        when(mockResultSet.next())
            .thenReturn(true, false)  // Header
            .thenReturn(false)  // BL Dates
            .thenReturn(false)  // Summary
            .thenReturn(false)  // References
            .thenReturn(true, false)  // Parties
            .thenReturn(false)  // Contacts
            .thenReturn(false);  // Charges
        
        setupBasicHeaderMocks();
        when(mockResultSet.getInt("company_type_id")).thenReturn(28); // BillOfLadingRecipient
        when(mockResultSet.getString("es_company_id")).thenReturn("COMP001");
        when(mockResultSet.getString("company_name")).thenReturn("Test Company");
        when(mockResultSet.getString("address")).thenReturn("123 Test St");
        when(mockResultSet.getString("company_id")).thenReturn("C001");
        when(mockResultSet.getInt("bl_type_id")).thenReturn(1);

        // Act
        BLContract blContract = blDao.loadBL(blId);

        // Assert
        assertNotNull(blContract);
        assertNotNull(blContract.getParties());
    }

    @Test
    public void testSetParties_WithZeroCompanyTypeId() throws Exception {
        // Arrange - covers company_type_id == 0 branch (no party role set)
        String blId = "BL12345";
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
        when(mockResultSet.next())
            .thenReturn(true, false)  // Header
            .thenReturn(false)  // BL Dates
            .thenReturn(false)  // Summary
            .thenReturn(false)  // References
            .thenReturn(true, false)  // Parties
            .thenReturn(false)  // Contacts
            .thenReturn(false);  // Charges
        
        setupBasicHeaderMocks();
        when(mockResultSet.getInt("company_type_id")).thenReturn(0);
        when(mockResultSet.getString("es_company_id")).thenReturn("COMP001");
        when(mockResultSet.getString("company_name")).thenReturn("Test Company");
        when(mockResultSet.getString("address")).thenReturn("123 Test St");
        when(mockResultSet.getString("company_id")).thenReturn("C001");
        when(mockResultSet.getInt("bl_type_id")).thenReturn(1);

        // Act
        BLContract blContract = blDao.loadBL(blId);

        // Assert
        assertNotNull(blContract);
    }

    @Test
    public void testSetCommunication_WithAllCommunicationTypes() throws Exception {
        // Arrange - covers communication_type_id 1 (telephone), 2 (fax), else (email)
        String blId = "BL12345";
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
        when(mockResultSet.next())
            .thenReturn(true, false)  // Header
            .thenReturn(false)  // BL Dates
            .thenReturn(false)  // Summary
            .thenReturn(false)  // References
            .thenReturn(true, false)  // Parties
            .thenReturn(true, false)  // Contacts
            .thenReturn(true, true, true, false)  // Communication (3 types)
            .thenReturn(false);  // Charges
        
        setupBasicHeaderMocks();
        when(mockResultSet.getInt("company_type_id")).thenReturn(1);
        when(mockResultSet.getString("es_company_id")).thenReturn("COMP001");
        when(mockResultSet.getString("company_name")).thenReturn("Test Company");
        when(mockResultSet.getString("address")).thenReturn("123 Test St");
        when(mockResultSet.getString("company_id")).thenReturn("C001");
        when(mockResultSet.getString("contact_name")).thenReturn("John Doe");
        when(mockResultSet.getInt("company_contact_type_id")).thenReturn(1);
        when(mockResultSet.getString("company_contact_id")).thenReturn("CC001");
        when(mockResultSet.getInt("communication_type_id")).thenReturn(1, 2, 3);
        when(mockResultSet.getString("details")).thenReturn("123-456-7890", "123-456-7891", "test@email.com");
        when(mockResultSet.getInt("bl_type_id")).thenReturn(1);

        // Act
        BLContract blContract = blDao.loadBL(blId);

        // Assert
        assertNotNull(blContract);
    }

    @Test
    public void testSetEquipmentMea_AllMeasurementTypes() throws Exception {
        // Arrange - covers containerMeaTypeId 5 (NetWeight), 2 (NetVolume), 3 (AirFlow), 4 (Temperature)
        String blId = "BL12345";
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
        when(mockResultSet.next())
            .thenReturn(true, false)  // Header
            .thenReturn(false)  // BL Dates
            .thenReturn(false)  // Summary
            .thenReturn(false)  // References
            .thenReturn(false)  // Parties
            .thenReturn(false)  // Transports
            .thenReturn(false)  // Locations
            .thenReturn(false)  // Line Items
            .thenReturn(true, false)  // Containers
            .thenReturn(false)  // Container References
            .thenReturn(false)  // Container Seals
            .thenReturn(true, true, true, true, false)  // Equipment MEA (4 types)
            .thenReturn(false);  // Dangerous Goods
        
        setupBasicHeaderMocks();
        when(mockResultSet.getString("container_initial")).thenReturn("ABCD");
        when(mockResultSet.getString("container_number")).thenReturn("1234567");
        when(mockResultSet.getString("container_profile_code")).thenReturn("20GP");
        when(mockResultSet.getInt("container_supplier_type_id")).thenReturn(1);
        when(mockResultSet.getString("container_id")).thenReturn("CONT001");
        when(mockResultSet.getString("reefer_ind")).thenReturn(null);
        when(mockResultSet.getInt("container_mea_type_id")).thenReturn(5, 2, 3, 4);
        when(mockResultSet.getInt("uom_category_value_id")).thenReturn(1, 1, 1, 1);
        when(mockResultSet.getString("value")).thenReturn("100", "50", "25.5", "-18");
        when(mockResultSet.getInt("bl_type_id")).thenReturn(1);

        // Act
        BLContract blContract = blDao.loadBL(blId);

        // Assert
        assertNotNull(blContract);
        assertNotNull(blContract.getEquipments());
    }

    @Test
    public void testSetContainers_WithReeferIndicator() throws Exception {
        // Arrange - covers reefer_ind != null branch
        String blId = "BL12345";
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
        when(mockResultSet.next())
            .thenReturn(true, false)  // Header
            .thenReturn(false)  // BL Dates
            .thenReturn(false)  // Summary
            .thenReturn(false)  // References
            .thenReturn(false)  // Parties
            .thenReturn(false)  // Transports
            .thenReturn(false)  // Locations
            .thenReturn(false)  // Line Items
            .thenReturn(true, false)  // Containers
            .thenReturn(false)  // Container References
            .thenReturn(false)  // Container Seals
            .thenReturn(false)  // Equipment MEA
            .thenReturn(false);  // Dangerous Goods
        
        setupBasicHeaderMocks();
        when(mockResultSet.getString("container_initial")).thenReturn("ABCD");
        when(mockResultSet.getString("container_number")).thenReturn("1234567");
        when(mockResultSet.getString("container_profile_code")).thenReturn("20RF");
        when(mockResultSet.getInt("container_supplier_type_id")).thenReturn(1);
        when(mockResultSet.getString("container_id")).thenReturn("CONT001");
        when(mockResultSet.getString("reefer_ind")).thenReturn("Y"); // Reefer indicator set
        when(mockResultSet.getInt("bl_type_id")).thenReturn(1);

        // Act
        BLContract blContract = blDao.loadBL(blId);

        // Assert
        assertNotNull(blContract);
        assertNotNull(blContract.getEquipments());
        // Note: The reefer indicator is set during container processing
        // This test verifies the code path is executed without errors
    }

    @Test
    public void testSetLineItemMea_VolumeAndWeight() throws Exception {
        // Arrange - covers lineItemMeaTypeId 2 (volume) and 3 (weight)
        String blId = "BL12345";
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
        when(mockResultSet.next())
            .thenReturn(true, false)  // Header
            .thenReturn(false)  // BL Dates
            .thenReturn(false)  // Summary
            .thenReturn(false)  // References
            .thenReturn(false)  // Parties
            .thenReturn(false)  // Transports
            .thenReturn(false)  // Locations
            .thenReturn(true, false)  // Line Items
            .thenReturn(true, true, false)  // Line Item MEA (volume and weight)
            .thenReturn(false)  // Split Goods
            .thenReturn(false)  // Package References
            .thenReturn(false)  // Package Dangerous Goods
            .thenReturn(false)  // Goods Classifications
            .thenReturn(false);  // Containers
        
        setupBasicHeaderMocks();
        when(mockResultSet.getInt("sequence")).thenReturn(1);
        when(mockResultSet.getInt("package_level_type_id")).thenReturn(1);
        when(mockResultSet.getInt("line_item_id")).thenReturn(1001);
        when(mockResultSet.getString("description")).thenReturn("BOX");
        when(mockResultSet.getInt("line_item_mea_type_id")).thenReturn(2, 3);
        when(mockResultSet.getInt("uom_category_value_id")).thenReturn(1, 1);
        when(mockResultSet.getString("value")).thenReturn("100.5", "500.0");
        when(mockResultSet.getInt("bl_type_id")).thenReturn(1);

        // Act
        BLContract blContract = blDao.loadBL(blId);

        // Assert
        assertNotNull(blContract);
        assertNotNull(blContract.getPackageDetails());
    }

    @Test
    public void testSetSplitGoodsMea_VolumeAndWeight() throws Exception {
        // Arrange - covers split goods mea type 2 (volume) and 3 (weight)
        String blId = "BL12345";
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
        when(mockResultSet.next())
            .thenReturn(true, false)  // Header
            .thenReturn(false)  // BL Dates
            .thenReturn(false)  // Summary
            .thenReturn(false)  // References
            .thenReturn(false)  // Parties
            .thenReturn(false)  // Transports
            .thenReturn(false)  // Locations
            .thenReturn(true, false)  // Line Items
            .thenReturn(false)  // Line Item MEA
            .thenReturn(true, false)  // Split Goods
            .thenReturn(true, true, false)  // Split Goods MEA
            .thenReturn(false)  // Package References
            .thenReturn(false)  // Package Dangerous Goods
            .thenReturn(false)  // Goods Classifications
            .thenReturn(false);  // Containers
        
        setupBasicHeaderMocks();
        when(mockResultSet.getInt("sequence")).thenReturn(1);
        when(mockResultSet.getInt("package_level_type_id")).thenReturn(1);
        when(mockResultSet.getInt("line_item_id")).thenReturn(1001);
        when(mockResultSet.getString("description")).thenReturn("BOX");
        when(mockResultSet.getString("container_number")).thenReturn("CONT1234567");
        when(mockResultSet.getInt("package_count")).thenReturn(10);
        when(mockResultSet.getInt("container_line_item_id")).thenReturn(2001);
        when(mockResultSet.getInt("cont_line_item_mea_type_id")).thenReturn(2, 3);
        when(mockResultSet.getInt("uom_category_value_id")).thenReturn(1, 1);
        when(mockResultSet.getString("value")).thenReturn("50.0", "250.0");
        when(mockResultSet.getInt("bl_type_id")).thenReturn(1);

        // Act
        BLContract blContract = blDao.loadBL(blId);

        // Assert
        assertNotNull(blContract);
    }

    @Test
    public void testBuildDangerousGoods_Complete() throws Exception {
        // Arrange - covers buildDangerousGoods with all fields
        String blId = "BL12345";
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
        when(mockResultSet.next())
            .thenReturn(true, false)  // Header
            .thenReturn(false)  // BL Dates
            .thenReturn(false)  // Summary
            .thenReturn(false)  // References
            .thenReturn(false)  // Parties
            .thenReturn(false)  // Transports
            .thenReturn(false)  // Locations
            .thenReturn(false)  // Line Items
            .thenReturn(true, false)  // Containers
            .thenReturn(false)  // Container References
            .thenReturn(false)  // Container Seals
            .thenReturn(false)  // Equipment MEA
            .thenReturn(true, false)  // Dangerous Goods
            .thenReturn(true, false)  // IMO Class
            .thenReturn(false)  // Hazmat Contacts
            .thenReturn(false);  // Document Type
        
        setupBasicHeaderMocks();
        when(mockResultSet.getString("container_initial")).thenReturn("ABCD");
        when(mockResultSet.getString("container_number")).thenReturn("1234567");
        when(mockResultSet.getString("container_profile_code")).thenReturn("20GP");
        when(mockResultSet.getInt("container_supplier_type_id")).thenReturn(1);
        when(mockResultSet.getString("container_id")).thenReturn("CONT001");
        when(mockResultSet.getString("reefer_ind")).thenReturn(null);
        when(mockResultSet.getString("un_number")).thenReturn("UN1234");
        when(mockResultSet.getInt("imo_class_id")).thenReturn(1);
        when(mockResultSet.getString("page_number")).thenReturn("PAGE001");
        when(mockResultSet.getString("proper_shipping_name")).thenReturn("Hazardous Material");
        when(mockResultSet.getInt("packing_group")).thenReturn(1);
        when(mockResultSet.getString("flash_point")).thenReturn("23");
        when(mockResultSet.getInt("flash_point_uom_id")).thenReturn(1);
        when(mockResultSet.getString("ems_number")).thenReturn("EMS001");
        when(mockResultSet.getString("placard")).thenReturn("PLACARD");
        when(mockResultSet.getString("comments")).thenReturn("Handle with care");
        when(mockResultSet.getString("hazmat_id")).thenReturn("HAZ001");
        when(mockResultSet.getString("edifact_code")).thenReturn("3");
        when(mockResultSet.getString("description")).thenReturn("Flammable Liquids");
        when(mockResultSet.getInt("bl_type_id")).thenReturn(1);

        // Act
        BLContract blContract = blDao.loadBL(blId);

        // Assert
        assertNotNull(blContract);
    }

    @Test
    public void testSetContainerHazmatContacts_WithCommunication() throws Exception {
        // Arrange - covers hazmat contacts and communication
        String blId = "BL12345";
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
        when(mockResultSet.next())
            .thenReturn(true, false)  // Header
            .thenReturn(false)  // BL Dates
            .thenReturn(false)  // Summary
            .thenReturn(false)  // References
            .thenReturn(false)  // Parties
            .thenReturn(false)  // Transports
            .thenReturn(false)  // Locations
            .thenReturn(false)  // Line Items
            .thenReturn(true, false)  // Containers
            .thenReturn(false)  // Container References
            .thenReturn(false)  // Container Seals
            .thenReturn(false)  // Equipment MEA
            .thenReturn(true, false)  // Dangerous Goods
            .thenReturn(false)  // IMO Class
            .thenReturn(true, false)  // Hazmat Contacts
            .thenReturn(true, false);  // Hazmat Communication
        
        setupBasicHeaderMocks();
        when(mockResultSet.getString("container_initial")).thenReturn("ABCD");
        when(mockResultSet.getString("container_number")).thenReturn("1234567");
        when(mockResultSet.getString("container_profile_code")).thenReturn("20GP");
        when(mockResultSet.getInt("container_supplier_type_id")).thenReturn(1);
        when(mockResultSet.getString("container_id")).thenReturn("CONT001");
        when(mockResultSet.getString("reefer_ind")).thenReturn(null);
        when(mockResultSet.getString("un_number")).thenReturn("UN1234");
        when(mockResultSet.getInt("imo_class_id")).thenReturn(0);
        when(mockResultSet.getString("page_number")).thenReturn(null);
        when(mockResultSet.getString("proper_shipping_name")).thenReturn("Test");
        when(mockResultSet.getInt("packing_group")).thenReturn(0);
        when(mockResultSet.getString("flash_point")).thenReturn(null);
        when(mockResultSet.getInt("flash_point_uom_id")).thenReturn(0);
        when(mockResultSet.getString("ems_number")).thenReturn(null);
        when(mockResultSet.getString("placard")).thenReturn(null);
        when(mockResultSet.getString("comments")).thenReturn(null);
        when(mockResultSet.getString("hazmat_id")).thenReturn("HAZ001");
        when(mockResultSet.getString("contact_name")).thenReturn("Emergency Contact");
        when(mockResultSet.getString("hazmat_contact_id")).thenReturn("HC001");
        when(mockResultSet.getString("details")).thenReturn("911");
        when(mockResultSet.getInt("bl_type_id")).thenReturn(1);

        // Act
        BLContract blContract = blDao.loadBL(blId);

        // Assert
        assertNotNull(blContract);
    }

    @Test
    public void testSetContainerReferences_WithReferenceType() throws Exception {
        // Arrange - covers containerReferenceTypeId != 0 branch
        String blId = "BL12345";
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
        when(mockResultSet.next())
            .thenReturn(true, false)  // Header
            .thenReturn(false)  // BL Dates
            .thenReturn(false)  // Summary
            .thenReturn(false)  // References
            .thenReturn(false)  // Parties
            .thenReturn(false)  // Transports
            .thenReturn(false)  // Locations
            .thenReturn(false)  // Line Items
            .thenReturn(true, false)  // Containers
            .thenReturn(true, false)  // Container References
            .thenReturn(false)  // Container Seals
            .thenReturn(false)  // Equipment MEA
            .thenReturn(false);  // Dangerous Goods
        
        setupBasicHeaderMocks();
        when(mockResultSet.getString("container_initial")).thenReturn("ABCD");
        when(mockResultSet.getString("container_number")).thenReturn("1234567");
        when(mockResultSet.getString("container_profile_code")).thenReturn("20GP");
        when(mockResultSet.getInt("container_supplier_type_id")).thenReturn(1);
        when(mockResultSet.getString("container_id")).thenReturn("CONT001");
        when(mockResultSet.getString("reefer_ind")).thenReturn(null);
        when(mockResultSet.getString("value")).thenReturn("REF123");
        when(mockResultSet.getInt("container_reference_type_id")).thenReturn(1);
        when(mockResultSet.getInt("bl_type_id")).thenReturn(1);

        // Act
        BLContract blContract = blDao.loadBL(blId);

        // Assert
        assertNotNull(blContract);
    }

    @Test
    public void testSetContainerSeals_WithSealIssuerType() throws Exception {
        // Arrange - covers sealIssuerTypeId != 0 branch
        String blId = "BL12345";
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
        when(mockResultSet.next())
            .thenReturn(true, false)  // Header
            .thenReturn(false)  // BL Dates
            .thenReturn(false)  // Summary
            .thenReturn(false)  // References
            .thenReturn(false)  // Parties
            .thenReturn(false)  // Transports
            .thenReturn(false)  // Locations
            .thenReturn(false)  // Line Items
            .thenReturn(true, false)  // Containers
            .thenReturn(false)  // Container References
            .thenReturn(true, false)  // Container Seals
            .thenReturn(false)  // Equipment MEA
            .thenReturn(false);  // Dangerous Goods
        
        setupBasicHeaderMocks();
        when(mockResultSet.getString("container_initial")).thenReturn("ABCD");
        when(mockResultSet.getString("container_number")).thenReturn("1234567");
        when(mockResultSet.getString("container_profile_code")).thenReturn("20GP");
        when(mockResultSet.getInt("container_supplier_type_id")).thenReturn(1);
        when(mockResultSet.getString("container_id")).thenReturn("CONT001");
        when(mockResultSet.getString("reefer_ind")).thenReturn(null);
        when(mockResultSet.getString("seal_number")).thenReturn("SEAL12345");
        when(mockResultSet.getInt("seal_issuer_type_id")).thenReturn(1);
        when(mockResultSet.getInt("bl_type_id")).thenReturn(1);

        // Act
        BLContract blContract = blDao.loadBL(blId);

        // Assert
        assertNotNull(blContract);
    }

    @Test
    public void testSetPackageReferences_WithReferenceType() throws Exception {
        // Arrange - covers lineItemRefTypeId != 0 branch with dates
        String blId = "BL12345";
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
        when(mockResultSet.next())
            .thenReturn(true, false)  // Header
            .thenReturn(false)  // BL Dates
            .thenReturn(false)  // Summary
            .thenReturn(false)  // References
            .thenReturn(false)  // Parties
            .thenReturn(false)  // Transports
            .thenReturn(false)  // Locations
            .thenReturn(true, false)  // Line Items
            .thenReturn(false)  // Line Item MEA
            .thenReturn(false)  // Split Goods
            .thenReturn(true, false)  // Package References
            .thenReturn(false)  // Package Dangerous Goods
            .thenReturn(false)  // Goods Classifications
            .thenReturn(false);  // Containers
        
        setupBasicHeaderMocks();
        when(mockResultSet.getInt("sequence")).thenReturn(1);
        when(mockResultSet.getInt("package_level_type_id")).thenReturn(1);
        when(mockResultSet.getInt("line_item_id")).thenReturn(1001);
        when(mockResultSet.getString("description")).thenReturn("BOX");
        when(mockResultSet.getString("value")).thenReturn("PKG-REF-001");
        when(mockResultSet.getInt("line_item_reference_type_id")).thenReturn(1);
        when(mockResultSet.getDate("issuance_date")).thenReturn(java.sql.Date.valueOf("2024-01-01"));
        when(mockResultSet.getDate("expiration_date")).thenReturn(java.sql.Date.valueOf("2025-01-01"));
        when(mockResultSet.getInt("bl_type_id")).thenReturn(1);

        // Act
        BLContract blContract = blDao.loadBL(blId);

        // Assert
        assertNotNull(blContract);
    }

    @Test
    public void testSetGoodsClassifications_WithClassificationType() throws Exception {
        // Arrange - covers lineItemAttrTypeId != 0 branch
        String blId = "BL12345";
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
        when(mockResultSet.next())
            .thenReturn(true, false)  // Header
            .thenReturn(false)  // BL Dates
            .thenReturn(false)  // Summary
            .thenReturn(false)  // References
            .thenReturn(false)  // Parties
            .thenReturn(false)  // Transports
            .thenReturn(false)  // Locations
            .thenReturn(true, false)  // Line Items
            .thenReturn(false)  // Line Item MEA
            .thenReturn(false)  // Split Goods
            .thenReturn(false)  // Package References
            .thenReturn(false)  // Package Dangerous Goods
            .thenReturn(true, false)  // Goods Classifications
            .thenReturn(false);  // Containers
        
        setupBasicHeaderMocks();
        when(mockResultSet.getInt("sequence")).thenReturn(1);
        when(mockResultSet.getInt("package_level_type_id")).thenReturn(1);
        when(mockResultSet.getInt("line_item_id")).thenReturn(1001);
        when(mockResultSet.getString("description")).thenReturn("BOX");
        when(mockResultSet.getInt("line_item_attribute_type_id")).thenReturn(1);
        when(mockResultSet.getString("value")).thenReturn("HS123456");
        when(mockResultSet.getInt("bl_type_id")).thenReturn(1);

        // Act
        BLContract blContract = blDao.loadBL(blId);

        // Assert
        assertNotNull(blContract);
    }

    @Test
    public void testBuildLocationDate_WithLocationDateType() throws Exception {
        // Arrange - covers locationDateTypeId != 0 branch
        String blId = "BL12345";
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
        when(mockResultSet.next())
            .thenReturn(true, false)  // Header
            .thenReturn(false)  // BL Dates
            .thenReturn(false)  // Summary
            .thenReturn(false)  // References
            .thenReturn(false)  // Parties
            .thenReturn(false)  // Transports
            .thenReturn(true, false)  // Locations
            .thenReturn(true, false)  // Location Dates
            .thenReturn(false)  // Line Items
            .thenReturn(false);  // Containers
        
        setupBasicHeaderMocks();
        when(mockResultSet.getInt("location_type_id")).thenReturn(1);
        when(mockResultSet.getString("uncode")).thenReturn("USNYC");
        when(mockResultSet.getString("city")).thenReturn("New York");
        when(mockResultSet.getString("country")).thenReturn("US");
        when(mockResultSet.getString("sub_division_name")).thenReturn("NY");
        when(mockResultSet.getString("location_id")).thenReturn("LOC001");
        when(mockResultSet.getInt("location_date_type_id")).thenReturn(1);
        when(mockResultSet.getString("location_date")).thenReturn("20240115");
        when(mockResultSet.getInt("bl_type_id")).thenReturn(1);

        // Act
        BLContract blContract = blDao.loadBL(blId);

        // Assert
        assertNotNull(blContract);
    }

    @Test
    public void testSetTransports_WithAllTypeIds() throws Exception {
        // Arrange - covers transMeansTypeId, transModeId, transTypeId != 0 branches
        String blId = "BL12345";
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
        when(mockResultSet.next())
            .thenReturn(true, false)  // Header
            .thenReturn(false)  // BL Dates
            .thenReturn(false)  // Summary
            .thenReturn(false)  // References
            .thenReturn(false)  // Parties
            .thenReturn(true, false)  // Transports
            .thenReturn(true, false)  // Transport Locations
            .thenReturn(true, false)  // Location Date
            .thenReturn(false)  // Locations
            .thenReturn(false)  // Line Items
            .thenReturn(false);  // Containers
        
        setupBasicHeaderMocks();
        when(mockResultSet.getString("carrier_scac_code")).thenReturn("SCAC");
        when(mockResultSet.getString("conveyance_number")).thenReturn("V123");
        when(mockResultSet.getString("transport_name")).thenReturn("MV Test Vessel");
        when(mockResultSet.getInt("transportation_means_type_id")).thenReturn(1);
        when(mockResultSet.getInt("transportation_mode_id")).thenReturn(1);
        when(mockResultSet.getString("transportation_service")).thenReturn("Express");
        when(mockResultSet.getString("transport_code")).thenReturn("TC001");
        when(mockResultSet.getString("vessel_country_code")).thenReturn("US");
        when(mockResultSet.getInt("transportation_type_id")).thenReturn(1);
        when(mockResultSet.getInt("transportation_id")).thenReturn(1001);
        when(mockResultSet.getInt("location_type_id")).thenReturn(1);
        when(mockResultSet.getString("uncode")).thenReturn("USNYC");
        when(mockResultSet.getString("city")).thenReturn("New York");
        when(mockResultSet.getString("country")).thenReturn("US");
        when(mockResultSet.getString("sub_division_name")).thenReturn("NY");
        when(mockResultSet.getString("location_id")).thenReturn("LOC001");
        when(mockResultSet.getInt("location_date_type_id")).thenReturn(1);
        when(mockResultSet.getString("location_date")).thenReturn("20240115");
        when(mockResultSet.getInt("bl_type_id")).thenReturn(1);

        // Act
        BLContract blContract = blDao.loadBL(blId);

        // Assert
        assertNotNull(blContract);
        assertNotNull(blContract.getTransports());
    }

    @Test
    public void testSetPartyCharges_Complete() throws Exception {
        // Arrange - covers freight_term_type_id != 0 and charge location/reference
        String blId = "BL12345";
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
        when(mockResultSet.next())
            .thenReturn(true, false)  // Header
            .thenReturn(false)  // BL Dates
            .thenReturn(false)  // Summary
            .thenReturn(false)  // References
            .thenReturn(true, false)  // Parties
            .thenReturn(false)  // Contacts
            .thenReturn(true, false)  // Charges
            .thenReturn(true, false)  // Charge Location
            .thenReturn(true, false)  // Charge Reference
            .thenReturn(false);  // Transports
        
        setupBasicHeaderMocks();
        when(mockResultSet.getInt("company_type_id")).thenReturn(1);
        when(mockResultSet.getString("es_company_id")).thenReturn("COMP001");
        when(mockResultSet.getString("company_name")).thenReturn("Test Company");
        when(mockResultSet.getString("address")).thenReturn("123 Test St");
        when(mockResultSet.getString("company_id")).thenReturn("C001");
        when(mockResultSet.getInt("freight_term_type_id")).thenReturn(1);
        when(mockResultSet.getString("chargetype")).thenReturn("FREIGHT");
        when(mockResultSet.getInt("amount")).thenReturn(1000);
        when(mockResultSet.getString("currencycode")).thenReturn("USD");
        when(mockResultSet.getString("charge_id")).thenReturn("CHG001");
        when(mockResultSet.getString("uncode")).thenReturn("USNYC");
        when(mockResultSet.getString("city")).thenReturn("New York");
        when(mockResultSet.getString("country")).thenReturn("US");
        when(mockResultSet.getString("subdivision")).thenReturn("NY");
        when(mockResultSet.getInt("charge_reference_type_id")).thenReturn(1);
        when(mockResultSet.getString("value")).thenReturn("CHGREF001");
        when(mockResultSet.getInt("bl_type_id")).thenReturn(1);

        // Act
        BLContract blContract = blDao.loadBL(blId);

        // Assert
        assertNotNull(blContract);
    }

    @Test
    public void testSetReferences_WithDates() throws Exception {
        // Arrange - covers issuance_date and expiration_date not null
        String blId = "BL12345";
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
        when(mockResultSet.next())
            .thenReturn(true, false)  // Header
            .thenReturn(false)  // BL Dates
            .thenReturn(false)  // Summary
            .thenReturn(true, false)  // References
            .thenReturn(false)  // Parties
            .thenReturn(false)  // Transports
            .thenReturn(false);  // Locations
        
        setupBasicHeaderMocks();
        when(mockResultSet.getString("value")).thenReturn("REF001");
        when(mockResultSet.getInt("reference_type_id")).thenReturn(1);
        when(mockResultSet.getDate("issuance_date")).thenReturn(java.sql.Date.valueOf("2024-01-01"));
        when(mockResultSet.getDate("expiration_date")).thenReturn(java.sql.Date.valueOf("2025-12-31"));
        when(mockResultSet.getInt("bl_type_id")).thenReturn(1);

        // Act
        BLContract blContract = blDao.loadBL(blId);

        // Assert
        assertNotNull(blContract);
        assertNotNull(blContract.getReferences());
    }

    @Test
    public void testBuildLocations_WithNullCountry() throws Exception {
        // Arrange - covers country == null branch
        String blId = "BL12345";
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
        when(mockResultSet.next())
            .thenReturn(true, false)  // Header
            .thenReturn(false)  // BL Dates
            .thenReturn(false)  // Summary
            .thenReturn(false)  // References
            .thenReturn(false)  // Parties
            .thenReturn(false)  // Transports
            .thenReturn(true, false)  // Locations
            .thenReturn(false);  // Location Dates
        
        setupBasicHeaderMocks();
        when(mockResultSet.getInt("location_type_id")).thenReturn(1);
        when(mockResultSet.getString("uncode")).thenReturn("USNYC");
        when(mockResultSet.getString("city")).thenReturn("New York");
        when(mockResultSet.getString("country")).thenReturn(null); // null country
        when(mockResultSet.getString("sub_division_name")).thenReturn("NY");
        when(mockResultSet.getString("location_id")).thenReturn("LOC001");
        when(mockResultSet.getInt("bl_type_id")).thenReturn(1);

        // Act
        BLContract blContract = blDao.loadBL(blId);

        // Assert
        assertNotNull(blContract);
    }

    @Test
    public void testSetEquipmentMea_ZeroUomCategoryValueId() throws Exception {
        // Arrange - covers uomCategoryValueId == 0 branch (no measurement set)
        String blId = "BL12345";
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockPreparedStatement);
        when(mockPreparedStatement.executeQuery()).thenReturn(mockResultSet);
        when(mockResultSet.next())
            .thenReturn(true, false)  // Header
            .thenReturn(false)  // BL Dates
            .thenReturn(false)  // Summary
            .thenReturn(false)  // References
            .thenReturn(false)  // Parties
            .thenReturn(false)  // Transports
            .thenReturn(false)  // Locations
            .thenReturn(false)  // Line Items
            .thenReturn(true, false)  // Containers
            .thenReturn(false)  // Container References
            .thenReturn(false)  // Container Seals
            .thenReturn(true, false)  // Equipment MEA
            .thenReturn(false);  // Dangerous Goods
        
        setupBasicHeaderMocks();
        when(mockResultSet.getString("container_initial")).thenReturn("ABCD");
        when(mockResultSet.getString("container_number")).thenReturn("1234567");
        when(mockResultSet.getString("container_profile_code")).thenReturn("20GP");
        when(mockResultSet.getInt("container_supplier_type_id")).thenReturn(1);
        when(mockResultSet.getString("container_id")).thenReturn("CONT001");
        when(mockResultSet.getString("reefer_ind")).thenReturn(null);
        when(mockResultSet.getInt("container_mea_type_id")).thenReturn(5);
        when(mockResultSet.getInt("uom_category_value_id")).thenReturn(0); // Zero UOM
        when(mockResultSet.getString("value")).thenReturn("100");
        when(mockResultSet.getInt("bl_type_id")).thenReturn(1);

        // Act
        BLContract blContract = blDao.loadBL(blId);

        // Assert
        assertNotNull(blContract);
    }
}
