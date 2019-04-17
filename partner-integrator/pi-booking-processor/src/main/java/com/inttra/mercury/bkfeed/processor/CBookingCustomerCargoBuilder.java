package com.inttra.mercury.bkfeed.processor;

import com.inttra.mercury.bkfeed.util.CBKFeedUtil;
import com.inttra.mercury.common.schema.bkws.core.v1.HazardousDetailsType;
import com.inttra.mercury.common.schema.bkws.core.v1.HazardousGoodsType;
import com.inttra.mercury.common.schema.bkws.core.v1.MeasurementType;
import com.inttra.mercury.common.schema.bkws.core.v1.OutOfGaugeDetailsType;
import com.inttra.mercury.common.schema.bkws.core.v1.PackageDetailsType;
import com.inttra.mercury.common.schema.bkws.core.v1.SplitHazardousGoodsType;
import com.inttra.mercury.common.schema.visibility.core.v1.AggregationStateValues;
import com.inttra.mercury.common.schema.visibility.core.v1.IndicatorTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.MarinePollutantStatusValues;
import com.inttra.mercury.common.schema.visibility.core.v1.VolumeUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.WeightUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIAcidConcentrationType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIAcidConcentrationUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHazardousDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHazardousGoodsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBROuterPackageType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRPackageDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRSplitHazardousGoodsDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRSplitHazardousGoodsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIDimensionType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIOutOfGaugeDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIRadioactivityType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIRadioactivityUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIVolumeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIWeightType;
import com.inttra.mercury.common.util.CIntegratorUtil;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.util.List;

/**
 * Class to populate cargo details specific to booking
 *
 * @author srh002
 * @version last updated : Jul 7, 2013
 * @since Jul 7,2013
 */
@Slf4j
public class CBookingCustomerCargoBuilder extends CBKCustomerCargoBuilder {


    /**
     * Function to get Cargo HazardousDetails.Booking has additional hazardous
     * details such as IMDGVersionNumber,TransportInLimitedQuantiesIndicator,
     * MarinePollutantStatus ,AggregationState,InhalantHazardIndicator,
     * EmptyUncleanReceptacleIndicator,
     * TechnicalName,RadioActiveComments,IBCPackageCode
     * ,RegulatoryInformation,HazardousSplitgooddetails, NetNetWEight,NetVolume
     *
     * @param bkHarmPackageDetailsType
     * @return
     */
    protected PIBRHazardousDetailsType getCargoHazardousDetails(
            PackageDetailsType bkHarmPackageDetailsType) {

        log.debug("[Method Entry][CBookingCustomerCargoBuilder:getCargoHazardousDetails]");
        PIBRHazardousDetailsType piBRHazardousDetailsType = null;
        if (null != bkHarmPackageDetailsType.getHazardousDetails()) {

            HazardousDetailsType bkHarmHazardousDetailsType = bkHarmPackageDetailsType
                    .getHazardousDetails();
            if (null != bkHarmHazardousDetailsType.getHazardousGoods()
                    && bkHarmHazardousDetailsType.getHazardousGoods().size() > 0) {
                List<HazardousGoodsType> bkHazardousGoodsTypeList = bkHarmHazardousDetailsType
                        .getHazardousGoods();
                piBRHazardousDetailsType = new PIBRHazardousDetailsType();

                for (HazardousGoodsType bkHazardousGoodsType : bkHazardousGoodsTypeList) {
                    PIBRHazardousGoodsType piBRHazardousGoodsType = new PIBRHazardousGoodsType();
                    populateHazardousGoodsIMDGPageNumber(
                            piBRHazardousGoodsType, bkHazardousGoodsType);
                    populateHazardousGoodsIMDGVersionNumber(
                            piBRHazardousGoodsType, bkHazardousGoodsType);
                    populateHazardousGoodsUNDGNumber(piBRHazardousGoodsType,
                            bkHazardousGoodsType);
                    populateHazardousGoodsIMOClassCode(piBRHazardousGoodsType,
                            bkHazardousGoodsType);
                    populateHazardousGoodsPackingGroupCode(
                            piBRHazardousGoodsType, bkHazardousGoodsType);
                    populateHazardousGoodsProperShippingName(
                            piBRHazardousGoodsType, bkHazardousGoodsType);
                    populateHazardousGoodsFlashPointTemperature(
                            piBRHazardousGoodsType, bkHazardousGoodsType);
                    populateHazardousGoodsEMSNumber(piBRHazardousGoodsType,
                            bkHazardousGoodsType);
                    populateHazardousGoodsTremCardNumber(
                            piBRHazardousGoodsType, bkHazardousGoodsType);
                    populateHazardousGoodsTransportInLimitedQuantitiesIndicator(
                            piBRHazardousGoodsType, bkHazardousGoodsType);
                    populateHazardousGoodsMarinePollutantStatus(
                            piBRHazardousGoodsType, bkHazardousGoodsType);
                    populateHazardousGoodsAggregationState(
                            piBRHazardousGoodsType, bkHazardousGoodsType);
                    populateHazardousGoodsInhalantHazardIndicator(
                            piBRHazardousGoodsType, bkHazardousGoodsType);
                    populateHazardousGoodsEmptyUncleanReceptacleIndicator(
                            piBRHazardousGoodsType, bkHazardousGoodsType);
                    populateHazardousGoodsTechnicalName(piBRHazardousGoodsType,
                            bkHazardousGoodsType);
                    populateHazardousGoodsPlacardInformation(
                            piBRHazardousGoodsType, bkHazardousGoodsType);
                    populateHazardousGoodsHazardousGoodsComments(
                            piBRHazardousGoodsType, bkHazardousGoodsType);
                    populateHazardousGoodsRadioactiveGoodsInformation(
                            piBRHazardousGoodsType, bkHazardousGoodsType);
                    populateHazardousGoodsIBCPackageCode(
                            piBRHazardousGoodsType, bkHazardousGoodsType);
                    populateHazardousGoodsRegulatoryInformation(
                            piBRHazardousGoodsType, bkHazardousGoodsType);
                    populateHazardousGoodsNetNetWeight(piBRHazardousGoodsType,
                            bkHazardousGoodsType);
                    populateHazardousGoodsNetVolume(piBRHazardousGoodsType,
                            bkHazardousGoodsType);
                    populateHazardousGoodsRadiactivityMeasure(
                            piBRHazardousGoodsType, bkHazardousGoodsType);
                    populateHazardousGoodsAcidConcentration(
                            piBRHazardousGoodsType, bkHazardousGoodsType);
                    populateHazardousGoodsHazardousGoodsContacts(
                            piBRHazardousGoodsType, bkHazardousGoodsType);
                    populateHazardousSplitGoodsDetails(piBRHazardousGoodsType,
                            bkHazardousGoodsType);

                    if (null != piBRHazardousGoodsType) {
                        piBRHazardousDetailsType.getHazardousGoods().add(
                                piBRHazardousGoodsType);
                    }
                }
            }
        }
        log.debug("[Method Exit][CBookingCustomerCargoBuilder:getCargoHazardousDetails]");
        return piBRHazardousDetailsType;
    }

