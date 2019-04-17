package com.inttra.mercury.bkfeed.processor;

import com.inttra.mercury.bkfeed.util.CBKFeedUtil;
import com.inttra.mercury.common.schema.bkws.core.v1.MeasurementType;
import com.inttra.mercury.common.schema.visibility.core.v1.VolumeUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.WeightUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIVolumeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIWeightType;
import com.inttra.mercury.common.util.CIntegratorUtil;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;

/**
 * Class to populate measurement types details specific to booking
 *
 * @author srh002
 * @version last updated : Jul 7, 2013
 * @since Jul 7,2013
 */
@Slf4j
public class CBookingCustomerMeasurementTypeBuilder {

    /**
     * Function to populate weight
     */
    protected PIWeightType getWeight(MeasurementType bkHarmMeasurementType) {
        WeightUOMTypeValues weightUOMTypeValues = null;
        PIWeightType piWeightType = null;
        if (IBookingFeedConstants.EXPORT_BR_BK_HARM_GROSS_WEIGHT_UOM_TYPE_KGM
                .equals(bkHarmMeasurementType.getUOM())) {
            weightUOMTypeValues = WeightUOMTypeValues.KGM;
        } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_GROSS_WEIGHT_UOM_TYPE_LBS
                .equals(bkHarmMeasurementType.getUOM())) {
            weightUOMTypeValues = WeightUOMTypeValues.LBR;
        }
        if (null != weightUOMTypeValues
                && !CBKFeedUtil.isEmpty(bkHarmMeasurementType.getValue())) {
            piWeightType = new PIWeightType();
            piWeightType.setUOM(weightUOMTypeValues);
            try {
                piWeightType.setValue(new BigDecimal(bkHarmMeasurementType
                        .getValue()));
            } catch (Exception ex) {
                log.error("Exception caught inside CBookingCustomerMeasurementTypeBuilder:getWeight "
                        + CIntegratorUtil.getStackTrace(ex));
            }
        }
        return piWeightType;

    }

    /**
     * Function to populate Volume
     */
    protected PIVolumeType getVolume(MeasurementType bkHarmMeasurementType) {

        PIVolumeType piVolumeType = null;
        VolumeUOMTypeValues volumeUOMTypeValues = null;
        if (IBookingFeedConstants.EXPORT_BR_BK_HARM_GROSS_VOLUME_UOM_TYPE_CBM
                .equals(bkHarmMeasurementType.getUOM())) {
            volumeUOMTypeValues = VolumeUOMTypeValues.MTQ;
        } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_GROSS_VOLUME_UOM_TYPE_CFT
                .equals(bkHarmMeasurementType.getUOM())) {
            volumeUOMTypeValues = VolumeUOMTypeValues.FTQ;
        }
        if (null != volumeUOMTypeValues
                && !CBKFeedUtil.isEmpty(bkHarmMeasurementType.getValue())) {
            piVolumeType = new PIVolumeType();
            piVolumeType.setUOM(volumeUOMTypeValues);
            try {
                piVolumeType.setValue(new BigDecimal(bkHarmMeasurementType
                        .getValue()));
            } catch (Exception ex) {
                log.error("Exception caught inside CBookingCustomerMeasurementTypeBuilder:getVolume "
                        + CIntegratorUtil.getStackTrace(ex));
            }
        }
        return piVolumeType;
    }

}
