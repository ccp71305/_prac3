package com.inttra.mercury.bkfeed.processor;

import com.inttra.mercury.bkfeed.util.CBKFeedUtil;
import com.inttra.mercury.common.schema.bkws.core.v1.HazardousDetailsType;
import com.inttra.mercury.common.schema.bkws.core.v1.HazardousGoodsType;
import com.inttra.mercury.common.schema.bkws.core.v1.PackageDetailsType;
import com.inttra.mercury.common.schema.visibility.core.v1.VolumeUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.WeightUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHazardousDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRHazardousGoodsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRInnerInnerPackageType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRInnerPackageType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBROuterPackageType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRPackageDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIPackageMarksType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIVolumeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIWeightType;
import com.inttra.mercury.common.util.CIntegratorUtil;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.util.List;

/**
 * Class to populate cargo details specific to SO
 *
 * @author srh002
 * @version last updated : Jul 7, 2013
 * @since Jul 7,2013
 */
@Slf4j
public class CSOCustomerCargoBuilder extends CBKCustomerCargoBuilder {


    /**
     * Function to get Cargo HazardousDetails.For SO request the following
     * hazardous details need not be mapped -
     * IMDGVersionNumber,TransportInLimitedQuantiesIndicator
     * ,MarinePollutantStatus ,AggregationState,InhalantHazardIndicator,
     * EmptyUncleanReceptacleIndicator,
     * TechnicalName,RadioActiveComments,IBCPackageCode
     * ,RegulatoryInformation,HazardousSplitgooddetails, NetNetWEight,NetVolume
     *
     * @param bkHarmPackageDetailsType
     * @return
     */
    protected PIBRHazardousDetailsType getCargoHazardousDetails(
            PackageDetailsType bkHarmPackageDetailsType) {

        log.debug("[Method Entry][CSOCustomerCargoBuilder:getCargoHazardousDetails]");
        PIBRHazardousDetailsType piBRHazardousDetailsType = null;
        if (null != bkHarmPackageDetailsType.getHazardousDetails()) {
            HazardousDetailsType bkHarmHazardousDetailsType = bkHarmPackageDetailsType
                    .getHazardousDetails();

            PIBRHazardousGoodsType piBRHazardousGoodsType = new PIBRHazardousGoodsType();
            if (null != bkHarmHazardousDetailsType.getHazardousGoods()
                    && !bkHarmHazardousDetailsType.getHazardousGoods()
                    .isEmpty()) {
                piBRHazardousDetailsType = new PIBRHazardousDetailsType();
                List<HazardousGoodsType> bkHazardousGoodsTypeList = bkHarmHazardousDetailsType
                        .getHazardousGoods();
                for (HazardousGoodsType bkHazardousGoodsType : bkHazardousGoodsTypeList) {
                    populateHazardousGoodsIMDGPageNumber(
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
                    populateHazardousGoodsPlacardInformation(
                            piBRHazardousGoodsType, bkHazardousGoodsType);
                    populateHazardousGoodsHazardousGoodsComments(
                            piBRHazardousGoodsType, bkHazardousGoodsType);
                    populateHazardousGoodsHazardousGoodsContacts(
                            piBRHazardousGoodsType, bkHazardousGoodsType);
                    piBRHazardousDetailsType.getHazardousGoods().add(
                            piBRHazardousGoodsType);
                }
            }
        }
        log.debug("[Method Exit][CSOCustomerCargoBuilder:populateCargoHazardousDetails]");
        return piBRHazardousDetailsType;
    }

    /**
     * Function to populate Cargo PackageDetailsType Package Marks is required
     * only for SO.
     *
     * @param piBROuterPackageType     the pi br outer package type
     * @param bkHarmPackageDetailsType the bk harm package details type
     */
    @Override
    protected void populateCargoOuterPackageDetailsType(
            PIBROuterPackageType piBROuterPackageType,
            PackageDetailsType bkHarmPackageDetailsType) {

        log.debug("[Method Entry][CSOCustomerCargoBuilder:populateCargoOuterPackageDetailsType]");
        super.populateCargoOuterPackageDetailsType(piBROuterPackageType,
                bkHarmPackageDetailsType);
        PIBRPackageDetailsType piBRPackageDetailsType = piBROuterPackageType
                .getPackageDetails();
        if (null == piBROuterPackageType.getPackageDetails()) {
            piBROuterPackageType = new PIBROuterPackageType();
        }
        populateCargoPackageMarks(piBRPackageDetailsType,
                bkHarmPackageDetailsType);
        piBROuterPackageType.setPackageDetails(piBRPackageDetailsType);
        log.debug("[Method Exit][CSOCustomerCargoBuilder:populateCargoOuterPackageDetailsType]");
    }

    /**
     * Function to populate Cargo PackageDetailsType for inner package Split
     * good details & out of gauge details are not required for inner packages
     * Hence both booking & SO will invopi this common method for populating
     * inner package details.This method is overidden in CSOCustomerCargoBuilder to
     * populate package marks which is applicable only for SO.
     *
     * @param pibrInnerPackageType     the pibr inner package type
     * @param bkHarmPackageDetailsType the bk harm package details type
     */
    @Override
    protected void populateCargoInnerPackageDetailsType(
            PIBRInnerPackageType pibrInnerPackageType,
            PackageDetailsType bkHarmPackageDetailsType) {
        log.debug("[Method Entry][CSOCustomerCargoBuilder:populateCargoInnerPackageDetailsType]");
        super.populateCargoInnerPackageDetailsType(pibrInnerPackageType,
                bkHarmPackageDetailsType);
        PIBRPackageDetailsType piBRPackageDetailsType = pibrInnerPackageType
                .getPackageDetails();
        if (null == pibrInnerPackageType.getPackageDetails()) {
            piBRPackageDetailsType = new PIBRPackageDetailsType();
        }
        populateCargoPackageMarks(piBRPackageDetailsType,
                bkHarmPackageDetailsType);
        pibrInnerPackageType.setPackageDetails(piBRPackageDetailsType);
        log.debug("[Method Exit][CSOCustomerCargoBuilder:populateCargoInnerPackageDetailsType]");
    }

    /**
     * Function to populate Cargo PackageDetailsType for inner inner package
     * Split good details & out of gauge details are not required for inner
     * packages Hence both booking & SO will invopi this common method for
     * populating inner package details.This method is overidden in
     * CSOCustomerCargoBuilder to populate package marks which is applicable only
     * for SO.
     *
     * @param pibrInnerInnerPackageType the pibr inner inner package type
     * @param bkHarmPackageDetailsType  the bk harm package details type
     */
    @Override
    protected void populateCargoInnerPackageDetailsType(
            PIBRInnerInnerPackageType pibrInnerInnerPackageType,
            PackageDetailsType bkHarmPackageDetailsType) {
        log.debug("[Method Entry][CSOCustomerCargoBuilder:populateCargoInnerPackageDetailsType]");
        super.populateCargoInnerPackageDetailsType(pibrInnerInnerPackageType,
                bkHarmPackageDetailsType);
        PIBRPackageDetailsType piBRPackageDetailsType = pibrInnerInnerPackageType
                .getPackageDetails();
        if (null == pibrInnerInnerPackageType.getPackageDetails()) {
            piBRPackageDetailsType = new PIBRPackageDetailsType();
        }
        populateCargoPackageMarks(piBRPackageDetailsType,
                bkHarmPackageDetailsType);
        pibrInnerInnerPackageType.setPackageDetails(piBRPackageDetailsType);
        log.debug("[Method Exit][CSOCustomerCargoBuilder:populateCargoInnerPackageDetailsType]");
    }

    /**
     * Function to populate Cargo package marks.
     *
     * @param piBRPackageDetailsType   the pi br package details type
     * @param bkHarmPackageDetailsType the bk harm package details type
     */
    private void populateCargoPackageMarks(
            PIBRPackageDetailsType piBRPackageDetailsType,
            PackageDetailsType bkHarmPackageDetailsType) {

        log.debug("[Method Entry][CSOCustomerCargoBuilder:populateCargoPackageMarks]");
        if (null != bkHarmPackageDetailsType.getPackageMarks()
                && null != bkHarmPackageDetailsType.getPackageMarks()
                .getMarks()
                && bkHarmPackageDetailsType.getPackageMarks().getMarks().size() > 0) {
            piBRPackageDetailsType.setPackageMarks(new PIPackageMarksType());
            for (String packageMarks : bkHarmPackageDetailsType.getPackageMarks().getMarks()) {
                if (!CBKFeedUtil.isEmpty(packageMarks)) {
                    piBRPackageDetailsType.getPackageMarks().getMarks().add(packageMarks);
                }
            }
        }
        log.debug("[Method Exit][CSOCustomerCargoBuilder:populateCargoPackageMarks]");
    }

    /**
     * Function to get Cargo GoodsGrossWeight.
     *
     * @param bkHarmPackageDetailsType the bk harm package details type
     * @return the cargo goods gross weight
     */
    @Override
    protected PIWeightType getCargoGoodsGrossWeight(
            PackageDetailsType bkHarmPackageDetailsType) {

        log.debug("[Method Entry][CSOCustomerCargoBuilder:getCargoGoodsGrossWeight]");
        PIWeightType piWeightType = null;
        if (null != bkHarmPackageDetailsType.getGoodsGrossWeight()
                && !CBKFeedUtil.isEmpty(bkHarmPackageDetailsType
                .getGoodsGrossWeight().getUOM())
                && !CBKFeedUtil.isEmpty(bkHarmPackageDetailsType
                .getGoodsGrossWeight().getValue())) {
            piWeightType = new PIWeightType();
            if (IBookingFeedConstants.EXPORT_BR_BK_HARM_GROSS_WEIGHT_UOM_TYPE_KGM
                    .equals(bkHarmPackageDetailsType.getGoodsGrossWeight()
                            .getUOM())) {
                piWeightType.setUOM(WeightUOMTypeValues.KGM);
            } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_GROSS_WEIGHT_UOM_TYPE_LBR
                    .equals(bkHarmPackageDetailsType.getGoodsGrossWeight()
                            .getUOM())) {
                piWeightType.setUOM(WeightUOMTypeValues.LBR);
            } else {
                return null; // If type is not set, don't set the value
            }
            try {
                piWeightType.setValue(new BigDecimal(bkHarmPackageDetailsType
                        .getGoodsGrossWeight().getValue()));
            } catch (Exception ex) {
                log.error("Exception caught inside CSOCustomerCargoBuilder:getCargoGoodsGrossWeight "
                        + CIntegratorUtil.getStackTrace(ex));
            }

        }
        log.debug("[Method Exit][CSOCustomerCargoBuilder:getCargoGoodsGrossWeight]");
        return piWeightType;
    }

