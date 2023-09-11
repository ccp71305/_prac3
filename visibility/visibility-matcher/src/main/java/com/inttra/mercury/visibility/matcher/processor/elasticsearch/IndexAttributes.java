package com.inttra.mercury.visibility.matcher.processor.elasticsearch;

import com.google.common.collect.HashBiMap;
import com.inttra.mercury.visibility.common.model.containerEvent.ReferenceType;
import com.inttra.mercury.visibility.matcher.processor.elasticsearch.model.ElasticsearchTypeName;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/**
 * Elasticsearch types could have different attribute names for the same context.
 * For instance, a Bill of Lading Reference in the Booking type has an attribute name of billOfLadingNumbers
 * A Bill of Lading Reference in the si type has an attribute name of blReferenceNumbers
 * This class provides a mapping between context and Elasticsearch type attribute name.
 * The Bill of Lading Reference context has a key of "BillOfLadingNumber"
 * The mapping for the Booking type is "BillOfLadingNumber" -> "billOfLadingNumbers"
 * The mapping for the si type is "BillOfLadingNumber" -> "blReferenceNumbers"
 */
public class IndexAttributes {
    public static final String HITS = "hits";
    public static final String SOURCE = "_source";
    public static final String TYPE_ATTRIBUTE = "_type";
    public static final String LAST_MODIFIED_ATTRIBUTE_KEY = "lastModified";
    public static final String CARRIER_ID_ATTRIBUTE_KEY = "carrierId";
    public static final String COMPANY_ID_LIST_ATTRIBUTE_KEY = "companyId";

    public static final String NON_INTTRA_BOOKING_ATTRIBUTE_KEY = "nonInttraBooking";

    private final ElasticsearchTypeName indexType;
    private final Map<String, String> attributeMap = new HashMap<>();

    private IndexAttributes(ElasticsearchTypeName indexType,
                            String lastModifiedDateAttributeName,
                            String carrierIdAttributeName,
                            String companyIdListAttributeName,
                            Map<ReferenceType, String> referenceTypeToAttributeName) {
        this.indexType = indexType;
        this.attributeMap.put(LAST_MODIFIED_ATTRIBUTE_KEY, lastModifiedDateAttributeName);
        this.attributeMap.put(CARRIER_ID_ATTRIBUTE_KEY, carrierIdAttributeName);
        this.attributeMap.put(COMPANY_ID_LIST_ATTRIBUTE_KEY, companyIdListAttributeName);
        referenceTypeToAttributeName.forEach((key,value) -> {
            this.attributeMap.put(key.name(), value);
        });
    }

    public static IndexAttributes getBillOfLadingAttributes() {
        return new IndexAttributes(ElasticsearchTypeName.bl,
                "lastModifiedDateUtc",
                "carrierId",
                "companiesWithAccess",
                HashBiMap.create(Map.of(
                        ReferenceType.CarrierBookingReference, "carrierBookingNumbers",
                        ReferenceType.BillOfLadingNumber, "blReferenceNumbers",
                        ReferenceType.PurchaseOrderNumber, "purchaseOrderNumbers",
                        ReferenceType.ContractPartyReferenceNumber, "contractReferenceNumbers",
                        ReferenceType.ConsigneeReferenceNumber, "consigneeOrderReferenceNumbers",
                        ReferenceType.ShipperReferenceNumber, "shipperReferenceNumbers",
                        ReferenceType.FreightForwarderRefNumber, "forwarderReferenceNumbers",
                        ReferenceType.INTTRAReferenceNumber, "inttraReferenceNumber",
                        ReferenceType.ShipmentID, "shipmentId")
                ));
    }

    public static IndexAttributes getShippingInstructionsAttributes() {
        return new IndexAttributes(ElasticsearchTypeName.si,
                "lastModifiedDateUtc",
                "carrierId",
                "companiesWithAccess",
                Map.of(
                        ReferenceType.CarrierBookingReference, "carrierBookingNumbers",
                        ReferenceType.BillOfLadingNumber, "blReferenceNumbers",
                        ReferenceType.PurchaseOrderNumber, "purchaseOrderNumbers",
                        ReferenceType.ContractPartyReferenceNumber, "contractReferenceNumbers",
                        ReferenceType.ConsigneeReferenceNumber, "consigneeOrderReferenceNumbers",
                        ReferenceType.ShipperReferenceNumber, "shipperReferenceNumbers",
                        ReferenceType.FreightForwarderRefNumber, "forwarderReferenceNumbers",
                        ReferenceType.INTTRAReferenceNumber, "inttraReferenceNumber",
                        ReferenceType.ShipmentID, "shipmentId"
                ));
    }

    public static IndexAttributes getBookingAttributes() {
        IndexAttributes bookingAttributes = new IndexAttributes(ElasticsearchTypeName.Booking,
                "lastModifiedDateUtc",
                "carrierId",
                "companyIds",
                Map.of(
                        ReferenceType.CarrierBookingReference, "carrierReferenceNumber",
                        ReferenceType.BillOfLadingNumber, "billOfLadingNumbers",
                        ReferenceType.PurchaseOrderNumber, "purchaseOrderNumbers",
                        ReferenceType.ContractPartyReferenceNumber, "contractPartyReferenceNumbers",
                        ReferenceType.ConsigneeReferenceNumber, "consigneeReferenceNumbers",
                        ReferenceType.ShipperReferenceNumber, "shipperReferenceNumbers",
                        ReferenceType.FreightForwarderRefNumber, "forwarderReferenceNumbers",
                        ReferenceType.INTTRAReferenceNumber, "inttraReferenceNumber",
                        ReferenceType.ShipmentID, "shipmentId"
                ));
        bookingAttributes.attributeMap.put(NON_INTTRA_BOOKING_ATTRIBUTE_KEY, NON_INTTRA_BOOKING_ATTRIBUTE_KEY);
        return bookingAttributes;
    }

    /**
     * Get type specific attribute name for the give context key
     * For instance,
     * The Bill of Lading Reference context has a key of "BillOfLadingNumber"
     * The mapping for the Booking type is "BillOfLadingNumber" -> "billOfLadingNumbers"
     * The mapping for the si type is "BillOfLadingNumber" -> "blReferenceNumbers"
     * @param attributeKey - Key representing business context of attribute
     * @return String
     */
    public String getAttributeName(String attributeKey) {
        return attributeMap.get(attributeKey);
    }

    /**
     * Get name of type
     * @return String
     */
    public String getType() {
        return indexType.name();
    }

    /**
     * Get collection of type specific attribute names
     * @return Collection<String>
     */
    public Collection<String> getAttributeNames() {
        return attributeMap.values();
    }
}
