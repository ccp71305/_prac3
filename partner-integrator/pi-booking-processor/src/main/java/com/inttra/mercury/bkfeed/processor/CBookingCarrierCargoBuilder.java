package com.inttra.mercury.bkfeed.processor;


import com.inttra.mercury.bkfeed.util.CBKFeedUtil;
import com.inttra.mercury.bkfeed.vo.CAtmosphereSettingsVO;
import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.bkfeed.vo.CLineItemReeferVO;
import com.inttra.mercury.common.schema.bkws.core.v1.CargoType;
import com.inttra.mercury.common.schema.bkws.core.v1.ContactType;
import com.inttra.mercury.common.schema.bkws.core.v1.GoodsClassificationType;
import com.inttra.mercury.common.schema.bkws.core.v1.HazardousGoodsType;
import com.inttra.mercury.common.schema.bkws.core.v1.InnerPackageType;
import com.inttra.mercury.common.schema.bkws.core.v1.OutOfGaugeDetailsType;
import com.inttra.mercury.common.schema.bkws.core.v1.OuterPackageType;
import com.inttra.mercury.common.schema.bkws.core.v1.PackageDetailsType;
import com.inttra.mercury.common.schema.bkws.core.v1.ReferenceType;
import com.inttra.mercury.common.schema.bkws.core.v1.ReferencesType;
import com.inttra.mercury.common.schema.bkws.validate.v1.DetailsType;
import com.inttra.mercury.common.schema.shared.v3.StringAttributeCodeType;
import com.inttra.mercury.common.schema.shared.v3.StringAttributeTypeType;
import com.inttra.mercury.common.schema.visibility.core.v1.AggregationStateValues;
import com.inttra.mercury.common.schema.visibility.core.v1.AirFlowUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.ControlledAtmosphereGasValues;
import com.inttra.mercury.common.schema.visibility.core.v1.IndicatorTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.MarinePollutantStatusValues;
import com.inttra.mercury.common.schema.visibility.core.v1.PackingGroupCodeTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.TemperatureUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.VentSettingValues;
import com.inttra.mercury.common.schema.visibility.core.v1.VolumeUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.WeightUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIAcidConcentrationType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIAcidConcentrationUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIAirFlowType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCCargoType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCCargoType.CargoLine;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHazardousDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCHazardousGoodsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCInnerInnerPackageType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCInnerPackageType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCOuterPackageType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCPackageDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCPackageDetailsType.GoodsClassification;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCPackageDetailsType.GoodsReferences;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKClassificationType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKClassificationTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKControlledAtmosphereType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKGoodsReeferDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKGoodsReferenceType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKGoodsReferenceTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKHazardousGoodsContactsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIControlledAtmosUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIDateFormatValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIHazardousGoodsContactType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIHumidityType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIHumidityUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIOutOfGaugeDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIPackageTypeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIRadioactivityType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIRadioactivityUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PITemperatureType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIVolumeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIWeightType;
import com.inttra.mercury.common.util.CIntegratorUtil;
import com.inttra.mercury.common.util.CUtil;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

/**
 * This builder class is responsible for
 * populating the ExportBCKewill object (Cargo details) with
 * values from harmonization payload and missing
 * details fetched from database
 *
 * @author sni002
 * @version last updated : Jul 26, 2013
 * @since Jul 7,2013
 */
@Slf4j
public class CBookingCarrierCargoBuilder {
    final String DELIMITER = " ";
    final int MAX_LENGTH = 1024;

    /**
     * Function to populate Cargo
     *
     * @param keBCDetailsType
     * @param bkHarmDetailsType
     * @param bookingVO
     */
    public static void populateCargo(PIBCDetailsType keBCDetailsType,
                                     DetailsType bkHarmDetailsType, CBookingVO bookingVO) {

        log.debug("[Method Entry][CBookingCarrierCargoBuilder:populateCargo]");

        if (null != bkHarmDetailsType.getCargo()) {
            CargoType bkHarmCargoType = bkHarmDetailsType.getCargo();
            if (null != bkHarmCargoType.getCargoLine() && !bkHarmCargoType.getCargoLine().isEmpty()) {
                PIBCCargoType keBCCargoType = new PIBCCargoType();
                populateCargoLine(keBCCargoType, bkHarmCargoType, bookingVO);
                // QC check if cargoline list is empty
                if (keBCCargoType.getCargoLine() != null && !keBCCargoType.getCargoLine().isEmpty()) {
                    keBCDetailsType.setCargo(keBCCargoType);
                }
            }
        }
        log.debug("[Method Exit][CBookingCarrierCargoBuilder:populateCargo]");
    }

