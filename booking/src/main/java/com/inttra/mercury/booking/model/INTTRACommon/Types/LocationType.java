package com.inttra.mercury.booking.model.INTTRACommon.Types;

import java.util.Arrays;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

import com.inttra.mercury.booking.util.MessageSupport;
import lombok.Getter;

public enum LocationType {
    BLReleaseOffice(false, false, false, false, 73),
    PlaceOfPayment(false, false, true, false, 57),
    GoodsOrigin(false, false, false, false, 198),
    PlaceOfReceipt(true, false, false, false, 88),
    PlaceOfDelivery(true, false, false, false,7),
    ProhibitedTransshipmentLocation(true, false, false, false, 74),
    RequestedTransshipmentLocation(true, false, false, false, 75),
    BookingOffice(true, false, false, false, 197),
    LastNonUSPort(false, false, false, true, 125),
    FirstUSPort(false, false, false, true, 87),
    FirstForeignPortOfAcceptance(false, false, false, true, 10),
    FinalPortForAMSDocumentation(false, false, false, true, 24),
    PlaceOfLoad(false, true, false, false, 9),
    PlaceOfDischarge(false, true, false, false, 11);
    
    @Getter
    private boolean validHeader; 
    @Getter
    private boolean validLeg;
    @Getter
    private boolean validCharge;
    @Getter
    private boolean validAms;
    @Getter
    private int locationFunctionCode;
    
    LocationType(boolean validHeader, boolean validLeg, boolean validCharge, boolean validAms, int locationFunctionCode){
        this.validHeader = validHeader;
        this.validLeg = validLeg;
        this.validCharge = validCharge;
        this.validAms = validAms;
        this.locationFunctionCode = locationFunctionCode;        
    }
    
    public static final Set<LocationType> VALID_HEADER_LOCATIONS = Arrays.stream(LocationType.values())
        .filter(e-> e.isValidHeader()).collect(Collectors.toSet());
    
    public static final Set<LocationType> VALID_AMS_LOCATIONS = Arrays.stream(LocationType.values())
        .filter(e-> e.isValidAms()).collect(Collectors.toSet());
    
    public static final Set<LocationType> VALID_CHARGE_LOCATIONS = Arrays.stream(LocationType.values())
        .filter(e-> e.isValidCharge()).collect(Collectors.toSet());
    
    public static final Set<LocationType> VALID_LEG_LOCATIONS = Arrays.stream(LocationType.values())
        .filter(e-> e.isValidLeg()).collect(Collectors.toSet());
	
	private static final MessageSupport descriptions = new MessageSupport("LocationType");
	
	public String getDescription() {
		return getDescription(Locale.getDefault());
	}
	
	public String getDescription(Locale locale) {
		return descriptions.getString(toString(), locale);
	}
}