    /**
     * Function to populate Cargo PackageDetailsType Out of Gauge details are
     * required only for booking and is not required in inner packages.
     *
     * @param piBROuterPackageType
     * @param bkHarmPackageDetailsType
     */
    @Override
    protected void populateCargoOuterPackageDetailsType(
            PIBROuterPackageType piBROuterPackageType,
            PackageDetailsType bkHarmPackageDetailsType) {

        log.debug("[Method Entry][CBookingCustomerCargoBuilder:populateCargoPackageDetailsType]");
        super.populateCargoOuterPackageDetailsType(piBROuterPackageType,
                bkHarmPackageDetailsType);
        PIBRPackageDetailsType piBRPackageDetailsType = piBROuterPackageType
                .getPackageDetails();
        if (null == piBROuterPackageType.getPackageDetails()) {
            piBROuterPackageType = new PIBROuterPackageType();
        }
        populateCargoOutOfGaugeDetails(piBRPackageDetailsType,
                bkHarmPackageDetailsType);
        piBROuterPackageType.setPackageDetails(piBRPackageDetailsType);
        log.debug("[Method Exit][CBookingCustomerCargoBuilder:populateCargoPackageDetailsType]");
    }

    /**
     * Function to populate Cargo OutOfGaugeDetails
     *
     * @param piBRPackageDetailsType
     * @param bkHarmPackageDetailsType
     */
    private void populateCargoOutOfGaugeDetails(
            PIBRPackageDetailsType piBRPackageDetailsType,
            PackageDetailsType bkHarmPackageDetailsType) {
        log.debug("[Method Entry][CBookingCustomerCargoBuilder:populateCargoOutOfGaugeDetails]");
        if (null != bkHarmPackageDetailsType.getOutOfGaugeDetails()) {
            PIOutOfGaugeDetailsType piOutOfGaugeDetailsType = new PIOutOfGaugeDetailsType();
            populateOutOfGuageDetails(piOutOfGaugeDetailsType,
                    bkHarmPackageDetailsType.getOutOfGaugeDetails());

            if (piOutOfGaugeDetailsType.getHeight() != null
                    && piOutOfGaugeDetailsType.getLength() != null
                    && piOutOfGaugeDetailsType.getWidth() != null)
                piBRPackageDetailsType
                        .setOutOfGaugeDetails(piOutOfGaugeDetailsType);
        }
        log.debug("[Method Exit][CBookingCustomerCargoBuilder:populateCargoOutOfGaugeDetails]");
    }

