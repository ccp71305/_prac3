package com.inttra.mercury.subscription;

/**
 *
 */
public enum SubscriptionPreferences {
    CONVERTCONTAINERCODES("BK_ConvertContainerCodes"),
    CONCATENATE_HDR_PARTYNAMES("BK_ConcatenateHeaderPartyNames"),
    INCLUDEHTMLATTACHMENT("BK_IncludeHTMLAttachment"),
    REMOVEACCENTCHARACTERS("BK_RemoveAccentCharacters"),
    SENDVASDETAILS("BK_SendVASDetails"),
    REMOVENEWLINECHARACTERS("BK_RemoveNewLinesFromAddressAndComments");

    String code;

    SubscriptionPreferences(String code) {
        this.code = code;
    }

    public String getCode(){
        return this.code;
    }
}
