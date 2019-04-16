package com.inttra.mercury.bkfeed.processor;

import com.inttra.mercury.bkfeed.util.CBKFeedUtil;
import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.common.schema.bkws.core.v1.ReferencesType;
import com.inttra.mercury.common.schema.bkws.validate.v1.DetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrReferenceType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrReferenceTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHdrReferencesType;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * Builder Class to populate details element common to Booking and SO requests
 *
 * @author srh002
 * @version last updated : Jul 7, 2013
 * @since Jul 7,2013
 */
@Slf4j
public abstract class CBKCustomerDetailsBuilder {

    /**
     * return instance of class passed
     *
     * @param <T>
     * @param clazz
     * @param obj
     * @return
     */
    public static <T> T getObject(Class<T> clazz, T obj) {

        if (obj == null) {
            try {
                return clazz.newInstance();
            } catch (Exception e) {
                log.debug(e.getMessage());
            }
        }
        return obj;
    }

    protected abstract List<PIBRHdrReferenceType> getDetailsReferenceTypes(
            ReferencesType bkHarmReferencesType);

    protected abstract void populateParties(PIBRDetailsType keBRDetailsType,
                                            DetailsType bkHarmDetailsType, CBookingVO bookingVO);

    protected abstract void populateCargo(PIBRDetailsType keBRDetailsType,
                                          DetailsType bkHarmDetailsType, CBookingVO bookingVO);

    protected abstract void populateEquipments(PIBRDetailsType keBRDetailsType,
                                               DetailsType bkHarmDetailsType, CBookingVO bookingVO);

    /**
     * Function to populate references
     *
     * @param keBRDetailsType
     * @param bkHarmDetailsType
     * @param bookingVO
     */
    protected void populateReferences(PIBRDetailsType keBRDetailsType,
                                      DetailsType bkHarmDetailsType, CBookingVO bookingVO) {

        log.debug("[Method Entry][CBKCustomerDetailsBuilder:populateReferences]");
        PIBRHdrReferencesType keBRHdrReferencesType = null;
        if (null != bkHarmDetailsType.getReferences()) {
            ReferencesType bkHarmReferencesType = bkHarmDetailsType
                    .getReferences();
            if (null != bkHarmReferencesType.getReference()
                    && !bkHarmReferencesType.getReference().isEmpty()) {
                List<PIBRHdrReferenceType> keBRHdrReferenceTypeList = getDetailsReferenceTypes(bkHarmDetailsType
                        .getReferences());
                if (null != keBRHdrReferenceTypeList
                        && !keBRHdrReferenceTypeList.isEmpty()) {
                    keBRHdrReferencesType = new PIBRHdrReferencesType();
                    keBRHdrReferencesType.getReference().addAll(
                            keBRHdrReferenceTypeList);
                }
            }
        }
        // Inttra refernce is always populated from DB
        if (!CBKFeedUtil.isEmpty(bookingVO.getInttraReference())) {
            PIBRHdrReferenceType keBRHdrReferenceType = new PIBRHdrReferenceType();
            keBRHdrReferenceType
                    .setType(PIBRHdrReferenceTypeValues.INTTRA_REFERENCE_NUMBER);
            keBRHdrReferenceType.setValue(bookingVO.getInttraReference());

            keBRHdrReferencesType = getObject(PIBRHdrReferencesType.class,
                    keBRHdrReferencesType);
            keBRHdrReferencesType.getReference().add(keBRHdrReferenceType);
        }

        if (keBRHdrReferencesType != null) {
            keBRDetailsType.setReferences(keBRHdrReferencesType);
        }
        log.debug("[Method Exit][CBKCustomerDetailsBuilder:populateReferences]");
    }
}
