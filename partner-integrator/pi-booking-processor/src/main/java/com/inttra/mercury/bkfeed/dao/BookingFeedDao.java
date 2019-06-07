package com.inttra.mercury.bkfeed.dao;

import com.google.inject.Inject;
import com.inttra.mercury.bkfeed.util.NChargeType;
import com.inttra.mercury.bkfeed.util.NLocationType;
import com.inttra.mercury.bkfeed.vo.CAtmosphereSettingsVO;
import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.bkfeed.vo.CContactVO;
import com.inttra.mercury.bkfeed.vo.CLineItemReeferVO;
import com.inttra.mercury.bkfeed.vo.CTransportLocationVO;
import lombok.extern.slf4j.Slf4j;
import org.skife.jdbi.v2.DBI;
import org.skife.jdbi.v2.Handle;

import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;


/**
 * The Dao class for retrieving details from DB for booking feed.
 */
@Slf4j
public class BookingFeedDao {
    private final DBI jdbi;

    @Inject
    public BookingFeedDao(DBI jdbi) {
        this.jdbi = jdbi;
    }

    /**
     * Gets the booking details for partner pay load.
     *
     * @param bookingVO the booking value object
     * @return the booking value object
     */
    public CBookingVO getBookingDetailsForPartnerPayLoad(CBookingVO bookingVO) {

        Handle handle = jdbi.open();
        Connection conn = handle.getConnection();

        if (bookingVO == null || bookingVO.getVersionId() == null)
            throw new RuntimeException("Version Id is not set for the Object");
        BigDecimal version_id = bookingVO.getVersionId();
        ResultSet rsBKDetails=null;
        ResultSet rsBKContact=null;
        ResultSet rsBKLocation=null;
        ResultSet rsBKLineItem=null;
        ResultSet rsAccessParties=null;
        CallableStatement call=null;
        try {
            call = conn.prepareCall("{call  IKVF.PKG_GET_BOOKING_DETAILS.prc_getbookingdatafeed_details(:VERSION_ID,:OUT_BK_DETAILS, " +
                    ":OUT_BK_CONTACT, :OUT_BK_LOCATION, :OUT_BK_LINE_ITEM, :OUT_BK_ACCESS_PARTIES)}");
            call.setBigDecimal(1, version_id);
            call.registerOutParameter(2, oracle.jdbc.driver.OracleTypes.CURSOR);
            call.registerOutParameter(3, oracle.jdbc.driver.OracleTypes.CURSOR);
            call.registerOutParameter(4, oracle.jdbc.driver.OracleTypes.CURSOR);
            call.registerOutParameter(5, oracle.jdbc.driver.OracleTypes.CURSOR);
            call.registerOutParameter(6, oracle.jdbc.driver.OracleTypes.CURSOR);
            call.execute();
            rsBKDetails = (ResultSet) call.getObject(2);
            rsBKContact = (ResultSet) call.getObject(3);
            rsBKLocation = (ResultSet) call.getObject(4);
            rsBKLineItem = (ResultSet) call.getObject(5);
            rsAccessParties = (ResultSet) call.getObject(6);

            if (rsBKDetails != null) {
                try {
                    if (rsBKDetails.next()) {
                        bookingVO.setVersionSeq(rsBKDetails.getInt("version_sequence"));
                        bookingVO.setInttraReference(rsBKDetails.getString("INTTRA_REFERENCE"));
                        bookingVO.setParentBookingId(rsBKDetails.getBigDecimal("parent_booking_id"));
                        bookingVO.setBookingId(rsBKDetails.getBigDecimal("booking_id"));
                        bookingVO.setCreationDate(rsBKDetails.getTimestamp("created_date"));
                        bookingVO.setMessageDate(rsBKDetails.getTimestamp("version_date"));
                    }
                } finally {
                    rsBKDetails.close();
                }
            }


            // Retrieve header BK_CONTACT

            if (rsBKContact != null) {
                try {
                    bookingVO.setTransactionContact(getContactDetails(rsBKContact));
                } finally {
                    rsBKContact.close();
                }
            }
            // Retrieve Location Literals for different locations

            if (rsBKLocation != null) {
                try {
                    setLocationLiterals(rsBKLocation, bookingVO);
                } finally {
                    rsBKLocation.close();
                }
            }
            // Retrieve Line item Reefer details
            if (rsBKLineItem != null) {
                try {
                    bookingVO.setReeferDetailsMap(getReeferDetailsMap(rsBKLineItem));
                } finally {
                    rsBKLineItem.close();
                }
            }
            // Parties with Access

            if (rsAccessParties != null) {
                try {
                    List<Integer> list = new ArrayList<>();
                    while (rsAccessParties.next()) {
                        list.add(rsAccessParties.getInt("company_id"));
                    }
                    bookingVO.setPartiesWithAccess(list);
                } finally {
                    rsAccessParties.close();
                }
            }

        } catch (Exception ex) {
            log.error("Error in DAO", ex);
            throw new RuntimeException(ex);
        } finally {
            closeResultSet(rsBKDetails);
            closeResultSet(rsBKContact);
            closeResultSet(rsBKLocation);
            closeResultSet(rsBKLineItem);
            closeResultSet(rsAccessParties);
            try {
                call.close();
            } catch (SQLException e) {
                log.error("Error while closing callable",e);
            }
            if (handle != null)
                try {
                    conn.close();
                    handle.close();
                } catch (Exception e) {
                    log.error("Error while closing callable",e);
                }
        }
        return bookingVO;
    }