    /**
     * Function to get Cargo GoodsGrossVolume.
     *
     * @param bkHarmPackageDetailsType the bk harm package details type
     * @return the cargo goods gross volume
     */
    @Override
    protected PIVolumeType getCargoGoodsGrossVolume(
            PackageDetailsType bkHarmPackageDetailsType) {

        log.debug("[Method Entry][CSOCustomerCargoBuilder:getCargoGoodsGrossVolume]");
        PIVolumeType piVolumeType = null;
        if (null != bkHarmPackageDetailsType.getGoodsGrossVolume()
                && !CBKFeedUtil.isEmpty(bkHarmPackageDetailsType
                .getGoodsGrossVolume().getUOM())
                && !CBKFeedUtil.isEmpty(bkHarmPackageDetailsType
                .getGoodsGrossVolume().getValue())) {

            piVolumeType = new PIVolumeType();
            if (IBookingFeedConstants.EXPORT_BR_BK_HARM_GROSS_VOLUME_UOM_TYPE_MTQ
                    .equals(bkHarmPackageDetailsType.getGoodsGrossVolume()
                            .getUOM())) {
                piVolumeType.setUOM(VolumeUOMTypeValues.MTQ);
            } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_GROSS_VOLUME_UOM_TYPE_FTQ
                    .equals(bkHarmPackageDetailsType.getGoodsGrossVolume()
                            .getUOM())) {
                piVolumeType.setUOM(VolumeUOMTypeValues.FTQ);
            } else {
                return null;
            }
            try {
                piVolumeType.setValue(new BigDecimal(bkHarmPackageDetailsType
                        .getGoodsGrossVolume().getValue()));
            } catch (Exception ex) {
                log.error("Exception caught inside CSOCustomerCargoBuilder:getCargoGoodsGrossWeight "
                        + CIntegratorUtil.getStackTrace(ex));
            }
        }
        log.debug("[Method Exit][CSOCustomerCargoBuilder:getCargoGoodsGrossVolume]");
        return piVolumeType;
    }

}