    /**
     * Function to populate HazardousGoods IMDGVersionNumber
     *
     * @param piBRHazardousGoodsType
     * @param bkHazardousGoodsType
     */
    private void populateHazardousGoodsIMDGVersionNumber(
            PIBRHazardousGoodsType piBRHazardousGoodsType,
            HazardousGoodsType bkHazardousGoodsType) {

        log.debug("[Method Entry][CBookingCustomerCargoBuilder:populateHazardousGoodsIMDGVersionNumber]");
        if (!CBKFeedUtil.isEmpty(bkHazardousGoodsType.getIMDGVersionNumber())) {
            piBRHazardousGoodsType.setIMDGVersionNumber(bkHazardousGoodsType
                    .getIMDGVersionNumber());
        }
        log.debug("[Method Entry][CBookingCustomerCargoBuilder:populateHazardousGoodsIMDGVersionNumber]");
    }

    /**
     * Function to populate HazardousGoods TransportInLimitedQuantitiesIndicator
     *
     * @param piBRHazardousGoodsType
     * @param bkHazardousGoodsType
     */
    private void populateHazardousGoodsTransportInLimitedQuantitiesIndicator(
            PIBRHazardousGoodsType piBRHazardousGoodsType,
            HazardousGoodsType bkHazardousGoodsType) {

        log.debug("[Method Entry][CBookingCustomerCargoBuilder:populateHazardousGoodsTransportInLimitedQuantitiesIndicator]");
        if (!CBKFeedUtil.isEmpty(bkHazardousGoodsType
                .getTransportInLimitedQuantitiesIndicator())) {
            if (IBookingFeedConstants.EXPORT_BR__BK_HARM_TRUE
                    .equals(bkHazardousGoodsType
                            .getTransportInLimitedQuantitiesIndicator())) {
                piBRHazardousGoodsType
                        .setTransportInLimitedQuantitiesIndicator(IndicatorTypeValues.TRUE);
            } else if (IBookingFeedConstants.EXPORT_BR__BK_HARM_FALSE
                    .equals(bkHazardousGoodsType
                            .getTransportInLimitedQuantitiesIndicator()))
                piBRHazardousGoodsType
                        .setTransportInLimitedQuantitiesIndicator(IndicatorTypeValues.FALSE);
        }
        log.debug("[Method Exit][CBookingCustomerCargoBuilder:populateHazardousGoodsTransportInLimitedQuantitiesIndicator]");
    }

    /**
     * Function to populate HazardousGoods MarinePollutantStatus
     *
     * @param piBRHazardousGoodsType
     * @param bkHazardousGoodsType
     */

