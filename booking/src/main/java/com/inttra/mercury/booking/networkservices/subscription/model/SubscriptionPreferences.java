package com.inttra.mercury.booking.networkservices.subscription.model;

/**
 *
 */
public enum SubscriptionPreferences {
    CONVERTCONTAINERCODES("BK_ConvertContainerCodes"),
    CONCATENATE_HDR_PARTYNAMES("BK_ConcatenateHeaderPartyNames"),
    INCLUDEHTMLATTACHMENT("BK_IncludeHTMLAttachment"),
    REMOVEACCENTCHARACTERS("BK_RemoveAccentCharacters"),
    SENDVASDETAILS("BK_SendVASDetails"),
    REMOVENEWLINECHARACTERS("BK_RemoveNewLinesFromAddressAndComments"),
    INCLUDE_SEAWAYBILL_AND_HOUSEBILLOFLADING("BK_Include_SWB_HBL_In_EDI"),
    DROP_SHIPFROM_SHIPTO_FROM_MERCHANT_HAULAGE("BK_DropShipFromShipToForMerchantHaulage"),
    INCLUDE_NET_WEIGHT_MARKS_AND_NUMBERS_IN_EDI("BK_Include_NetWeight_MarksAndNumbers_In_EDI"),
    INCLUDE_LATEST_DGS_IN_EDI("BK_Include_Latest_DGS_In_EDI"),
    BK_INCLUDE_BOOKINGENHANCEMENTS("BK_Include_BookingEnhancements"),
    OUTBOUND_TO_SUBMITTER_ONLY("Send_Outbound_To_BKSubmitterEDI");

    String code;

    SubscriptionPreferences(String code) {
        this.code = code;
    }

    public String getCode(){
        return this.code;
    }
}