    /**
     * Function to populate CargoLine
     *
     * @param keBCCargoType
     * @param bkHarmCargoType
     */
    private static void populateCargoLine(PIBCCargoType keBCCargoType,
                                          CargoType bkHarmCargoType, CBookingVO bookingVO) {

        log
                .debug("[Method Entry][CBookingCarrierCargoBuilder:populateCargoLine]");
        if (null != bkHarmCargoType.getCargoLine()
                && !bkHarmCargoType.getCargoLine().isEmpty()) {
            List<CargoType.CargoLine> bkHarmCargoLineList = bkHarmCargoType
                    .getCargoLine();
            for (CargoType.CargoLine bkHarmCargoLine : bkHarmCargoLineList) {
                if (!CBKFeedUtil.isEmpty(bkHarmCargoLine.getLineNumber())) {
                    PIBCCargoType.CargoLine keBCCargoTypeCargoLine = new PIBCCargoType.CargoLine();
                    keBCCargoTypeCargoLine.setLineNumber(Integer.parseInt(bkHarmCargoLine.getLineNumber()));
                    /*keBCCargoTypeCargoLine.setLineNumber(new Integer(
                            bkHarmCargoLine.getLineNumber()));*/
                    populateOuterPackage(keBCCargoTypeCargoLine, bkHarmCargoLine,
                            bookingVO);
                    //QC 20196 Check if outerpackage exists
                    if (keBCCargoTypeCargoLine.getOuterPackage() != null) {
                        keBCCargoType.getCargoLine().add(keBCCargoTypeCargoLine);
                    }
                }
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierCargoBuilder:populateCargoLine]");
    }

    /**
     * Function to populate Outer Package
     *
     * @param keBCCargoTypeCargoLine
     * @param bkHarmCargoLine
     */
    private static void populateOuterPackage(
            CargoLine keBCCargoTypeCargoLine,
            com.inttra.mercury.common.schema.bkws.core.v1.CargoType.CargoLine bkHarmCargoLine,
            CBookingVO bookingVO) {

        log
                .debug("[Method Entry][CBookingCarrierCargoBuilder:populateOuterPackage]");

        if (null != bkHarmCargoLine.getOuterPackage()) {
            if (null != bkHarmCargoLine.getOuterPackage().getPackageDetails()) {
                PIBCOuterPackageType keBCOuterPackageType = new PIBCOuterPackageType();
                /* Populate package details */
                OuterPackageType bkHarmOuterPackageType = bkHarmCargoLine
                        .getOuterPackage();

                if (null != bkHarmOuterPackageType.getPackageDetails()) {
                    populateCargoOuterPackageDetailsType(keBCOuterPackageType,
                            bkHarmOuterPackageType.getPackageDetails());
                }
				/* Populate inner package details */
                if (null != bkHarmOuterPackageType.getInnerPackage()
                        && !bkHarmOuterPackageType.getInnerPackage().isEmpty()) {
                    List<InnerPackageType> bkHarmInnerPackageTypeList = bkHarmOuterPackageType
                            .getInnerPackage();
                    for (InnerPackageType bkHarmInnerPackageType : bkHarmInnerPackageTypeList) {
                        PIBCInnerPackageType keBCInnerPackageType = new PIBCInnerPackageType();
                        populateCargoInnerPackage(keBCInnerPackageType,
                                bkHarmInnerPackageType);
                        keBCOuterPackageType.getInnerPackage().add(
                                keBCInnerPackageType);
                    }
                }
				/* Populate ReeferDetails */
                try {
                    if (null != bookingVO
                            && null != bookingVO.getReeferDetailsMap()) {
                        Integer lineNumber = Integer.parseInt(bkHarmCargoLine
                                .getLineNumber());
                        if (null != bookingVO.getReeferDetailsMap().get(
                                lineNumber)) {
                            populateCargoReeferDetails(
                                    keBCOuterPackageType,
                                    bookingVO.getReeferDetailsMap().get(
                                            lineNumber));
                        }
                    }
                    // CQ 20196 check if Package details exists
                    if (null != keBCOuterPackageType && keBCOuterPackageType.getPackageDetails() != null) {
                        keBCCargoTypeCargoLine
                                .setOuterPackage(keBCOuterPackageType);
                    }
                } catch (Exception ex) {
                    log.error("Exception caught inside CBookingCarrierCargoBuilder:populateOuterPackage : "
                            + CUtil.getStackTrace(ex));
                }

            }
        }
        log
                .debug("[Method Exit][CBookingCarrierCargoBuilder:populateOuterPackage]");
    }

    /**
     * Function to populate CargoReeferDetails from DB
     *
     * @param keBCOuterPackageType
     * @param keCLineItemReeferVO
     */

    private static void populateCargoReeferDetails(
            PIBCOuterPackageType keBCOuterPackageType, CLineItemReeferVO keCLineItemReeferVO) {
        log
                .debug("[Method Entry][CBookingCarrierCargoBuilder:populateCargoReeferDetails]");

        if (null != keCLineItemReeferVO.getTemperature()) {

            PIBKGoodsReeferDetailsType keBKGoodsReeferDetailsType = null;
            PITemperatureType keTemperatureType = getReeferDetailsTemperature(keCLineItemReeferVO);
            if (null != keTemperatureType) {
                keBKGoodsReeferDetailsType = getObject(PIBKGoodsReeferDetailsType.class, keBKGoodsReeferDetailsType);
                keBKGoodsReeferDetailsType.setTemperature(keTemperatureType);
            }
            VentSettingValues reeferDetailsVentSetting = getReeferDetailsVentSetting(keCLineItemReeferVO);
            if (null != reeferDetailsVentSetting) {
                keBKGoodsReeferDetailsType = getObject(PIBKGoodsReeferDetailsType.class, keBKGoodsReeferDetailsType);
                keBKGoodsReeferDetailsType.setVentSetting(reeferDetailsVentSetting);
            }
            PIAirFlowType keAirFlowType = getReeferDetailsAirFlow(keCLineItemReeferVO);
            if (null != keAirFlowType) {
                keBKGoodsReeferDetailsType = getObject(PIBKGoodsReeferDetailsType.class, keBKGoodsReeferDetailsType);
                keBKGoodsReeferDetailsType.setAirFlow(keAirFlowType);
            }
            IndicatorTypeValues reeferDetailsHumidificationRequested = getReeferDetailsHumidificationRequested(keCLineItemReeferVO);
            if (null != reeferDetailsHumidificationRequested) {
                keBKGoodsReeferDetailsType = getObject(PIBKGoodsReeferDetailsType.class, keBKGoodsReeferDetailsType);
                keBKGoodsReeferDetailsType.setHumidificationRequested(reeferDetailsHumidificationRequested);
            }
            PIHumidityType keHumidityType = getReeferDetailsPercentHumidity(keCLineItemReeferVO);
            if (null != keHumidityType) {
                keBKGoodsReeferDetailsType = getObject(PIBKGoodsReeferDetailsType.class, keBKGoodsReeferDetailsType);
                keBKGoodsReeferDetailsType.setPercentHumidity(keHumidityType);
            }
            IndicatorTypeValues reeferDetailsGensetRequested = getReeferDetailsGensetRequested(keCLineItemReeferVO);
            if (null != reeferDetailsGensetRequested) {
                keBKGoodsReeferDetailsType = getObject(PIBKGoodsReeferDetailsType.class, keBKGoodsReeferDetailsType);
                keBKGoodsReeferDetailsType.setGensetRequested(reeferDetailsGensetRequested);
            }
            IndicatorTypeValues reeferDetailsControlledAtmosphereRequested = getReeferDetailsControlledAtmosphereRequested(keCLineItemReeferVO);
            if (null != reeferDetailsControlledAtmosphereRequested) {
                keBKGoodsReeferDetailsType = getObject(PIBKGoodsReeferDetailsType.class, keBKGoodsReeferDetailsType);
                keBKGoodsReeferDetailsType.setControlledAtmosphereRequested(reeferDetailsControlledAtmosphereRequested);
            }
            String reeferDetailsTemperatureControlInstructions = getReeferDetailsTemperatureControlInstructions(keCLineItemReeferVO);
            if (!CBKFeedUtil.isEmpty(reeferDetailsTemperatureControlInstructions)) {
                keBKGoodsReeferDetailsType = getObject(PIBKGoodsReeferDetailsType.class, keBKGoodsReeferDetailsType);
                keBKGoodsReeferDetailsType.setTemperatureControlInstructions(reeferDetailsTemperatureControlInstructions);
            }
            List<PIBKControlledAtmosphereType> keBKControlledAtmosphereTypeList = getReeferDetailsControlledAtmosphereSettings(keCLineItemReeferVO);
            if (null != keBKControlledAtmosphereTypeList) {
                keBKGoodsReeferDetailsType = getObject(PIBKGoodsReeferDetailsType.class, keBKGoodsReeferDetailsType);
                keBKGoodsReeferDetailsType.getControlledAtmosphereSettings().addAll(keBKControlledAtmosphereTypeList);
            }
            if (null != keBKGoodsReeferDetailsType) {
                keBCOuterPackageType.setReeferDetails(keBKGoodsReeferDetailsType);
            }

        }
			/*}
		}*/
        log
                .debug("[Method Exit][CBookingCarrierCargoBuilder:populateCargoReeferDetails]");
    }

    /**
     * Function to get ReeferDetailsTemperature
     *
     * @param keCLineItemReeferVO
     * @return
     */
    private static PITemperatureType getReeferDetailsTemperature(CLineItemReeferVO keCLineItemReeferVO) {
        log
                .debug("[Method Entry][CBookingCarrierCargoBuilder:getReeferDetailsTemperature]");
        PITemperatureType keTemperatureType = null;
        if (!CBKFeedUtil.isEmpty(keCLineItemReeferVO.getTemperatureUOM())) {

            if (IBookingFeedConstants.EXPORT_BC_BK_HARM_TEMP_CEL
                    .equals(keCLineItemReeferVO.getTemperatureUOM())) {
                keTemperatureType = getObject(PITemperatureType.class, keTemperatureType);
                keTemperatureType.setUOM(TemperatureUOMTypeValues.CEL);
            }
            if (IBookingFeedConstants.EXPORT_BC_BK_HARM_TEMP_FAH
                    .equals(keCLineItemReeferVO.getTemperatureUOM())) {
                keTemperatureType = getObject(PITemperatureType.class, keTemperatureType);
                keTemperatureType.setUOM(TemperatureUOMTypeValues.FAH);
            }
            if (null != keTemperatureType && null != keTemperatureType.getUOM()) {
                try {
                    keTemperatureType.setValue(new BigDecimal(keCLineItemReeferVO
                            .getTemperature()));
                } catch (Exception e) {
                    log.error("Exception in getReeferDetailsTemperature: " + CIntegratorUtil.getStackTrace(e));
                }
            }
        }
        log
                .debug("[Method Entry][CBookingCarrierCargoBuilder:getReeferDetailsTemperature]");
        return keTemperatureType;
    }

    /**
     * Function to get ReeferDetailsVentSetting
     *
     * @param keCLineItemReeferVO
     * @return
     */
    private static VentSettingValues getReeferDetailsVentSetting(CLineItemReeferVO keCLineItemReeferVO) {
        log
                .debug("[Method Entry][CBookingCarrierCargoBuilder:getReeferDetailsVentSetting]");
        VentSettingValues reeferDetailsVentSetting = null;
        if (!CBKFeedUtil.isEmpty(keCLineItemReeferVO.getVentSetting())) {

            if (IBookingFeedConstants.EXPORT_BC_BK_HARM_VENT_SETTING_OPEN
                    .equals(keCLineItemReeferVO.getVentSetting())) {
                reeferDetailsVentSetting = VentSettingValues.OPEN;
            } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_VENT_SETTING_CLOSED
                    .equals(keCLineItemReeferVO.getVentSetting())) {
                reeferDetailsVentSetting = VentSettingValues.CLOSED;
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierCargoBuilder:getReeferDetailsVentSetting]");
        return reeferDetailsVentSetting;
    }

    /**
     * Function to get ReeferDetailsAirFlow
     *
     * @param keCLineItemReeferVO
     * @return
     */
    private static PIAirFlowType getReeferDetailsAirFlow(CLineItemReeferVO keCLineItemReeferVO) {
        log
                .debug("[Method Entry][CBookingCarrierCargoBuilder:getReeferDetailsAirFlow]");
        PIAirFlowType keAirFlowType = null;
        if (!CBKFeedUtil.isEmpty(keCLineItemReeferVO.getAirFlow())) {

            if (null != keCLineItemReeferVO.getAirFlowUOM()
                    && null != keCLineItemReeferVO.getAirFlow()) {
                if (IBookingFeedConstants.EXPORT_BC_BK_HARM_CBF
                        .equals(keCLineItemReeferVO.getAirFlowUOM())) {
                    keAirFlowType = getObject(PIAirFlowType.class, keAirFlowType);
                    keAirFlowType.setUOM(AirFlowUOMTypeValues.CBF);
                } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_CBM
                        .equals(keCLineItemReeferVO.getAirFlowUOM())) {
                    keAirFlowType = getObject(PIAirFlowType.class, keAirFlowType);
                    keAirFlowType.setUOM(AirFlowUOMTypeValues.CBM);
                }
                if (null != keAirFlowType && null != keAirFlowType.getUOM()) {
                    try {
                        keAirFlowType.setValue(new BigDecimal(keCLineItemReeferVO
                                .getAirFlow()));
                    } catch (Exception e) {
                        log.error("Exception in getReeferDetailsAirFlow :" + CIntegratorUtil.getStackTrace(e));
                    }
                }
            }

        }
        log
                .debug("[Method Exit][CBookingCarrierCargoBuilder:populateReeferDetailsAirFlow]");
        return keAirFlowType;
    }