    private void closeResultSet(ResultSet rs){
        try {
            if (rs != null && !rs.isClosed())
                rs.close();
        } catch(Exception ex) {}
    }

    /**
     * Gets the header contact details.
     *
     * @param rs the result set object
     * @return the contact details object
     */
    private CContactVO getContactDetails(ResultSet rs) throws Exception {
        CContactVO contact = new CContactVO();
        List<String> phone = new ArrayList<>();
        List<String> email = new ArrayList<>();
        List<String> fax = new ArrayList<>();
        while (rs.next()) {
            contact.setContactName(rs.getString("contact_name")); // contact name would be same in all row
            switch (rs.getInt("communication_type_id")) {
                case 1:
                    phone.add(rs.getString("communication_number"));
                    break;
                case 2:
                    fax.add(rs.getString("communication_number"));
                    break;
                case 3:
                    email.add(rs.getString("communication_number"));
                    break;
            }
        }

        contact.setPhone(phone);
        contact.setFax(fax);
        contact.setEmail(email);

        return contact;
    }


    /**
     * Sets the location literals for BK_TRANSPORT, BK_LOCATIOn and BK_PARTY_CHARGE.
     *
     * @param rs        the result set object
     * @param bookingVO the booking value object
     */
    private void setLocationLiterals(ResultSet rs, CBookingVO bookingVO) throws Exception {

        HashMap<NLocationType, String> headerLocationLiteralMap = new HashMap<>();
        HashMap<NChargeType, String> chargeLocationLiteralMap = new HashMap<>();
        HashMap<Integer, CTransportLocationVO> transportLocationMap = new HashMap<>();
        /* Loop through each result set row and obtain the table and location identifier.
         * Then put the location literals object to corresponding map object using
		 * location identifier as the key.
		 * For BK_TRANSPORT locations, stage sequence number is the map key
		 * For BK_LOCATION, location type is the map key
		 * For BK_PARTY_CHARGE, charge type is map key
		 */
        while (rs.next()) {
            String table_name = rs.getString("table_name");
            Integer location_identifier = rs.getInt("location_identifier");

            if ("BK_TRANSPORT".equalsIgnoreCase(table_name)) {
                CTransportLocationVO location = new CTransportLocationVO();
                location.setStageSeq(location_identifier);
                location.setStartLocationLiteral(rs.getString("location1")); // start location
                location.setEndLocationLiteral(rs.getString("location2")); // end location
                transportLocationMap.put(location_identifier, location);

            } else if ("BK_LOCATION".equalsIgnoreCase(table_name)) {
                NLocationType location_type = NLocationType.resolve(location_identifier);
                headerLocationLiteralMap.put(location_type, rs.getString("location1"));

            } else if ("BK_PARTY_CHARGE".equalsIgnoreCase(table_name)) {
                NChargeType charge_type = NChargeType.resolve(location_identifier);
                chargeLocationLiteralMap.put(charge_type, rs.getString("location1"));
            }
        }
        bookingVO.setHeaderLocationLiteralMap(headerLocationLiteralMap);
        bookingVO.setChargeLocationLiteralMap(chargeLocationLiteralMap);
        bookingVO.setTransportLocationMap(transportLocationMap);
    }


