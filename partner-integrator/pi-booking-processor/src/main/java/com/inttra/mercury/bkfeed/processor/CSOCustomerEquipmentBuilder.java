package com.inttra.mercury.bkfeed.processor;

import com.inttra.mercury.bkfeed.util.CBKFeedUtil;
import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.common.schema.bkws.core.v1.EquipmentType;
import com.inttra.mercury.common.schema.bkws.core.v1.EquipmentsType;
import com.inttra.mercury.common.schema.bkws.core.v1.MeasurementType;
import com.inttra.mercury.common.schema.bkws.validate.v1.DetailsType;
import com.inttra.mercury.common.schema.visibility.core.v1.VolumeUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.WeightUOMTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBREquipmentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBREquipmentsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIVolumeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIWeightType;
import com.inttra.mercury.common.util.CIntegratorUtil;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.util.List;

/**
 * Class to populate equipment details specific to booking
 *
 * @author srh002
 * @version last updated : Jul 7, 2013
 * @since Jul 7,2013
 */
@Slf4j
public class CSOCustomerEquipmentBuilder extends CBKCustomerEquipmentBuilder {

    /**
     * Function to populate Equipments
     *
     * @param piBRDetailsType
     * @param bkHarmDetailsType
     * @param bookingVO
     */
    protected void populateEquipments(PIBRDetailsType piBRDetailsType,
                                      DetailsType bkHarmDetailsType, CBookingVO bookingVO) {

        log.debug("[Method Entry][CSOCustomerEquipmentBuilder:populateEquipments]");
        if (null != bkHarmDetailsType.getEquipments()) {
            EquipmentsType bkHarmEquipmentsType = bkHarmDetailsType
                    .getEquipments();
            if (null != bkHarmEquipmentsType.getEquipment()
                    && !bkHarmEquipmentsType.getEquipment().isEmpty()) {
                List<EquipmentType> bkHarmEquipmentTypeList = bkHarmEquipmentsType
                        .getEquipment();
                PIBREquipmentsType piBREquipmentsType = getEquipment(bkHarmEquipmentTypeList);
                if (null != piBREquipmentsType) {
                    piBRDetailsType.setEquipments(piBREquipmentsType);
                }
            }
        }
        log.debug("[Method Exit][CSOCustomerEquipmentBuilder:populateEquipments]");
    }

    /**
     * Function to populate Equipment.
     *
     * @param bkHarmEquipmentTypeList the bk harm equipment type list
     * @return the equipment
     */
    protected PIBREquipmentsType getEquipment(
            List<EquipmentType> bkHarmEquipmentTypeList) {

        log.debug("[Method Entry][CSOCustomerEquipmentBuilder:populateEquipment]");
        PIBREquipmentsType piBREquipmentsType = null;
        for (EquipmentType bkHarmEquipmentType : bkHarmEquipmentTypeList) {
            if (null != bkHarmEquipmentType.getEquipmentCount()) {
                PIBREquipmentType piBREquipmentType = new PIBREquipmentType();
                populateEquipmentCount(piBREquipmentType, bkHarmEquipmentType);
                populateEquipmentIdentifier(piBREquipmentType,
                        bkHarmEquipmentType);
                populateEquipmentSizeType(piBREquipmentType,
                        bkHarmEquipmentType);
                populateEquipmentSupplier(piBREquipmentType,
                        bkHarmEquipmentType);
                populateServiceType(piBREquipmentType, bkHarmEquipmentType);
                populateEquipmentHaulage(piBREquipmentType, bkHarmEquipmentType);
                populateEquipmentNetWeight(piBREquipmentType,
                        bkHarmEquipmentType);
                populateEquipmentNetVolume(piBREquipmentType,
                        bkHarmEquipmentType);
                populateEquipmentComments(piBREquipmentType,
                        bkHarmEquipmentType);
                populateReeferDetails(piBREquipmentType, bkHarmEquipmentType);
                if (null == piBREquipmentsType) {
                    piBREquipmentsType = new PIBREquipmentsType();
                }
                piBREquipmentsType.getEquipment().add(piBREquipmentType);
            }

        }
        log.debug("[Method Exit][CSOCustomerEquipmentBuilder:populateEquipment]");
        return piBREquipmentsType;
    }