    /**
     * Function to get ReeferDetails HumidificationRequested
     *
     * @param keCLineItemReeferVO
     * @return
     */
    private static IndicatorTypeValues getReeferDetailsHumidificationRequested(CLineItemReeferVO keCLineItemReeferVO) {
        log
                .debug("[Method Entry][CBookingCarrierCargoBuilder:getReeferDetailsHumidificationRequested]");
        IndicatorTypeValues reeferDetailsHumidificationRequested = null;
        if (!CBKFeedUtil.isEmpty(keCLineItemReeferVO
                .getHumidificationRequested())) {
            if (IBookingFeedConstants.EXPORT_BC_BK_HARM_TRUE
                    .equalsIgnoreCase(keCLineItemReeferVO.getHumidificationRequested())) {
                reeferDetailsHumidificationRequested = IndicatorTypeValues.TRUE;
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierCargoBuilder:getReeferDetailsHumidificationRequested]");
        return reeferDetailsHumidificationRequested;
    }

    /**
     * Function to get ReeferDetails PercentHumidity
     *
     * @param keCLineItemReeferVO
     * @return
     */
    private static PIHumidityType getReeferDetailsPercentHumidity(CLineItemReeferVO keCLineItemReeferVO) {
        log
                .debug("[Method Entry][CBookingCarrierCargoBuilder:getReeferDetailsPercentHumidity]");
        PIHumidityType keHumidityType = null;
        if (!CBKFeedUtil.isEmpty(keCLineItemReeferVO.getPercentHumidity())) {


            if (!CBKFeedUtil.isEmpty(keCLineItemReeferVO
                    .getPercentHumidityUOM())
                    && !CBKFeedUtil.isEmpty(keCLineItemReeferVO
                    .getPercentHumidity())) {
                if (IBookingFeedConstants.EXPORT_BC_BK_HARM_EQUIPMENT_PERCENT_HUMIDITY_PERCENT_OF_MOISTURE_IN_AIR
                        .equals(keCLineItemReeferVO.getPercentHumidityUOM())) {
                    keHumidityType = getObject(PIHumidityType.class, keHumidityType);
                    keHumidityType
                            .setUOM(PIHumidityUOMTypeValues.PERCENT_OF_MOISTURE_IN_AIR);
                }
                if (null != keHumidityType && null != keHumidityType.getUOM()) {
                    try {
                        keHumidityType.setValue(new BigDecimal(keCLineItemReeferVO
                                .getPercentHumidity()));
                    } catch (Exception e) {
                        log.error("Exception in getReeferDetailsPercentHumidity :" + CIntegratorUtil.getStackTrace(e));
                    }
                }
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierCargoBuilder:getReeferDetailsPercentHumidity]");
        return keHumidityType;

    }

    /**
     * Function to get ReeferDetails GensetRequested
     */
    private static IndicatorTypeValues getReeferDetailsGensetRequested(CLineItemReeferVO keCLineItemReeferVO) {
        log
                .debug("[Method Entry][CBookingCarrierCargoBuilder:getReeferDetailsGensetRequested]");
        IndicatorTypeValues reeferDetailsGensetRequested = null;
        if (!CBKFeedUtil.isEmpty(keCLineItemReeferVO.getGensetRequested())) {
            if (IBookingFeedConstants.EXPORT_BC_BK_HARM_TRUE
                    .equalsIgnoreCase(keCLineItemReeferVO.getGensetRequested())) {
                reeferDetailsGensetRequested = IndicatorTypeValues.TRUE;
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierCargoBuilder:getReeferDetailsGensetRequested]");
        return reeferDetailsGensetRequested;
    }

    /**
     * Function to get ReeferDetails ControlledAtmosphereRequested
     *
     * @param keCLineItemReeferVO
     * @return
     */
    private static IndicatorTypeValues getReeferDetailsControlledAtmosphereRequested(CLineItemReeferVO keCLineItemReeferVO) {
        log
                .debug("[Method Entry][CBookingCarrierCargoBuilder:getReeferDetailsControlledAtmosphereRequested]");
        IndicatorTypeValues reeferDetailsControlledAtmosphereRequested = null;
        if (!CBKFeedUtil.isEmpty(keCLineItemReeferVO
                .getControlledAtmosphereRequested())) {
            if (IBookingFeedConstants.EXPORT_BC_BK_HARM_TRUE
                    .equalsIgnoreCase(keCLineItemReeferVO
                            .getControlledAtmosphereRequested())) {
                reeferDetailsControlledAtmosphereRequested = IndicatorTypeValues.TRUE;
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierCargoBuilder:getReeferDetailsControlledAtmosphereRequested]");
        return reeferDetailsControlledAtmosphereRequested;
    }

    /**
     * Function to get ReeferDetails ControlledAtmosphereSettings
     *
     * @param keCLineItemReeferVO
     * @return
     */
    private static List<PIBKControlledAtmosphereType> getReeferDetailsControlledAtmosphereSettings(CLineItemReeferVO keCLineItemReeferVO) {
        log
                .debug("[Method Entry][CBookingCarrierCargoBuilder:getReeferDetailsControlledAtmosphereSettings]");
        List<PIBKControlledAtmosphereType> keBKControlledAtmosphereTypeList = null;
        if (null != keCLineItemReeferVO.getAtmosphereSettings()
                && !keCLineItemReeferVO.getAtmosphereSettings().isEmpty()) {

            List<CAtmosphereSettingsVO> atmosphereSettingsList = keCLineItemReeferVO
                    .getAtmosphereSettings();

            for (CAtmosphereSettingsVO atmosphereSettings : atmosphereSettingsList) {
                PIBKControlledAtmosphereType keBKControlledAtmosphereType = null;
                if (!CBKFeedUtil.isEmpty(atmosphereSettings.getGas())
                        && !CBKFeedUtil.isEmpty(atmosphereSettings.getLevel())
                        && !CBKFeedUtil.isEmpty(atmosphereSettings.getUOM())) {
                    if (null == keBKControlledAtmosphereTypeList) {
                        keBKControlledAtmosphereTypeList = new ArrayList<PIBKControlledAtmosphereType>();
                    }
                    if (IBookingFeedConstants.EXPORT_BC_BK_HARM_GAS_NITROGEN
                            .equals(atmosphereSettings.getGas())) {
                        keBKControlledAtmosphereType = getObject(PIBKControlledAtmosphereType.class, keBKControlledAtmosphereType);
                        keBKControlledAtmosphereType
                                .setGas(ControlledAtmosphereGasValues.NITROGEN);
                    } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_GAS_OXYGEN
                            .equals(atmosphereSettings.getGas())) {
                        keBKControlledAtmosphereType = getObject(PIBKControlledAtmosphereType.class, keBKControlledAtmosphereType);
                        keBKControlledAtmosphereType
                                .setGas(ControlledAtmosphereGasValues.OXYGEN);
                    } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_GAS_CARBON_DIOXIDE
                            .equals(atmosphereSettings.getGas())) {
                        keBKControlledAtmosphereType = getObject(PIBKControlledAtmosphereType.class, keBKControlledAtmosphereType);
                        keBKControlledAtmosphereType
                                .setGas(ControlledAtmosphereGasValues.CARBON_DIOXIDE);
                    } else {
                        continue;
                    }
                    if (IBookingFeedConstants.EXPORT_BC_BK_HARM_GAS_PERCENT
                            .equals(atmosphereSettings.getUOM())) {
                        keBKControlledAtmosphereType = getObject(PIBKControlledAtmosphereType.class, keBKControlledAtmosphereType);
                        keBKControlledAtmosphereType
                                .setUOM(PIControlledAtmosUOMTypeValues.PERCENT);
                    } else {
                        continue;
                    }
                    try {
                        keBKControlledAtmosphereType.setValue(new BigDecimal(
                                atmosphereSettings.getLevel()));
                    } catch (Exception e) {
                        log.error("Exception in populateReeferDetailsControlledAtmosphereSettings:" + CIntegratorUtil.getStackTrace(e));
                    }
                    keBKControlledAtmosphereTypeList.add(keBKControlledAtmosphereType);

                }

            }
        }
        log
                .debug("[Method Exit][CBookingCarrierCargoBuilder:populateReeferDetailsControlledAtmosphereSettings]");
        return keBKControlledAtmosphereTypeList;
    }

    /**
     * Function to get ReeferDetails TemperatureControlInstructions
     *
     * @param keCLineItemReeferVO
     * @return
     */
    private static String getReeferDetailsTemperatureControlInstructions(CLineItemReeferVO keCLineItemReeferVO) {
        log
                .debug("[Method Entry][CBookingCarrierCargoBuilder:getReeferDetailsTemperatureControlInstructions]");
        String reeferDetailsTemperatureControlInstructions = null;
        if (!CBKFeedUtil.isEmpty(keCLineItemReeferVO
                .getTemperatureInstruction())) {
            reeferDetailsTemperatureControlInstructions = keCLineItemReeferVO
                    .getTemperatureInstruction();
        }
        log
                .debug("[Method Exit][CBookingCarrierCargoBuilder:getReeferDetailsTemperatureControlInstructions]");
        return reeferDetailsTemperatureControlInstructions;
    }

    /**
     * Function to populate CargoInnerPackage
     *
     * @param keBCInnerPackageType
     * @param bkHarmInnerPackageType
     */
    private static void populateCargoInnerPackage(
            PIBCInnerPackageType keBCInnerPackageType,
            InnerPackageType bkHarmInnerPackageType) {
        log
                .debug("[Method Entry][CBookingCarrierCargoBuilder:populateCargoInnerPackage]");
        if (null != bkHarmInnerPackageType.getPackageDetails()) {
            populateCargoInnerPackageDetailsType(keBCInnerPackageType,
                    bkHarmInnerPackageType.getPackageDetails());
        }
        if (null != bkHarmInnerPackageType.getInnerInnerPackage()
                && !bkHarmInnerPackageType.getInnerInnerPackage().isEmpty()) {
            List<com.inttra.mercury.common.schema.bkws.core.v1.InnerInnerPackageType> innerInnerPackageTypeList = bkHarmInnerPackageType
                    .getInnerInnerPackage();
            for (com.inttra.mercury.common.schema.bkws.core.v1.InnerInnerPackageType innerInnerPackageType : innerInnerPackageTypeList) {
                if (null != innerInnerPackageType
                        .getPackageDetails()) {
                    PIBCInnerInnerPackageType keBCInnerInnerPackageType = new PIBCInnerInnerPackageType();
                    populateCargoInnerPackageDetailsType(
                            keBCInnerInnerPackageType, innerInnerPackageType
                                    .getPackageDetails());
                    keBCInnerPackageType.getInnerInnerPackage().add(
                            keBCInnerInnerPackageType);
                }
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierCargoBuilder:populateCargoInnerPackage]");

    }

    /**
     * Function to populate CargoInnerPackageDetailsType
     *
     * @param keBCInnerPackageType
     * @param bkHarmPackageDetailsType
     */
    protected static void populateCargoInnerPackageDetailsType(
            PIBCInnerPackageType keBCInnerPackageType,
            PackageDetailsType bkHarmPackageDetailsType) {
        log
                .debug("[Method Entry][CBookingCarrierCargoBuilder:populateCargoInnerPackageDetailsType]");
        PIBCPackageDetailsType keBCPackageDetailsType = getCargoOuterInnerPackageDetailsType(bkHarmPackageDetailsType);
        if (null != keBCPackageDetailsType) {
            keBCInnerPackageType.setPackageDetails(keBCPackageDetailsType);
        }

        log
                .debug("[Method Exit][CBookingCarrierCargoBuilder:populateCargoInnerPackageDetailsType]");
    }

    /**
     * Function to populate Cargo PackageDetailsType for inner package
     */
    protected static void populateCargoInnerPackageDetailsType(
            PIBCInnerInnerPackageType keBCInnerInnerPackageType,
            PackageDetailsType bkHarmPackageDetailsType) {
        log
                .debug("[Method Entry][CBookingCarrierCargoBuilder:populateCargoInnerPackageDetailsType]");

        PIBCPackageDetailsType keBCPackageDetailsType = getCargoOuterInnerPackageDetailsType(bkHarmPackageDetailsType);
        if (null != keBCPackageDetailsType) {
            keBCInnerInnerPackageType.setPackageDetails(keBCPackageDetailsType);
        }
        log
                .debug("[Method Exit][CBookingCarrierCargoBuilder:populateCargoInnerPackageDetailsType]");
    }

    /**
     * Function to populate CargoOuterPackageDetailsType
     *
     * @param keBCOuterPackageType
     * @param bkHarmPackageDetailsType
     */
    private static void populateCargoOuterPackageDetailsType(
            PIBCOuterPackageType keBCOuterPackageType,
            PackageDetailsType bkHarmPackageDetailsType) {
        log
                .debug("[Method Entry][CBookingCarrierCargoBuilder:populateCargoPackageDetailsType]");

        PIBCPackageDetailsType keBCPackageDetailsType = getCargoOuterInnerPackageDetailsType(bkHarmPackageDetailsType);
        if (null != keBCPackageDetailsType) {
            keBCOuterPackageType.setPackageDetails(keBCPackageDetailsType);
        }

        if (null != bkHarmPackageDetailsType.getOutOfGaugeDetails()) {
            populateCargoOutOfGaugeDetails(keBCPackageDetailsType,
                    bkHarmPackageDetailsType);
        }

        keBCOuterPackageType.setPackageDetails(keBCPackageDetailsType);
        log.debug("[Method Exit][CBookingCarrierCargoBuilder:populateCargoPackageDetailsType]");
    }

    /**
     * Function to get CargoOuterInnerPackageDetailsType
     *
     * @param bkHarmPackageDetailsType
     * @return
     */

    private static PIBCPackageDetailsType getCargoOuterInnerPackageDetailsType(PackageDetailsType bkHarmPackageDetailsType) {
        log.debug("[Method Entry][CBookingCarrierCargoBuilder:getCargoOuterInnerPackageDetailsType]");
        PIBCPackageDetailsType keBCPackageDetailsType = null;

        Integer packageCount = getCargoPackageCount(bkHarmPackageDetailsType);
        if (null != packageCount) {
            keBCPackageDetailsType = getObject(PIBCPackageDetailsType.class, keBCPackageDetailsType);
            keBCPackageDetailsType.setPackageCount(packageCount);
        }
        PIPackageTypeType kePackageTypeType = getCargoPackageType(bkHarmPackageDetailsType);
        if (null != kePackageTypeType) {
            keBCPackageDetailsType = getObject(PIBCPackageDetailsType.class, keBCPackageDetailsType);
            keBCPackageDetailsType.setPackageType(kePackageTypeType);
        }
        String cargoGoodsDescription = getCargoGoodsDescription(bkHarmPackageDetailsType);
        if (null != cargoGoodsDescription) {
            keBCPackageDetailsType = getObject(PIBCPackageDetailsType.class, keBCPackageDetailsType);
            keBCPackageDetailsType.setGoodsDescription(cargoGoodsDescription);
        }
        GoodsClassification goodsClassification = getCargoGoodsClassification(bkHarmPackageDetailsType);
        if (null != goodsClassification) {
            keBCPackageDetailsType = getObject(PIBCPackageDetailsType.class, keBCPackageDetailsType);
            keBCPackageDetailsType.setGoodsClassification(goodsClassification);
        }
        PIWeightType keWeightType = getCargoGoodsGrossWeight(bkHarmPackageDetailsType);
        if (null != keWeightType) {
            keBCPackageDetailsType = getObject(PIBCPackageDetailsType.class, keBCPackageDetailsType);
            keBCPackageDetailsType.setGoodsGrossWeight(keWeightType);
        }
        PIVolumeType keVolumeType = getCargoGoodsGrossVolume(bkHarmPackageDetailsType);
        if (null != keVolumeType) {
            keBCPackageDetailsType = getObject(PIBCPackageDetailsType.class, keBCPackageDetailsType);
            keBCPackageDetailsType.setGoodsGrossVolume(keVolumeType);
        }
        GoodsReferences goodsReferences = getCargoGoodsReferences(bkHarmPackageDetailsType);
        if (null != goodsReferences) {
            keBCPackageDetailsType = getObject(PIBCPackageDetailsType.class, keBCPackageDetailsType);
            keBCPackageDetailsType.setGoodsReferences(goodsReferences);
        }
        List<PIBCHazardousDetailsType> keBCHazardousDetailsTypeList = getCargoHazardousDetails(bkHarmPackageDetailsType);
        if (null != keBCHazardousDetailsTypeList && !keBCHazardousDetailsTypeList.isEmpty()) {
            keBCPackageDetailsType = getObject(PIBCPackageDetailsType.class, keBCPackageDetailsType);
            keBCPackageDetailsType.getHazardousDetails().addAll(keBCHazardousDetailsTypeList);
        }
        log.debug("[Method Exit][CBookingCarrierCargoBuilder:getCargoOuterInnerPackageDetailsType]");
        return keBCPackageDetailsType;

    }

    /**
     * Function to populate Cargo OutOfGaugeDetails
     *
     * @param keBCPackageDetailsType
     * @param bkHarmPackageDetailsType
     */
    private static void populateCargoOutOfGaugeDetails(
            PIBCPackageDetailsType keBCPackageDetailsType,
            PackageDetailsType bkHarmPackageDetailsType) {

        log
                .debug("[Method Entry][CBookingCarrierCargoBuilder:populateCargoOutOfGaugeDetails]");
        if (null != bkHarmPackageDetailsType
                .getOutOfGaugeDetails()) {
            OutOfGaugeDetailsType cargoOutOfGuageDetails = bkHarmPackageDetailsType
                    .getOutOfGaugeDetails();
            if (null != cargoOutOfGuageDetails.getLength() || null != cargoOutOfGuageDetails.getHeight() ||
                    null != cargoOutOfGuageDetails.getWidth()) {
                PIOutOfGaugeDetailsType keOutOfGaugeDetailsType = CBookingCarrierHelper.getOutOfGuageDetails(cargoOutOfGuageDetails);
                if (null != keOutOfGaugeDetailsType) {
                    keBCPackageDetailsType.setOutOfGaugeDetails(keOutOfGaugeDetailsType);
                }

            }
        }
        log
                .debug("[Method Exit][CBookingCarrierCargoBuilder:populateCargoOutOfGaugeDetails]");
    }


    /**
     * Function to get Cargo PackageCount
     *
     * @param bkHarmPackageDetailsType
     * @return
     */
    private static Integer getCargoPackageCount(PackageDetailsType bkHarmPackageDetailsType) {
        Integer packageCount = null;
        log
                .debug("[Method Entry][CBookingCarrierCargoBuilder:getCargoPackageCount]");
        if (null != bkHarmPackageDetailsType.getPackageCount()) {
            try {
                packageCount = Integer
                        .parseInt(bkHarmPackageDetailsType.getPackageCount());
            } catch (NumberFormatException e) {
                log.error("Exception caught in getCargoPackageCount"
                        + e.getMessage());
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierCargoBuilder:getCargoPackageCount]");
        return packageCount;
    }

    /**
     * Function to get Cargo Package Type
     *
     * @param bkHarmPackageDetailsType
     * @return
     */
    private static PIPackageTypeType getCargoPackageType(PackageDetailsType bkHarmPackageDetailsType) {

        log
                .debug("[Method Entry][CBookingCarrierCargoBuilder:getCargoPackageDetailsType]");
        PIPackageTypeType kePackageTypeType = null;
        if (null != bkHarmPackageDetailsType.getPackageType()
                && !bkHarmPackageDetailsType.getPackageType().isEmpty()) {
            List<StringAttributeCodeType> bkHarmPackageTypeList = bkHarmPackageDetailsType
                    .getPackageType();
            kePackageTypeType = new PIPackageTypeType();
            for (StringAttributeCodeType bkHarmPackageType : bkHarmPackageTypeList) {
                if (null != bkHarmPackageType.getCode()
                        && null != bkHarmPackageType.getValue()) {
                    kePackageTypeType.setCode(bkHarmPackageType.getCode());
                    kePackageTypeType.setValue(bkHarmPackageType.getValue());
                }
            }

        }
        log
                .debug("[Method Exit][CBookingCarrierCargoBuilder:getCargoPackageDetailsType]");
        return kePackageTypeType;
    }

    /**
     * Function to get Cargo GoodsDescription
     *
     * @param bkHarmPackageDetailsType
     * @return
     */
    private static String getCargoGoodsDescription(PackageDetailsType bkHarmPackageDetailsType) {

        log
                .debug("[Method Entry][CBookingCarrierCargoBuilder:getCargoGoodsDescription]");
        String cargoGoodsDescription = null;
        if (null != bkHarmPackageDetailsType.getGoodsDescription()
                && !bkHarmPackageDetailsType.getGoodsDescription().isEmpty()) {
            cargoGoodsDescription = CBKFeedUtil
                    .concatWithSpace(bkHarmPackageDetailsType.getGoodsDescription());

        }
        log
                .debug("[Method Exit][CBookingCarrierCargoBuilder:getCargoGoodsDescription]");
        return cargoGoodsDescription;
    }

    /**
     * Function to get Cargo GoodsClassification
     */
    private static GoodsClassification getCargoGoodsClassification(PackageDetailsType bkHarmPackageDetailsType) {

        log
                .debug("[Method Entry][CBookingCarrierCargoBuilder:getCargoGoodsClassification]");
        GoodsClassification goodsClassification = null;
        if (null != bkHarmPackageDetailsType.getGoodsClassification()) {
            GoodsClassificationType bkHarmGoodsClassificationType = bkHarmPackageDetailsType
                    .getGoodsClassification();
            if (null != bkHarmGoodsClassificationType.getClassification()
                    && !bkHarmGoodsClassificationType.getClassification().isEmpty()) {

                List<StringAttributeTypeType> bkHarmClassificationList = bkHarmGoodsClassificationType
                        .getClassification();
                List<PIBKClassificationType> keBKClassificationTypeList = getClassification(bkHarmClassificationList);
                if (null != keBKClassificationTypeList && !keBKClassificationTypeList.isEmpty()) {
                    goodsClassification = getObject(GoodsClassification.class, goodsClassification);
                    goodsClassification.getClassification().addAll(keBKClassificationTypeList);
                }
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierCargoBuilder:getCargoGoodsClassification]");
        return goodsClassification;
    }

    /**
     * Function to get Classification
     *
     * @param bkHarmClassificationList
     * @return
     */
    private static List<PIBKClassificationType> getClassification(List<StringAttributeTypeType> bkHarmClassificationList) {

        log
                .debug("[Method Entry][CBookingCarrierCargoBuilder:getClassification]");
        List<PIBKClassificationType> keBKClassificationTypeList = null;
        PIBKClassificationType keBKClassificationType = null;
        for (StringAttributeTypeType bkHarmClassification : bkHarmClassificationList) {
            if (null != bkHarmClassification.getType()
                    && null != bkHarmClassification.getValue()) {
                if (null == keBKClassificationTypeList) {
                    keBKClassificationTypeList = new ArrayList<PIBKClassificationType>();
                }
                if (IBookingFeedConstants.EXPORT_BC_BK_HARM_CARGO_SCHEDB
                        .equals(bkHarmClassification.getType())) {
                    keBKClassificationType = new PIBKClassificationType();
                    keBKClassificationType
                            .setType(PIBKClassificationTypeValues.SCHED_B);
                } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_CARGO_WCO
                        .equals(bkHarmClassification.getType())) {
                    keBKClassificationType = new PIBKClassificationType();
                    keBKClassificationType
                            .setType(PIBKClassificationTypeValues.WCO);
                }
                if (null != keBKClassificationType && null != keBKClassificationType.getType()) {
                    keBKClassificationType
                            .setValue(bkHarmClassification.getValue());
                }
                if (null != keBKClassificationType) {
                    keBKClassificationTypeList.add(keBKClassificationType);
                }
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierCargoBuilder:getClassification]");
        return keBKClassificationTypeList;
    }

    /**
     * Function to get Cargo GoodsGrossWeight
     *
     * @param bkHarmPackageDetailsType
     * @return
     */
    private static PIWeightType getCargoGoodsGrossWeight(PackageDetailsType bkHarmPackageDetailsType) {

        log
                .debug("[Method Entry][CBookingCarrierCargoBuilder:getCargoGoodsGrossWeight]");
        PIWeightType keWeightType = null;
        if (null != bkHarmPackageDetailsType.getGoodsGrossWeight()) {

            if (null != bkHarmPackageDetailsType.getGoodsGrossWeight().getUOM()
                    && null != bkHarmPackageDetailsType.getGoodsGrossWeight().getValue()) {
                if (IBookingFeedConstants.EXPORT_BC_BK_HARM_EQUIPMENT_NET_WEIGHT_KGM
                        .equals(bkHarmPackageDetailsType.getGoodsGrossWeight().getUOM())) {
                    keWeightType = getObject(PIWeightType.class, keWeightType);
                    keWeightType.setUOM(WeightUOMTypeValues.KGM);
                } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_EQUIPMENT_NET_WEIGHT_LBR
                        .equals(bkHarmPackageDetailsType
                                .getGoodsGrossWeight().getUOM())) {
                    keWeightType = getObject(PIWeightType.class, keWeightType);
                    keWeightType.setUOM(WeightUOMTypeValues.LBR);
                }
                if (null != keWeightType && null != keWeightType.getUOM()) {
                    try {
                        keWeightType.setValue(new BigDecimal(bkHarmPackageDetailsType
                                .getGoodsGrossWeight().getValue()));
                    } catch (Exception e) {
                        log.error("Exception in getCargoGoodsGrossWeight :" + CIntegratorUtil.getStackTrace(e));
                    }
                }
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierCargoBuilder:getCargoGoodsGrossWeight]");
        return keWeightType;
    }

    /**
     * Function to get Cargo GoodsGrossVolume
     *
     * @param bkHarmPackageDetailsType
     * @return
     */

    private static PIVolumeType getCargoGoodsGrossVolume(PackageDetailsType bkHarmPackageDetailsType) {

        log
                .debug("[Method Entry][CBookingCarrierCargoBuilder:getCargoGoodsGrossVolume]");
        PIVolumeType keVolumeType = null;
        if (null != bkHarmPackageDetailsType.getGoodsGrossVolume()) {

            if (null != bkHarmPackageDetailsType.getGoodsGrossVolume().getUOM()
                    && null != bkHarmPackageDetailsType.getGoodsGrossVolume().getValue()) {
                if (IBookingFeedConstants.EXPORT_BC_BK_HARM_MTQ
                        .equals(bkHarmPackageDetailsType.getGoodsGrossVolume().getUOM())) {
                    keVolumeType = getObject(PIVolumeType.class, keVolumeType);
                    keVolumeType.setUOM(VolumeUOMTypeValues.MTQ);
                } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_FTQ
                        .equals(bkHarmPackageDetailsType.getGoodsGrossVolume().getUOM())) {
                    keVolumeType = getObject(PIVolumeType.class, keVolumeType);
                    keVolumeType.setUOM(VolumeUOMTypeValues.FTQ);
                }
                if (null != keVolumeType && null != keVolumeType.getUOM()) {
                    try {
                        keVolumeType.setValue(new BigDecimal(
                                bkHarmPackageDetailsType.getGoodsGrossVolume().getValue()));
                    } catch (Exception e) {
                        log.error("Exception in getCargoGoodsGrossVolume :" + CIntegratorUtil.getStackTrace(e));
                    }
                }
            }

        }
        log
                .debug("[Method Exit][CBookingCarrierCargoBuilder:getCargoGoodsGrossVolume]");
        return keVolumeType;
    }

    /**
     * Function to get Cargo GoodsReferences
     */

    private static GoodsReferences getCargoGoodsReferences(PackageDetailsType bkHarmPackageDetailsType) {

        log
                .debug("[Method Entry][CBookingCarrierCargoBuilder:getCargoGoodsReferences]");
        GoodsReferences goodsReferences = null;
        if (null != bkHarmPackageDetailsType.getGoodsReferences()) {

            ReferencesType bkHarmGoodsReferenceType = bkHarmPackageDetailsType
                    .getGoodsReferences();
            if (null != bkHarmGoodsReferenceType.getReference() && !bkHarmGoodsReferenceType.getReference().isEmpty()) {

                List<PIBKGoodsReferenceType> keBKGoodsReferenceTypeList = getCargoReference(bkHarmGoodsReferenceType);
                if (null != keBKGoodsReferenceTypeList && !keBKGoodsReferenceTypeList.isEmpty()) {
                    goodsReferences = new GoodsReferences();
                    goodsReferences.getReference().addAll(keBKGoodsReferenceTypeList);
                }
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierCargoBuilder:getCargoGoodsReferences]");
        return goodsReferences;
    }

    private static List<PIBKGoodsReferenceType> getCargoReference(ReferencesType bkHarmGoodsReferenceType) {


        log
                .debug("[Method Entry][CBookingCarrierCargoBuilder:getCargoGoodsReferences]");
        List<PIBKGoodsReferenceType> keBKGoodsReferenceTypeList = null;

        if (null != bkHarmGoodsReferenceType.getReference()
                && !bkHarmGoodsReferenceType.getReference().isEmpty()) {

            for (ReferenceType bkHarmCargoGoodsReferenceType : bkHarmGoodsReferenceType
                    .getReference()) {

                if (!CBKFeedUtil.isEmpty(bkHarmCargoGoodsReferenceType
                        .getType())
                        && !CBKFeedUtil.isEmpty(bkHarmCargoGoodsReferenceType
                        .getValue())) {
                    PIBKGoodsReferenceType keBKGoodsReferenceType = new PIBKGoodsReferenceType();

                    if (IBookingFeedConstants.EXPORT_BC_BK_HARM_REFERENCES_EXPORT_LICENSE_NUMBER
                            .equals(bkHarmCargoGoodsReferenceType.getType())) {
                        if (!CBKFeedUtil.isEmpty(bkHarmCargoGoodsReferenceType.getExpiryDate())) {
                            keBKGoodsReferenceType.setExpiryDate(bkHarmCargoGoodsReferenceType
                                    .getExpiryDate());
                        }
                        if (!CBKFeedUtil.isEmpty(bkHarmCargoGoodsReferenceType.getIssueDate())) {
                            keBKGoodsReferenceType.setIssueDate(bkHarmCargoGoodsReferenceType
                                    .getIssueDate());
                        }
                        if (null != keBKGoodsReferenceType.getExpiryDate() || null != keBKGoodsReferenceType.getIssueDate()) {
                            keBKGoodsReferenceType
                                    .setDateFormat(PIDateFormatValues.CCYYMMDD);
                            keBKGoodsReferenceType
                                    .setType(PIBKGoodsReferenceTypeValues.EXPORT_LICENSE_NUMBER);
                        }
                    } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_REFERENCES_PURCHASE_ORDER_NUMBER
                            .equals(bkHarmCargoGoodsReferenceType.getType())) {
                        keBKGoodsReferenceType
                                .setType(PIBKGoodsReferenceTypeValues.PURCHASE_ORDER_NUMBER);
                    } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_REFERENCE_STOCK_KEEPING_UNIT
                            .equals(bkHarmCargoGoodsReferenceType.getType())) {
                        keBKGoodsReferenceType
                                .setType(PIBKGoodsReferenceTypeValues.STOCK_KEEPING_UNIT);
                    } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_REFERENCES_UNIQUE_CONSIGNMENT_NUMBER
                            .equals(bkHarmCargoGoodsReferenceType.getType())) {
                        keBKGoodsReferenceType
                                .setType(PIBKGoodsReferenceTypeValues.UNIQUE_CONSIGNMENT_NUMBER);
                    } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_REFERENCES_VEHICLE_IDENTIFICATION_NUMBER
                            .equals(bkHarmCargoGoodsReferenceType.getType())) {
                        keBKGoodsReferenceType
                                .setType(PIBKGoodsReferenceTypeValues.VEHICLE_IDENTIFICATION_NUMBER);
                    } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_REFERENCES_CANADIAN_CARGO_CONTROL_NUMBER
                            .equals(bkHarmCargoGoodsReferenceType.getType())) {
                        keBKGoodsReferenceType
                                .setType(PIBKGoodsReferenceTypeValues.CANADIAN_CARGO_CONTROL_NUMBER);
                    } else { //other references need not be mapped
                        continue;
                    }
                    keBKGoodsReferenceType
                            .setValue(bkHarmCargoGoodsReferenceType.getValue());
                    if (null == keBKGoodsReferenceTypeList) {
                        keBKGoodsReferenceTypeList = new ArrayList<PIBKGoodsReferenceType>();
                    }
                    keBKGoodsReferenceTypeList.add(keBKGoodsReferenceType);
                }
            }
        }
        log.debug("[Method Exit][CBookingCarrierCargoBuilder:getCargoReference]");
        return keBKGoodsReferenceTypeList;


    }


