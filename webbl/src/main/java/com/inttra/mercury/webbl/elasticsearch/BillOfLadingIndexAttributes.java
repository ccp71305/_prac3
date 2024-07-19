package com.inttra.mercury.webbl.elasticsearch;

import com.google.common.collect.HashBiMap;
import com.inttra.mercury.webbl.elasticsearch.model.ElasticsearchTypeName;
import com.inttra.mercury.webbl.model.types.ReferenceType;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public class BillOfLadingIndexAttributes {
    public static final String TYPE_ATTRIBUTE = "_type";
    public static final String LAST_MODIFIED_ATTRIBUTE_KEY = "lastModified";
    public static final String CARRIER_ID_ATTRIBUTE_KEY = "carrierId";
    public static final String COMPANY_ID_LIST_ATTRIBUTE_KEY = "companyId";
    public static final String BL_ID_ATTRIBUTE_KEY = "siId";

    private final ElasticsearchTypeName indexType;
    private final Map<String, String> attributeMap = new HashMap<>();

    private BillOfLadingIndexAttributes(ElasticsearchTypeName indexType,
                                        String lastModifiedDateAttributeName,
                                        String carrierIdAttributeName,
                                        String companyIdListAttributeName,
                                        String blId,
                                        Map<ReferenceType, String> referenceTypeToAttributeName) {
        this.indexType = indexType;
        this.attributeMap.put(LAST_MODIFIED_ATTRIBUTE_KEY, lastModifiedDateAttributeName);
        this.attributeMap.put(CARRIER_ID_ATTRIBUTE_KEY, carrierIdAttributeName);
        this.attributeMap.put(COMPANY_ID_LIST_ATTRIBUTE_KEY, companyIdListAttributeName);
        this.attributeMap.put(BL_ID_ATTRIBUTE_KEY, blId);
        referenceTypeToAttributeName.forEach((key, value) -> this.attributeMap.put(key.name(), value));
    }

    public static BillOfLadingIndexAttributes getBillOfLadingAttributes() {
        return new BillOfLadingIndexAttributes(ElasticsearchTypeName.bl,
                "lastModifiedDateUtc",
                CARRIER_ID_ATTRIBUTE_KEY,
                "companiesWithAccess",
                "siId",
                HashBiMap.create(Map.of(
                        ReferenceType.BookingNumber, "carrierBookingNumbers",
                        ReferenceType.BillOfLadingNumber, "blReferenceNumbers"
                )));
    }

    /**
     * Get type specific attribute name for the give context key
     * For instance,
     * The Bill of Lading Reference context has a key of "BillOfLadingNumber"
     * The mapping for the Booking type is "BillOfLadingNumber" -> "billOfLadingNumbers"
     * The mapping for the si type is "BillOfLadingNumber" -> "blReferenceNumbers"
     *
     * @param attributeKey - Key representing business context of attribute
     * @return String
     */
    public String getAttributeName(String attributeKey) {
        return attributeMap.get(attributeKey);
    }

    /**
     * Get name of type
     *
     * @return String
     */
    public String getType() {
        return indexType.name();
    }

    /**
     * Get collection of type specific attribute names
     *
     * @return Collection<String>
     */
    public Collection<String> getAttributeNames() {
        return attributeMap.values();
    }
}