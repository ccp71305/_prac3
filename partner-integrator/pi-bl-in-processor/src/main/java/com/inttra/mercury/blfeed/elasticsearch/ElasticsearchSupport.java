package com.inttra.mercury.blfeed.elasticsearch;

public class ElasticsearchSupport {
    public static final String SERVICE_NAME = "es";
    public static final String INDEX_NAME = "bl";
    public static final String TYPE_NAME = "bl";
    public static final String MAPPING_NAME = "bl";
    public static final int MAX_RESULT_SET_SIZE = 1000;
    public static String STATE_FIELD = "state";
    public static String SI_FIELD = "siId";
    public static String INTTRA_REFERENCE_FIELD = "inttraReferenceNumber";
    public static String REQUESTOR_FIELD = "requestorId";
    public static String LAST_MODIFIED_DATE_FIELD = "lastModifiedDateUtc";
    public static String DATE_FORMAT = "yyyy-MM-dd HH:mm:ss";
    public static String CARRIER_PARTY_TYPE = "Carrier";
    public static String CONSIGNEE_PARTY_TYPE = "Consignee";
    public static String FORWARD_PARTY_TYPE = "Forwarder";
    public static String SHIPPER_PARTY_TYPE = "Shipper";
    public static String CONTRACT_PARTY_TYPE = "ContractParty";
    public static String REQUESTOR_PARTY_TYPE = "Requestor";
    public static String FREIGHT_PAYER_PARTY_TYPE = "FreightPayer";
    public static String MAIN_NOTIFY_PARTY_TYPE = "MainNotifyParty";
    public static String BL_RECIPIENT_PARTY_TYPE = "BillOfLadingRecipient";
    public static String EXPORTER_PARTY_TYPE = "Exporter";
    public static String GOODS_OWNER_PARTY_TYPE = "GoodsOwner";
    public static String TO_ORDER_PARTY_TYPE = "ToOrder";

}