    /**
     * Function to get Cargo HazardousDetails
     *
     * @param bkHarmPackageDetailsType
     * @return
     */

    private static List<PIBCHazardousDetailsType> getCargoHazardousDetails(PackageDetailsType bkHarmPackageDetailsType) {

        log
                .debug("[Method Entry][CBookingCarrierCargoBuilder:getCargoHazardousDetails]");
        List<PIBCHazardousDetailsType> keBCHazardousDetailsTypeList = null;
        PIBCHazardousDetailsType keBCHazardousDetailsType = null;
        if (null != bkHarmPackageDetailsType.getHazardousDetails()) {

            if (null != bkHarmPackageDetailsType.getHazardousDetails()
                    .getHazardousGoods()
                    && !bkHarmPackageDetailsType.getHazardousDetails()
                    .getHazardousGoods().isEmpty()) {
                List<HazardousGoodsType> bkHazardousGoodsTypeList = bkHarmPackageDetailsType
                        .getHazardousDetails().getHazardousGoods();
                if (null == keBCHazardousDetailsTypeList) {
                    keBCHazardousDetailsTypeList = new ArrayList<PIBCHazardousDetailsType>();
                }
                for (HazardousGoodsType bkHazardousGoodsType : bkHazardousGoodsTypeList) {
                    keBCHazardousDetailsType = new PIBCHazardousDetailsType();
                    PIBCHazardousGoodsType keBCHazardousGoodsType = new PIBCHazardousGoodsType();
                    populateHazardousGoodsIMDGPageNumber(
                            keBCHazardousGoodsType, bkHazardousGoodsType);
                    populateHazardousGoodsIMDGVersionNumber(
                            keBCHazardousGoodsType, bkHazardousGoodsType);
                    populateHazardousGoodsUNDGNumber(keBCHazardousGoodsType,
                            bkHazardousGoodsType);
                    populateHazardousGoodsIMOClassCode(keBCHazardousGoodsType,
                            bkHazardousGoodsType);
                    populateHazardousGoodsPackingGroupCode(
                            keBCHazardousGoodsType, bkHazardousGoodsType);
                    populateHazardousGoodsProperShippingName(
                            keBCHazardousGoodsType, bkHazardousGoodsType);
                    populateHazardousGoodsFlashPointTemperature(
                            keBCHazardousGoodsType, bkHazardousGoodsType);
                    populateHazardousGoodsEMSNumber(keBCHazardousGoodsType,
                            bkHazardousGoodsType);
                    populateHazardousGoodsTremCardNumber(
                            keBCHazardousGoodsType, bkHazardousGoodsType);
                    populateHazardousGoodsTransportInLimitedQuantitiesIndicator(
                            keBCHazardousGoodsType, bkHazardousGoodsType);
                    populateHazardousGoodsMarinePollutantStatus(
                            keBCHazardousGoodsType, bkHazardousGoodsType);
                    populateHazardousGoodsAggregationState(
                            keBCHazardousGoodsType, bkHazardousGoodsType);
                    populateHazardousGoodsInhalantHazardIndicator(
                            keBCHazardousGoodsType, bkHazardousGoodsType);
                    populateHazardousGoodsEmptyUncleanReceptacleIndicator(
                            keBCHazardousGoodsType, bkHazardousGoodsType);
                    populateHazardousGoodsTechnicalName(keBCHazardousGoodsType,
                            bkHazardousGoodsType);
                    populateHazardousGoodsPlacardInformation(
                            keBCHazardousGoodsType, bkHazardousGoodsType);
                    populateHazardousGoodsHazardousGoodsComments(
                            keBCHazardousGoodsType, bkHazardousGoodsType);
                    populateHazardousGoodsRadioactiveGoodsInformation(
                            keBCHazardousGoodsType, bkHazardousGoodsType);
                    populateHazardousGoodsIBCPackageCode(
                            keBCHazardousGoodsType, bkHazardousGoodsType);
                    populateHazardousGoodsRegulatoryInformation(
                            keBCHazardousGoodsType, bkHazardousGoodsType);
                    populateHazardousGoodsNetNetWeight(keBCHazardousGoodsType,
                            bkHazardousGoodsType);
                    populateHazardousGoodsNetVolume(keBCHazardousGoodsType,
                            bkHazardousGoodsType);
                    populateHazardousGoodsRadiactivityMeasure(
                            keBCHazardousGoodsType, bkHazardousGoodsType);
                    populateHazardousGoodsAcidConcentration(
                            keBCHazardousGoodsType, bkHazardousGoodsType);
                    populateHazardousGoodsHazardousGoodsContacts(
                            keBCHazardousGoodsType, bkHazardousGoodsType);
                    if (null != keBCHazardousGoodsType) {
                        keBCHazardousDetailsType.getHazardousGoods().add(
                                keBCHazardousGoodsType);
                    }
                    if (null != keBCHazardousDetailsType) {
                        keBCHazardousDetailsTypeList.add(keBCHazardousDetailsType);
                    }

                }
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierCargoBuilder:getCargoHazardousDetails]");
        return keBCHazardousDetailsTypeList;
    }

    /**
     * Function to populate HazardousGoods IMDGVersionNumber
     *
     * @param keBCHazardousGoodsType
     * @param bkHazardousGoodsType
     */
    private static void populateHazardousGoodsIMDGVersionNumber(
            PIBCHazardousGoodsType keBCHazardousGoodsType,
            HazardousGoodsType bkHazardousGoodsType) {
        log
                .debug("[Method Entry][CBookingCarrierCargoBuilder:populateHazardousGoodsIMDGVersionNumber]");
        if (!CBKFeedUtil.isEmpty(bkHazardousGoodsType.getIMDGVersionNumber())) {
            keBCHazardousGoodsType.setIMDGVersionNumber(bkHazardousGoodsType
                    .getIMDGVersionNumber());
        }
        log
                .debug("[Method Entry][CBookingCarrierCargoBuilder:populateHazardousGoodsIMDGVersionNumber]");
    }

    /**
     * Function to populate HazardousGoods IMDGPageNumber
     *
     * @param keBCHazardousGoodsType
     * @param bkHazardousGoodsType
     */
    private static void populateHazardousGoodsIMDGPageNumber(
            PIBCHazardousGoodsType keBCHazardousGoodsType,
            HazardousGoodsType bkHazardousGoodsType) {

        log
                .debug("[Method Entry][CBookingCarrierCargoBuilder:populateHazardousGoodsIMDGPageNumber]");
        if (!CBKFeedUtil.isEmpty(bkHazardousGoodsType.getIMDGPageNumber())) {
            keBCHazardousGoodsType.setIMDGPageNumber(bkHazardousGoodsType
                    .getIMDGPageNumber());
        }
        log
                .debug("[Method Entry][CBookingCarrierCargoBuilder:populateHazardousGoodsIMDGPageNumber]");
    }

    /**
     * Function to populate HazardousGoods UNDGNumber
     *
     * @param keBCHazardousGoodsType
     * @param bkHazardousGoodsType
     */
    private static void populateHazardousGoodsUNDGNumber(
            PIBCHazardousGoodsType keBCHazardousGoodsType,
            HazardousGoodsType bkHazardousGoodsType) {

        log
                .debug("[Method Entry][CBookingCarrierCargoBuilder:populateHazardousGoodsUNDGNumber]");
        if (!CBKFeedUtil.isEmpty(bkHazardousGoodsType.getUNDGNumber())) {
            try {
                keBCHazardousGoodsType.setUNDGNumber(new BigInteger(
                        bkHazardousGoodsType.getUNDGNumber()));
            } catch (Exception e) {
                log.error("Exception in populateHazardousGoodsUNDGNumber" + CIntegratorUtil.getStackTrace(e));
            }
        }
        log
                .debug("[Method Entry][CBookingCarrierCargoBuilder:populateHazardousGoodsUNDGNumber]");
    }

    /**
     * Function to populate HazardousGoods IMOClassCode
     */
    private static void populateHazardousGoodsIMOClassCode(
            PIBCHazardousGoodsType keBCHazardousGoodsType,
            HazardousGoodsType bkHarmHazardousGoodsIMOClassCode) {
        log
                .debug("[Method Entry][CBookingCarrierCargoBuilder:populateHazardousGoodsIMOClassCode]");
        if (null != bkHarmHazardousGoodsIMOClassCode.getIMOClassCode()
                && !bkHarmHazardousGoodsIMOClassCode.getIMOClassCode().isEmpty()) {
            List<String> imoClassCodeList = bkHarmHazardousGoodsIMOClassCode.getIMOClassCode();
            for (String imoClassCode : imoClassCodeList) {
                if (!CBKFeedUtil.isEmpty(imoClassCode)) {
                    keBCHazardousGoodsType.getIMOClassCode().add(imoClassCode);
                }
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierCargoBuilder:populateHazardousGoodsIMOClassCode]");

    }

    /**
     * Function to populate HazardousGoods PackingGroupCode
     *
     * @param keBCHazardousGoodsType
     * @param bkHazardousGoodsType
     */

    private static void populateHazardousGoodsPackingGroupCode(
            PIBCHazardousGoodsType keBCHazardousGoodsType,
            HazardousGoodsType bkHazardousGoodsType) {

        log
                .debug("[Method Entry][CBookingCarrierCargoBuilder:populateHazardousGoodsPackingGroupCode]");
        if (!CBKFeedUtil.isEmpty(bkHazardousGoodsType.getPackingGroupCode())) {
            if (IBookingFeedConstants.EXPORT_BC_BK_HARM_GREAT_DANGER
                    .equals(bkHazardousGoodsType.getPackingGroupCode())) {
                keBCHazardousGoodsType
                        .setPackingGroupCode(PackingGroupCodeTypeValues.GREAT_DANGER);
            } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_MEDIUM_DANGER
                    .equals(bkHazardousGoodsType.getPackingGroupCode())) {
                keBCHazardousGoodsType
                        .setPackingGroupCode(PackingGroupCodeTypeValues.MEDIUM_DANGER);
            } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_MINOR_DANGER
                    .equals(bkHazardousGoodsType.getPackingGroupCode())) {
                keBCHazardousGoodsType
                        .setPackingGroupCode(PackingGroupCodeTypeValues.MINOR_DANGER);
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierCargoBuilder:populateHazardousGoodsPackingGroupCode]");
    }

    /**
     * Function to populate HazardousGoods ProperShippingName
     *
     * @param keBCHazardousGoodsType
     * @param bkHazardousGoodsType
     */

    private static void populateHazardousGoodsProperShippingName(
            PIBCHazardousGoodsType keBCHazardousGoodsType,
            HazardousGoodsType bkHazardousGoodsType) {

        log
                .debug("[Method Entry][CBookingCarrierCargoBuilder:populateHazardousGoodsProperShippingName]");
        if (null != bkHazardousGoodsType.getProperShippingName()
                && !bkHazardousGoodsType.getProperShippingName().isEmpty()) {
            keBCHazardousGoodsType.setProperShippingName(CBKFeedUtil
                    .concatWithSpace(bkHazardousGoodsType
                            .getProperShippingName()));

        }
        log
                .debug("[Method Exit][CBookingCarrierCargoBuilder:populateHazardousGoodsProperShippingName]");
    }

    /**
     * Function to populate HazardousGoods FlashPointTemperature
     *
     * @param keBCHazardousGoodsType
     * @param bkHazardousGoodsType
     */

    private static void populateHazardousGoodsFlashPointTemperature(
            PIBCHazardousGoodsType keBCHazardousGoodsType,
            HazardousGoodsType bkHazardousGoodsType) {

        log
                .debug("[Method Entry][CBookingCarrierCargoBuilder:populateHazardousGoodsFlashPointTemperature]");
        if (null != bkHazardousGoodsType
                .getFlashpointTemperature()) {
            PITemperatureType keTemperatureType = null;
            if (null != bkHazardousGoodsType.getFlashpointTemperature()
                    .getUOM()
                    && null != bkHazardousGoodsType.getFlashpointTemperature()
                    .getValue()) {

                if (IBookingFeedConstants.EXPORT_BC_BK_HARM_TEMP_CEL
                        .equals(bkHazardousGoodsType.getFlashpointTemperature()
                                .getUOM())) {
                    keTemperatureType = getObject(PITemperatureType.class, keTemperatureType);
                    keTemperatureType.setUOM(TemperatureUOMTypeValues.CEL);
                } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_TEMP_FAH
                        .equals(bkHazardousGoodsType.getFlashpointTemperature()
                                .getUOM())) {
                    keTemperatureType = getObject(PITemperatureType.class, keTemperatureType);
                    keTemperatureType.setUOM(TemperatureUOMTypeValues.FAH);
                }
                if (null != keTemperatureType && null != keTemperatureType.getUOM()) {
                    try {
                        keTemperatureType.setValue(new BigDecimal(bkHazardousGoodsType
                                .getFlashpointTemperature().getValue()));
                    } catch (Exception e) {
                        log.error("Exception in populateHazardousGoodsFlashPointTemperature: " + CIntegratorUtil.getStackTrace(e));
                    }
                }
                if (null != keTemperatureType) {
                    keBCHazardousGoodsType
                            .setFlashpointTemperature(keTemperatureType);
                }


            }
        }
        log
                .debug("[Method Exit][CBookingCarrierCargoBuilder:populateHazardousGoodsFlashPointTemperature]");
    }

