package com.inttra.mercury.bkfeed.processor;

import com.inttra.mercury.bkfeed.util.CBKFeedUtil;
import com.inttra.mercury.common.schema.bkws.core.v1.CommunicationDetailsType;
import com.inttra.mercury.common.schema.bkws.core.v1.MeasurementType;
import com.inttra.mercury.common.schema.bkws.core.v1.OutOfGaugeDetailsType;
import com.inttra.mercury.common.schema.bkws.core.v1.StructuredAddressType;
import com.inttra.mercury.common.schema.bkws.core.v1.UnstructuredAddressType;
import com.inttra.mercury.common.schema.shared.v3.StringAttributeTypeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PICommunicationDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PICountryCodeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PICountryCodeTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIDimensionType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIDimensionUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIOutOfGaugeDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIPartyIdentifierType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIPartyIdentifierTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIStructuredAddressType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIUnstructuredAddressType;
import com.inttra.mercury.common.util.CIntegratorUtil;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.util.List;

/**
 * This helper class is used to populate common elements
 *
 * @author sni002
 */
@Slf4j
public class CBookingCarrierHelper {
    /**
     * Function to populate CommunicationDetails
     *
     * @param keCommunicationDetailsType
     * @param bkHarmCommunicationDetailsType
     */
    public static PICommunicationDetailsType populateCommunicationDetails(
            PICommunicationDetailsType keCommunicationDetailsType,
            CommunicationDetailsType bkHarmCommunicationDetailsType) {
        log.debug("[Method Entry][CBookingCarrierHelper:populateCommunicationDetails]");

        if (null != bkHarmCommunicationDetailsType.getEmail() && !bkHarmCommunicationDetailsType.getEmail().isEmpty()) {
            for (String bkHarmEmail : bkHarmCommunicationDetailsType.getEmail()) {
                if (!CBKFeedUtil.isEmpty(bkHarmEmail)) {
                    keCommunicationDetailsType.getEmail().add(bkHarmEmail);
                }
            }
        }
        if (null != bkHarmCommunicationDetailsType.getFax() && !bkHarmCommunicationDetailsType.getFax().isEmpty()) {
            for (String bkHarmFax : bkHarmCommunicationDetailsType.getFax()) {
                if (!CBKFeedUtil.isEmpty(bkHarmFax)) {
                    keCommunicationDetailsType.getFax().add(bkHarmFax);
                }
            }
        }
        if (null != bkHarmCommunicationDetailsType.getPhone() && !bkHarmCommunicationDetailsType.getPhone().isEmpty()) {
            for (String bkHarmPhone : bkHarmCommunicationDetailsType.getPhone()) {
                if (!CBKFeedUtil.isEmpty(bkHarmPhone)) {
                    keCommunicationDetailsType.getPhone().add(bkHarmPhone);
                }
            }
        }
        log.debug("[Method Exit][CBookingCarrierHelper:populateCommunicationDetails]");
        return keCommunicationDetailsType;

    }

    /**
     * Function to populate OutOfGuageDetails
     */
    public static PIOutOfGaugeDetailsType getOutOfGuageDetails(
            OutOfGaugeDetailsType bkHarmOutOfGaugeDetailsType) {
        log
                .debug("[Method Entry][CBookingCarrierHelper:populateOutOfGaugeDetails]");
        PIOutOfGaugeDetailsType keOutOfGaugeDetailsType = null;
        if (null != bkHarmOutOfGaugeDetailsType.getLength()) {
            PIDimensionType keDimensionTypeLength = getOutOfGaugeDetailsLength(bkHarmOutOfGaugeDetailsType.getLength());
            if (null != keDimensionTypeLength) {
                keOutOfGaugeDetailsType = getObject(PIOutOfGaugeDetailsType.class, keOutOfGaugeDetailsType);
                keOutOfGaugeDetailsType.setLength(keDimensionTypeLength);
            }
        }
        if (null != bkHarmOutOfGaugeDetailsType.getHeight()) {
            PIDimensionType keDimensionTypeHeight = getOutOfGaugeDetailsHeight(bkHarmOutOfGaugeDetailsType.getHeight());
            if (null != keDimensionTypeHeight) {
                keOutOfGaugeDetailsType = getObject(PIOutOfGaugeDetailsType.class, keOutOfGaugeDetailsType);
                keOutOfGaugeDetailsType.setHeight(keDimensionTypeHeight);
            }
        }

        if (null != bkHarmOutOfGaugeDetailsType.getWidth()) {
            PIDimensionType keDimensionTypeWidth = getOutOfGaugeDetailsWidth(bkHarmOutOfGaugeDetailsType.getWidth());
            if (null != keDimensionTypeWidth) {
                keOutOfGaugeDetailsType = getObject(PIOutOfGaugeDetailsType.class, keOutOfGaugeDetailsType);
                keOutOfGaugeDetailsType.setWidth(keDimensionTypeWidth);
            }
        }

        log
                .debug("[Method Exit][CBookingCarrierHelper:populateOutOfGaugeDetails]");
        return keOutOfGaugeDetailsType;
    }


