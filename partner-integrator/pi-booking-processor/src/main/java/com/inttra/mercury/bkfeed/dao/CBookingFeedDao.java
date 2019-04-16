package com.inttra.mercury.bkfeed.dao;

import com.inttra.mercury.bkfeed.util.NChargeType;
import com.inttra.mercury.bkfeed.util.NLocationType;
import com.inttra.mercury.bkfeed.vo.CAtmosphereSettingsVO;
import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.bkfeed.vo.CContactVO;
import com.inttra.mercury.bkfeed.vo.CLineItemReeferVO;
import com.inttra.mercury.bkfeed.vo.CTransportLocationVO;
import org.skife.jdbi.v2.DBI;
import org.skife.jdbi.v2.Handle;

import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;


/**
 * The Dao class for retrieving details from DB for booking feed.
 */
public class CBookingFeedDao {
    final DBI jdbi;

    public CBookingFeedDao(DBI jdbi) {
        this.jdbi = jdbi;
    }

    /**
     * Gets the booking details for partner pay load.
     *
     * @param bookingVO the booking value object
     * @return the booking value object
     */
    public CBookingVO getBookingDetailsForPartnerPayLoad(CBookingVO bookingVO) {

		/*
        REMOVE THIS CODE - JPV
		 */

        Handle handle = jdbi.open();
        Connection conn = handle.getConnection();

        if (bookingVO == null || bookingVO.getVersionId() == null)
            throw new RuntimeException("Version Id is not set for the Object");
        BigDecimal version_id = bookingVO.getVersionId();
        //ICallable call = getCallable("get_bk_data_feed_details");
        ResultSet rs = null;
        try {
            CallableStatement call = conn.prepareCall("{call PKG_GET_BOOKING_DETAILS.prc_getbookingdatafeed_details(:VERSION_ID,:OUT_BK_DETAILS, " +
                    ":OUT_BK_CONTACT, :OUT_BK_LOCATION, :OUT_BK_LINE_ITEM, :OUT_BK_ACCESS_PARTIES)}");
            call.setBigDecimal(1, version_id);
            call.registerOutParameter(2, oracle.jdbc.driver.OracleTypes.CURSOR);
            call.registerOutParameter(3, oracle.jdbc.driver.OracleTypes.CURSOR);
            call.registerOutParameter(4, oracle.jdbc.driver.OracleTypes.CURSOR);
            call.registerOutParameter(5, oracle.jdbc.driver.OracleTypes.CURSOR);
            call.registerOutParameter(6, oracle.jdbc.driver.OracleTypes.CURSOR);
            call.execute();
            //Retrieve BK_VERSION details
            //rs = call.getResultSet("OUT_BK_DETAILS");
            rs = (ResultSet) call.getObject(2);

            if (rs != null) {
                try {
                    if (rs.next()) {
                        bookingVO.setVersionSeq(rs.getInt("version_sequence"));
                        bookingVO.setInttraReference(rs.getString("INTTRA_REFERENCE"));
                        bookingVO.setParentBookingId(rs.getBigDecimal("parent_booking_id"));
                        bookingVO.setBookingId(rs.getBigDecimal("booking_id"));
                        bookingVO.setCreationDate(rs.getDate("created_date"));
                        bookingVO.setMessageDate(rs.getDate("version_date"));
                    }
                } finally {
                    rs.close();
                }
            }
            // Retrieve header BK_CONTACT
            rs = (ResultSet) call.getObject(3);
            if (rs != null) {
                try {
                    bookingVO.setTransactionContact(getContactDetails(rs));
                } finally {
                    rs.close();
                }
            }
            // Retrieve Location Literals for different locations
            rs = (ResultSet) call.getObject(4);
            if (rs != null) {
                try {
                    setLocationLiterals(rs, bookingVO);
                } finally {
                    rs.close();
                }
            }
            // Retrieve Line item Reefer details
            rs = (ResultSet) call.getObject(5);
            if (rs != null) {
                try {
                    bookingVO.setReeferDetailsMap(getReeferDetailsMap(rs));
                } finally {
                    rs.close();
                }
            }
            // Parties with Access
            rs = (ResultSet) call.getObject(6);
            if (rs != null) {
                try {
                    List<Integer> list = new ArrayList<Integer>();
                    while (rs.next()) {
                        list.add(rs.getInt("company_id"));
                    }
                    bookingVO.setPartiesWithAccess(list);
                } finally {
                    rs.close();
                }
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        } finally {
            if (handle != null)
                try {
                    handle.close();
                } catch (Exception e) {
                    e.printStackTrace();
                }
        }
        return bookingVO;
    }


    /**
     * Gets the header contact details.
     *
     * @param rs the result set object
     * @return the contact details object
     */
    private CContactVO getContactDetails(ResultSet rs) throws Exception {
        CContactVO contact = new CContactVO();
        List<String> phone = new ArrayList<String>();
        List<String> email = new ArrayList<String>();
        List<String> fax = new ArrayList<String>();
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

        HashMap<NLocationType, String> headerLocationLiteralMap = new HashMap<NLocationType, String>();
        HashMap<NChargeType, String> chargeLocationLiteralMap = new HashMap<NChargeType, String>();
        HashMap<Integer, CTransportLocationVO> transportLocationMap = new HashMap<Integer, CTransportLocationVO>();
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
        HashMap<Integer, CLineItemReeferVO> reeferDetailsMap = new HashMap<Integer, CLineItemReeferVO>();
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

            List<CAtmosphereSettingsVO> atmosphereSettingsList = new ArrayList<CAtmosphereSettingsVO>();
            CAtmosphereSettingsVO atmosphereSettingsVO = null;
            String level = null;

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
