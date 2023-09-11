package com.inttra.mercury.bkfeed.processor;

import com.inttra.mercury.bkfeed.util.CBKFeedUtil;
import com.inttra.mercury.common.schema.bkws.core.v1.CommentsType;
import com.inttra.mercury.common.schema.bkws.core.v1.CommunicationDetailsType;
import com.inttra.mercury.common.schema.bkws.core.v1.ContactType;
import com.inttra.mercury.common.schema.bkws.core.v1.ContactsType;
import com.inttra.mercury.common.schema.bkws.core.v1.DateType;
import com.inttra.mercury.common.schema.bkws.core.v1.EquipmentHaulageType;
import com.inttra.mercury.common.schema.bkws.core.v1.EquipmentType;
import com.inttra.mercury.common.schema.bkws.core.v1.HaulagePointType;
import com.inttra.mercury.common.schema.bkws.core.v1.MeasurementType;
import com.inttra.mercury.common.schema.bkws.core.v1.PartyType;
import com.inttra.mercury.common.schema.bkws.core.v1.ReeferDetailsType;
import com.inttra.mercury.common.schema.bkws.core.v1.StructuredAddressType;
import com.inttra.mercury.common.schema.bkws.core.v1.UnstructuredAddressType;
import com.inttra.mercury.common.schema.shared.v3.StringAttributeTypeType;
import com.inttra.mercury.common.schema.visibility.core.v1.AirFlowUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.EquipmentSupplierTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.HaulageTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.IndicatorTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.TemperatureUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIAddressType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIAirFlowType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKEquipCommentTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKEquipmentCommentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKServiceTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBREquipHaulageType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBREquipReeferDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBREquipmentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBREquipmentsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHaulageDateType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHaulageDateTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHaulagePartyType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHaulagePartyTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHaulagePointType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRReeferPartiesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRReeferPartyType;
import com.inttra.mercury.common.schema.visibility.export.v1.PICommunicationDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIDateFormatValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEquipmentCodeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEquipmentCodeTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEquipmentContactType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEquipmentContactTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEquipmentContactsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEquipmentTypeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIPartyIdentifierType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIPartyIdentifierTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIStructuredAddressType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIUnstructuredAddressType;
import com.inttra.mercury.common.schema.visibility.export.v1.PITemperatureType;
import com.inttra.mercury.common.util.CIntegratorUtil;
import com.inttra.mercury.common.util.CUtil;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.util.List;

/**
 * Class to populate equipment details common to Booking and SO requests
 *
 * @author srh002
 * @version last updated : Jul 7, 2013
 * @since Jul 7,2013
 */
@Slf4j
public abstract class CBKCustomerEquipmentBuilder {


    protected final int MAX_LENGTH = 1024;

    protected abstract PIBREquipmentsType getEquipment(
            List<EquipmentType> bkHarmEquipmentTypeList);


    /**
     * Function to populate Equipment
     *
     * @param keBREquipmentsType
     * @param bkHarmEquipmentTypeList
     */

    /**
     * Function to populate Equipment Count
     *
     * @param keBREquipmentType
     * @param bkHarmEquipmentType
     */
    protected void populateEquipmentCount(PIBREquipmentType keBREquipmentType,
                                          EquipmentType bkHarmEquipmentType) {

        log.debug("[Method Entry][CBKCustomerEquipmentBuilder:populateEquipmentCount]");
        if (!CBKFeedUtil.isEmpty(bkHarmEquipmentType.getEquipmentCount())) {
            try {
                keBREquipmentType.setEquipmentCount(Integer
                        .parseInt(bkHarmEquipmentType.getEquipmentCount()));
            } catch (NumberFormatException e) {
                log.error("Exception in populateEquipmentCount()"
                        + e.getMessage());
            }
        }
        log.debug("[Method Entry][CBKCustomerEquipmentBuilder:populateEquipmentCount]");
    }

    /**
     * Function to populate EquipmentIdentifier
     *
     * @param keBREquipmentType
     * @param bkHarmEquipmentType
     */
    protected void populateEquipmentIdentifier(
            PIBREquipmentType keBREquipmentType,
            EquipmentType bkHarmEquipmentType) {

        log.debug("[Method Entry][CBKCustomerEquipmentBuilder:populateEquipmentIdentifier]");
        com.inttra.mercury.common.schema.bkws.core.v1.EquipmentIdentifierType bkHarmEquipmentIdentifier = bkHarmEquipmentType
                .getEquipmentIdentifier();
        if (null != bkHarmEquipmentIdentifier) {
            if (!CBKFeedUtil.isEmpty(bkHarmEquipmentIdentifier.getActual())
                    && !CBKFeedUtil.isEmpty(bkHarmEquipmentIdentifier
                    .getValue())) {
                com.inttra.mercury.common.schema.visibility.core.v1.EquipmentIdentifierType equipmentIdentifierType = new com.inttra.mercury.common.schema.visibility.core.v1.EquipmentIdentifierType();
                if (IBookingFeedConstants.EXPORT_BR__BK_HARM_TRUE
                        .equals(bkHarmEquipmentIdentifier.getActual())) {
                    equipmentIdentifierType.setActual(IndicatorTypeValues.TRUE);
                } else {
                    equipmentIdentifierType
                            .setActual(IndicatorTypeValues.FALSE);
                }
                if (null != equipmentIdentifierType.getActual()) {
                    equipmentIdentifierType.setValue(bkHarmEquipmentIdentifier
                            .getValue());
                    keBREquipmentType
                            .setEquipmentIdentifier(equipmentIdentifierType);
                }
            }
        }
        log.debug("[Method Exit][CBKCustomerEquipmentBuilder:populateEquipmentIdentifier]");

    }