    private void populateHazardousGoodsMarinePollutantStatus(
            PIBRHazardousGoodsType piBRHazardousGoodsType,
            HazardousGoodsType bkHazardousGoodsType) {

        log.debug("[Method Entry][CBookingCustomerCargoBuilder:populateHazardousGoodsMarinePollutantStatus]");
        if (!CBKFeedUtil.isEmpty(bkHazardousGoodsType
                .getMarinePollutantStatus())) {
            if (IBookingFeedConstants.EXPORT_BR_BK_HARM_NOT_MARINE_POLLUTANT
                    .equals(bkHazardousGoodsType.getMarinePollutantStatus())) {
                piBRHazardousGoodsType
                        .setMarinePollutantStatus(MarinePollutantStatusValues.NOT_MARINE_POLLUTANT);
            } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_MARINE_POLLUTANT
                    .equals(bkHazardousGoodsType.getMarinePollutantStatus())) {
                piBRHazardousGoodsType
                        .setMarinePollutantStatus(MarinePollutantStatusValues.MARINE_POLLUTANT);
            } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_SEVERE_MARINE_POLLUTANT
                    .equals(bkHazardousGoodsType.getMarinePollutantStatus())) {
                piBRHazardousGoodsType
                        .setMarinePollutantStatus(MarinePollutantStatusValues.SEVERE_MARINE_POLLUTANT);
            }
        }
        log.debug("[Method Exit][CBookingCustomerCargoBuilder:populateHazardousGoodsMarinePollutantStatus]");
    }

    /**
     * Function to populate HazardousGoods AggregationState
     *
     * @param piBRHazardousGoodsType
     * @param bkHazardousGoodsType
     */
    private void populateHazardousGoodsAggregationState(
            PIBRHazardousGoodsType piBRHazardousGoodsType,
            HazardousGoodsType bkHazardousGoodsType) {

        log.debug("[Method Entry][CBookingCustomerCargoBuilder:populateHazardousGoodsAggregationState]");
        if (!CBKFeedUtil.isEmpty(bkHazardousGoodsType.getAggregationState())) {
            if (IBookingFeedConstants.EXPORT_BR_BK_HARM_SOLID
                    .equals(bkHazardousGoodsType.getAggregationState())) {
                piBRHazardousGoodsType
                        .setAggregationState(AggregationStateValues.SOLID);
            } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_LIQUID
                    .equals(bkHazardousGoodsType.getAggregationState())) {
                piBRHazardousGoodsType
                        .setAggregationState(AggregationStateValues.LIQUID);
            } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_GAS
                    .equals(bkHazardousGoodsType.getAggregationState())) {
                piBRHazardousGoodsType
                        .setAggregationState(AggregationStateValues.GAS);
            }
        }
        log.debug("[Method Exit][CBookingCustomerCargoBuilder:populateHazardousGoodsAggregationState]");
    }

    /**
     * Function to populate HazardousGoods InhalantHazardIndicator
     *
     * @param piBRHazardousGoodsType
     * @param bkHazardousGoodsType
     */
    private void populateHazardousGoodsInhalantHazardIndicator(
            PIBRHazardousGoodsType piBRHazardousGoodsType,
            HazardousGoodsType bkHazardousGoodsType) {

        log.debug("[Method Entry][CBookingCustomerCargoBuilder:populateHazardousGoodsInhalantHazardIndicator]");
        if (!CBKFeedUtil.isEmpty(bkHazardousGoodsType
                .getInhalantHazardIndicator())) {
            if (IBookingFeedConstants.EXPORT_BR__BK_HARM_TRUE
                    .equals(bkHazardousGoodsType.getInhalantHazardIndicator())) {
                piBRHazardousGoodsType
                        .setInhalantHazardIndicator(IndicatorTypeValues.TRUE);
            } else if (IBookingFeedConstants.EXPORT_BR__BK_HARM_FALSE
                    .equals(bkHazardousGoodsType.getInhalantHazardIndicator())) {
                piBRHazardousGoodsType
                        .setInhalantHazardIndicator(IndicatorTypeValues.FALSE);
            }
        }
        log.debug("[Method Exit][CBookingCustomerCargoBuilder:populateHazardousGoodsInhalantHazardIndicator]");
    }

    /**
     * Function to populate HazardousGoods EmptyUncleanReceptacleIndicator
     *
     * @param piBRHazardousGoodsType
     * @param bkHazardousGoodsType
     */
    private void populateHazardousGoodsEmptyUncleanReceptacleIndicator(
            PIBRHazardousGoodsType piBRHazardousGoodsType,
            HazardousGoodsType bkHazardousGoodsType) {

        log.debug("[Method Entry][CBookingCustomerCargoBuilder:populateHazardousGoodsEmptyUncleanReceptacleIndicator]");
        if (!CBKFeedUtil.isEmpty(bkHazardousGoodsType
                .getEmptyUncleanReceptacleIndicator())) {
            if (IBookingFeedConstants.EXPORT_BR__BK_HARM_TRUE
                    .equals(bkHazardousGoodsType
                            .getEmptyUncleanReceptacleIndicator())) {
                piBRHazardousGoodsType
                        .setEmptyUncleanReceptacleIndicator(IndicatorTypeValues.TRUE);
            } else if (IBookingFeedConstants.EXPORT_BR__BK_HARM_FALSE
                    .equals(bkHazardousGoodsType
                            .getEmptyUncleanReceptacleIndicator())) {
                piBRHazardousGoodsType
                        .setEmptyUncleanReceptacleIndicator(IndicatorTypeValues.FALSE);
            }
        }
        log.debug("[Method Exit][CBookingCustomerCargoBuilder:populateHazardousGoodsEmptyUncleanReceptacleIndicator]");
    }

    /**
     * Function to populate HazardousGoods RadioactiveGoodsInformation
     *
     * @param piBRHazardousGoodsType
     * @param bkHazardousGoodsType
     */
    private void populateHazardousGoodsRadioactiveGoodsInformation(
            PIBRHazardousGoodsType piBRHazardousGoodsType,
            HazardousGoodsType bkHazardousGoodsType) {

        log.debug("[Method Entry][CBookingCustomerCargoBuilder:populateHazardousGoodsRadioactiveGoodsInformation]");
        if (null != bkHazardousGoodsType.getRadioactiveGoodsInformation()
                && bkHazardousGoodsType.getRadioactiveGoodsInformation().size() > 0) {
            List<String> bkHarmRadioactiveGoodsInformationList = bkHazardousGoodsType
                    .getRadioactiveGoodsInformation();
            piBRHazardousGoodsType.setRadioactiveGoodsInformation(CBKFeedUtil
                    .concatWithSpace(bkHarmRadioactiveGoodsInformationList));
            /*
             * for (String radioactiveGoodsInformation :
			 * bkHarmRadioactiveGoodsInformationList) {
			 * piBRHazardousGoodsType.setRadioactiveGoodsInformation
			 * (radioactiveGoodsInformation); }
			 */
        }
        log.debug("[Method Exit][CBookingCustomerCargoBuilder:populateHazardousGoodsRadioactiveGoodsInformation]");
    }

    /**
     * Function to populate HazardousGoods IBCPackageCode
     *
     * @param piBRHazardousGoodsType
     * @param bkHazardousGoodsType
     */
    private void populateHazardousGoodsIBCPackageCode(
            PIBRHazardousGoodsType piBRHazardousGoodsType,
            HazardousGoodsType bkHazardousGoodsType) {

        log.debug("[Method Entry][CBookingCustomerCargoBuilder:populateHazardousGoodsIBCPackageCode]");
        if (!CBKFeedUtil.isEmpty(bkHazardousGoodsType.getIBCPackageCode())) {
            piBRHazardousGoodsType.setIBCPackageCode(bkHazardousGoodsType
                    .getIBCPackageCode());
        }
        log.debug("[Method Exit][CBookingCustomerCargoBuilder:populateHazardousGoodsIBCPackageCode]");
    }

    /**
     * Function to populate HazardousGoods RegulatoryInformation
     *
     * @param piBRHazardousGoodsType
     * @param bkHazardousGoodsType
     */

    private void populateHazardousGoodsRegulatoryInformation(
            PIBRHazardousGoodsType piBRHazardousGoodsType,
            HazardousGoodsType bkHazardousGoodsType) {

        log.debug("[Method Entry][CBookingCustomerCargoBuilder:populateHazardousGoodsRegulatoryInformation]");
        if (null != bkHazardousGoodsType.getRegulatoryInformation()
                && !bkHazardousGoodsType.getRegulatoryInformation().isEmpty()) {
            piBRHazardousGoodsType.setRegulatoryInformation(CBKFeedUtil
                    .concatWithSpace(bkHazardousGoodsType
                            .getRegulatoryInformation()));

        }
        log.debug("[Method Entry][CBookingCustomerCargoBuilder:populateHazardousGoodsRegulatoryInformation]");
    }

    /**
     * Function to populate HazardousGoods NetVolume
     *
     * @param piBRHazardousGoodsType
     * @param bkHazardousGoodsType
     */
    private void populateHazardousGoodsNetVolume(
            PIBRHazardousGoodsType piBRHazardousGoodsType,
            HazardousGoodsType bkHazardousGoodsType) {

        log.debug("[Method Entry][CBookingCustomerCargoBuilder:populateHazardousGoodsNetVolume]");
        if (null != bkHazardousGoodsType.getNetVolume()) {
            if (!CBKFeedUtil.isEmpty(bkHazardousGoodsType.getNetVolume()
                    .getUOM())
                    && !CBKFeedUtil.isEmpty(bkHazardousGoodsType.getNetVolume()
                    .getValue())) {
                PIVolumeType piVolumeType = new PIVolumeType();
                if (IBookingFeedConstants.EXPORT_BR_BK_HARM_EQUIPMENT_NET_VOLUME_CBM
                        .equals(bkHazardousGoodsType.getNetVolume().getUOM())) {
                    piVolumeType.setUOM(VolumeUOMTypeValues.MTQ);
                } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_EQUIPMENT_NET_VOLUME_CFT
                        .equals(bkHazardousGoodsType.getNetVolume().getUOM())) {
                    piVolumeType.setUOM(VolumeUOMTypeValues.FTQ);
                }
                if (null != piVolumeType.getUOM()) {
                    try {
                        piVolumeType
                                .setValue(new BigDecimal(bkHazardousGoodsType
                                        .getNetVolume().getValue()));
                    } catch (Exception ex) {
                        log.error("Exception caught inside CBookingCustomerCargoBuilder:populateHazardousGoodsNetVolume"
                                + CIntegratorUtil.getStackTrace(ex));
                    }
                    piBRHazardousGoodsType.setNetVolume(piVolumeType);
                }
            }
        }
        log.debug("[Method Exit][CBookingCustomerCargoBuilder:populateHazardousGoodsNetVolume]");
    }

    /**
     * Function to populate HazardousGoods RadiactivityMeasure
     *
     * @param piBRHazardousGoodsType
     * @param bkHazardousGoodsType
     */
    private void populateHazardousGoodsRadiactivityMeasure(
            PIBRHazardousGoodsType piBRHazardousGoodsType,
            HazardousGoodsType bkHazardousGoodsType) {

        log.debug("[Method Entry][CBookingCustomerCargoBuilder:populateHazardousGoodsRadiactivityMeasure]");
        if (null != bkHazardousGoodsType.getRadioactivityMeasure()) {
            if (!CBKFeedUtil.isEmpty(bkHazardousGoodsType
                    .getRadioactivityMeasure().getUOM())
                    && !CBKFeedUtil.isEmpty(bkHazardousGoodsType
                    .getRadioactivityMeasure().getValue())) {
                PIRadioactivityType piRadioactivityType = new PIRadioactivityType();
                if (IBookingFeedConstants.EXPORT_BR_BK_HARM_MEGA_BECQUERELS
                        .equals(bkHazardousGoodsType.getRadioactivityMeasure()
                                .getUOM())) {
                    piRadioactivityType
                            .setUOM(PIRadioactivityUOMTypeValues.MEGA_BECQUERELS);
                }
                if (null != piRadioactivityType.getUOM()) {
                    try {
                        piRadioactivityType.setValue(new BigDecimal(
                                bkHazardousGoodsType.getRadioactivityMeasure()
                                        .getValue()));
                    } catch (Exception ex) {
                        log.error("Exception caught inside CBookingCustomerCargoBuilder:populateHazardousGoodsRadiactivityMeasure"
                                + CIntegratorUtil.getStackTrace(ex));
                    }
                    piBRHazardousGoodsType
                            .setRadioactivityMeasure(piRadioactivityType);
                }
            }
        }
        log.debug("[Method Exit][CBookingCustomerCargoBuilder:populateHazardousGoodsRadiactivityMeasure]");
    }

    /**
     * Function to populate HazardousGoods AcidConcentration
     *
     * @param piBRHazardousGoodsType
     * @param bkHazardousGoodsType
     */

    private void populateHazardousGoodsAcidConcentration(
            PIBRHazardousGoodsType piBRHazardousGoodsType,
            HazardousGoodsType bkHazardousGoodsType) {

        log.debug("[Method Entry][CBookingCustomerCargoBuilder:populateHazardousGoodsAcidConcentration]");
        if (null != bkHazardousGoodsType.getAcidConcentration()) {
            if (!CBKFeedUtil.isEmpty(bkHazardousGoodsType
                    .getAcidConcentration().getUOM())
                    && !CBKFeedUtil.isEmpty(bkHazardousGoodsType
                    .getAcidConcentration().getValue())) {
                PIAcidConcentrationType piAcidConcentrationType = new PIAcidConcentrationType();
                if (IBookingFeedConstants.EXPORT_BR_BK_HARM_PERCANTAGE_OF_ACIDVS_WATER
                        .equals(bkHazardousGoodsType.getAcidConcentration()
                                .getUOM())) {
                    piAcidConcentrationType
                            .setUOM(PIAcidConcentrationUOMTypeValues.PERCANTAGE_OF_ACIDVS_WATER);
                }
                if (null != piAcidConcentrationType.getUOM()) {
                    try {
                        piAcidConcentrationType.setValue(new BigDecimal(
                                bkHazardousGoodsType.getAcidConcentration()
                                        .getValue()));
                    } catch (Exception ex) {
                        log.error("Exception caught inside CBookingCustomerCargoBuilder:populateHazardousGoodsAcidConcentration "
                                + CIntegratorUtil.getStackTrace(ex));
                    }
                    piBRHazardousGoodsType
                            .setAcidConcentration(piAcidConcentrationType);
                }
            }
        }
        log.debug("[Method Exit][CBookingCustomerCargoBuilder:populateHazardousGoodsAcidConcentration]");
    }

    /**
     * Function to populate HazardousGoods NetNetWeight
     *
     * @param piBRHazardousGoodsType
     * @param bkHazardousGoodsType
     */
    private void populateHazardousGoodsNetNetWeight(
            PIBRHazardousGoodsType piBRHazardousGoodsType,
            HazardousGoodsType bkHazardousGoodsType) {

        log.debug("[Method Entry][CBookingCustomerCargoBuilder:populateHazardousGoodsNetNetWeight]");
        if (null != bkHazardousGoodsType.getNetNetWeight()) {
            if (!CBKFeedUtil.isEmpty(bkHazardousGoodsType.getNetNetWeight()
                    .getUOM())
                    && !CBKFeedUtil.isEmpty(bkHazardousGoodsType
                    .getNetNetWeight().getValue())) {
                PIWeightType piWeightType = new PIWeightType();
                if (IBookingFeedConstants.EXPORT_BR_BK_HARM_EQUIPMENT_NET_WEIGHT_KGM
                        .equals(bkHazardousGoodsType.getNetNetWeight().getUOM())) {
                    piWeightType.setUOM(WeightUOMTypeValues.KGM);
                } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_EQUIPMENT_NET_WEIGHT_LBS
                        .equals(bkHazardousGoodsType.getNetNetWeight().getUOM())) {
                    piWeightType.setUOM(WeightUOMTypeValues.LBR);
                }
                if (null != piWeightType.getUOM()) {
                    try {
                        piWeightType.setValue(new BigDecimal(
                                bkHazardousGoodsType.getNetNetWeight()
                                        .getValue()));
                    } catch (Exception ex) {
                        log.error("Exception caught inside CBookingCustomerCargoBuilder:populateHazardousGoodsNetNetWeight "
                                + CIntegratorUtil.getStackTrace(ex));
                    }
                    piBRHazardousGoodsType.setNetNetWeight(piWeightType);
                }
            }
        }
        log.debug("[Method Exit][CBookingCustomerCargoBuilder:populateHazardousGoodsNetNetWeight]");
    }

    /**
     * Function to populate HazardousGoods TechnicalName
     *
     * @param piBRHazardousGoodsType
     * @param bkHazardousGoodsType
     */
    private void populateHazardousGoodsTechnicalName(
            PIBRHazardousGoodsType piBRHazardousGoodsType,
            HazardousGoodsType bkHazardousGoodsType) {

        log.debug("[Method Entry][CBookingCustomerCargoBuilder:populateHazardousGoodsTechnicalName]");
        if (null != bkHazardousGoodsType.getTechnicalName()
                && bkHazardousGoodsType.getTechnicalName().size() > 0) {
            List<String> bkHarmTechnicalNameList = bkHazardousGoodsType
                    .getTechnicalName();
            piBRHazardousGoodsType.setTechnicalName(CBKFeedUtil
                    .concatWithSpace(bkHarmTechnicalNameList));
            /*
			 * for (String technicalName : bkHarmTechnicalNameList) {
			 * piBRHazardousGoodsType.setTechnicalName(technicalName); }
			 */
        }
        log.debug("[Method Exit][CBookingCustomerCargoBuilder:populateHazardousGoodsTechnicalName]");
    }

    /**
     * Function to populate HazardousGoods HazardousGoodsContacts
     *
     * @param piBRHazardousGoodsType
     * @param bkHazardousGoodsType
     */
    private void populateHazardousSplitGoodsDetails(
            PIBRHazardousGoodsType piBRHazardousGoodsType,
            HazardousGoodsType bkHazardousGoodsType) {
        if (null != bkHazardousGoodsType
                && null != bkHazardousGoodsType.getSplitHazardousGoodsDetails()
                && null != bkHazardousGoodsType.getSplitHazardousGoodsDetails()
                .getSplitGoods()
                && bkHazardousGoodsType.getSplitHazardousGoodsDetails()
                .getSplitGoods().size() > 0) {
            List<SplitHazardousGoodsType> bkHarmSplitHazardousGoodsTypeList = bkHazardousGoodsType
                    .getSplitHazardousGoodsDetails().getSplitGoods();
            PIBRSplitHazardousGoodsDetailsType pibrSplitHazardousGoodsDetailsType = new PIBRSplitHazardousGoodsDetailsType();
            for (SplitHazardousGoodsType bkHarmSplitHazardousGoodsType : bkHarmSplitHazardousGoodsTypeList) {
                PIBRSplitHazardousGoodsType piSplitHazardousGoodsType = new PIBRSplitHazardousGoodsType();
                populateHazardousSplitGoodsEquipmentIdentifier(
                        piSplitHazardousGoodsType,
                        bkHarmSplitHazardousGoodsType);
                populateHazardousSplitGoodsPackageCount(
                        piSplitHazardousGoodsType,
                        bkHarmSplitHazardousGoodsType);
                populateHazardousSplitGoodsGrossVolume(
                        piSplitHazardousGoodsType,
                        bkHarmSplitHazardousGoodsType);
                populateHazardousSplitGoodsGrossWeight(
                        piSplitHazardousGoodsType,
                        bkHarmSplitHazardousGoodsType);
                pibrSplitHazardousGoodsDetailsType.getSplitGoods().add(
                        piSplitHazardousGoodsType);

            }
            piBRHazardousGoodsType.getSplitHazardousGoodsDetails().addAll(
                    pibrSplitHazardousGoodsDetailsType.getSplitGoods());
        }
    }

    /**
     * Function to populate hazardous Cargo equipment identifier
     *
     * @param piSplitHazardousGoodsType
     * @param bkHarmSplitHazardousGoodsType
     */
    private void populateHazardousSplitGoodsEquipmentIdentifier(
            PIBRSplitHazardousGoodsType piSplitHazardousGoodsType,
            SplitHazardousGoodsType bkHarmSplitHazardousGoodsType) {

        log.debug("[Method Entry][CBookingCustomerCargoBuilder:populateHazardousSplitGoodsEquipmentIdentifier]");
        if (!CBKFeedUtil.isEmpty(bkHarmSplitHazardousGoodsType
                .getEquipmentIdentifier())) {
            piSplitHazardousGoodsType
                    .setEquipmentIdentifier(bkHarmSplitHazardousGoodsType
                            .getEquipmentIdentifier());
        }
        log.debug("[Method Exit][CBookingCustomerCargoBuilder:populateHazardousSplitGoodsEquipmentIdentifier]");

    }

    /**
     * Function to populate Cargo hazardous PackageCount
     *
     * @param piSplitHazardousGoodsType
     * @param bkHarmSplitHazardousGoodsType
     */
    private void populateHazardousSplitGoodsPackageCount(
            PIBRSplitHazardousGoodsType piSplitHazardousGoodsType,
            SplitHazardousGoodsType bkHarmSplitHazardousGoodsType) {

        log.debug("[Method Entry][CBookingCustomerCargoBuilder:populateHazardousSplitGoodsPackageCount]");
        if (!CBKFeedUtil.isEmpty(bkHarmSplitHazardousGoodsType
                .getPackageCount())) {
            try {
                piSplitHazardousGoodsType.setPackageCount(Integer
                        .parseInt(bkHarmSplitHazardousGoodsType
                                .getPackageCount()));
            } catch (NumberFormatException e) {
                log.error("Exception in  populateSplitGoodsPackageCount "
                        + e.getMessage());
            }
        }
        log.debug("[Method Exit][CBookingCustomerCargoBuilder:populateHazardousSplitGoodsPackageCount]");
    }

    /**
     * Function to populate hazardous split goods gross weight
     *
     * @param piSplitHazardousGoodsType
     * @param bkHarmSplitHazardousGoodsType
     */
    private void populateHazardousSplitGoodsGrossWeight(
            PIBRSplitHazardousGoodsType piSplitHazardousGoodsType,
            SplitHazardousGoodsType bkHarmSplitHazardousGoodsType) {

        log.debug("[Method Entry][CBookingCustomerCargoBuilder:populateHazardousSplitGoodsGrossWeight]");
        if (null != bkHarmSplitHazardousGoodsType.getNetNetWeight()
                && bkHarmSplitHazardousGoodsType.getNetNetWeight().size() > 0
                && null != bkHarmSplitHazardousGoodsType.getNetNetWeight().get(
                0)) {
            MeasurementType bkHarmMeasurementType = bkHarmSplitHazardousGoodsType
                    .getNetNetWeight().get(0);
            PIWeightType piWeightType = new CBookingCustomerMeasurementTypeBuilder()
                    .getWeight(bkHarmMeasurementType);
            if (null != piWeightType) {
                piSplitHazardousGoodsType.setNetNetWeight(piWeightType);
            }
        }
        log.debug("[Method Exit][CBookingCustomerCargoBuilder:populateHazardousSplitGoodsGrossWeight]");
    }

    /**
     * Function to populate hazardous split goods gross volume
     *
     * @param piSplitHazardousGoodsType
     * @param bkHarmSplitHazardousGoodsType
     */
    private void populateHazardousSplitGoodsGrossVolume(
            PIBRSplitHazardousGoodsType piSplitHazardousGoodsType,
            SplitHazardousGoodsType bkHarmSplitHazardousGoodsType) {

        log.debug("[Method Entry][CBookingCustomerCargoBuilder:populateHazardousSplitGoodsGrossVolume]");
        if (null != bkHarmSplitHazardousGoodsType.getNetVolume()
                && bkHarmSplitHazardousGoodsType.getNetVolume().size() > 0
                && null != bkHarmSplitHazardousGoodsType.getNetVolume().get(0)) {
            MeasurementType bkHarmMeasurementType = bkHarmSplitHazardousGoodsType
                    .getNetVolume().get(0);
            PIVolumeType piVolumeType = new CBookingCustomerMeasurementTypeBuilder()
                    .getVolume(bkHarmMeasurementType);
            if (null != piVolumeType) {
                piSplitHazardousGoodsType.setNetVolume(piVolumeType);
            }
        }
        log.debug("[Method Exit][CBookingCustomerCargoBuilder:populateHazardousSplitGoodsGrossVolume]");
    }

    /**
     * Function to populate OutOfGuageDetails
     *
     * @param piOutOfGaugeDetailsType
     * @param bkHarmOutOfGaugeDetailsType
     */
    private void populateOutOfGuageDetails(
            PIOutOfGaugeDetailsType piOutOfGaugeDetailsType,
            OutOfGaugeDetailsType bkHarmOutOfGaugeDetailsType) {
        log.debug("[Method Entry][CBookingCustomerCargoBuilder:populateOutOfGaugeDetails]");
        CBKCustomerHelper cbkCustomerHelper = new CBKCustomerHelper();
        if (null != bkHarmOutOfGaugeDetailsType.getLength()) {
            PIDimensionType piDimensionType = cbkCustomerHelper
                    .getPIDimensionType(bkHarmOutOfGaugeDetailsType.getLength());
            if (null != piDimensionType) {
                piOutOfGaugeDetailsType.setLength(piDimensionType);
            }
        }
        if (null != bkHarmOutOfGaugeDetailsType.getHeight()) {
            PIDimensionType piDimensionType = cbkCustomerHelper
                    .getPIDimensionType(bkHarmOutOfGaugeDetailsType.getHeight());
            if (null != piDimensionType) {
                piOutOfGaugeDetailsType.setHeight(piDimensionType);
            }
        }
        if (null != bkHarmOutOfGaugeDetailsType.getWidth()) {
            PIDimensionType piDimensionType = cbkCustomerHelper
                    .getPIDimensionType(bkHarmOutOfGaugeDetailsType.getWidth());
            if (null != piDimensionType) {
                piOutOfGaugeDetailsType.setWidth(piDimensionType);
            }
        }

        log.debug("[Method Exit][CBookingCustomerCargoBuilder:populateOutOfGaugeDetails]");
    }

}