    public static PIDimensionType getOutOfGaugeDetailsLength(MeasurementType lengthMeasurementType) {
        log.debug("[Method Entry][CBookingCarrierHelper:populateEquipmentOutOfGaugeDetailsLength]");
        PIDimensionType keDimensionTypeLength = null;
        if (!CBKFeedUtil.isEmpty(lengthMeasurementType.getUOM())
                && !CBKFeedUtil.isEmpty(lengthMeasurementType.getValue())) {
            if (IBookingFeedConstants.EXPORT_BC_BK_HARM_EQUIPMENT_METER
                    .equals(lengthMeasurementType.getUOM())) {
                keDimensionTypeLength = getObject(PIDimensionType.class, keDimensionTypeLength);
                keDimensionTypeLength.setUOM(PIDimensionUOMTypeValues.METER);
            } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_EQUIPMENT_FEET
                    .equals(lengthMeasurementType.getUOM())) {
                keDimensionTypeLength = getObject(PIDimensionType.class, keDimensionTypeLength);
                keDimensionTypeLength.setUOM(PIDimensionUOMTypeValues.FEET);
            }
            if (null != keDimensionTypeLength && null != keDimensionTypeLength.getUOM()) {
                try {
                    keDimensionTypeLength.setValue(new BigDecimal(lengthMeasurementType
                            .getValue()));
                } catch (Exception e) {
                    log.error("Exception in populateEquipmentOutOfGaugeDetailsLength :" + CIntegratorUtil.getStackTrace(e));
                }
            }
        }
        log.debug("[Method Exit][CBookingCarrierHelper:populateEquipmentOutOfGaugeDetailsLength]");
        return keDimensionTypeLength;
    }


    public static PIDimensionType getOutOfGaugeDetailsHeight(MeasurementType HeightMeasurementType) {
        log.debug("[Method Entry][CBookingCarrierHelper:populateEquipmentOutOfGaugeDetailsHeight]");
        PIDimensionType keDimensionTypeHeight = null;
        if (!CBKFeedUtil.isEmpty(HeightMeasurementType.getUOM())
                && !CBKFeedUtil.isEmpty(HeightMeasurementType.getValue())) {
            if (IBookingFeedConstants.EXPORT_BC_BK_HARM_EQUIPMENT_METER
                    .equals(HeightMeasurementType.getUOM())) {
                keDimensionTypeHeight = getObject(PIDimensionType.class, keDimensionTypeHeight);
                keDimensionTypeHeight.setUOM(PIDimensionUOMTypeValues.METER);
            } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_EQUIPMENT_FEET
                    .equals(HeightMeasurementType.getUOM())) {
                keDimensionTypeHeight = getObject(PIDimensionType.class, keDimensionTypeHeight);
                keDimensionTypeHeight.setUOM(PIDimensionUOMTypeValues.FEET);
            }
            if (null != keDimensionTypeHeight && null != keDimensionTypeHeight.getUOM()) {
                try {
                    keDimensionTypeHeight.setValue(new BigDecimal(HeightMeasurementType
                            .getValue()));
                } catch (Exception e) {
                    log.error("Exception in populateEquipmentOutOfGaugeDetailsHeight :" + CIntegratorUtil.getStackTrace(e));
                }
            }
        }
        log.debug("[Method Exit][CBookingCarrierHelper:populateEquipmentOutOfGaugeDetailsHeight]");
        return keDimensionTypeHeight;
    }

    public static PIDimensionType getOutOfGaugeDetailsWidth(MeasurementType WidthMeasurementType) {
        log.debug("[Method Entry][CBookingCarrierHelper:populateEquipmentOutOfGaugeDetailsWidth]");
        PIDimensionType keDimensionTypeWidth = null;
        if (!CBKFeedUtil.isEmpty(WidthMeasurementType.getUOM())
                && !CBKFeedUtil.isEmpty(WidthMeasurementType.getValue())) {
            if (IBookingFeedConstants.EXPORT_BC_BK_HARM_EQUIPMENT_METER
                    .equals(WidthMeasurementType.getUOM())) {
                keDimensionTypeWidth = getObject(PIDimensionType.class, keDimensionTypeWidth);
                keDimensionTypeWidth.setUOM(PIDimensionUOMTypeValues.METER);
            } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_EQUIPMENT_FEET
                    .equals(WidthMeasurementType.getUOM())) {
                keDimensionTypeWidth = getObject(PIDimensionType.class, keDimensionTypeWidth);
                keDimensionTypeWidth.setUOM(PIDimensionUOMTypeValues.FEET);
            }
            if (null != keDimensionTypeWidth && null != keDimensionTypeWidth.getUOM()) {
                try {
                    keDimensionTypeWidth.setValue(new BigDecimal(WidthMeasurementType
                            .getValue()));
                } catch (Exception e) {
                    log.error("Exception in populateEquipmentOutOfGaugeDetailsWidth :" + CIntegratorUtil.getStackTrace(e));
                }
            }
        }
        log.debug("[Method Exit][CBookingCarrierHelper:populateEquipmentOutOfGaugeDetailsWidth]");
        return keDimensionTypeWidth;
    }

    /**
     * Function to get UnstructuredAddress
     *
     * @param bkHarmUnstructuredAddressType
     * @return
     */
    public static PISIUnstructuredAddressType getUnstructuredAddress(
            UnstructuredAddressType bkHarmUnstructuredAddressType) {
        log.debug("[Method Entry][CBookingCarrierHelper:getUnstructuredAddress]");
        PISIUnstructuredAddressType keUnstructuredAddressType = null;
        if (null != bkHarmUnstructuredAddressType.getAddressLine()
                && !bkHarmUnstructuredAddressType.getAddressLine().isEmpty()) {
            List<String> bkHarmAdressLineList = bkHarmUnstructuredAddressType
                    .getAddressLine();
            keUnstructuredAddressType = new PISIUnstructuredAddressType();
            for (String bkHarmAdressLine : bkHarmAdressLineList) {
                if (keUnstructuredAddressType.getAddressLine().size() < 4) {
                    keUnstructuredAddressType.getAddressLine()
                            .add(bkHarmAdressLine);
                } else
                    break;
            }
        }
        log.debug("[Method Exit][CBookingCarrierHelper:getUnstructuredAddress]");
        return keUnstructuredAddressType;
    }


    /**
     * Function to get StructuredAddress
     *
     * @param bkHarmStructuredAddressType
     * @return
     */
    public static PISIStructuredAddressType getStructuredAddress(
            StructuredAddressType bkHarmStructuredAddressType) {
        log.debug("[Method Entry][CBookingCarrierHelper:getStructuredAddress]");
        PISIStructuredAddressType keStructuredAddressType = null;
        if (null != bkHarmStructuredAddressType.getStreet() && !bkHarmStructuredAddressType.getStreet().isEmpty()) {
            keStructuredAddressType = getObject(PISIStructuredAddressType.class, keStructuredAddressType);
            List<String> structuredStreetList = bkHarmStructuredAddressType.getStreet();
            for (String structuredStreet : structuredStreetList) {
                if (!CBKFeedUtil.isEmpty(structuredStreet)) {
                    keStructuredAddressType.getStreet().add(structuredStreet);
                }
            }
        }
        if (!CBKFeedUtil.isEmpty(bkHarmStructuredAddressType.getCity())) {
            keStructuredAddressType = getObject(PISIStructuredAddressType.class, keStructuredAddressType);
            keStructuredAddressType.setCity(bkHarmStructuredAddressType
                    .getCity());
        }
        if (!CBKFeedUtil.isEmpty(bkHarmStructuredAddressType.getState())) {
            keStructuredAddressType = getObject(PISIStructuredAddressType.class, keStructuredAddressType);
            keStructuredAddressType.setState(bkHarmStructuredAddressType
                    .getState());
        }
        if (!CBKFeedUtil.isEmpty(bkHarmStructuredAddressType.getPostalCode())) {
            keStructuredAddressType = getObject(PISIStructuredAddressType.class, keStructuredAddressType);
            keStructuredAddressType.setPostalCode(bkHarmStructuredAddressType
                    .getPostalCode());
        }
        if (null != bkHarmStructuredAddressType.getCountry()) {
            keStructuredAddressType = getObject(PISIStructuredAddressType.class, keStructuredAddressType);
            PICountryCodeType keCountryCodeType = new PICountryCodeType();
            if (null != bkHarmStructuredAddressType.getCountry().getCode()
                    && bkHarmStructuredAddressType.getCountry().getCode()
                    .size() > 0
                    && null != bkHarmStructuredAddressType.getCountry()
                    .getCode().get(0)
                    && IBookingFeedConstants.EXPORT_BC_BK_HARM_LOCATION_COUNTRY_CODE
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

        log.debug("[Method Exit][CBookingCarrierHelper:getStructuredAddress]");
        return keStructuredAddressType;
    }

    /**
     * Function to get StructuredAddress
     *
     * @param bkHarmStructuredAddressType
     * @return
     */
    public static PISIStructuredAddressType getStructuredAddress(
            StructuredAddressType bkHarmStructuredAddressType, UnstructuredAddressType bkHarmUnstructuredAddressType) {
        log.debug("[Method Entry][CBookingCarrierHelper:getStructuredAddress]");
        PISIStructuredAddressType keStructuredAddressType = null;
        if (null != bkHarmStructuredAddressType.getStreet() && !bkHarmStructuredAddressType.getStreet().isEmpty()) {
            keStructuredAddressType = getObject(PISIStructuredAddressType.class, keStructuredAddressType);
            List<String> structuredStreetList = bkHarmStructuredAddressType.getStreet();
            for (String structuredStreet : structuredStreetList) {
                if (!CBKFeedUtil.isEmpty(structuredStreet)) {
                    keStructuredAddressType.getStreet().add(structuredStreet);
                }
            }
        }
        if (!CBKFeedUtil.isEmpty(bkHarmStructuredAddressType.getCity())) {
            keStructuredAddressType = getObject(PISIStructuredAddressType.class, keStructuredAddressType);
            keStructuredAddressType.setCity(bkHarmStructuredAddressType
                    .getCity());
        }
        if (!CBKFeedUtil.isEmpty(bkHarmStructuredAddressType.getState())) {
            keStructuredAddressType = getObject(PISIStructuredAddressType.class, keStructuredAddressType);
            keStructuredAddressType.setState(bkHarmStructuredAddressType
                    .getState());
        }
        if (!CBKFeedUtil.isEmpty(bkHarmStructuredAddressType.getPostalCode())) {
            keStructuredAddressType = getObject(PISIStructuredAddressType.class, keStructuredAddressType);
            keStructuredAddressType.setPostalCode(bkHarmStructuredAddressType
                    .getPostalCode());
        }
        if (null != bkHarmStructuredAddressType.getCountry()) {
            keStructuredAddressType = getObject(PISIStructuredAddressType.class, keStructuredAddressType);
            PICountryCodeType keCountryCodeType = new PICountryCodeType();
            if (null != bkHarmStructuredAddressType.getCountry().getCode()
                    && bkHarmStructuredAddressType.getCountry().getCode()
                    .size() > 0
                    && null != bkHarmStructuredAddressType.getCountry()
                    .getCode().get(0)
                    && IBookingFeedConstants.EXPORT_BC_BK_HARM_LOCATION_COUNTRY_CODE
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

				/* Populate Street with last two lines of address line
                 * if the unstructured address line has more than 4 lines
				 * The First four lines of address line will be populated in the
				 * unstructured element address line.
				 */
        if (null != bkHarmUnstructuredAddressType && null != bkHarmUnstructuredAddressType.getAddressLine()
                && bkHarmUnstructuredAddressType.getAddressLine().size() > 4) {
            for (int i = 4; i < bkHarmUnstructuredAddressType.getAddressLine().size(); i++) {
                if (!CBKFeedUtil.isEmpty(bkHarmUnstructuredAddressType.getAddressLine().get(i))) {
                    keStructuredAddressType.getStreet().add(bkHarmUnstructuredAddressType.getAddressLine().get(i));
                }
                if (keStructuredAddressType.getStreet().size() == 2) {
                    break;
                }

            }

        }

        log.debug("[Method Exit][CBookingCarrierHelper:getStructuredAddress]");
        return keStructuredAddressType;
    }

    /**
     * Function to populate Party Identifier
     *
     * @param bkHarmPartyIdentifierList
     * @return
     */
    public static PIPartyIdentifierType populatePartyIdentifier(
            List<StringAttributeTypeType> bkHarmPartyIdentifierList) {

        PIPartyIdentifierType kePartyIdentifierType = null;
        for (StringAttributeTypeType bkHarmPartyIdentifier : bkHarmPartyIdentifierList) {
            if (!CBKFeedUtil.isEmpty(bkHarmPartyIdentifier.getType())
                    && !CBKFeedUtil.isEmpty(bkHarmPartyIdentifier.getValue())) {
                if (IBookingFeedConstants.EXPORT_BC_BK_HARM_PARTY_IDENTIFIER_INTTRA_COMPANY_ID
                        .equals(bkHarmPartyIdentifier.getType())) {
                    kePartyIdentifierType = new PIPartyIdentifierType();
                    kePartyIdentifierType
                            .setType(PIPartyIdentifierTypeValues.INTTRA_COMPANY_ID);
                    kePartyIdentifierType
                            .setValue(bkHarmPartyIdentifier.getValue());
                }
            }
        }
        return kePartyIdentifierType;
    }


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

}
