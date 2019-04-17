package com.inttra.mercury.bkfeed.processor;

import com.inttra.mercury.bkfeed.util.CBKFeedUtil;
import com.inttra.mercury.common.schema.bkws.core.v1.ContactType;
import com.inttra.mercury.common.schema.bkws.core.v1.MeasurementType;
import com.inttra.mercury.common.schema.bkws.core.v1.StructuredAddressType;
import com.inttra.mercury.common.schema.bkws.core.v1.UnstructuredAddressType;
import com.inttra.mercury.common.schema.visibility.export.v1.PICommunicationDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIContactType;
import com.inttra.mercury.common.schema.visibility.export.v1.PICountryCodeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PICountryCodeTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIDimensionType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIDimensionUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIStructuredAddressType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIUnstructuredAddressType;
import com.inttra.mercury.common.util.CIntegratorUtil;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.util.List;

/**
 * Helper class for common methods in booking
 *
 * @author srh002
 * @version last updated : Jul 7, 2013
 * @since Jul 7,2013
 */
@Slf4j
public class CBKCustomerHelper {

    /**
     * return instance of class passed
     *
     * @param <T>
     * @param clazz
     * @param obj
     * @return
     */
    public <T> T getObject(Class<T> clazz, T obj) {

        if (obj == null) {
            try {
                return clazz.newInstance();
            } catch (Exception e) {
                log.debug(e.getMessage());
            }
        }
        return obj;
    }

    /**
     * Function to populate charge party contacts name
     *
     * @param keContactType
     * @param bkHarmContactType
     */
    protected void populateContactName(PIContactType keContactType,
                                       ContactType bkHarmContactType) {

        log.debug("[Method Entry][CBKCustomerHelper:populateContactName]");
        if (null != bkHarmContactType.getName()
                && !bkHarmContactType.getName().isEmpty()
                && !CBKFeedUtil.isEmpty(bkHarmContactType.getName().get(0))) {
            keContactType.setName(bkHarmContactType.getName().get(0));
        }
        log.debug("[Method Exit][CBKCustomerHelper:populateContactName]");
    }

    /**
     * Function to populate charge party contacts name
     *
     * @param keContactsType
     * @param bkHarmContactType
     */
    protected void populateContactCommunicationDetails(
            PIContactType keContactsType, ContactType bkHarmContactType) {

        log.debug("[Method Entry][CBKCustomerHelper:populateContactCommunicationDetails]");
        if (null != bkHarmContactType.getCommunicationDetails()) {
            PICommunicationDetailsType keCommunicationDetailsType = null;
            /* Populate Email */
            if (null != bkHarmContactType.getCommunicationDetails().getEmail()
                    && !bkHarmContactType.getCommunicationDetails().getEmail()
                    .isEmpty()) {
                keCommunicationDetailsType = getObject(
                        PICommunicationDetailsType.class,
                        keCommunicationDetailsType);
                for (String email : bkHarmContactType.getCommunicationDetails().getEmail()) {
                    if (!CBKFeedUtil.isEmpty(email)) {
                        keCommunicationDetailsType.getEmail().add(email);
                    }
                }
            }
            /* Populate Phone */
            if (null != bkHarmContactType.getCommunicationDetails().getPhone()
                    && !bkHarmContactType.getCommunicationDetails().getPhone()
                    .isEmpty()) {
                keCommunicationDetailsType = getObject(
                        PICommunicationDetailsType.class,
                        keCommunicationDetailsType);
                for (String phone : bkHarmContactType.getCommunicationDetails().getPhone()) {
                    if (!CBKFeedUtil.isEmpty(phone)) {
                        keCommunicationDetailsType.getPhone().add(phone);
                    }
                }
            }
            /* Populate Fax */
            if (null != bkHarmContactType.getCommunicationDetails().getFax()
                    && !bkHarmContactType.getCommunicationDetails().getFax()
                    .isEmpty()) {
                keCommunicationDetailsType = getObject(
                        PICommunicationDetailsType.class,
                        keCommunicationDetailsType);
                for (String fax : bkHarmContactType.getCommunicationDetails().getFax()) {
                    if (!CBKFeedUtil.isEmpty(fax)) {
                        keCommunicationDetailsType.getFax().add(fax);
                    }
                }
            }
            if (null != keCommunicationDetailsType) {
                keContactsType
                        .setCommunicationDetails(keCommunicationDetailsType);
            }

        }
        log.debug("[Method Exit][CBKCustomerHelper:populateContactCommunicationDetails]");
    }

