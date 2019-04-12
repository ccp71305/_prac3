/*
 * @author rvk002
 */
package com.inttra.mercury.bkfeed.util;

import java.util.HashMap;
import java.util.List;

import com.inttra.mercury.common.util.CStringUtil;
import com.inttra.mercury.shared.booking.NChargeType;
import com.inttra.mercury.shared.booking.NLocationType;
import com.inttra.mercury.shared.schema.visibility.core.v1.ChargeTypeValues;
import com.inttra.mercury.shared.schema.visibility.core.v1.LocationTypeValues;


/** The Util class for validating booking
 * data feed elements
 *  
 * @author	srh002
 * @version	last updated : Jul 7, 2013 
 * @since Jul 7,2013 
 */
public class CBKFeedUtil {
	public static final String FORMAT_CCYYMMDDHHMMSS 	= "yyyyMMddkkmmss";
	public static final String FORMAT_CCYYMMDDHHMM 		= "yyyyMMddkkmm";
	public static final String FORMAT_CCYYMMDD	 		= "yyyyMMdd";
	
	public static final HashMap<LocationTypeValues, NLocationType> HEADER_LOCATION_TYPE_MAP = createHeaderLocationTypeMap();

	public static final HashMap<ChargeTypeValues, NChargeType> CHARGE_TYPE_MAP = createChargeTypeMap();

	/** Function to check whether the given object is a string
	 * 
	 * @param obj
	 * @return
	 */
	public static boolean isEmpty(Object obj) {
	    return CStringUtil.nullOrBlank(obj);
	}
    public static String subString(String sourceString,int noOFCharacters){
    	String targetString = null;
    	if(null!= sourceString){
    		targetString = sourceString.substring(0, Math.min(noOFCharacters, sourceString.length()));
    	}
    	return targetString;

    }

	/** Function to concatenate the elements of list 
	 *  to a String separated by a space character.
	 *  
	 * @param strs
	 * @return
	 */
    public static String concatWithSpace(List<String> strs) {
        final String DELIMITER = " ";
        final int MAX_LENGTH= 1024;
        String result = null;
        
        if (strs != null && strs.size() > 0) {
            StringBuilder builder = new StringBuilder();
            int idx = 0;
            
            for (String str : strs) {
                if (str != null) {
                    if (idx == 0) {
                        // do nothing
                    } else {
                        builder.append(DELIMITER);
                    }
                    builder.append(""+str);
                    idx++;
                }
            }
            result = builder.toString();
        }
        result = subString(result,MAX_LENGTH);
        return result;
    }
   
    /**
     * Creates the header location type mapping between Kewill XSD and Booking.
     *
     * @return the hash map
     */
    private static HashMap<LocationTypeValues, NLocationType> createHeaderLocationTypeMap(){
    	HashMap<LocationTypeValues, NLocationType> map = new HashMap<LocationTypeValues, NLocationType>();
    	map.put(LocationTypeValues.BL_RELEASE_OFFICE,					NLocationType.PlaceOfIssue);
    	map.put(LocationTypeValues.PLACE_OF_PAYMENT,					NLocationType.PaymentLocation);
    	map.put(LocationTypeValues.GOODS_ORIGIN,						NLocationType.OriginOfGoods);
    	map.put(LocationTypeValues.PLACE_OF_RECEIPT,					NLocationType.PlaceOfReceipt);
    	map.put(LocationTypeValues.PLACE_OF_DELIVERY,					NLocationType.PlaceOfDelivery);
    	map.put(LocationTypeValues.PROHIBITED_TRANSSHIPMENT_LOCATION,	NLocationType.ProhibitedTransshipmentPort);
    	map.put(LocationTypeValues.REQUESTED_TRANSSHIPMENT_LOCATION,	NLocationType.RequestedTransshipmentPort);
    	map.put(LocationTypeValues.BOOKING_OFFICE,						NLocationType.BookingOffice);
    	map.put(LocationTypeValues.LAST_NON_US_PORT,					NLocationType.AmsLastForeignNonUsPortVisitedAms);
    	map.put(LocationTypeValues.FIRST_US_PORT,						NLocationType.AmsFirstUsPortVisitedAms);
    	map.put(LocationTypeValues.FIRST_FOREIGN_PORT_OF_ACCEPTANCE,	NLocationType.AmsForeignPlacePortOfAcceptancePortAms);
    	map.put(LocationTypeValues.FINAL_PORT_FOR_AMS_DOCUMENTATION,	NLocationType.FinalPortofAMSDocumentation);
    	return map;
    }
    
    private static HashMap<ChargeTypeValues, NChargeType> createChargeTypeMap(){
    	HashMap<ChargeTypeValues, NChargeType> map = new HashMap<ChargeTypeValues, NChargeType> ();
    	map.put(ChargeTypeValues.ADDITIONAL,					NChargeType.AdditionalCharges);
    	map.put(ChargeTypeValues.OCEAN_FREIGHT,					NChargeType.BasicFreight);
    	map.put(ChargeTypeValues.DESTINATION_HAULAGE,			NChargeType.DestinationHaulageCharges);
    	map.put(ChargeTypeValues.DESTINATION_TERMINAL_HANDLING,	NChargeType.DestinationPortCharges);
    	map.put(ChargeTypeValues.ORIGIN_TERMINAL_HANDLING,		NChargeType.OriginPortCharges);
    	map.put(ChargeTypeValues.ORIGIN_HAULAGE,				NChargeType.OriginHaulageCharges);
    	map.put(ChargeTypeValues.ALL_CHARGES,					NChargeType.AllCharges);
    	return map;
    }
}
