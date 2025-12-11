package com.inttra.mercury.bkfeed.dao;

import com.inttra.mercury.bkfeed.util.NChargeType;
import com.inttra.mercury.bkfeed.util.NLocationType;
import com.inttra.mercury.bkfeed.vo.*;
import com.inttra.mercury.common.ilog.NDataFeedSubType;
import org.jdbi.v3.core.Handle;
import org.jdbi.v3.core.Jdbi;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.sql.*;
import java.util.HashMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingFeedDaoTest {

    @Mock
    private Jdbi jdbi;

    @Mock
    private Handle handle;

    @Mock
    private Connection connection;

    @Mock
    private CallableStatement callableStatement;

    @Mock
    private ResultSet rsBKDetails;

    @Mock
    private ResultSet rsBKContact;

    @Mock
    private ResultSet rsBKLocation;

    @Mock
    private ResultSet rsBKLineItem;

    @Mock
    private ResultSet rsAccessParties;

    private BookingFeedDao bookingFeedDao;

    @BeforeEach
    void setUp() {
        bookingFeedDao = new BookingFeedDao(jdbi);
    }

    @Test
    void testGetBookingDetailsForPartnerPayLoad_WithCompleteData_ShouldReturnPopulatedBookingVO() throws Exception {
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        bookingVO.setVersionId(BigDecimal.valueOf(12345));

        setupBasicMocks();
        setupBKDetailsResultSet();
        setupBKContactResultSet();
        setupBKLocationResultSet();
        setupBKLineItemResultSet();
        setupAccessPartiesResultSet();

        CBookingVO result = bookingFeedDao.getBookingDetailsForPartnerPayLoad(bookingVO);

        assertNotNull(result);
        assertEquals(1, result.getVersionSeq());
        assertEquals("INTTRA123", result.getInttraReference());
        assertEquals(BigDecimal.valueOf(100), result.getParentBookingId());
        assertEquals(BigDecimal.valueOf(200), result.getBookingId());
        assertNotNull(result.getCreationDate());
        assertNotNull(result.getMessageDate());
        assertNotNull(result.getTransactionContact());
        assertNotNull(result.getHeaderLocationLiteralMap());
        assertNotNull(result.getChargeLocationLiteralMap());
        assertNotNull(result.getTransportLocationMap());
        assertNotNull(result.getReeferDetailsMap());
        assertNotNull(result.getPartiesWithAccess());

        verify(callableStatement).setBigDecimal(1, BigDecimal.valueOf(12345));
        verify(callableStatement).registerOutParameter(2, oracle.jdbc.OracleTypes.CURSOR);
        verify(callableStatement).registerOutParameter(3, oracle.jdbc.OracleTypes.CURSOR);
        verify(callableStatement).registerOutParameter(4, oracle.jdbc.OracleTypes.CURSOR);
        verify(callableStatement).registerOutParameter(5, oracle.jdbc.OracleTypes.CURSOR);
        verify(callableStatement).registerOutParameter(6, oracle.jdbc.OracleTypes.CURSOR);
        verify(callableStatement).execute();
    }

    @Test
    void testGetBookingDetailsForPartnerPayLoad_WithNullBookingVO_ShouldThrowRuntimeException() {
        when(jdbi.open()).thenReturn(handle);
        when(handle.getConnection()).thenReturn(connection);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> bookingFeedDao.getBookingDetailsForPartnerPayLoad(null)
        );

        assertEquals("Version Id is not set for the Object", exception.getMessage());
    }

    @Test
    void testGetBookingDetailsForPartnerPayLoad_WithNullVersionId_ShouldThrowRuntimeException() {
        when(jdbi.open()).thenReturn(handle);
        when(handle.getConnection()).thenReturn(connection);

        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        bookingVO.setVersionId(null);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> bookingFeedDao.getBookingDetailsForPartnerPayLoad(bookingVO)
        );

        assertEquals("Version Id is not set for the Object", exception.getMessage());
    }

    @Test
    void testGetBookingDetailsForPartnerPayLoad_WithNullBKDetails_ShouldSkipBKDetailsProcessing() throws Exception {
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        bookingVO.setVersionId(BigDecimal.valueOf(12345));

        when(jdbi.open()).thenReturn(handle);
        when(handle.getConnection()).thenReturn(connection);
        when(connection.prepareCall(anyString())).thenReturn(callableStatement);
        when(callableStatement.getObject(2)).thenReturn(null);
        when(callableStatement.getObject(3)).thenReturn(null);
        when(callableStatement.getObject(4)).thenReturn(null);
        when(callableStatement.getObject(5)).thenReturn(null);
        when(callableStatement.getObject(6)).thenReturn(null);

        CBookingVO result = bookingFeedDao.getBookingDetailsForPartnerPayLoad(bookingVO);

        assertNotNull(result);
        assertNull(result.getInttraReference());
        assertNull(result.getTransactionContact());
    }

    @Test
    void testGetBookingDetailsForPartnerPayLoad_WithMultiplePhoneNumbers_ShouldAddAllToContact() throws Exception {
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        bookingVO.setVersionId(BigDecimal.valueOf(12345));

        setupBasicMocks();
        
        when(callableStatement.getObject(2)).thenReturn(null);
        when(callableStatement.getObject(3)).thenReturn(rsBKContact);
        when(callableStatement.getObject(4)).thenReturn(null);
        when(callableStatement.getObject(5)).thenReturn(null);
        when(callableStatement.getObject(6)).thenReturn(null);

        when(rsBKContact.next()).thenReturn(true, true, false);
        when(rsBKContact.getString("contact_name")).thenReturn("John Doe");
        when(rsBKContact.getInt("communication_type_id")).thenReturn(1, 1);
        when(rsBKContact.getString("communication_number")).thenReturn("555-1234", "555-5678");

        CBookingVO result = bookingFeedDao.getBookingDetailsForPartnerPayLoad(bookingVO);

        assertNotNull(result);
        assertNotNull(result.getTransactionContact());
        assertEquals("John Doe", result.getTransactionContact().getContactName());
        assertEquals(2, result.getTransactionContact().getPhone().size());
        assertTrue(result.getTransactionContact().getPhone().contains("555-1234"));
        assertTrue(result.getTransactionContact().getPhone().contains("555-5678"));
    }

    @Test
    void testGetBookingDetailsForPartnerPayLoad_WithMultipleFaxNumbers_ShouldAddAllToContact() throws Exception {
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        bookingVO.setVersionId(BigDecimal.valueOf(12345));

        setupBasicMocks();
        
        when(callableStatement.getObject(2)).thenReturn(null);
        when(callableStatement.getObject(3)).thenReturn(rsBKContact);
        when(callableStatement.getObject(4)).thenReturn(null);
        when(callableStatement.getObject(5)).thenReturn(null);
        when(callableStatement.getObject(6)).thenReturn(null);

        when(rsBKContact.next()).thenReturn(true, true, false);
        when(rsBKContact.getString("contact_name")).thenReturn("John Doe");
        when(rsBKContact.getInt("communication_type_id")).thenReturn(2, 2);
        when(rsBKContact.getString("communication_number")).thenReturn("555-FAX1", "555-FAX2");

        CBookingVO result = bookingFeedDao.getBookingDetailsForPartnerPayLoad(bookingVO);

        assertNotNull(result);
        assertNotNull(result.getTransactionContact());
        assertEquals(2, result.getTransactionContact().getFax().size());
        assertTrue(result.getTransactionContact().getFax().contains("555-FAX1"));
        assertTrue(result.getTransactionContact().getFax().contains("555-FAX2"));
    }

    @Test
    void testGetBookingDetailsForPartnerPayLoad_WithMultipleEmailAddresses_ShouldAddAllToContact() throws Exception {
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        bookingVO.setVersionId(BigDecimal.valueOf(12345));

        setupBasicMocks();
        
        when(callableStatement.getObject(2)).thenReturn(null);
        when(callableStatement.getObject(3)).thenReturn(rsBKContact);
        when(callableStatement.getObject(4)).thenReturn(null);
        when(callableStatement.getObject(5)).thenReturn(null);
        when(callableStatement.getObject(6)).thenReturn(null);

        when(rsBKContact.next()).thenReturn(true, true, false);
        when(rsBKContact.getString("contact_name")).thenReturn("John Doe");
        when(rsBKContact.getInt("communication_type_id")).thenReturn(3, 3);
        when(rsBKContact.getString("communication_number")).thenReturn("john@example.com", "doe@example.com");

        CBookingVO result = bookingFeedDao.getBookingDetailsForPartnerPayLoad(bookingVO);

        assertNotNull(result);
        assertNotNull(result.getTransactionContact());
        assertEquals(2, result.getTransactionContact().getEmail().size());
        assertTrue(result.getTransactionContact().getEmail().contains("john@example.com"));
        assertTrue(result.getTransactionContact().getEmail().contains("doe@example.com"));
    }

    @Test
    void testGetBookingDetailsForPartnerPayLoad_WithMixedCommunicationTypes_ShouldCategorizeCorrectly() throws Exception {
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        bookingVO.setVersionId(BigDecimal.valueOf(12345));

        setupBasicMocks();
        
        when(callableStatement.getObject(2)).thenReturn(null);
        when(callableStatement.getObject(3)).thenReturn(rsBKContact);
        when(callableStatement.getObject(4)).thenReturn(null);
        when(callableStatement.getObject(5)).thenReturn(null);
        when(callableStatement.getObject(6)).thenReturn(null);

        when(rsBKContact.next()).thenReturn(true, true, true, false);
        when(rsBKContact.getString("contact_name")).thenReturn("John Doe");
        when(rsBKContact.getInt("communication_type_id")).thenReturn(1, 2, 3);
        when(rsBKContact.getString("communication_number")).thenReturn("555-1234", "555-FAX1", "john@example.com");

        CBookingVO result = bookingFeedDao.getBookingDetailsForPartnerPayLoad(bookingVO);

        assertNotNull(result);
        CContactVO contact = result.getTransactionContact();
        assertNotNull(contact);
        assertEquals("John Doe", contact.getContactName());
        assertEquals(1, contact.getPhone().size());
        assertEquals("555-1234", contact.getPhone().get(0));
        assertEquals(1, contact.getFax().size());
        assertEquals("555-FAX1", contact.getFax().get(0));
        assertEquals(1, contact.getEmail().size());
        assertEquals("john@example.com", contact.getEmail().get(0));
    }

    @Test
    void testGetBookingDetailsForPartnerPayLoad_WithBKTransportLocations_ShouldPopulateTransportLocationMap() throws Exception {
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        bookingVO.setVersionId(BigDecimal.valueOf(12345));

        setupBasicMocks();
        
        when(callableStatement.getObject(2)).thenReturn(null);
        when(callableStatement.getObject(3)).thenReturn(null);
        when(callableStatement.getObject(4)).thenReturn(rsBKLocation);
        when(callableStatement.getObject(5)).thenReturn(null);
        when(callableStatement.getObject(6)).thenReturn(null);

        when(rsBKLocation.next()).thenReturn(true, false);
        when(rsBKLocation.getString("table_name")).thenReturn("BK_TRANSPORT");
        when(rsBKLocation.getInt("location_identifier")).thenReturn(1);
        when(rsBKLocation.getString("location1")).thenReturn("Shanghai");
        when(rsBKLocation.getString("location2")).thenReturn("Los Angeles");

        CBookingVO result = bookingFeedDao.getBookingDetailsForPartnerPayLoad(bookingVO);

        assertNotNull(result);
        HashMap<Integer, CTransportLocationVO> transportLocationMap = result.getTransportLocationMap();
        assertNotNull(transportLocationMap);
        assertEquals(1, transportLocationMap.size());
        
        CTransportLocationVO location = transportLocationMap.get(1);
        assertNotNull(location);
        assertEquals(1, location.getStageSeq());
        assertEquals("Shanghai", location.getStartLocationLiteral());
        assertEquals("Los Angeles", location.getEndLocationLiteral());
    }

    @Test
    void testGetBookingDetailsForPartnerPayLoad_WithBKLocationTable_ShouldPopulateHeaderLocationLiteralMap() throws Exception {
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        bookingVO.setVersionId(BigDecimal.valueOf(12345));

        setupBasicMocks();
        
        when(callableStatement.getObject(2)).thenReturn(null);
        when(callableStatement.getObject(3)).thenReturn(null);
        when(callableStatement.getObject(4)).thenReturn(rsBKLocation);
        when(callableStatement.getObject(5)).thenReturn(null);
        when(callableStatement.getObject(6)).thenReturn(null);

        when(rsBKLocation.next()).thenReturn(true, false);
        when(rsBKLocation.getString("table_name")).thenReturn("BK_LOCATION");
        when(rsBKLocation.getInt("location_identifier")).thenReturn(1);
        when(rsBKLocation.getString("location1")).thenReturn("New York");

        CBookingVO result = bookingFeedDao.getBookingDetailsForPartnerPayLoad(bookingVO);

        assertNotNull(result);
        HashMap<NLocationType, String> headerLocationLiteralMap = result.getHeaderLocationLiteralMap();
        assertNotNull(headerLocationLiteralMap);
        assertTrue(headerLocationLiteralMap.size() > 0);
    }

    @Test
    void testGetBookingDetailsForPartnerPayLoad_WithBKPartyChargeTable_ShouldPopulateChargeLocationLiteralMap() throws Exception {
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        bookingVO.setVersionId(BigDecimal.valueOf(12345));

        setupBasicMocks();
        
        when(callableStatement.getObject(2)).thenReturn(null);
        when(callableStatement.getObject(3)).thenReturn(null);
        when(callableStatement.getObject(4)).thenReturn(rsBKLocation);
        when(callableStatement.getObject(5)).thenReturn(null);
        when(callableStatement.getObject(6)).thenReturn(null);

        when(rsBKLocation.next()).thenReturn(true, false);
        when(rsBKLocation.getString("table_name")).thenReturn("BK_PARTY_CHARGE");
        when(rsBKLocation.getInt("location_identifier")).thenReturn(1);
        when(rsBKLocation.getString("location1")).thenReturn("Rotterdam");

        CBookingVO result = bookingFeedDao.getBookingDetailsForPartnerPayLoad(bookingVO);

        assertNotNull(result);
        HashMap<NChargeType, String> chargeLocationLiteralMap = result.getChargeLocationLiteralMap();
        assertNotNull(chargeLocationLiteralMap);
        assertTrue(chargeLocationLiteralMap.size() > 0);
    }

    @Test
    void testGetBookingDetailsForPartnerPayLoad_WithReeferDetails_ShouldPopulateReeferDetailsMap() throws Exception {
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        bookingVO.setVersionId(BigDecimal.valueOf(12345));

        setupBasicMocks();
        
        when(callableStatement.getObject(2)).thenReturn(null);
        when(callableStatement.getObject(3)).thenReturn(null);
        when(callableStatement.getObject(4)).thenReturn(null);
        when(callableStatement.getObject(5)).thenReturn(rsBKLineItem);
        when(callableStatement.getObject(6)).thenReturn(null);

        when(rsBKLineItem.next()).thenReturn(true, false);
        when(rsBKLineItem.getInt("line_item_number")).thenReturn(1);
        when(rsBKLineItem.getString("temperatureuom")).thenReturn("CEL");
        when(rsBKLineItem.getString("temperature")).thenReturn("-18");
        when(rsBKLineItem.getString("ventsetting")).thenReturn("10");
        when(rsBKLineItem.getString("airflowuom")).thenReturn("CFM");
        when(rsBKLineItem.getString("airflow")).thenReturn("100");
        when(rsBKLineItem.getString("humudificationrequested")).thenReturn("true");
        when(rsBKLineItem.getString("percenthumidityuom")).thenReturn("PCT");
        when(rsBKLineItem.getString("percenthumidity")).thenReturn("85");
        when(rsBKLineItem.getString("gensetrequested")).thenReturn("false");
        when(rsBKLineItem.getString("controlledatmosphererequested")).thenReturn("true");
        when(rsBKLineItem.getString("oxygen_level")).thenReturn(null);
        when(rsBKLineItem.getString("nitrogen_level")).thenReturn(null);
        when(rsBKLineItem.getString("carbon_dioxide_level")).thenReturn(null);
        when(rsBKLineItem.getString("reefer_comments")).thenReturn("Keep frozen");

        CBookingVO result = bookingFeedDao.getBookingDetailsForPartnerPayLoad(bookingVO);

        assertNotNull(result);
        HashMap<Integer, CLineItemReeferVO> reeferDetailsMap = result.getReeferDetailsMap();
        assertNotNull(reeferDetailsMap);
        assertEquals(1, reeferDetailsMap.size());
        
        CLineItemReeferVO reeferVO = reeferDetailsMap.get(1);
        assertNotNull(reeferVO);
        assertEquals(1, reeferVO.getLineItemNumber());
        assertEquals("CEL", reeferVO.getTemperatureUOM());
        assertEquals("-18", reeferVO.getTemperature());
        assertEquals("10", reeferVO.getVentSetting());
        assertEquals("Keep frozen", reeferVO.getTemperatureInstruction());
    }

    @Test
    void testGetBookingDetailsForPartnerPayLoad_WithOxygenLevel_ShouldAddOxygenToAtmosphereSettings() throws Exception {
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        bookingVO.setVersionId(BigDecimal.valueOf(12345));

        setupBasicMocks();
        
        when(callableStatement.getObject(2)).thenReturn(null);
        when(callableStatement.getObject(3)).thenReturn(null);
        when(callableStatement.getObject(4)).thenReturn(null);
        when(callableStatement.getObject(5)).thenReturn(rsBKLineItem);
        when(callableStatement.getObject(6)).thenReturn(null);

        when(rsBKLineItem.next()).thenReturn(true, false);
        when(rsBKLineItem.getInt("line_item_number")).thenReturn(1);
        when(rsBKLineItem.getString("temperatureuom")).thenReturn("CEL");
        when(rsBKLineItem.getString("temperature")).thenReturn("2");
        when(rsBKLineItem.getString("ventsetting")).thenReturn("OPEN");
        when(rsBKLineItem.getString("airflowuom")).thenReturn("CFM");
        when(rsBKLineItem.getString("airflow")).thenReturn("100");
        when(rsBKLineItem.getString("humudificationrequested")).thenReturn("N");
        when(rsBKLineItem.getString("percenthumidityuom")).thenReturn("PCT");
        when(rsBKLineItem.getString("percenthumidity")).thenReturn("50");
        when(rsBKLineItem.getString("gensetrequested")).thenReturn("N");
        when(rsBKLineItem.getString("controlledatmosphererequested")).thenReturn("Y");
        when(rsBKLineItem.getString("oxygen_level")).thenReturn("21");
        when(rsBKLineItem.getString("oxygenleveluom")).thenReturn("PCT");
        when(rsBKLineItem.getString("nitrogen_level")).thenReturn(null);
        when(rsBKLineItem.getString("carbon_dioxide_level")).thenReturn(null);

        CBookingVO result = bookingFeedDao.getBookingDetailsForPartnerPayLoad(bookingVO);

        assertNotNull(result);
        HashMap<Integer, CLineItemReeferVO> reeferDetailsMap = result.getReeferDetailsMap();
        CLineItemReeferVO reeferVO = reeferDetailsMap.get(1);
        
        assertNotNull(reeferVO.getAtmosphereSettings());
        assertEquals(1, reeferVO.getAtmosphereSettings().size());
        assertEquals("Oxygen", reeferVO.getAtmosphereSettings().get(0).getGas());
        assertEquals("21", reeferVO.getAtmosphereSettings().get(0).getLevel());
        assertEquals("PCT", reeferVO.getAtmosphereSettings().get(0).getUOM());
    }

    @Test
    void testGetBookingDetailsForPartnerPayLoad_WithNitrogenLevel_ShouldAddNitrogenToAtmosphereSettings() throws Exception {
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        bookingVO.setVersionId(BigDecimal.valueOf(12345));

        setupBasicMocks();
        
        when(callableStatement.getObject(2)).thenReturn(null);
        when(callableStatement.getObject(3)).thenReturn(null);
        when(callableStatement.getObject(4)).thenReturn(null);
        when(callableStatement.getObject(5)).thenReturn(rsBKLineItem);
        when(callableStatement.getObject(6)).thenReturn(null);

        when(rsBKLineItem.next()).thenReturn(true, false);
        when(rsBKLineItem.getInt("line_item_number")).thenReturn(1);
        when(rsBKLineItem.getString("temperatureuom")).thenReturn("CEL");
        when(rsBKLineItem.getString("temperature")).thenReturn("2");
        when(rsBKLineItem.getString("ventsetting")).thenReturn("OPEN");
        when(rsBKLineItem.getString("airflowuom")).thenReturn("CFM");
        when(rsBKLineItem.getString("airflow")).thenReturn("100");
        when(rsBKLineItem.getString("humudificationrequested")).thenReturn("N");
        when(rsBKLineItem.getString("percenthumidityuom")).thenReturn("PCT");
        when(rsBKLineItem.getString("percenthumidity")).thenReturn("50");
        when(rsBKLineItem.getString("gensetrequested")).thenReturn("N");
        when(rsBKLineItem.getString("controlledatmosphererequested")).thenReturn("Y");
        when(rsBKLineItem.getString("oxygen_level")).thenReturn(null);
        when(rsBKLineItem.getString("nitrogen_level")).thenReturn("78");
        when(rsBKLineItem.getString("nitrogenleveluom")).thenReturn("PCT");
        when(rsBKLineItem.getString("carbon_dioxide_level")).thenReturn(null);

        CBookingVO result = bookingFeedDao.getBookingDetailsForPartnerPayLoad(bookingVO);

        assertNotNull(result);
        HashMap<Integer, CLineItemReeferVO> reeferDetailsMap = result.getReeferDetailsMap();
        CLineItemReeferVO reeferVO = reeferDetailsMap.get(1);
        
        assertNotNull(reeferVO.getAtmosphereSettings());
        assertEquals(1, reeferVO.getAtmosphereSettings().size());
        assertEquals("Nitrogen", reeferVO.getAtmosphereSettings().get(0).getGas());
        assertEquals("78", reeferVO.getAtmosphereSettings().get(0).getLevel());
        assertEquals("PCT", reeferVO.getAtmosphereSettings().get(0).getUOM());
    }

    @Test
    void testGetBookingDetailsForPartnerPayLoad_WithCarbonDioxideLevel_ShouldAddCarbonDioxideToAtmosphereSettings() throws Exception {
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        bookingVO.setVersionId(BigDecimal.valueOf(12345));

        setupBasicMocks();
        
        when(callableStatement.getObject(2)).thenReturn(null);
        when(callableStatement.getObject(3)).thenReturn(null);
        when(callableStatement.getObject(4)).thenReturn(null);
        when(callableStatement.getObject(5)).thenReturn(rsBKLineItem);
        when(callableStatement.getObject(6)).thenReturn(null);

        when(rsBKLineItem.next()).thenReturn(true, false);
        when(rsBKLineItem.getInt("line_item_number")).thenReturn(1);
        when(rsBKLineItem.getString("temperatureuom")).thenReturn("CEL");
        when(rsBKLineItem.getString("temperature")).thenReturn("2");
        when(rsBKLineItem.getString("ventsetting")).thenReturn("OPEN");
        when(rsBKLineItem.getString("airflowuom")).thenReturn("CFM");
        when(rsBKLineItem.getString("airflow")).thenReturn("100");
        when(rsBKLineItem.getString("humudificationrequested")).thenReturn("N");
        when(rsBKLineItem.getString("percenthumidityuom")).thenReturn("PCT");
        when(rsBKLineItem.getString("percenthumidity")).thenReturn("50");
        when(rsBKLineItem.getString("gensetrequested")).thenReturn("N");
        when(rsBKLineItem.getString("controlledatmosphererequested")).thenReturn("Y");
        when(rsBKLineItem.getString("oxygen_level")).thenReturn(null);
        when(rsBKLineItem.getString("nitrogen_level")).thenReturn(null);
        when(rsBKLineItem.getString("carbon_dioxide_level")).thenReturn("0.04");
        when(rsBKLineItem.getString("carbondioxideleveluom")).thenReturn("PCT");

        CBookingVO result = bookingFeedDao.getBookingDetailsForPartnerPayLoad(bookingVO);

        assertNotNull(result);
        HashMap<Integer, CLineItemReeferVO> reeferDetailsMap = result.getReeferDetailsMap();
        CLineItemReeferVO reeferVO = reeferDetailsMap.get(1);
        
        assertNotNull(reeferVO.getAtmosphereSettings());
        assertEquals(1, reeferVO.getAtmosphereSettings().size());
        assertEquals("CarbonDioxide", reeferVO.getAtmosphereSettings().get(0).getGas());
        assertEquals("0.04", reeferVO.getAtmosphereSettings().get(0).getLevel());
        assertEquals("PCT", reeferVO.getAtmosphereSettings().get(0).getUOM());
    }

    @Test
    void testGetBookingDetailsForPartnerPayLoad_WithAllAtmosphereGases_ShouldAddAllThree() throws Exception {
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        bookingVO.setVersionId(BigDecimal.valueOf(12345));

        setupBasicMocks();
        
        when(callableStatement.getObject(2)).thenReturn(null);
        when(callableStatement.getObject(3)).thenReturn(null);
        when(callableStatement.getObject(4)).thenReturn(null);
        when(callableStatement.getObject(5)).thenReturn(rsBKLineItem);
        when(callableStatement.getObject(6)).thenReturn(null);

        when(rsBKLineItem.next()).thenReturn(true, false);
        when(rsBKLineItem.getInt("line_item_number")).thenReturn(1);
        when(rsBKLineItem.getString("temperatureuom")).thenReturn("CEL");
        when(rsBKLineItem.getString("temperature")).thenReturn("2");
        when(rsBKLineItem.getString("ventsetting")).thenReturn("OPEN");
        when(rsBKLineItem.getString("airflowuom")).thenReturn("CFM");
        when(rsBKLineItem.getString("airflow")).thenReturn("100");
        when(rsBKLineItem.getString("humudificationrequested")).thenReturn("N");
        when(rsBKLineItem.getString("percenthumidityuom")).thenReturn("PCT");
        when(rsBKLineItem.getString("percenthumidity")).thenReturn("50");
        when(rsBKLineItem.getString("gensetrequested")).thenReturn("N");
        when(rsBKLineItem.getString("controlledatmosphererequested")).thenReturn("Y");
        when(rsBKLineItem.getString("oxygen_level")).thenReturn("21");
        when(rsBKLineItem.getString("oxygenleveluom")).thenReturn("PCT");
        when(rsBKLineItem.getString("nitrogen_level")).thenReturn("78");
        when(rsBKLineItem.getString("nitrogenleveluom")).thenReturn("PCT");
        when(rsBKLineItem.getString("carbon_dioxide_level")).thenReturn("0.04");
        when(rsBKLineItem.getString("carbondioxideleveluom")).thenReturn("PCT");

        CBookingVO result = bookingFeedDao.getBookingDetailsForPartnerPayLoad(bookingVO);

        assertNotNull(result);
        HashMap<Integer, CLineItemReeferVO> reeferDetailsMap = result.getReeferDetailsMap();
        CLineItemReeferVO reeferVO = reeferDetailsMap.get(1);
        
        assertNotNull(reeferVO.getAtmosphereSettings());
        assertEquals(3, reeferVO.getAtmosphereSettings().size());
        
        List<CAtmosphereSettingsVO> atmosphereSettings = reeferVO.getAtmosphereSettings();
        assertTrue(atmosphereSettings.stream().anyMatch(s -> "Oxygen".equals(s.getGas())));
        assertTrue(atmosphereSettings.stream().anyMatch(s -> "Nitrogen".equals(s.getGas())));
        assertTrue(atmosphereSettings.stream().anyMatch(s -> "CarbonDioxide".equals(s.getGas())));
    }

    @Test
    void testGetBookingDetailsForPartnerPayLoad_WithAccessParties_ShouldPopulatePartiesWithAccess() throws Exception {
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        bookingVO.setVersionId(BigDecimal.valueOf(12345));

        setupBasicMocks();
        
        when(callableStatement.getObject(2)).thenReturn(null);
        when(callableStatement.getObject(3)).thenReturn(null);
        when(callableStatement.getObject(4)).thenReturn(null);
        when(callableStatement.getObject(5)).thenReturn(null);
        when(callableStatement.getObject(6)).thenReturn(rsAccessParties);

        when(rsAccessParties.next()).thenReturn(true, true, true, false);
        when(rsAccessParties.getInt("company_id")).thenReturn(101, 102, 103);

        CBookingVO result = bookingFeedDao.getBookingDetailsForPartnerPayLoad(bookingVO);

        assertNotNull(result);
        List<Integer> partiesWithAccess = result.getPartiesWithAccess();
        assertNotNull(partiesWithAccess);
        assertEquals(3, partiesWithAccess.size());
        assertTrue(partiesWithAccess.contains(101));
        assertTrue(partiesWithAccess.contains(102));
        assertTrue(partiesWithAccess.contains(103));
    }

    @Test
    void testGetBookingDetailsForPartnerPayLoad_WithException_ShouldThrowRuntimeException() throws Exception {
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        bookingVO.setVersionId(BigDecimal.valueOf(12345));

        when(jdbi.open()).thenReturn(handle);
        when(handle.getConnection()).thenReturn(connection);
        when(connection.prepareCall(anyString())).thenThrow(new SQLException("Database error"));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> bookingFeedDao.getBookingDetailsForPartnerPayLoad(bookingVO)
        );

        assertNotNull(exception);
    }

    @Test
    void testGetBookingDetailsForPartnerPayLoad_WithExceptionDuringClose_ShouldHandleGracefully() throws Exception {
        CBookingVO bookingVO = new CBookingVO(NDataFeedSubType.BOOKING_CARRIER);
        bookingVO.setVersionId(BigDecimal.valueOf(12345));

        when(jdbi.open()).thenReturn(handle);
        when(handle.getConnection()).thenReturn(connection);
        when(connection.prepareCall(anyString())).thenReturn(callableStatement);
        when(callableStatement.getObject(anyInt())).thenReturn(null);
        doThrow(new SQLException("Close error")).when(callableStatement).close();

        CBookingVO result = bookingFeedDao.getBookingDetailsForPartnerPayLoad(bookingVO);

        assertNotNull(result);
    }

    @Test
    void testConstructor_WithJdbi_ShouldInitialize() {
        BookingFeedDao dao = new BookingFeedDao(jdbi);
        
        assertNotNull(dao);
    }

    // Helper methods for setting up mocks

    private void setupBasicMocks() throws Exception {
        when(jdbi.open()).thenReturn(handle);
        when(handle.getConnection()).thenReturn(connection);
        when(connection.prepareCall(anyString())).thenReturn(callableStatement);
    }

    private void setupBKDetailsResultSet() throws Exception {
        when(callableStatement.getObject(2)).thenReturn(rsBKDetails);
        when(rsBKDetails.next()).thenReturn(true);
        when(rsBKDetails.getInt("version_sequence")).thenReturn(1);
        when(rsBKDetails.getString("INTTRA_REFERENCE")).thenReturn("INTTRA123");
        when(rsBKDetails.getBigDecimal("parent_booking_id")).thenReturn(BigDecimal.valueOf(100));
        when(rsBKDetails.getBigDecimal("booking_id")).thenReturn(BigDecimal.valueOf(200));
        when(rsBKDetails.getTimestamp("created_date")).thenReturn(new Timestamp(System.currentTimeMillis()));
        when(rsBKDetails.getTimestamp("version_date")).thenReturn(new Timestamp(System.currentTimeMillis()));
    }

    private void setupBKContactResultSet() throws Exception {
        when(callableStatement.getObject(3)).thenReturn(rsBKContact);
        when(rsBKContact.next()).thenReturn(true, false);
        when(rsBKContact.getString("contact_name")).thenReturn("John Doe");
        when(rsBKContact.getInt("communication_type_id")).thenReturn(1);
        when(rsBKContact.getString("communication_number")).thenReturn("555-1234");
    }

    private void setupBKLocationResultSet() throws Exception {
        when(callableStatement.getObject(4)).thenReturn(rsBKLocation);
        when(rsBKLocation.next()).thenReturn(false);
    }

    private void setupBKLineItemResultSet() throws Exception {
        when(callableStatement.getObject(5)).thenReturn(rsBKLineItem);
        when(rsBKLineItem.next()).thenReturn(false);
    }

    private void setupAccessPartiesResultSet() throws Exception {
        when(callableStatement.getObject(6)).thenReturn(rsAccessParties);
        when(rsAccessParties.next()).thenReturn(false);
    }
}