    /**
     * Function to populate EquipmentSizeType
     *
     * @param keBREquipmentType
     * @param bkHarmEquipmentType
     */
    protected void populateEquipmentSizeType(
            PIBREquipmentType keBREquipmentType,
            EquipmentType bkHarmEquipmentType) {

        log.debug("[Method Entry][CBKCustomerEquipmentBuilder:populateEquipmentSizeType]");
        if (null != bkHarmEquipmentType.getEquipmentSizeType()) {
            List<StringAttributeTypeType> bkHarmEquipmentSizeTypeCodeList = bkHarmEquipmentType
                    .getEquipmentSizeType().getCode();
            if (null != bkHarmEquipmentSizeTypeCodeList
                    && bkHarmEquipmentSizeTypeCodeList.size() > 0
                    && !CBKFeedUtil.isEmpty(bkHarmEquipmentType
                    .getEquipmentSizeType().getDescription())) {
                PIEquipmentTypeType keEquipmentTypeType = new PIEquipmentTypeType();
                for (StringAttributeTypeType bkHarmEquipmentSizeTypeCode : bkHarmEquipmentSizeTypeCodeList) {
                    if (!CBKFeedUtil.isEmpty(bkHarmEquipmentSizeTypeCode
                            .getType())
                            && null != bkHarmEquipmentSizeTypeCode.getValue()) {
                        PIEquipmentCodeType keEquipmentCodeType = new PIEquipmentCodeType();
                        keEquipmentCodeType
                                .setValue(bkHarmEquipmentSizeTypeCode
                                        .getValue());
                        if (IBookingFeedConstants.EXPORT_BR_BK_HARM_EQUIPMENT_CODE_ISO
                                .equals(bkHarmEquipmentSizeTypeCode.getType())) {
                            keEquipmentCodeType
                                    .setType(PIEquipmentCodeTypeValues.ISO);
                        }
                        keEquipmentTypeType.setCode(keEquipmentCodeType);
                        keEquipmentTypeType.setDescription(bkHarmEquipmentType
                                .getEquipmentSizeType().getDescription());
                    }
                }

                keBREquipmentType.setEquipmentSizeType(keEquipmentTypeType);
            }
        }

        log.debug("[Method Exit][CBKCustomerEquipmentBuilder:populateEquipmentSizeType]");
    }