    /**
     * Function to get StructuredAddress In this method street is populated with
     * last two lines from bk harm unstructured address line.
     *
     * @param bkHarmStructuredAddressType
     * @param bkHarmUnstructuredAddressType
     * @return
     */
    protected PISIStructuredAddressType getStructuredAddress(
            StructuredAddressType bkHarmStructuredAddressType,
            UnstructuredAddressType bkHarmUnstructuredAddressType) {
        log.debug("[Method Entry][CBKCustomerHelper:getStructuredAddress]");
        PISIStructuredAddressType keStructuredAddressType = null;
        if (null != bkHarmStructuredAddressType.getStreet()
                && !bkHarmStructuredAddressType.getStreet().isEmpty()) {
            keStructuredAddressType = getObject(
                    PISIStructuredAddressType.class, keStructuredAddressType);
            for (String structuredStreet : bkHarmStructuredAddressType.getStreet()) {
                if (!CBKFeedUtil.isEmpty(structuredStreet)) {
                    keStructuredAddressType.getStreet().add(structuredStreet);
                }
            }
        }
        if (!CBKFeedUtil.isEmpty(bkHarmStructuredAddressType.getCity())) {
            keStructuredAddressType = getObject(
                    PISIStructuredAddressType.class, keStructuredAddressType);
            keStructuredAddressType.setCity(bkHarmStructuredAddressType
                    .getCity());
        }
        if (!CBKFeedUtil.isEmpty(bkHarmStructuredAddressType.getState())) {
            keStructuredAddressType = getObject(
                    PISIStructuredAddressType.class, keStructuredAddressType);
            keStructuredAddressType.setState(bkHarmStructuredAddressType
                    .getState());
        }
        if (!CBKFeedUtil.isEmpty(bkHarmStructuredAddressType.getPostalCode())) {
            keStructuredAddressType = getObject(
                    PISIStructuredAddressType.class, keStructuredAddressType);
            keStructuredAddressType.setPostalCode(bkHarmStructuredAddressType
                    .getPostalCode());
        }
        if (null != bkHarmStructuredAddressType.getCountry()) {
            keStructuredAddressType = getObject(
                    PISIStructuredAddressType.class, keStructuredAddressType);
            PICountryCodeType keCountryCodeType = new PICountryCodeType();
            if (null != bkHarmStructuredAddressType.getCountry().getCode()
                    && bkHarmStructuredAddressType.getCountry().getCode()
                    .size() > 0
                    && null != bkHarmStructuredAddressType.getCountry()
                    .getCode().get(0)
                    && IBookingFeedConstants.EXPORT_BR_BK_HARM_COUNTRY_CODE_ISO
                    .equals(bkHarmStructuredAddressType.getCountry()
                            .getCode().get(0).getType())
                    && !CBKFeedUtil.isEmpty(bkHarmStructuredAddressType
                    .getCountry().getCode().get(0).getValue())) {
                keCountryCodeType.setType(PICountryCodeTypeValues.ISO);
                keCountryCodeType.setValue(bkHarmStructuredAddressType
                        .getCountry().getCode().get(0).getValue());

                if (!CBKFeedUtil.isEmpty(bkHarmStructuredAddressType
                        .getCountry().getName())) {
                    keCountryCodeType.setValue(bkHarmStructuredAddressType
                            .getCountry().getName());
                }
                keStructuredAddressType.setCountry(keCountryCodeType);

            }
        }

		/*
		 * Populate Street with last two lines of address line if the
		 * unstructured address line has more than 4 lines The First four lines
		 * of address line will be populated in the unstructured element address
		 * line.
		 */
        if (null != bkHarmUnstructuredAddressType
                && null != bkHarmUnstructuredAddressType.getAddressLine()
                && bkHarmUnstructuredAddressType.getAddressLine().size() > 4) {
            for (int i = 4; i < bkHarmUnstructuredAddressType.getAddressLine().size(); i++) {
                if (!CBKFeedUtil.isEmpty(bkHarmUnstructuredAddressType
                        .getAddressLine().get(i))) {
                    keStructuredAddressType.getStreet().add(
                            bkHarmUnstructuredAddressType.getAddressLine().get(
                                    i));
                }
                if (keStructuredAddressType.getStreet().size() == 2) {
                    break;
                }

            }

        }
        log.debug("[Method Exit][CBKCustomerHelper:getStructuredAddress]");
        return keStructuredAddressType;
    }