    /**
     * Function to populateHazardousGoodsEMSNumber
     *
     * @param keBCHazardousGoodsType
     * @param bkHazardousGoodsType
     */
    private static void populateHazardousGoodsEMSNumber(
            PIBCHazardousGoodsType keBCHazardousGoodsType,
            HazardousGoodsType bkHazardousGoodsType) {

        log
                .debug("[Method Entry][CBookingCarrierCargoBuilder:populateHazardousGoodsEMSNumber]");
        if (!CBKFeedUtil.isEmpty(bkHazardousGoodsType.getEMSNumber())) {
            keBCHazardousGoodsType.setEMSNumber(bkHazardousGoodsType
                    .getEMSNumber());
        }
        log
                .debug("[Method Exit][CBookingCarrierCargoBuilder:populateHazardousGoodsEMSNumber]");
    }

    /**
     * Function to populate HazardousGoodsTremCardNumber
     *
     * @param keBCHazardousGoodsType
     * @param bkHazardousGoodsType
     */
    private static void populateHazardousGoodsTremCardNumber(
            PIBCHazardousGoodsType keBCHazardousGoodsType,
            HazardousGoodsType bkHazardousGoodsType) {

        log
                .debug("[Method Entry][CBookingCarrierCargoBuilder:populateHazardousGoodsTremCardNumber]");
        if (!CBKFeedUtil.isEmpty(bkHazardousGoodsType.getTremCardNumber())) {
            keBCHazardousGoodsType.setTremCardNumber(bkHazardousGoodsType
                    .getTremCardNumber());
        }
        log
                .debug("[Method Exit][CBookingCarrierCargoBuilder:populateHazardousGoodsTremCardNumber]");

    }