    /**
     * Function to populate EquipmentSupplier
     *
     * @param keBREquipmentType
     * @param bkHarmEquipmentType
     */
    protected void populateEquipmentSupplier(
            PIBREquipmentType keBREquipmentType,
            EquipmentType bkHarmEquipmentType) {

        log.debug("[Method Entry][CBKCustomerEquipmentBuilder:populateEquipmentSupplier]");
        String bkHarmEquipmentSupplier = bkHarmEquipmentType
                .getEquipmentSupplier();
        if (!CBKFeedUtil.isEmpty(bkHarmEquipmentSupplier)) {
            if (IBookingFeedConstants.EXPORT_BR_BK_HARM_SHIPPER_SUPPLIED
                    .equals(bkHarmEquipmentSupplier)) {
                keBREquipmentType
                        .setEquipmentSupplier(EquipmentSupplierTypeValues.SHIPPER_SUPPLIED);
            } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_CARRIER_SUPPLIED
                    .equals(bkHarmEquipmentSupplier)) {
                keBREquipmentType
                        .setEquipmentSupplier(EquipmentSupplierTypeValues.CARRIER_SUPPLIED);
            }
        }
        log.debug("[Method Exit][CBKCustomerEquipmentBuilder:populateEquipmentSupplier]");
    }

    /**
     * Function to populate ServiceType
     *
     * @param keBREquipmentType
     * @param bkHarmEquipmentType
     */

    protected void populateServiceType(PIBREquipmentType keBREquipmentType,
                                       EquipmentType bkHarmEquipmentType) {

        log.debug("[Method Entry][CBKCustomerEquipmentBuilder:populateServiceType]");
        String bkHarmServiceType = bkHarmEquipmentType.getServiceType();
        if (!CBKFeedUtil.isEmpty(bkHarmServiceType)) {
            if (IBookingFeedConstants.EXPORT_BR_BK_HARM_EQUIPMENT_SERVICE_TYPE_FCLFCL
                    .equals(bkHarmServiceType)) {
                keBREquipmentType.setServiceType(PIBKServiceTypeValues.FCLFCL);
            } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_EQUIPMENT_SERVICE_TYPE_FCLLCL
                    .equals(bkHarmServiceType)) {
                keBREquipmentType.setServiceType(PIBKServiceTypeValues.FCLLCL);
            }
        }
        log.debug("[Method Exit][CBKCustomerEquipmentBuilder:populateServiceType]");
    }

    /**
     * Function to populate EquipmentComments
     *
     * @param keBREquipmentType
     * @param bkHarmEquipmentType
     */

    protected void populateEquipmentComments(
            PIBREquipmentType keBREquipmentType,
            EquipmentType bkHarmEquipmentType) {

        log.debug("[Method Entry][CBKCustomerEquipmentBuilder:populateEquipmentComments]");
        CommentsType bkHarmCommentsType = bkHarmEquipmentType.getComments();
        if (null != bkHarmCommentsType) {
            if (null != bkHarmCommentsType.getComment()
                    && bkHarmCommentsType.getComment().size() > 0) {
                PIBKEquipmentCommentType keBKEquipmentCommentType = new PIBKEquipmentCommentType();
                populateEquipmentComment(keBKEquipmentCommentType,
                        bkHarmCommentsType.getComment());
                keBREquipmentType.setComments(keBKEquipmentCommentType);
            }
        }
        log.debug("[Method Exit][CBKCustomerEquipmentBuilder:populateEquipmentComments]");
    }

    /**
     * Function to populate Equipment Comment
     *
     * @param keBKEquipmentCommentType
     * @param bkHarmEquipmentCommentList
     */
    private void populateEquipmentComment(
            PIBKEquipmentCommentType keBKEquipmentCommentType,
            List<StringAttributeTypeType> bkHarmEquipmentCommentList) {

        log.debug("[Method Entry][CBKCustomerEquipmentBuilder:populateEquipmentComment]");
        StringBuilder equipmentComments = null;
        final String DELIMITER = " ";
        for (StringAttributeTypeType bkHarmEquipmentComment : bkHarmEquipmentCommentList) {
            if (!CBKFeedUtil.isEmpty(bkHarmEquipmentComment.getValue())
                    && !CBKFeedUtil.isEmpty(bkHarmEquipmentComment.getType())) {

                if (IBookingFeedConstants.EXPORT_BR_BK_HARM_EQUIPMENT_COMMENTS
                        .equals(bkHarmEquipmentComment.getType())) {
                    if (null == equipmentComments) {
                        equipmentComments = new StringBuilder();
                    } else {
                        equipmentComments.append(DELIMITER);
                    }
                    equipmentComments.append(bkHarmEquipmentComment.getValue());
                }

            }
        }
        if (null != equipmentComments) {
            keBKEquipmentCommentType
                    .setType(PIBKEquipCommentTypeValues.EQUIPMENT_COMMENTS);
            String equipmentCommentsString = CBKFeedUtil.subString(
                    equipmentComments.toString(), MAX_LENGTH);
            keBKEquipmentCommentType.setValue(equipmentCommentsString);
        }

        log.debug("[Method Exit][CBKCustomerEquipmentBuilder:populateEquipmentComment]");
    }

    /**
     * Function to populate ReeferDetails
     *
     * @param keBREquipmentType
     * @param bkHarmEquipmentType
     */

    protected void populateReeferDetails(PIBREquipmentType keBREquipmentType,
                                         EquipmentType bkHarmEquipmentType) {

        log.debug("[Method Entry][CBKCustomerEquipmentBuilder:populateReeferDetails]");

        if (null != bkHarmEquipmentType.getReeferDetails()) {
            ReeferDetailsType bkHarmReeferDetails = bkHarmEquipmentType
                    .getReeferDetails();
            PIBREquipReeferDetailsType keBREquipReeferDetailsType = null;
            PITemperatureType keTemperatureType = getTemperature(bkHarmReeferDetails);
            if (null != keTemperatureType) {
                keBREquipReeferDetailsType = getObject(
                        PIBREquipReeferDetailsType.class,
                        keBREquipReeferDetailsType);
                keBREquipReeferDetailsType.setTemperature(keTemperatureType);
            }
            PIAirFlowType keAirFlowType = getAirFlow(bkHarmReeferDetails);
            if (null != keAirFlowType) {
                keBREquipReeferDetailsType = getObject(
                        PIBREquipReeferDetailsType.class,
                        keBREquipReeferDetailsType);
                keBREquipReeferDetailsType.setAirFlow(keAirFlowType);
            }
            String temperatureControlInstructions = getTemperatureControlInstructions(bkHarmReeferDetails);
            if (null != temperatureControlInstructions) {
                keBREquipReeferDetailsType = getObject(
                        PIBREquipReeferDetailsType.class,
                        keBREquipReeferDetailsType);
                keBREquipReeferDetailsType
                        .setTemperatureControlInstructions(temperatureControlInstructions);
            }
            if (null != bkHarmEquipmentType.getEquipmentHaulage()) {
                if (null != bkHarmEquipmentType.getEquipmentHaulage()
                        .getHaulagePoint()
                        && !bkHarmEquipmentType.getEquipmentHaulage()
                        .getHaulagePoint().isEmpty()) {
                    List<HaulagePointType> haulagePointTypeList = bkHarmEquipmentType.getEquipmentHaulage().getHaulagePoint();
                    for (HaulagePointType haulagePointType : haulagePointTypeList) {
                        if (null != haulagePointType.getHaulageAddress()) {
                            PartyType haulageAddress = haulagePointType.getHaulageAddress();
                            if (null != haulageAddress.getRole()) {
                                if (IBookingFeedConstants.EXPORT_BR_BK_HARM_REEFER_SUBCONTRACTOR
                                        .equals(haulageAddress.getRole())) {
                                    PIBRReeferPartiesType keBRReeferPartiesType = getReeferParties(haulageAddress);
                                    if (null != keBRReeferPartiesType) {
                                        keBREquipReeferDetailsType = getObject(
                                                PIBREquipReeferDetailsType.class,
                                                keBREquipReeferDetailsType);
                                        keBREquipReeferDetailsType
                                                .setReeferParties(keBRReeferPartiesType);
                                    }
                                } else
                                    continue; //Only SUBCONTRACTOR needs to be mapped for ReeferParty Role
                            }

                        }
                    }
                }
            }
            if (null != keBREquipReeferDetailsType) {
                keBREquipmentType.setReeferDetails(keBREquipReeferDetailsType);
            }
        }
        log.debug("[Method Exit][CBKCustomerEquipmentBuilder:populateReeferDetails]");

    }

    /**
     * Function to get Temperature
     *
     * @param bkHarmReeferDetails
     * @return
     */

    private PITemperatureType getTemperature(
            ReeferDetailsType bkHarmReeferDetails) {

        log.debug("[Method Entry][CBKCustomerEquipmentBuilder:getTemperature]");
        PITemperatureType keTemperatureType = null;
        if (null != bkHarmReeferDetails.getTemperature()) {
            MeasurementType bkHarmTemperature = bkHarmReeferDetails
                    .getTemperature();
            if (!CBKFeedUtil.isEmpty(bkHarmTemperature.getUOM())
                    && !CBKFeedUtil.isEmpty(bkHarmTemperature.getValue())) {
                keTemperatureType = new PITemperatureType();
                if (IBookingFeedConstants.EXPORT_BR_BK_HARM_TEMP_CEL
                        .equals(bkHarmTemperature.getUOM())) {
                    keTemperatureType.setUOM(TemperatureUOMTypeValues.CEL);
                } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_TEMP_FAH
                        .equals(bkHarmTemperature.getUOM())) {
                    keTemperatureType.setUOM(TemperatureUOMTypeValues.FAH);
                }
                try {
                    keTemperatureType.setValue(new BigDecimal(bkHarmTemperature
                            .getValue()));
                } catch (Exception ex) {
                    log.error("Exception caught inside CBKCustomerEquipmentBuilder:getTemperature "
                            + CIntegratorUtil.getStackTrace(ex));
                }

            }
        }
        log.debug("[Method Exit][CBKCustomerEquipmentBuilder:getTemperature]");
        return keTemperatureType;
    }

    /**
     * Function to get AirFlow
     *
     * @param bkHarmReeferDetails
     * @return
     */
    private PIAirFlowType getAirFlow(ReeferDetailsType bkHarmReeferDetails) {

        log.debug("[Method Entry][CBKCustomerEquipmentBuilder:getAirFlow]");
        PIAirFlowType keAirFlowType = null;
        if (null != bkHarmReeferDetails.getAirFlow()) {
            MeasurementType bkHarmMeasurementType = bkHarmReeferDetails
                    .getAirFlow();
            keAirFlowType = new PIAirFlowType();
            if (!CBKFeedUtil.isEmpty(bkHarmMeasurementType.getUOM())
                    && !CBKFeedUtil.isEmpty(bkHarmMeasurementType.getValue())) {
                if (IBookingFeedConstants.EXPORT_BR_BK_HARM_CFT
                        .equals(bkHarmMeasurementType.getUOM())) {
                    keAirFlowType.setUOM(AirFlowUOMTypeValues.CBF);
                } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_CBM
                        .equals(bkHarmMeasurementType.getUOM())) {
                    keAirFlowType.setUOM(AirFlowUOMTypeValues.CBM);
                }
                try {
                    keAirFlowType.setValue(new BigDecimal(bkHarmMeasurementType
                            .getValue()));
                } catch (Exception ex) {
                    log.error("Exception caught inside CBKCustomerEquipmentBuilder:getAirFlow"
                            + CUtil.getStackTrace(ex));
                }
            }

        }
        log.debug("[Method Exit][CBKCustomerEquipmentBuilder:getAirFlow]");
        return keAirFlowType;
    }

    /**
     * Function to get TemperatureControlInstructions
     *
     * @param bkHarmReeferDetails
     * @return
     */
    private String getTemperatureControlInstructions(
            ReeferDetailsType bkHarmReeferDetails) {

        log.debug("[Method Entry][CBKCustomerEquipmentBuilder:getTemperatureControlInstructions]");
        String temperatureControlInstructions = null;
        if (null != bkHarmReeferDetails.getTemperatureControlInstructions()
                && !bkHarmReeferDetails.getTemperatureControlInstructions()
                .isEmpty()) {
            List<String> bkHarmTemperatureControlInstructionsList = bkHarmReeferDetails
                    .getTemperatureControlInstructions();
            temperatureControlInstructions = CBKFeedUtil
                    .concatWithSpace(bkHarmTemperatureControlInstructionsList);

        }
        log.debug("[Method Exit][CBKCustomerEquipmentBuilder:getTemperatureControlInstructions]");
        return temperatureControlInstructions;
    }

    /**
     * Function to get ReeferParties
     *
     * @param haulageAddress
     * @return
     */
    private PIBRReeferPartiesType getReeferParties(
            PartyType haulageAddress) {

        log.debug("[Method Entry][CBKCustomerEquipmentBuilder:getReeferParties]");
        PIBRReeferPartiesType keBRReeferPartiesType = new PIBRReeferPartiesType();
        populateReeferParty(keBRReeferPartiesType,
                haulageAddress);

        log.debug("[Method Exit][CBKCustomerEquipmentBuilder:getReeferParties]");
        return keBRReeferPartiesType;
    }

    /**
     * Function to populate ReeferParty
     *
     * @param keBRReeferPartiesType
     * @param haulageAddress
     */
    protected void populateReeferParty(
            PIBRReeferPartiesType keBRReeferPartiesType,
            PartyType haulageAddress) {
        log.debug("[Method Entry][CBKCustomerEquipmentBuilder:populateReeferParty]");

        PIBRReeferPartyType keBRReeferPartyType = new PIBRReeferPartyType();
        populateReeferPartyDUNSNumberAndPassThroughCode(
                keBRReeferPartyType, haulageAddress);
        keBRReeferPartiesType.setParty(keBRReeferPartyType);

        log.debug("[Method Exit][CBKCustomerEquipmentBuilder:populateReeferParty]");

    }

    /**
     * Function to populate ReeferParty DUNSNumber And PassThroughCode
     *
     * @param keBRReeferPartyType
     * @param haulageAddress
     */
    protected void populateReeferPartyDUNSNumberAndPassThroughCode(
            PIBRReeferPartyType keBRReeferPartyType, PartyType haulageAddress) {

        log.debug("[Method Entry][CBKCustomerEquipmentBuilder:populateReeferPartyDUNSNumberAndPassThroughCode(]");
        if (null != haulageAddress.getPartyIdentifier()
                && haulageAddress.getPartyIdentifier().size() > 0
                && null != haulageAddress.getPartyIdentifier().get(0)
                && null != haulageAddress.getPartyIdentifier().get(0).getValue()) {

            if (IBookingFeedConstants.EXPORT_BR_BK_HARM_PARTY_IDENTFIER_DUNS_NUMBER
                    .equals(haulageAddress.getPartyIdentifier().get(0).getType())) {
                keBRReeferPartyType.setDUNSNumber(haulageAddress
                        .getPartyIdentifier().get(0).getValue());
            }
            if (IBookingFeedConstants.EXPORT_BR_BK_HARM_PARTY_IDENTIFIER_PASS_THROUGH_CODE
                    .equals(haulageAddress.getPartyIdentifier().get(0).getType())) {
                keBRReeferPartyType.setPassThroughCode(haulageAddress
                        .getPartyIdentifier().get(0).getValue());
            }
        }
        log.debug("[Method Exit][CBKCustomerEquipmentBuilder:populateReeferPartyDUNSNumberAndPassThroughCode(]");
    }

    /**
     * Function to populate EquipmentHaulage
     *
     * @param piBREquipmentType
     * @param bkHarmEquipmentType
     */

    protected void populateEquipmentHaulage(
            PIBREquipmentType piBREquipmentType,
            EquipmentType bkHarmEquipmentType) {

        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:populateEquipmentHaulage]");

        PIBREquipHaulageType piBREquipHaulageType = new PIBREquipHaulageType();
        EquipmentHaulageType bkHarmEquipmentHaulageType = bkHarmEquipmentType
                .getEquipmentHaulage();
        if (null != bkHarmEquipmentHaulageType) {
            populateHaulageArrangement(piBREquipHaulageType,
                    bkHarmEquipmentHaulageType);
            populateHaulagePoint(piBREquipHaulageType,
                    bkHarmEquipmentHaulageType);
            piBREquipmentType.setEquipmentHaulage(piBREquipHaulageType);
        }
        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:populateEquipmentHaulage]");
    }


    /**
     * Function to populate Haulage Arrangement
     *
     * @param piBREquipHaulageType
     * @param bkHarmEquipmentHaulageType
     */

    private void populateHaulageArrangement(
            PIBREquipHaulageType piBREquipHaulageType,
            EquipmentHaulageType bkHarmEquipmentHaulageType) {
        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:populateHaulageArrangement]");
        if (null != bkHarmEquipmentHaulageType.getHaulageArrangement()) {
            if (IBookingFeedConstants.EXPORT_BR_BK_HARM_EQUIPMENT_HAULAGE_ARRANGEMENT_CARRIER_CARRIER
                    .equals(bkHarmEquipmentHaulageType.getHaulageArrangement())) {
                piBREquipHaulageType
                        .setHaulageArrangement(HaulageTypeValues.CARRIER_CARRIER);
            } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_EQUIPMENT_HAULAGE_ARRANGEMENT_CARRIER_MERCHANT
                    .equals(bkHarmEquipmentHaulageType.getHaulageArrangement())) {
                piBREquipHaulageType
                        .setHaulageArrangement(HaulageTypeValues.CARRIER_MERCHANT);
            } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_EQUIPMENT_HAULAGE_ARRANGEMENT_MERCHANT_CARRIER
                    .equals(bkHarmEquipmentHaulageType.getHaulageArrangement())) {
                piBREquipHaulageType
                        .setHaulageArrangement(HaulageTypeValues.MERCHANT_CARRIER);
            } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_EQUIPMENT_HAULAGE_ARRANGEMENT_MERCHANT_MERCHANT
                    .equals(bkHarmEquipmentHaulageType.getHaulageArrangement())) {
                piBREquipHaulageType
                        .setHaulageArrangement(HaulageTypeValues.MERCHANT_MERCHANT);
            }
        }
        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:populateHaulageArrangement]");
    }

    /**
     * Function to populate HaulagePoint
     *
     * @param piBREquipHaulageType
     * @param bkHarmEquipmentHaulageType
     */

    private void populateHaulagePoint(
            PIBREquipHaulageType piBREquipHaulageType,
            EquipmentHaulageType bkHarmEquipmentHaulageType) {

        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:populateHaulagePoint]");
        List<HaulagePointType> bkHarmHaulagePointTypeList = bkHarmEquipmentHaulageType
                .getHaulagePoint();
        if (null != bkHarmHaulagePointTypeList
                && bkHarmHaulagePointTypeList.size() > 0) {
            for (HaulagePointType bkHarmHaulagePointType : bkHarmHaulagePointTypeList) {
                PIBRHaulagePointType piBRHaulagePointType = null;
                if (null != bkHarmHaulagePointType.getHaulageAddress()) {
                    piBRHaulagePointType = getHaulageAddress(bkHarmHaulagePointType
                            .getHaulageAddress());
                    if (null != piBRHaulagePointType
                            && null != piBRHaulagePointType.getHaulageAddress()) {
                        piBREquipHaulageType.getHaulagePoint().add(
                                piBRHaulagePointType);
                        if (null != bkHarmHaulagePointType.getDate()
                                && bkHarmHaulagePointType.getDate().size() > 0
                                && null != piBRHaulagePointType
                                .getHaulageAddress().getRole()) {

                            for (DateType bkHarmHaulageDateType : bkHarmHaulagePointType
                                    .getDate()) {
                                populateHaulageDate(piBRHaulagePointType,
                                        bkHarmHaulageDateType,
                                        piBRHaulagePointType
                                                .getHaulageAddress());

                            }

                        }
                    }
                }
            }

        }
        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:populateHaulagePoint]");

    }


    /**
     * Function to populate HaulageDate
     */
    private void populateHaulageDate(PIBRHaulagePointType piBRHaulagePointType,
                                     DateType bkHarmHaulageDateType,
                                     PIBRHaulagePartyType piBRHaulagePartyType) {

        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:populateHaulageDate]");

        if (!CBKFeedUtil.isEmpty(bkHarmHaulageDateType.getFormat())
                && !CBKFeedUtil.isEmpty(bkHarmHaulageDateType.getType())
                && !CBKFeedUtil.isEmpty(bkHarmHaulageDateType.getValue())) {
            PIBRHaulageDateType piBRHaulageDateType = new PIBRHaulageDateType();
            String bkHarmHaulageDate = bkHarmHaulageDateType.getType();
            if (PIBRHaulagePartyTypeValues.SHIP_TO_DOOR
                    .equals(piBRHaulagePartyType.getRole())
                    && IBookingFeedConstants.EXPORT_BR_BK_HARM_EQUIPMENT_HAULAGE_REQUESTED_DOOR_DELIVERY_DATE
                    .equals(bkHarmHaulageDate)) {
                piBRHaulageDateType
                        .setType(PIBRHaulageDateTypeValues.REQUESTED_DOOR_DELIVERY_DATE);
            } else if (PIBRHaulagePartyTypeValues.SHIP_FROM_DOOR
                    .equals(piBRHaulagePartyType.getRole())
                    && IBookingFeedConstants.EXPORT_BR_BK_HARM_EQUIPMENT_HAULAGE_EMPTY_POSITIONING_DATE
                    .equals(bkHarmHaulageDate)) {
                piBRHaulageDateType
                        .setType(PIBRHaulageDateTypeValues.EMPTY_POSITIONING_DATE);
            } else if (PIBRHaulagePartyTypeValues.SHIP_FROM_DOOR
                    .equals(piBRHaulagePartyType.getRole())
                    && IBookingFeedConstants.EXPORT_BR_BK_HARM_EQUIPMENT_HAULAGE_FULL_PICK_UP_DATE_TIME
                    .equals(bkHarmHaulageDate)) {
                piBRHaulageDateType
                        .setType(PIBRHaulageDateTypeValues.FULL_PICK_UP_DATE_TIME);
            } else if (PIBRHaulagePartyTypeValues.INTERMEDIATE_STOP_OFF
                    .equals(piBRHaulagePartyType.getRole())
                    && IBookingFeedConstants.EXPORT_BR_BK_HARM_EQUIPMENT_HAULAGE_FULL_PICK_UP_DATE_TIME
                    .equals(bkHarmHaulageDate)) {
                piBRHaulageDateType
                        .setType(PIBRHaulageDateTypeValues.FULL_PICK_UP_DATE_TIME);
            } else if (PIBRHaulagePartyTypeValues.INTERMEDIATE_STOP_OFF
                    .equals(piBRHaulagePartyType.getRole())
                    && IBookingFeedConstants.EXPORT_BR_BK_HARM_EQUIPMENT_HAULAGE_REQUESTED_POSITION_DATE_AT_STOP_OFF
                    .equals(bkHarmHaulageDate)) {
                piBRHaulageDateType
                        .setType(PIBRHaulageDateTypeValues.REQUESTED_POSITION_DATE_AT_STOP_OFF);
            }
            if (PIBRHaulagePartyTypeValues.EMPTY_PICK_UP
                    .equals(piBRHaulagePartyType.getRole())
                    && IBookingFeedConstants.EXPORT_BR_BK_HARM_EQUIPMENT_HAULAGE_REQUESTED_EMPTY_PICK_UP_DATE
                    .equals(bkHarmHaulageDate)) {
                piBRHaulageDateType
                        .setType(PIBRHaulageDateTypeValues.REQUESTED_EMPTY_PICK_UP_DATE);
            }

            if (null != piBRHaulageDateType.getType()) {
                if (IBookingFeedConstants.EXPORT_BR_DATE_FORMAT_CCYYMMDDHHMMSS
                        .equals(bkHarmHaulageDateType.getFormat())) {
                    piBRHaulageDateType
                            .setFormat(PIDateFormatValues.CCYYMMDDHHMMSS);
                } else if (IBookingFeedConstants.EXPORT_BR_DATE_FORMAT_CCYYMMDDHHMM
                        .equals(bkHarmHaulageDateType.getFormat())) {
                    piBRHaulageDateType
                            .setFormat(PIDateFormatValues.CCYYMMDDHHMM);
                } else if (IBookingFeedConstants.EXPORT_BR_DATE_FORMAT_CCYYMMDD
                        .equals(bkHarmHaulageDateType.getFormat())) {
                    piBRHaulageDateType.setFormat(PIDateFormatValues.CCYYMMDD);
                }
                piBRHaulageDateType.setValue(bkHarmHaulageDateType.getValue());
                piBRHaulagePointType.getDate().add(piBRHaulageDateType);
            }
        }

        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:populateHaulageDate]");

    }

    /**
     * Function to populate HaulageAddress
     */
    protected PIBRHaulagePointType getHaulageAddress(
            PartyType bkHarmHaulageAddress) {

        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:getHaulageAddress]");
        PIBRHaulagePointType piBRHaulagePointType = null;
        PIBRHaulagePartyType piBRHaulagePartyType = null;
        if (null != bkHarmHaulageAddress.getRole()) {
            PIBRHaulagePartyTypeValues piBRHaulagePartyTypeValues = getHaulageAddressRole(bkHarmHaulageAddress);
            if (null != piBRHaulagePartyTypeValues) { // populate other details
                // only if address role
                // is populated
                piBRHaulagePartyType = getObject(PIBRHaulagePartyType.class,
                        piBRHaulagePartyType);
                piBRHaulagePartyType.setRole(piBRHaulagePartyTypeValues);
                PIPartyIdentifierType piPartyIdentifierType = getHaulageAddressPartyIdentifier(bkHarmHaulageAddress);
                if (null != piPartyIdentifierType) {
                    piBRHaulagePartyType
                            .setPartyIdentifier(piPartyIdentifierType);
                }
                populateHaulageAddressDUNSNumberAndPassThroughCode(
                        piBRHaulagePartyType, bkHarmHaulageAddress);
                populateHaulageAddressAddress(piBRHaulagePartyType,
                        bkHarmHaulageAddress);

                populateHaulageAddressPartyName(piBRHaulagePartyType,
                        bkHarmHaulageAddress);
                populateHaulageAddressContacts(piBRHaulagePartyType,
                        bkHarmHaulageAddress);
                piBRHaulagePointType = getObject(PIBRHaulagePointType.class,
                        piBRHaulagePointType);
                piBRHaulagePointType.setHaulageAddress(piBRHaulagePartyType);

            }
        }
        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:getHaulageAddress]");
        return piBRHaulagePointType;

    }

    /**
     * Function to populate HaulageAddress Role
     */
    private PIBRHaulagePartyTypeValues getHaulageAddressRole(
            PartyType bkHarmHaulageAddress) {

        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:getHaulageAddressRole]");
        PIBRHaulagePartyTypeValues piBRHaulagePartyTypeValues = null;
        if (null != bkHarmHaulageAddress.getRole()) {
            if (IBookingFeedConstants.EXPORT_BR_BK_HARM_EQUIPMENT_HAULAGE_SHIP_FROM_DOOR
                    .equals(bkHarmHaulageAddress.getRole())) {
                piBRHaulagePartyTypeValues = PIBRHaulagePartyTypeValues.SHIP_FROM_DOOR;
            } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_EQUIPMENT_HAULAGE_SHIP_TO_DOOR
                    .equals(bkHarmHaulageAddress.getRole())) {
                piBRHaulagePartyTypeValues = PIBRHaulagePartyTypeValues.SHIP_TO_DOOR;
            } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_EQUIPMENT_HAULAGE_INTERMEDIATE_STOP_OFF
                    .equals(bkHarmHaulageAddress.getRole())) {
                piBRHaulagePartyTypeValues = PIBRHaulagePartyTypeValues.INTERMEDIATE_STOP_OFF;
            } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_EQUIPMENT_HAULAGE_EMPTY_PICK_UP
                    .equals(bkHarmHaulageAddress.getRole())) {
                piBRHaulagePartyTypeValues = PIBRHaulagePartyTypeValues.EMPTY_PICK_UP;
            } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_EQUIPMENT_HAULAGE_FULL_DROP_OFF
                    .equals(bkHarmHaulageAddress.getRole())) {
                piBRHaulagePartyTypeValues = PIBRHaulagePartyTypeValues.FULL_DROP_OFF;
            }
        }
        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:getHaulageAddressRole]");
        return piBRHaulagePartyTypeValues;
    }


    /**
     * Function to populate HaulageAddress PartyName
     *
     * @param piBRHaulagePartyType
     * @param bkHarmHaulageAddress
     */
    private void populateHaulageAddressPartyName(
            PIBRHaulagePartyType piBRHaulagePartyType,
            PartyType bkHarmHaulageAddress) {

        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:populateHaulageAddressPartyName]");
        if (null != bkHarmHaulageAddress.getPartyName()
                && !bkHarmHaulageAddress.getPartyName().isEmpty()) {
            for (String partyName : bkHarmHaulageAddress.getPartyName()) {
                if (!CBKFeedUtil.isEmpty(partyName)) {
                    piBRHaulagePartyType.getPartyName().add(partyName);
                }
            }
        }
        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:populateHaulageAddressPartyName]");
    }

    /**
     * Function to populate HaulageAddress Contacts Element
     *
     * @param piBRHaulagePartyType
     * @param bkHarmHaulageAddress
     */
    private void populateHaulageAddressContacts(
            PIBRHaulagePartyType piBRHaulagePartyType,
            PartyType bkHarmHaulageAddress) {

        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:populateHaulageAddressContacts]");
        ContactsType bkHarmHaulageAddressContacts = bkHarmHaulageAddress
                .getContacts();
        if (null != bkHarmHaulageAddressContacts) {
            PIEquipmentContactType piEquipmentContactType = getEquipmentContact(bkHarmHaulageAddressContacts);
            if (null != piEquipmentContactType) {
                PIEquipmentContactsType piEquipmentContactsType = new PIEquipmentContactsType();
                piEquipmentContactsType.setContact(piEquipmentContactType);
                piBRHaulagePartyType.setContacts(piEquipmentContactsType);
            }
        }
        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:populateEquipmentContacts]");

    }


    /**
     * Function to populate Equipment Contact Element
     */
    protected PIEquipmentContactType getEquipmentContact(
            ContactsType bkHarmEquipmentContacts) {

        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:populateEquipmentContact]");
        PIEquipmentContactType piEquipmentContactType = null;
        List<ContactType> bkHarmEquipmentContactList = bkHarmEquipmentContacts
                .getContact();

        if (null != bkHarmEquipmentContactList
                && bkHarmEquipmentContactList.size() > 0) {
            for (ContactType bkHarmEquipmentContact : bkHarmEquipmentContactList) {
                piEquipmentContactType = new PIEquipmentContactType();
                populateEquipmentContactType(piEquipmentContactType,
                        bkHarmEquipmentContact);
                if (null != piEquipmentContactType.getType()) {
                    populateEquipmentContactName(piEquipmentContactType,
                            bkHarmEquipmentContact);
                    populateEquipmentContactCommunicationDetails(
                            piEquipmentContactType, bkHarmEquipmentContact);
                }
            }
        }
        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:populateEquipmentContact]");
        return piEquipmentContactType;

    }

    /**
     * Function to populate Equipment Contact Type
     *
     * @param piEquipmentContactType
     * @param bkHarmEquipmentContact
     */
    private void populateEquipmentContactType(
            PIEquipmentContactType piEquipmentContactType,
            ContactType bkHarmEquipmentContact) {

        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:populateEquipmentContactType]");
        String bkHarmEquipmentContactType = bkHarmEquipmentContact.getType();
        if (!CBKFeedUtil.isEmpty(bkHarmEquipmentContactType)) {
            if (IBookingFeedConstants.EXPORT_BR_BK_HARM_EQUIPMENT_HAULAGE_EQUIPMENT_CONTACT
                    .equals(bkHarmEquipmentContactType)) {
                piEquipmentContactType
                        .setType(PIEquipmentContactTypeValues.EQUIPMENT_CONTACT);
            }
        }
        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:populateEquipmentContactType]");

    }

    /**
     * Function to populate Equipment Contact Name
     *
     * @param piEquipmentContactType
     * @param bkHarmEquipmentContact
     */
    private void populateEquipmentContactName(
            PIEquipmentContactType piEquipmentContactType,
            ContactType bkHarmEquipmentContact) {

        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:populateEquipmentContactName]");
        List<String> bkHarmEquipmentContactNameList = bkHarmEquipmentContact
                .getName();
        if (null != bkHarmEquipmentContactNameList
                && !bkHarmEquipmentContactNameList.isEmpty()) {

            for (String bkHarmEquipmentContactName : bkHarmEquipmentContactNameList) {
                if (!CBKFeedUtil.isEmpty(bkHarmEquipmentContactName)) {
                    piEquipmentContactType.setName(bkHarmEquipmentContactName);
                }
            }
        }
        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:populateEquipmentContactName]");

    }

    /**
     * Function to populate Equipment Contact CommunicationDetails
     *
     * @param piEquipmentContactType
     * @param bkHarmEquipmentContact
     */
    private void populateEquipmentContactCommunicationDetails(
            PIEquipmentContactType piEquipmentContactType,
            ContactType bkHarmEquipmentContact) {

        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:populateEquipmentContactCommunicationDetails]");
        CommunicationDetailsType bkHarmEquipmentContactCommunicationDetails = bkHarmEquipmentContact
                .getCommunicationDetails();
        if (null != bkHarmEquipmentContactCommunicationDetails) {
            PICommunicationDetailsType piCommunicationDetailsType = new PICommunicationDetailsType();
            populateEquipmentContactCommunicationPhone(
                    piCommunicationDetailsType,
                    bkHarmEquipmentContactCommunicationDetails);
            populateEquipmentContactCommunicationFax(
                    piCommunicationDetailsType,
                    bkHarmEquipmentContactCommunicationDetails);
            populateEquipmentContactCommunicationEmail(
                    piCommunicationDetailsType,
                    bkHarmEquipmentContactCommunicationDetails);
            piEquipmentContactType
                    .setCommunicationDetails(piCommunicationDetailsType);
        }
        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:populateEquipmentContactCommunicationDetails]");

    }

    /**
     * Function to populate Equipment Contact CommunicationDetails - Phone
     *
     * @param piCommunicationDetailsType
     * @param bkHarmEquipmentContactCommunicationDetails
     */
    private void populateEquipmentContactCommunicationPhone(
            PICommunicationDetailsType piCommunicationDetailsType,
            CommunicationDetailsType bkHarmEquipmentContactCommunicationDetails) {

        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:populateEquipmentContactCommunicationDetailsPhone]");
        List<String> bkHarmEquipmentContactCommunicationPhoneList = bkHarmEquipmentContactCommunicationDetails
                .getPhone();
        if (null != bkHarmEquipmentContactCommunicationPhoneList
                && bkHarmEquipmentContactCommunicationPhoneList.size() > 0) {
            for (String bkHarmEquipmentContactCommunicationPhone : bkHarmEquipmentContactCommunicationPhoneList) {
                if (!CBKFeedUtil
                        .isEmpty(bkHarmEquipmentContactCommunicationPhone)) {
                    piCommunicationDetailsType.getPhone().add(
                            bkHarmEquipmentContactCommunicationPhone);
                }
            }
        }
        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:populateEquipmentContactCommunicationDetailsPhone]");

    }

    /**
     * Function to populate Equipment Contact CommunicationDetails - Fax
     *
     * @param piCommunicationDetailsType
     * @param bkHarmEquipmentContactCommunicationDetails
     */
    private void populateEquipmentContactCommunicationFax(
            PICommunicationDetailsType piCommunicationDetailsType,
            CommunicationDetailsType bkHarmEquipmentContactCommunicationDetails) {

        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:populateEquipmentContactCommunicationDetailsFax]");
        List<String> bkHarmEquipmentContactCommunicationFaxList = bkHarmEquipmentContactCommunicationDetails
                .getFax();
        if (null != bkHarmEquipmentContactCommunicationFaxList
                && bkHarmEquipmentContactCommunicationFaxList.size() > 0) {
            for (String bkHarmEquipmentContactCommunicationFax : bkHarmEquipmentContactCommunicationFaxList) {
                if (!CBKFeedUtil
                        .isEmpty(bkHarmEquipmentContactCommunicationFax)) {
                    piCommunicationDetailsType.getFax().add(
                            bkHarmEquipmentContactCommunicationFax);
                }
            }
        }
        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:populateEquipmentContactCommunicationDetailsFax]");

    }

    /**
     * Function to populate Equipment Contact CommunicationDetails - Email
     *
     * @param piCommunicationDetailsType
     * @param bkHarmEquipmentContactCommunicationDetails
     */
    private void populateEquipmentContactCommunicationEmail(
            PICommunicationDetailsType piCommunicationDetailsType,
            CommunicationDetailsType bkHarmEquipmentContactCommunicationDetails) {

        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:populateEquipmentContactCommunicationDetailsEmail]");

        List<String> bkHarmEquipmentContactCommunicationEmailList = bkHarmEquipmentContactCommunicationDetails
                .getEmail();
        if (null != bkHarmEquipmentContactCommunicationEmailList
                && bkHarmEquipmentContactCommunicationEmailList.size() > 0) {
            for (String bkHarmEquipmentContactCommunicationEmail : bkHarmEquipmentContactCommunicationEmailList) {
                if (!CBKFeedUtil
                        .isEmpty(bkHarmEquipmentContactCommunicationEmail)) {
                    piCommunicationDetailsType.getEmail().add(
                            bkHarmEquipmentContactCommunicationEmail);
                }
            }
        }
        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:populateEquipmentContactCommunicationDetailsEmail]");

    }

    /**
     * Function to populate HaulageAddress PartyIdentifier
     */
    private PIPartyIdentifierType getHaulageAddressPartyIdentifier(
            PartyType bkHarmHaulageAddress) {

        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:populateHaulageAddressPartyIdentifier]");
        PIPartyIdentifierType piPartyIdentifierType = null;
        if (null != bkHarmHaulageAddress.getPartyIdentifier()
                && !bkHarmHaulageAddress.getPartyIdentifier().isEmpty()) {
            List<StringAttributeTypeType> bkHarmPartyIdentifierList = bkHarmHaulageAddress
                    .getPartyIdentifier();
            for (StringAttributeTypeType bkHarmPartyIdentifier : bkHarmPartyIdentifierList) {
                String partyIdentifierType = bkHarmPartyIdentifier.getType();
                String partyIdentifierValue = bkHarmPartyIdentifier.getValue();
                if (!CBKFeedUtil.isEmpty(partyIdentifierType)
                        && !CBKFeedUtil.isEmpty(partyIdentifierValue)) {
                    if (IBookingFeedConstants.EXPORT_BR_BK_HARM_PARTY_IDENTIFIER_INTTRA_COMPANY_ID
                            .equals(partyIdentifierType)) {
                        piPartyIdentifierType = new PIPartyIdentifierType();
                        piPartyIdentifierType
                                .setType(PIPartyIdentifierTypeValues.INTTRA_COMPANY_ID);
                        piPartyIdentifierType.setValue(partyIdentifierValue);
                    }
                }
            }
        }
        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:populateHaulageAddressPartyIdentifier]");
        return piPartyIdentifierType;
    }

    /**
     * Function to populate HaulageAddress DUNSNumber And PassThroughCode
     *
     * @param piBRHaulagePartyType
     * @param bkHarmHaulageAddress
     */
    private void populateHaulageAddressDUNSNumberAndPassThroughCode(
            PIBRHaulagePartyType piBRHaulagePartyType,
            PartyType bkHarmHaulageAddress) {
        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:populateHaulageAddressDUNSNumberAndPassThroughCode]");
        if (null != bkHarmHaulageAddress.getPartyIdentifier()
                && bkHarmHaulageAddress.getPartyIdentifier().size() > 0
                && null != bkHarmHaulageAddress.getPartyIdentifier().get(0)
                && null != bkHarmHaulageAddress.getPartyIdentifier().get(0).getValue()) {

            if (IBookingFeedConstants.EXPORT_BR_BK_HARM_PARTY_IDENTFIER_DUNS_NUMBER
                    .equals(bkHarmHaulageAddress.getPartyIdentifier().get(0)
                            .getType())) {
                piBRHaulagePartyType.setDUNSNumber(bkHarmHaulageAddress
                        .getPartyIdentifier().get(0).getValue());
            }
            if (IBookingFeedConstants.EXPORT_BR_BK_HARM_PARTY_IDENTIFIER_PASS_THROUGH_CODE
                    .equals(bkHarmHaulageAddress.getPartyIdentifier().get(0)
                            .getType())) {
                piBRHaulagePartyType.setPassThroughCode(bkHarmHaulageAddress
                        .getPartyIdentifier().get(0).getValue());
            }
        }
        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:populateHaulageAddressDUNSNumberAndPassThroughCode]");
    }

    /**
     * Function to populate HaulageAddress Address Element
     *
     * @param piBRHaulagePartyType
     * @param bkHarmHaulageAddress
     */
    private void populateHaulageAddressAddress(
            PIBRHaulagePartyType piBRHaulagePartyType,
            PartyType bkHarmHaulageAddress) {

        log.debug("[Method Entry][CBookingCustomerEquipmentBuilder:populateHaulageAddress]");
        if (!CBKFeedUtil.isEmpty(bkHarmHaulageAddress.getAddress())) {
            CBKCustomerHelper cBKCustomerHelper = new CBKCustomerHelper();
            PIAddressType piAddressType = null;
            UnstructuredAddressType bkHarmUnstructuredAddressType = null;
            if (null != bkHarmHaulageAddress.getAddress()
                    .getUnstructuredAddress()) {
                bkHarmUnstructuredAddressType = bkHarmHaulageAddress
                        .getAddress().getUnstructuredAddress();
            }

            if (!CBKFeedUtil.isEmpty(bkHarmHaulageAddress.getAddress()
                    .getStructuredAddress())) {
                StructuredAddressType bkHarmStructuredAddressType = bkHarmHaulageAddress
                        .getAddress().getStructuredAddress();

                PISIStructuredAddressType piStructuredAddressType = cBKCustomerHelper
                        .getStructuredAddress(bkHarmStructuredAddressType,
                                bkHarmUnstructuredAddressType);
                if (null != piStructuredAddressType) {
                    piAddressType = getObject(PIAddressType.class,
                            piAddressType);
                    piAddressType.setStructuredAddress(piStructuredAddressType);
                }
            }
            if (null != bkHarmUnstructuredAddressType) {
                bkHarmUnstructuredAddressType = bkHarmHaulageAddress
                        .getAddress().getUnstructuredAddress();

                PISIUnstructuredAddressType piUnstructuredAddressType = cBKCustomerHelper
                        .getUnstructuredAddress(bkHarmUnstructuredAddressType);
                if (null != piUnstructuredAddressType) {
                    piAddressType = getObject(PIAddressType.class,
                            piAddressType);
                    piAddressType
                            .setUnstructuredAddress(piUnstructuredAddressType);
                }
            }
            if (null != piAddressType) {
                piBRHaulagePartyType.setAddress(piAddressType);
            }

        }
        log.debug("[Method Exit][CBookingCustomerEquipmentBuilder:populateHaulageAddress]");
    }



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

}