    /**
     * Function to populate EquipmentNetWeight.
     *
     * @param piBREquipmentType   the pi br equipment type
     * @param bkHarmEquipmentType the bk harm equipment type
     */
    protected void populateEquipmentNetWeight(
            PIBREquipmentType piBREquipmentType,
            EquipmentType bkHarmEquipmentType) {

        log.debug("[Method Entry][CSOCustomerEquipmentBuilder:populateEquipmentNetWeight]");

        MeasurementType bkHarmEquipmentNetWeight = bkHarmEquipmentType
                .getEquipmentNetWeight();
        if (null != bkHarmEquipmentNetWeight) {
            String weightUOM = bkHarmEquipmentNetWeight.getUOM();
            String weightValue = bkHarmEquipmentNetWeight.getValue();
            if (!CBKFeedUtil.isEmpty(weightUOM)
                    && !CBKFeedUtil.isEmpty(weightValue)) {
                PIWeightType piWeightType = new PIWeightType();
                if (IBookingFeedConstants.EXPORT_BR_BK_HARM_EQUIPMENT_NET_WEIGHT_KGM
                        .equals(weightUOM)) {
                    piWeightType.setUOM(WeightUOMTypeValues.KGM);
                } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_EQUIPMENT_NET_WEIGHT_LBR
                        .equals(weightUOM)) {
                    piWeightType.setUOM(WeightUOMTypeValues.LBR);
                }
                if (null != piWeightType.getUOM()) {
                    try {
                        piWeightType.setValue(new BigDecimal(weightValue));
                    } catch (Exception ex) {
                        log.error("Exception caught inside CSOCustomerEquipmentBuilder:populateEquipmentNetWeight"
                                + CIntegratorUtil.getStackTrace(ex));
                    }
                    piBREquipmentType.setEquipmentNetWeight(piWeightType);
                }
            }
        }
        log.debug("[Method Exit][CSOCustomerEquipmentBuilder:populateEquipmentNetWeight]");
    }

    /**
     * Function to populate EquipmentNetVolume.
     *
     * @param piBREquipmentType   the pi br equipment type
     * @param bkHarmEquipmentType the bk harm equipment type
     */
    protected void populateEquipmentNetVolume(
            PIBREquipmentType piBREquipmentType,
            EquipmentType bkHarmEquipmentType) {

        log.debug("[Method Entry][CSOCustomerEquipmentBuilder:populateEquipmentNetVolume]");
        MeasurementType bkHarmNetVolume = bkHarmEquipmentType
                .getEquipmentNetVolume();
        if (null != bkHarmNetVolume) {
            String volumeUOM = bkHarmNetVolume.getUOM();
            String volumeValue = bkHarmNetVolume.getValue();
            if (!CBKFeedUtil.isEmpty(volumeUOM)
                    && !CBKFeedUtil.isEmpty(volumeValue)) {
                PIVolumeType piVolumeType = new PIVolumeType();
                if (IBookingFeedConstants.EXPORT_BR_BK_HARM_EQUIPMENT_NET_VOLUME_MTQ
                        .equals(volumeUOM)) {
                    piVolumeType.setUOM(VolumeUOMTypeValues.MTQ);
                } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_EQUIPMENT_NET_VOLUME_FTQ
                        .equals(volumeUOM)) {
                    piVolumeType.setUOM(VolumeUOMTypeValues.FTQ);
                }
                if (null != piVolumeType.getUOM()) {
                    try {
                        piVolumeType.setValue(new BigDecimal(volumeValue));
                    } catch (Exception ex) {
                        log.error("Exception caught inside CSOCustomerEquipmentBuilder:populateEquipmentNetVolume"
                                + CIntegratorUtil.getStackTrace(ex));
                    }
                    piBREquipmentType.setEquipmentNetVolume(piVolumeType);
                }
            }
        }

        log.debug("[Method Exit][CSOCustomerEquipmentBuilder:populateEquipmentNetVolume]");
    }

}