    /**
     * Function to get StructuredAddress
     *
     * @param bkHarmStructuredAddressType
     * @return
     */
    protected PISIStructuredAddressType getStructuredAddress(
            StructuredAddressType bkHarmStructuredAddressType) {
        log.debug("[Method Entry][CBKCustomerHelper:getStructuredAddress]");
        PISIStructuredAddressType keStructuredAddressType = null;
        if (null != bkHarmStructuredAddressType.getStreet()
                && !bkHarmStructuredAddressType.getStreet().isEmpty()) {
            keStructuredAddressType = getObject(
                    PISIStructuredAddressType.class, keStructuredAddressType);
            for (String structuredStreet : bkHarmStructuredAddressType.getStreet()) {
                if (!CBKFeedUtil.isEmpty(structuredStreet)) {
                    keStructuredAddressType.getStreet().add(structuredStreet);
                }
            }
        }
        if (!CBKFeedUtil.isEmpty(bkHarmStructuredAddressType.getCity())) {
            keStructuredAddressType = getObject(
                    PISIStructuredAddressType.class, keStructuredAddressType);
            keStructuredAddressType.setCity(bkHarmStructuredAddressType
                    .getCity());
        }
        if (!CBKFeedUtil.isEmpty(bkHarmStructuredAddressType.getState())) {
            keStructuredAddressType = getObject(
                    PISIStructuredAddressType.class, keStructuredAddressType);
            keStructuredAddressType.setState(bkHarmStructuredAddressType
                    .getState());
        }
        if (!CBKFeedUtil.isEmpty(bkHarmStructuredAddressType.getPostalCode())) {
            keStructuredAddressType = getObject(
                    PISIStructuredAddressType.class, keStructuredAddressType);
            keStructuredAddressType.setPostalCode(bkHarmStructuredAddressType
                    .getPostalCode());
        }
        if (null != bkHarmStructuredAddressType.getCountry()) {
            keStructuredAddressType = getObject(
                    PISIStructuredAddressType.class, keStructuredAddressType);
            PICountryCodeType keCountryCodeType = new PICountryCodeType();
            if (null != bkHarmStructuredAddressType.getCountry().getCode()
                    && bkHarmStructuredAddressType.getCountry().getCode()
                    .size() > 0
                    && null != bkHarmStructuredAddressType.getCountry()
                    .getCode().get(0)
                    && IBookingFeedConstants.EXPORT_BR_BK_HARM_COUNTRY_CODE_ISO
                    .equals(bkHarmStructuredAddressType.getCountry()
                            .getCode().get(0).getType())
                    && !CBKFeedUtil.isEmpty(bkHarmStructuredAddressType
                    .getCountry().getCode().get(0).getValue())) {
                keCountryCodeType.setType(PICountryCodeTypeValues.ISO);
                keCountryCodeType.setValue(bkHarmStructuredAddressType
                        .getCountry().getCode().get(0).getValue());

                if (!CBKFeedUtil.isEmpty(bkHarmStructuredAddressType
                        .getCountry().getName())) {
                    keCountryCodeType.setValue(bkHarmStructuredAddressType
                            .getCountry().getName());
                }
                keStructuredAddressType.setCountry(keCountryCodeType);

            }
        }
        log.debug("[Method Exit][CBKCustomerHelper:getStructuredAddress]");
        return keStructuredAddressType;
    }

    /**
     * Function to get UnstructuredAddress
     *
     * @param bkHarmUnstructuredAddressType
     * @return
     */
    protected PISIUnstructuredAddressType getUnstructuredAddress(
            UnstructuredAddressType bkHarmUnstructuredAddressType) {
        log.debug("[Method Entry][CBKCustomerHelper:getUnstructuredAddress]");
        PISIUnstructuredAddressType keUnstructuredAddressType = null;
        if (null != bkHarmUnstructuredAddressType.getAddressLine()
                && !bkHarmUnstructuredAddressType.getAddressLine().isEmpty()) {
            List<String> bkHarmAdressLineList = bkHarmUnstructuredAddressType
                    .getAddressLine();
            keUnstructuredAddressType = new PISIUnstructuredAddressType();
            for (String bkHarmAdressLine : bkHarmAdressLineList) {
                if (keUnstructuredAddressType.getAddressLine().size() < 4) {
                    keUnstructuredAddressType.getAddressLine().add(
                            bkHarmAdressLine);
                } else
                    break;
            }
        }
        log.debug("[Method Exit][CBKCustomerHelper:getUnstructuredAddress]");
        return keUnstructuredAddressType;
    }

    /**
     * Function to populate dimension types value
     *
     * @param measurementType
     */
    protected PIDimensionType getPIDimensionType(MeasurementType measurementType) {

        log.debug("[Method Entry][CBKCustomerHelper:getPIDimensionType]");
        PIDimensionType keDimensionType = null;
        PIDimensionUOMTypeValues keDimensionUOMTypeValues = null;
        if (null != measurementType) {
            if (null != measurementType.getUOM()
                    && null != measurementType.getValue()) {
                if (IBookingFeedConstants.EXPORT_BR_BK_HARM_EQUIPMENT_METER
                        .equals(measurementType.getUOM())) {
                    keDimensionUOMTypeValues = PIDimensionUOMTypeValues.METER;
                } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_EQUIPMENT_FEET
                        .equals(measurementType.getUOM())) {
                    keDimensionUOMTypeValues = PIDimensionUOMTypeValues.FEET;
                }
                if (null != keDimensionUOMTypeValues) {
                    keDimensionType = new PIDimensionType();
                    keDimensionType.setUOM(keDimensionUOMTypeValues);
                    try {
                        keDimensionType.setValue(new BigDecimal(measurementType
                                .getValue()));
                    } catch (Exception ex) {
                        log.error("Exception caught inside CBookingCustomerProcessor:getPIDimensionType "
                                + CIntegratorUtil.getStackTrace(ex));
                    }
                }
            }
        }
        log.debug("[Method Exit][CBKCustomerHelper:getPIDimensionType]");
        return keDimensionType;

    }

}