    /**
     * Function to populate HazardousGoods TransportInLimitedQuantitiesIndicator
     *
     * @param keBCHazardousGoodsType
     * @param bkHazardousGoodsType
     */
    private static void populateHazardousGoodsTransportInLimitedQuantitiesIndicator(
            PIBCHazardousGoodsType keBCHazardousGoodsType,
            HazardousGoodsType bkHazardousGoodsType) {

        log
                .debug("[Method Entry][CBookingCarrierCargoBuilder:populateHazardousGoodsTransportInLimitedQuantitiesIndicator]");
        if (!CBKFeedUtil.isEmpty(bkHazardousGoodsType
                .getTransportInLimitedQuantitiesIndicator())) {
            if (IBookingFeedConstants.EXPORT_BC_BK_HARM_TRUE
                    .equals(bkHazardousGoodsType
                            .getTransportInLimitedQuantitiesIndicator())) {
                keBCHazardousGoodsType
                        .setTransportInLimitedQuantitiesIndicator(IndicatorTypeValues.TRUE);
            } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_FALSE
                    .equals(bkHazardousGoodsType
                            .getTransportInLimitedQuantitiesIndicator()))
                keBCHazardousGoodsType
                        .setTransportInLimitedQuantitiesIndicator(IndicatorTypeValues.FALSE);
        }
        log
                .debug("[Method Exit][CBookingCarrierCargoBuilder:populateHazardousGoodsTransportInLimitedQuantitiesIndicator]");
    }

    /**
     * Function to populate HazardousGoods MarinePollutantStatus
     *
     * @param keBCHazardousGoodsType
     * @param bkHazardousGoodsType
     */

    private static void populateHazardousGoodsMarinePollutantStatus(
            PIBCHazardousGoodsType keBCHazardousGoodsType,
            HazardousGoodsType bkHazardousGoodsType) {

        log
                .debug("[Method Entry][CBookingCarrierCargoBuilder:populateHazardousGoodsMarinePollutantStatus]");
        if (!CBKFeedUtil.isEmpty(bkHazardousGoodsType
                .getMarinePollutantStatus())) {
            if (IBookingFeedConstants.EXPORT_BC_BK_HARM_NOT_MARINE_POLLUTANT
                    .equals(bkHazardousGoodsType.getMarinePollutantStatus())) {
                keBCHazardousGoodsType
                        .setMarinePollutantStatus(MarinePollutantStatusValues.NOT_MARINE_POLLUTANT);
            } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_MARINE_POLLUTANT
                    .equals(bkHazardousGoodsType.getMarinePollutantStatus())) {
                keBCHazardousGoodsType
                        .setMarinePollutantStatus(MarinePollutantStatusValues.MARINE_POLLUTANT);
            } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_SEVERE_MARINE_POLLUTANT
                    .equals(bkHazardousGoodsType.getMarinePollutantStatus())) {
                keBCHazardousGoodsType
                        .setMarinePollutantStatus(MarinePollutantStatusValues.SEVERE_MARINE_POLLUTANT);
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierCargoBuilder:populateHazardousGoodsMarinePollutantStatus]");
    }

    /**
     * Function to populate HazardousGoods AggregationState
     *
     * @param keBCHazardousGoodsType
     * @param bkHazardousGoodsType
     */
    private static void populateHazardousGoodsAggregationState(
            PIBCHazardousGoodsType keBCHazardousGoodsType,
            HazardousGoodsType bkHazardousGoodsType) {

        log
                .debug("[Method Entry][CBookingCarrierCargoBuilder:populateHazardousGoodsAggregationState]");
        if (!CBKFeedUtil.isEmpty(bkHazardousGoodsType.getAggregationState())) {
            if (IBookingFeedConstants.EXPORT_BC_BK_HARM_SOLID
                    .equals(bkHazardousGoodsType.getAggregationState())) {
                keBCHazardousGoodsType
                        .setAggregationState(AggregationStateValues.SOLID);
            } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_LIQUID
                    .equals(bkHazardousGoodsType.getAggregationState())) {
                keBCHazardousGoodsType
                        .setAggregationState(AggregationStateValues.LIQUID);
            } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_GAS
                    .equals(bkHazardousGoodsType.getAggregationState())) {
                keBCHazardousGoodsType
                        .setAggregationState(AggregationStateValues.GAS);
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierCargoBuilder:populateHazardousGoodsAggregationState]");
    }

    /**
     * Function to populate HazardousGoods InhalantHazardIndicator
     *
     * @param keBCHazardousGoodsType
     * @param bkHazardousGoodsType
     */
    private static void populateHazardousGoodsInhalantHazardIndicator(
            PIBCHazardousGoodsType keBCHazardousGoodsType,
            HazardousGoodsType bkHazardousGoodsType) {

        log
                .debug("[Method Entry][CBookingCarrierCargoBuilder:populateHazardousGoodsInhalantHazardIndicator]");
        if (!CBKFeedUtil.isEmpty(bkHazardousGoodsType
                .getInhalantHazardIndicator())) {
            if (IBookingFeedConstants.EXPORT_BC_BK_HARM_TRUE
                    .equals(bkHazardousGoodsType.getInhalantHazardIndicator())) {
                keBCHazardousGoodsType
                        .setInhalantHazardIndicator(IndicatorTypeValues.TRUE);
            } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_FALSE
                    .equals(bkHazardousGoodsType.getInhalantHazardIndicator())) {
                keBCHazardousGoodsType
                        .setInhalantHazardIndicator(IndicatorTypeValues.FALSE);
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierCargoBuilder:populateHazardousGoodsInhalantHazardIndicator]");
    }

    /**
     * Function to populate HazardousGoods EmptyUncleanReceptacleIndicator
     *
     * @param keBCHazardousGoodsType
     * @param bkHazardousGoodsType
     */
    private static void populateHazardousGoodsEmptyUncleanReceptacleIndicator(
            PIBCHazardousGoodsType keBCHazardousGoodsType,
            HazardousGoodsType bkHazardousGoodsType) {

        log
                .debug("[Method Entry][CBookingCarrierCargoBuilder:populateHazardousGoodsEmptyUncleanReceptacleIndicator]");
        if (!CBKFeedUtil.isEmpty(bkHazardousGoodsType
                .getEmptyUncleanReceptacleIndicator())) {
            if (IBookingFeedConstants.EXPORT_BC_BK_HARM_TRUE
                    .equals(bkHazardousGoodsType
                            .getEmptyUncleanReceptacleIndicator())) {
                keBCHazardousGoodsType
                        .setEmptyUncleanReceptacleIndicator(IndicatorTypeValues.TRUE);
            } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_FALSE
                    .equals(bkHazardousGoodsType
                            .getEmptyUncleanReceptacleIndicator())) {
                keBCHazardousGoodsType
                        .setEmptyUncleanReceptacleIndicator(IndicatorTypeValues.FALSE);
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierCargoBuilder:populateHazardousGoodsEmptyUncleanReceptacleIndicator]");
    }

    /**
     * Function to populate HazardousGoods TechnicalName
     *
     * @param keBCHazardousGoodsType
     * @param bkHazardousGoodsType
     */
    private static void populateHazardousGoodsTechnicalName(
            PIBCHazardousGoodsType keBCHazardousGoodsType,
            HazardousGoodsType bkHazardousGoodsType) {

        log
                .debug("[Method Entry][CBookingCarrierCargoBuilder:populateHazardousGoodsTechnicalName]");
        if (null != bkHazardousGoodsType.getTechnicalName()
                && !bkHazardousGoodsType.getTechnicalName().isEmpty()) {
            keBCHazardousGoodsType.setTechnicalName(CBKFeedUtil
                    .concatWithSpace(bkHazardousGoodsType.getTechnicalName()));

        }
        log
                .debug("[Method Exit][CBookingCarrierCargoBuilder:populateHazardousGoodsTechnicalName]");
    }

    /**
     * Function to populate HazardousGoods PlacardInformation
     *
     * @param keBCHazardousGoodsType
     * @param bkHazardousGoodsType
     */
    private static void populateHazardousGoodsPlacardInformation(
            PIBCHazardousGoodsType keBCHazardousGoodsType,
            HazardousGoodsType bkHazardousGoodsType) {

        log
                .debug("[Method Entry][CBookingCarrierCargoBuilder:populateHazardousGoodsPlacardInformation]");
        if (null != bkHazardousGoodsType.getPlacardInformation()
                && !bkHazardousGoodsType.getPlacardInformation().isEmpty()) {
            keBCHazardousGoodsType.setPlacardInformation(CBKFeedUtil
                    .concatWithSpace(bkHazardousGoodsType
                            .getPlacardInformation()));

        }
        log
                .debug("[Method Exit][CBookingCarrierCargoBuilder:populateHazardousGoodsPlacardInformation]");
    }

    /**
     * Function to populate HazardousGoods HazardousGoodsComments
     *
     * @param keBCHazardousGoodsType
     * @param bkHazardousGoodsType
     */

    private static void populateHazardousGoodsHazardousGoodsComments(
            PIBCHazardousGoodsType keBCHazardousGoodsType,
            HazardousGoodsType bkHazardousGoodsType) {

        log
                .debug("[Method Entry][CBookingCarrierCargoBuilder:populateHazardousGoodsHazardousGoodsComments]");
        if (null != bkHazardousGoodsType.getHazardousGoodsComments()
                && !bkHazardousGoodsType.getHazardousGoodsComments().isEmpty()) {
            keBCHazardousGoodsType.setHazardousGoodsComments(CBKFeedUtil
                    .concatWithSpace(bkHazardousGoodsType
                            .getHazardousGoodsComments()));

        }
        log
                .debug("[Method Exit][CBookingCarrierCargoBuilder:populateHazardousGoodsHazardousGoodsComments]");
    }

    /**
     * Function to populate HazardousGoods RadioactiveGoodsInformation
     *
     * @param keBCHazardousGoodsType
     * @param bkHazardousGoodsType
     */
    private static void populateHazardousGoodsRadioactiveGoodsInformation(
            PIBCHazardousGoodsType keBCHazardousGoodsType,
            HazardousGoodsType bkHazardousGoodsType) {

        log
                .debug("[Method Entry][CBookingCarrierCargoBuilder:populateHazardousGoodsRadioactiveGoodsInformation]");
        if (null != bkHazardousGoodsType.getRadioactiveGoodsInformation()
                && !bkHazardousGoodsType.getRadioactiveGoodsInformation().isEmpty()) {
            keBCHazardousGoodsType.setRadioactiveGoodsInformation(CBKFeedUtil
                    .concatWithSpace(bkHazardousGoodsType
                            .getRadioactiveGoodsInformation()));

        }
        log
                .debug("[Method Exit][CBookingCarrierCargoBuilder:populateHazardousGoodsRadioactiveGoodsInformation]");
    }

    /**
     * Function to populate HazardousGoods IBCPackageCode
     *
     * @param keBCHazardousGoodsType
     * @param bkHazardousGoodsType
     */
    private static void populateHazardousGoodsIBCPackageCode(
            PIBCHazardousGoodsType keBCHazardousGoodsType,
            HazardousGoodsType bkHazardousGoodsType) {

        log
                .debug("[Method Entry][CBookingCarrierCargoBuilder:populateHazardousGoodsIBCPackageCode]");
        if (!CBKFeedUtil.isEmpty(bkHazardousGoodsType.getIBCPackageCode())) {
            keBCHazardousGoodsType.setIBCPackageCode(bkHazardousGoodsType
                    .getIBCPackageCode());
        }
        log
                .debug("[Method Exit][CBookingCarrierCargoBuilder:populateHazardousGoodsIBCPackageCode]");
    }

    /**
     * Function to populate HazardousGoods RegulatoryInformation
     *
     * @param keBCHazardousGoodsType
     * @param bkHazardousGoodsType
     */

    private static void populateHazardousGoodsRegulatoryInformation(
            PIBCHazardousGoodsType keBCHazardousGoodsType,
            HazardousGoodsType bkHazardousGoodsType) {

        log
                .debug("[Method Entry][CBookingCarrierCargoBuilder:populateHazardousGoodsRegulatoryInformation]");
        if (null != bkHazardousGoodsType.getRegulatoryInformation()
                && !bkHazardousGoodsType.getRegulatoryInformation().isEmpty()) {
            keBCHazardousGoodsType.setRegulatoryInformation(CBKFeedUtil
                    .concatWithSpace(bkHazardousGoodsType
                            .getRegulatoryInformation()));

        }
        log
                .debug("[Method Entry][CBookingCarrierCargoBuilder:populateHazardousGoodsRegulatoryInformation]");
    }

    /**
     * Function to populate HazardousGoods NetNetWeight
     *
     * @param keBCHazardousGoodsType
     * @param bkHazardousGoodsType
     */
    private static void populateHazardousGoodsNetNetWeight(
            PIBCHazardousGoodsType keBCHazardousGoodsType,
            HazardousGoodsType bkHazardousGoodsType) {

        log
                .debug("[Method Entry][CBookingCarrierCargoBuilder:populateHazardousGoodsNetNetWeight]");
        PIWeightType keWeightType = null;
        if (null != bkHazardousGoodsType.getNetNetWeight()) {
            if (!CBKFeedUtil.isEmpty(bkHazardousGoodsType.getNetNetWeight()
                    .getUOM())
                    && !CBKFeedUtil.isEmpty(bkHazardousGoodsType
                    .getNetNetWeight().getValue())) {

                if (IBookingFeedConstants.EXPORT_BC_BK_HARM_EQUIPMENT_NET_WEIGHT_KGM
                        .equals(bkHazardousGoodsType.getNetNetWeight().getUOM())) {
                    keWeightType = getObject(PIWeightType.class, keWeightType);
                    keWeightType.setUOM(WeightUOMTypeValues.KGM);
                } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_EQUIPMENT_NET_WEIGHT_LBR
                        .equals(bkHazardousGoodsType.getNetNetWeight().getUOM())) {
                    keWeightType = getObject(PIWeightType.class, keWeightType);
                    keWeightType.setUOM(WeightUOMTypeValues.LBR);
                }
                if (null != keWeightType && null != keWeightType.getUOM()) {
                    try {
                        keWeightType.setValue(new BigDecimal(bkHazardousGoodsType
                                .getNetNetWeight().getValue()));
                    } catch (Exception e) {
                        log.error("Exception in populateHazardousGoodsNetNetWeight :" + CIntegratorUtil.getStackTrace(e));
                    }
                    keBCHazardousGoodsType.setNetNetWeight(keWeightType);
                }

            }
        }
        log
                .debug("[Method Exit][CBookingCarrierCargoBuilder:populateHazardousGoodsNetNetWeight]");
    }

    /**
     * Function to populate HazardousGoods NetVolume
     *
     * @param keBCHazardousGoodsType
     * @param bkHazardousGoodsType
     */
    private static void populateHazardousGoodsNetVolume(
            PIBCHazardousGoodsType keBCHazardousGoodsType,
            HazardousGoodsType bkHazardousGoodsType) {

        log
                .debug("[Method Entry][CBookingCarrierCargoBuilder:populateHazardousGoodsNetVolume]");
        PIVolumeType keVolumeType = null;
        if (null != bkHazardousGoodsType.getNetVolume()) {
            if (!CBKFeedUtil.isEmpty(bkHazardousGoodsType.getNetVolume()
                    .getUOM())
                    && !CBKFeedUtil.isEmpty(bkHazardousGoodsType.getNetVolume()
                    .getValue())) {

                if (IBookingFeedConstants.EXPORT_BC_BK_HARM_MTQ
                        .equals(bkHazardousGoodsType.getNetVolume().getUOM())) {
                    keVolumeType = getObject(PIVolumeType.class, keVolumeType);
                    keVolumeType.setUOM(VolumeUOMTypeValues.MTQ);
                } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_FTQ
                        .equals(bkHazardousGoodsType.getNetVolume().getUOM())) {
                    keVolumeType = getObject(PIVolumeType.class, keVolumeType);
                    keVolumeType.setUOM(VolumeUOMTypeValues.FTQ);
                }
                if (null != keVolumeType && null != keVolumeType.getUOM()) {
                    try {
                        keVolumeType.setValue(new BigDecimal(bkHazardousGoodsType
                                .getNetVolume().getValue()));
                    } catch (Exception e) {
                        log.error("Exception in populateHazardousGoodsNetVolume :" + CIntegratorUtil.getStackTrace(e));
                    }
                    keBCHazardousGoodsType.setNetVolume(keVolumeType);
                }
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierCargoBuilder:populateHazardousGoodsNetVolume]");
    }

    /**
     * Function to populate HazardousGoods RadiactivityMeasure
     *
     * @param keBCHazardousGoodsType
     * @param bkHazardousGoodsType
     */
    private static void populateHazardousGoodsRadiactivityMeasure(
            PIBCHazardousGoodsType keBCHazardousGoodsType,
            HazardousGoodsType bkHazardousGoodsType) {

        log
                .debug("[Method Entry][CBookingCarrierCargoBuilder:populateHazardousGoodsRadiactivityMeasure]");
        if (null != bkHazardousGoodsType.getRadioactivityMeasure()) {
            if (!CBKFeedUtil.isEmpty(bkHazardousGoodsType
                    .getRadioactivityMeasure().getUOM())
                    && !CBKFeedUtil.isEmpty(bkHazardousGoodsType
                    .getRadioactivityMeasure().getValue())) {
                PIRadioactivityType keRadioactivityType = null;
                if (IBookingFeedConstants.EXPORT_BC_BK_HARM_MEGA_BECQUERELS
                        .equals(bkHazardousGoodsType.getRadioactivityMeasure()
                                .getUOM())) {
                    keRadioactivityType = getObject(PIRadioactivityType.class, keRadioactivityType);
                    keRadioactivityType
                            .setUOM(PIRadioactivityUOMTypeValues.MEGA_BECQUERELS);
                }
                if (null != keRadioactivityType && null != keRadioactivityType.getUOM()) {
                    try {
                        keRadioactivityType.setValue(new BigDecimal(
                                bkHazardousGoodsType.getRadioactivityMeasure()
                                        .getValue()));
                    } catch (Exception e) {
                        log.error("Exception in populateHazardousGoodsRadiactivityMeasure: " + CIntegratorUtil.getStackTrace(e));
                    }
                    keBCHazardousGoodsType
                            .setRadioactivityMeasure(keRadioactivityType);
                }
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierCargoBuilder:populateHazardousGoodsRadiactivityMeasure]");
    }

    /**
     * Function to populate HazardousGoods AcidConcentration
     *
     * @param keBCHazardousGoodsType
     * @param bkHazardousGoodsType
     */

    private static void populateHazardousGoodsAcidConcentration(
            PIBCHazardousGoodsType keBCHazardousGoodsType,
            HazardousGoodsType bkHazardousGoodsType) {

        log
                .debug("[Method Entry][CBookingCarrierCargoBuilder:populateHazardousGoodsAcidConcentration]");
        if (null != bkHazardousGoodsType.getAcidConcentration()) {
            if (!CBKFeedUtil.isEmpty(bkHazardousGoodsType
                    .getAcidConcentration().getUOM())
                    && !CBKFeedUtil.isEmpty(bkHazardousGoodsType
                    .getAcidConcentration().getValue())) {
                PIAcidConcentrationType keAcidConcentrationType = null;
                if (IBookingFeedConstants.EXPORT_BC_BK_HARM_PERCANTAGE_OF_ACIDVS_WATER
                        .equals(bkHazardousGoodsType.getAcidConcentration()
                                .getUOM())) {
                    keAcidConcentrationType = getObject(PIAcidConcentrationType.class, keAcidConcentrationType);
                    keAcidConcentrationType
                            .setUOM(PIAcidConcentrationUOMTypeValues.PERCANTAGE_OF_ACIDVS_WATER);
                }
                if (null != keAcidConcentrationType && null != keAcidConcentrationType.getUOM()) {
                    try {
                        keAcidConcentrationType
                                .setValue(new BigDecimal(bkHazardousGoodsType
                                        .getAcidConcentration().getValue()));
                    } catch (Exception e) {
                        log.error("Exception in populateHazardousGoodsAcidConcentration:" + CIntegratorUtil.getStackTrace(e));
                    }
                    keBCHazardousGoodsType
                            .setAcidConcentration(keAcidConcentrationType);
                }
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierCargoBuilder:populateHazardousGoodsAcidConcentration]");
    }

    /**
     * Function to populate HazardousGoods HazardousGoodsContacts
     *
     * @param keBCHazardousGoodsType
     * @param bkHazardousGoodsType
     */

    private static void populateHazardousGoodsHazardousGoodsContacts(
            PIBCHazardousGoodsType keBCHazardousGoodsType,
            HazardousGoodsType bkHazardousGoodsType) {

        log
                .debug("[Method Entry][CBookingCarrierCargoBuilder:populateHazardousGoodsHazardousGoodsContacts]");
        if (null != bkHazardousGoodsType.getContacts()) {
            PIBKHazardousGoodsContactsType keBKHazardousGoodsContactsType = new PIBKHazardousGoodsContactsType();
            if (null != bkHazardousGoodsType.getContacts().getContact()
                    && !bkHazardousGoodsType.getContacts().getContact().isEmpty()) {

                for (ContactType contactType : bkHazardousGoodsType.getContacts().getContact()) {
                    if (null != contactType.getName() && !contactType.getName().isEmpty()
                            && null != contactType.getCommunicationDetails().getPhone()
                            && !contactType.getCommunicationDetails().getPhone().isEmpty()) {
                        PIHazardousGoodsContactType keHazardousGoodsContactType = new PIHazardousGoodsContactType();
                        for (String contactName : contactType.getName()) {
                            keHazardousGoodsContactType.setName(contactName);
                        }
                        for (String contactPhone : contactType.getCommunicationDetails().getPhone()) {
                            keHazardousGoodsContactType.setPhone(contactPhone);
                        }
                        if (null != keHazardousGoodsContactType) {
                            keBKHazardousGoodsContactsType.getContact().add(keHazardousGoodsContactType);
                            keBCHazardousGoodsType
                                    .setHazardousGoodsContacts(keBKHazardousGoodsContactsType);
                        }
                    }
                }
            }

        }
        log
                .debug("[Method Exit][CBookingCarrierCargoBuilder:populateHazardousGoodsHazardousGoodsContacts]");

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