    /**
     * Gets the reefer details for outer Package details.
     *
     * @param rs the result set
     * @return the reefer details map
     */
    private HashMap<Integer, CLineItemReeferVO> getReeferDetailsMap(ResultSet rs) throws Exception {
        HashMap<Integer, CLineItemReeferVO> reeferDetailsMap = new HashMap<>();
        while (rs.next()) {
            CLineItemReeferVO reeferVO = new CLineItemReeferVO();
            Integer line_item_number = rs.getInt("line_item_number");
            reeferVO.setLineItemNumber(line_item_number);
            reeferVO.setTemperatureUOM(rs.getString("temperatureuom"));
            reeferVO.setTemperature(rs.getString("temperature"));
            reeferVO.setVentSetting(rs.getString("ventsetting"));
            reeferVO.setAirFlowUOM(rs.getString("airflowuom"));
            reeferVO.setAirFlow(rs.getString("airflow"));
            reeferVO.setHumidificationRequested(rs.getString("humudificationrequested"));
            reeferVO.setPercentHumidityUOM(rs.getString("percenthumidityuom"));
            reeferVO.setPercentHumidity(rs.getString("percenthumidity"));
            reeferVO.setGensetRequested(rs.getString("gensetrequested"));
            reeferVO.setControlledAtmosphereRequested(rs.getString("controlledatmosphererequested"));

            List<CAtmosphereSettingsVO> atmosphereSettingsList = new ArrayList<>();
            CAtmosphereSettingsVO atmosphereSettingsVO;
            String level;

            level = rs.getString("oxygen_level");
            if (null != level) {
                atmosphereSettingsVO = new CAtmosphereSettingsVO();
                atmosphereSettingsVO.setGas("Oxygen");
                atmosphereSettingsVO.setLevel(level);
                atmosphereSettingsVO.setUOM(rs.getString("oxygenleveluom"));
                atmosphereSettingsList.add(atmosphereSettingsVO);
            }
            level = rs.getString("nitrogen_level");
            if (null != level) {
                atmosphereSettingsVO = new CAtmosphereSettingsVO();
                atmosphereSettingsVO.setGas("Nitrogen");
                atmosphereSettingsVO.setLevel(level);
                atmosphereSettingsVO.setUOM(rs.getString("nitrogenleveluom"));
                atmosphereSettingsList.add(atmosphereSettingsVO);
            }
            level = rs.getString("carbon_dioxide_level");
            if (null != level) {
                atmosphereSettingsVO = new CAtmosphereSettingsVO();
                atmosphereSettingsVO.setGas("CarbonDioxide");
                atmosphereSettingsVO.setLevel(level);
                atmosphereSettingsVO.setUOM(rs.getString("carbondioxideleveluom"));
                atmosphereSettingsList.add(atmosphereSettingsVO);
            }

            reeferVO.setAtmosphereSettings(atmosphereSettingsList);
            reeferVO.setTemperatureInstruction(rs.getString("reefer_comments"));

            reeferDetailsMap.put(line_item_number, reeferVO);
        }

        return reeferDetailsMap;
    }
}
