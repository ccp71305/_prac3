package com.inttra.mercury.bkfeed.processor;

import com.inttra.mercury.bkfeed.util.CBKFeedUtil;
import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.bkfeed.vo.CTransportLocationVO;
import com.inttra.mercury.common.schema.bkws.core.v1.CarriageType;
import com.inttra.mercury.common.schema.bkws.core.v1.CountryType;
import com.inttra.mercury.common.schema.bkws.core.v1.DateType;
import com.inttra.mercury.common.schema.bkws.core.v1.LegLocationsType;
import com.inttra.mercury.common.schema.bkws.core.v1.LocationDetailsType;
import com.inttra.mercury.common.schema.bkws.core.v1.LocationType;
import com.inttra.mercury.common.schema.bkws.core.v1.TransportType;
import com.inttra.mercury.common.schema.bkws.core.v1.VesselType;
import com.inttra.mercury.common.schema.bkws.validate.v1.DetailsType;
import com.inttra.mercury.common.schema.shared.v3.StringAttributeCodeType;
import com.inttra.mercury.common.schema.shared.v3.StringAttributeTypeType;
import com.inttra.mercury.common.schema.visibility.core.v1.TransportMeansTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.TransportModeTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.TransportStageTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRCarriageType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRLegDateType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRLegDateTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRLegLocationsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRLocationDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRTransportType;
import com.inttra.mercury.common.schema.visibility.export.v1.PICountryCodeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PICountryCodeTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PICountryType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIDateFormatValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PILocationIdentifierType;
import com.inttra.mercury.common.schema.visibility.export.v1.PILocationIdentifierTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.TransLocVesselType;
import com.inttra.mercury.common.util.CUtil;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * Class to populate transport details common to
 * Booking and SO requests
 *
 * @author srh002
 * @version last updated : Jul 7, 2013
 * @since Jul 7,2013
 */
@Slf4j
public class CBKCustomerTransportBuilder {


    /**
     * Function to populate Transport
     *
     * @param keBRDetailsType
     * @param bkHarmDetailsType
     * @param bookingVO
     */
    protected void populateTransport(PIBRDetailsType keBRDetailsType,
                                     DetailsType bkHarmDetailsType, CBookingVO bookingVO) {

        log.debug("[Method Entry][CBKCustomerTransportBuilder:populateTransport]");
        if (null != bkHarmDetailsType.getTransport()) {
            TransportType bkHarmTransportType = bkHarmDetailsType
                    .getTransport();
            if (null != bkHarmDetailsType.getTransport().getCarriage() && !bkHarmDetailsType.getTransport().getCarriage().isEmpty()) {
                PIBRTransportType keBRTransportType = new PIBRTransportType();
                populateLeg(keBRTransportType, bkHarmTransportType, bookingVO);
                keBRDetailsType.setTransport(keBRTransportType);
            }
        }
        log.debug("[Method Exit][CBKCustomerTransportBuilder:populateTransport]");
    }

    /**
     * Function to populate Leg
     *
     * @param keBRTransportType
     * @param bkHarmTransportType
     */
    private void populateLeg(PIBRTransportType keBRTransportType,
                             TransportType bkHarmTransportType, CBookingVO bookingVO) {

        log.debug("[Method Entry][CBKCustomerTransportBuilder:populateLeg]");
        if (null != bkHarmTransportType.getCarriage()
                && !bkHarmTransportType.getCarriage().isEmpty()) {
            List<CarriageType> bkHarmCarriageTypeList = bkHarmTransportType
                    .getCarriage();

            for (CarriageType bkHarmCarriageType : bkHarmCarriageTypeList) {
                if (!CBKFeedUtil.isEmpty(bkHarmCarriageType.getTransportStage())) {
                    PIBRCarriageType keBRCarriageType = new PIBRCarriageType();
                    if (!CBKFeedUtil.isEmpty(bkHarmCarriageType.getSequenceNo())) {
                        keBRCarriageType.setSequenceNo(bkHarmCarriageType
                                .getSequenceNo());
                    }
                    populateTransportStage(keBRCarriageType, bkHarmCarriageType);

                    if (null != keBRCarriageType.getTransportStage()) {
                        populateCarrierSCAC(keBRCarriageType, bkHarmCarriageType);
                        populateMode(keBRCarriageType, bkHarmCarriageType);
                        populateMeans(keBRCarriageType, bkHarmCarriageType);
                        populateVessel(keBRCarriageType, bkHarmCarriageType);
                        populateConveyanceNumber(keBRCarriageType, bkHarmCarriageType);
                        populateTransportLocations(keBRCarriageType,
                                bkHarmCarriageType, bookingVO);
                        populateServiceName(keBRCarriageType, bkHarmCarriageType);
                        keBRTransportType.getLeg().add(keBRCarriageType);
                    }
                }


            }
        }
        log.debug("[Method Exit][CBKCustomerTransportBuilder:populateLeg]");
    }

    /**
     * Function to populate TransportStage
     *
     * @param keBRCarriageType
     * @param bkHarmCarriageType
     */
    private void populateServiceName(PIBRCarriageType keBRCarriageType,
                                     CarriageType bkHarmCarriageType) {

        log.debug("[Method Entry][CBKCustomerTransportBuilder:populateLeg]");
        if (null != bkHarmCarriageType.getServiceName()
                && !bkHarmCarriageType.getServiceName().isEmpty()
                && !CBKFeedUtil.isEmpty(bkHarmCarriageType.getServiceName()
                .get(0))) {
            keBRCarriageType.setServiceName(bkHarmCarriageType.getServiceName()
                    .get(0));
        }
        log.debug("[Method Exit][CBKCustomerTransportBuilder:populateLeg]");
    }

    /**
     * Function to populate TransportStage
     *
     * @param keBRCarriageType
     * @param bkHarmCarriageType
     */
    private void populateTransportStage(PIBRCarriageType keBRCarriageType,
                                        CarriageType bkHarmCarriageType) {

        log
                .debug("[Method Entry][CBKCustomerTransportBuilder:populateTransportStage]");
        if (!CBKFeedUtil.isEmpty(bkHarmCarriageType.getTransportStage())) {
            if (IBookingFeedConstants.EXPORT_BR_BK_HARM_TRANSPORT_MAIN_CARRIAGE
                    .equals(bkHarmCarriageType.getTransportStage())) {
                keBRCarriageType
                        .setTransportStage(TransportStageTypeValues.MAIN_CARRIAGE);
            } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_TRANSPORT_PRE_CARRIAGE
                    .equals(bkHarmCarriageType.getTransportStage())) {
                keBRCarriageType
                        .setTransportStage(TransportStageTypeValues.PRE_CARRIAGE);
            } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_TRANSPORT_ON_CARRIAGE
                    .equals(bkHarmCarriageType.getTransportStage())) {
                keBRCarriageType
                        .setTransportStage(TransportStageTypeValues.ON_CARRIAGE);
            }
        }
        log
                .debug("[Method Exit][CBKCustomerTransportBuilder:populateTransportStage]");
    }

    /**
     * Function to populate CarrierSCAC
     *
     * @param keBRCarriageType
     * @param bkHarmCarriageType
     */

    private void populateCarrierSCAC(PIBRCarriageType keBRCarriageType,
                                     CarriageType bkHarmCarriageType) {

        log.debug("[Method Entry][CBKCustomerTransportBuilder:populateCarrierSCAC]");
        if (!CBKFeedUtil.isEmpty(bkHarmCarriageType.getCarrierSCAC())) {
            keBRCarriageType
                    .setCarrierSCAC(bkHarmCarriageType.getCarrierSCAC());
        }
        log.debug("[Method Exit][CBKCustomerTransportBuilder:populateCarrierSCAC]");
    }

    /**
     * Function to populate Mode
     *
     * @param keBRCarriageType
     * @param bkHarmCarriageType
     */
    private void populateMode(PIBRCarriageType keBRCarriageType,
                              CarriageType bkHarmCarriageType) {

        log.debug("[Method Entry][CBKCustomerTransportBuilder:populateMode]");
        if (null != bkHarmCarriageType.getMode()) {
            String modeValue = bkHarmCarriageType.getMode().getCode();
            if (!CBKFeedUtil.isEmpty(modeValue)
                    && !CBKFeedUtil.isEmpty(bkHarmCarriageType.getMode()
                    .getCode())) {
                if (IBookingFeedConstants.EXPORT_BR_BK_HARM_TRANSPORT_MODE_MARITIME_TRANSPORT
                        .equals(modeValue)) {
                    keBRCarriageType
                            .setMode(TransportModeTypeValues.MARITIME_TRANSPORT);
                } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_TRANSPORT_MODE_INLANDWATER_TRANSPORT
                        .equals(modeValue)) {
                    keBRCarriageType
                            .setMode(TransportModeTypeValues.INLAND_WATER_TRANSPORT);
                } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_TRANSPORT_MODE_RAIL_ROAD_TRANSPORT
                        .equals(modeValue)) {
                    keBRCarriageType
                            .setMode(TransportModeTypeValues.RAIL_ROAD_TRANSPORT);
                } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_TRANSPORT_MODE_RAIL_TRANSPORT
                        .equals(modeValue)) {
                    keBRCarriageType
                            .setMode(TransportModeTypeValues.RAIL_TRANSPORT);
                } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_TRANSPORT_MODE_RAIL_WATER_TRANSPORT
                        .equals(modeValue)) {
                    keBRCarriageType
                            .setMode(TransportModeTypeValues.RAIL_WATER_TRANSPORT);
                } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_TRANSPORT_MODE_ROAD_TRANSPORT
                        .equals(modeValue)) {
                    keBRCarriageType
                            .setMode(TransportModeTypeValues.ROAD_TRANSPORT);
                } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_TRANSPORT_MODE_ROAD_WATER_TRANSPORT
                        .equals(modeValue)) {
                    keBRCarriageType
                            .setMode(TransportModeTypeValues.ROAD_WATER_TRANSPORT);
                }
            }
        }
        log.debug("[Method Exit][CBKCustomerTransportBuilder:populateMode]");
    }

    /**
     * Function to populate Means
     *
     * @param keBRCarriageType
     * @param bkHarmCarriageType
     */
    private void populateMeans(PIBRCarriageType keBRCarriageType,
                               CarriageType bkHarmCarriageType) {

        log.debug("[Method Entry][CBKCustomerTransportBuilder:populateMeans]");
        StringAttributeCodeType bkHarmMeans = bkHarmCarriageType.getMeans();
        if (null != bkHarmMeans) {
            String meanValue = bkHarmMeans.getCode();
            if (null != meanValue && null != bkHarmMeans.getCode()) {
                if (IBookingFeedConstants.EXPORT_BR_BK_HARM_TRANSPORT_MEAN_BARGE
                        .equals(meanValue)) {
                    keBRCarriageType.setMeans(TransportMeansTypeValues.BARGE);
                } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_TRANSPORT_MEAN_CONTAINER_SHIP
                        .equals(meanValue)) {
                    keBRCarriageType
                            .setMeans(TransportMeansTypeValues.CONTAINER_SHIP);
                } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_TRANSPORT_MEAN_OCEAN_VESSEL
                        .equals(meanValue)) {
                    keBRCarriageType
                            .setMeans(TransportMeansTypeValues.OCEAN_VESSEL);
                } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_TRANSPORT_MEAN_SHIP
                        .equals(meanValue)) {
                    keBRCarriageType.setMeans(TransportMeansTypeValues.SHIP);
                } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_TRANSPORT_MEAN_RAIL
                        .equals(meanValue)) {
                    keBRCarriageType.setMeans(TransportMeansTypeValues.RAIL);
                } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_TRANSPORT_MEAN_ROAD
                        .equals(meanValue)) {
                    keBRCarriageType.setMeans(TransportMeansTypeValues.ROAD);
                } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_TRANSPORT_MEAN_FEEDER_VESSEL
                        .equals(meanValue)) {
                    keBRCarriageType.setMeans(TransportMeansTypeValues.FEEDER_VESSEL);
                } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_TRANSPORT_MEAN_BULK_CARRIER
                        .equals(meanValue)) {
                    keBRCarriageType.setMeans(TransportMeansTypeValues.BULK_CARRIER);
                } else if (IBookingFeedConstants.EXPORT_BR_BK_HARM_TRANSPORT_MEAN_RAIL_OR_ROAD
                        .equals(meanValue)) {
                    keBRCarriageType.setMeans(TransportMeansTypeValues.RAIL_OR_ROAD);
                }
            }
        }
        log.debug("[Method Exit][CBKCustomerTransportBuilder:populateMeans]");
    }

    /**
     * Function to populate Vessel
     *
     * @param keBRCarriageType
     * @param bkHarmCarriageType
     */
    private void populateVessel(PIBRCarriageType keBRCarriageType,
                                CarriageType bkHarmCarriageType) {

        log.debug("[Method Entry][CBKCustomerTransportBuilder:populateVessel]");
        if (null != bkHarmCarriageType.getVessel()) {
            if (null != bkHarmCarriageType.getVessel().getVesselName()) {
                VesselType bkHarmVesselType = bkHarmCarriageType.getVessel();
                TransLocVesselType transLocVesselType = new TransLocVesselType();
                populateVesselName(transLocVesselType, bkHarmVesselType);
                populateLloydsCode(transLocVesselType, bkHarmVesselType);
                populateVesselFlagCountryCode(transLocVesselType, bkHarmVesselType);
                keBRCarriageType.setVessel(transLocVesselType);
            }

        }
        log.debug("[Method Exit][CBKCustomerTransportBuilder:populateVessel]");
    }

    /**
     * Function to populate Vessel Name
     *
     * @param transLocVesselType
     * @param bkHarmVesselType
     */
    private void populateVesselName(TransLocVesselType transLocVesselType,
                                    VesselType bkHarmVesselType) {

        log.debug("[Method Entry][CBKCustomerTransportBuilder:populateVesselName]");
        if (!CBKFeedUtil.isEmpty(bkHarmVesselType.getVesselName())) {
            transLocVesselType.setVesselName(bkHarmVesselType.getVesselName());
        }
        log.debug("[Method Exit][CBKCustomerTransportBuilder:populateVesselName]");
    }

    /**
     * Function to populate LloydsCode
     *
     * @param transLocVesselType
     * @param bkHarmVesselType
     */
    private void populateLloydsCode(TransLocVesselType transLocVesselType,
                                    VesselType bkHarmVesselType) {

        log.debug("[Method Entry][CBKCustomerTransportBuilder:populateLloydsCode]");
        if (!CBKFeedUtil.isEmpty(bkHarmVesselType.getLloydsCode())) {
            transLocVesselType.setLloydsCode(bkHarmVesselType.getLloydsCode());
        }
        log.debug("[Method Exit][CBKCustomerTransportBuilder:populateLloydsCode]");
    }

    /**
     * Function to populate VesselflagCountryCode
     *
     * @param transLocVesselType
     * @param bkHarmVesselType
     */
    private void populateVesselFlagCountryCode(
            TransLocVesselType transLocVesselType, VesselType bkHarmVesselType) {

        log
                .debug("[Method Entry][CBKCustomerTransportBuilder:populateVesselFlagCountryCode]");
        if (null != bkHarmVesselType.getCountry()) {
            PICountryCodeType keCountryCodeType = new PICountryCodeType();
            List<StringAttributeTypeType> bkHarmVesselCountryCodeList = bkHarmVesselType
                    .getCountry().getCode();
            if (null != bkHarmVesselCountryCodeList
                    && !bkHarmVesselCountryCodeList.isEmpty()) {
                for (StringAttributeTypeType bkHarmVesselCountryCode : bkHarmVesselCountryCodeList) {
                    if (!CBKFeedUtil.isEmpty(bkHarmVesselCountryCode.getType())
                            && !CBKFeedUtil.isEmpty(bkHarmVesselCountryCode
                            .getValue())) {
                        keCountryCodeType.setValue(bkHarmVesselCountryCode
                                .getValue());
                        if (IBookingFeedConstants.EXPORT_BR_BK_HARM_COUNTRY_CODE_ISO
                                .equals(bkHarmVesselCountryCode.getType())) {
                            keCountryCodeType
                                    .setType(PICountryCodeTypeValues.ISO);
                        }
                    }
                }
                transLocVesselType.setVesselFlagCountryCode(keCountryCodeType);
            }
        }
        log
                .debug("[Method Exit][CBKCustomerTransportBuilder:populateVesselFlagCountryCode]");
    }

    /**
     * Function to populate Conveyance Number
     */
    private void populateConveyanceNumber(PIBRCarriageType keBRCarriageType,
                                          CarriageType bkHarmCarriageType) {

        log
                .debug("[Method Entry][CBKCustomerTransportBuilder:populateConveyanceNumber]");
        if (!CBKFeedUtil.isEmpty(bkHarmCarriageType.getConveyanceNumber())) {
            keBRCarriageType.setConveyanceNumber(bkHarmCarriageType
                    .getConveyanceNumber());
        }
        log
                .debug("[Method Exit][CBKCustomerTransportBuilder:populateConveyanceNumber]");
    }

    /**
     * Function to populate Locations in Transport
     */

    private void populateTransportLocations(PIBRCarriageType keBRCarriageType,
                                            CarriageType bkHarmCarriageType, CBookingVO bookingVO) {

        log
                .debug("[Method Entry][CBKCustomerTransportBuilder:populateTransportLocations]");
        if (null != bkHarmCarriageType.getLocations()) {
            LegLocationsType bkHarmLegLocationsType = bkHarmCarriageType
                    .getLocations();
            PIBRLegLocationsType keBRLegLocationsType = new PIBRLegLocationsType();
            LocationDetailsType bkHarmStartLocation = bkHarmLegLocationsType
                    .getStartLocation();
            if (null != bkHarmLegLocationsType.getStartLocation()) {
                populateStartLocation(keBRLegLocationsType, bkHarmStartLocation);
            }
            LocationDetailsType bkHarmEndLocation = bkHarmLegLocationsType
                    .getEndLocation();
            if (null != bkHarmEndLocation) {
                populateEndLocation(keBRLegLocationsType, bkHarmEndLocation);
                populateEndLocationDates(keBRLegLocationsType,
                        bkHarmEndLocation);
            }
            if (null == keBRLegLocationsType.getStartLocation() && null != keBRLegLocationsType.getEndLocation()) {
                PIBRLocationDetailsType keBRLocationDetailsType = new PIBRLocationDetailsType();
                keBRLocationDetailsType.setCity(IBookingFeedConstants.CITY_NOT_PROVIDED);
                keBRLegLocationsType.setStartLocation(keBRLocationDetailsType);
            }
            if (null != keBRLegLocationsType.getStartLocation() && null == keBRLegLocationsType.getEndLocation()) {
                PIBRLocationDetailsType keBRLocationDetailsType = new PIBRLocationDetailsType();
                keBRLocationDetailsType.setCity(IBookingFeedConstants.CITY_NOT_PROVIDED);
                keBRLegLocationsType.setEndLocation(keBRLocationDetailsType);
            }
            keBRCarriageType.setLocations(keBRLegLocationsType);

            populateLocationLocationSystemLiteral(keBRCarriageType,
                    bookingVO);

        }
        log
                .debug("[Method Exit][CBKCustomerTransportBuilder:populateTransportLocations]");
    }

    /**
     * Function to populate StartLocation
     *
     * @param keBRLegLocationsType
     * @param bkHarmStartLocation
     */
    private void populateStartLocation(
            PIBRLegLocationsType keBRLegLocationsType,
            LocationDetailsType bkHarmStartLocation) {

        log
                .debug("[Method Entry][CBKCustomerTransportBuilder:populateStartLocation]");
        LocationType bkHarmStartLocationType = bkHarmStartLocation
                .getLocation();
        if (null != bkHarmStartLocationType) {
            PIBRLocationDetailsType keBRLocationDetailsType = new PIBRLocationDetailsType();
            populateStartLocationLocationIdentifier(keBRLocationDetailsType,
                    bkHarmStartLocationType);
            populateStartLocationCity(keBRLocationDetailsType,
                    bkHarmStartLocationType);
            populateStartLocationSubDivision(keBRLocationDetailsType,
                    bkHarmStartLocationType);
            populateStartLocationCountry(keBRLocationDetailsType,
                    bkHarmStartLocationType);
            populateStartLocationDates(keBRLocationDetailsType,
                    bkHarmStartLocation);
            keBRLegLocationsType.setStartLocation(keBRLocationDetailsType);
        }
        log
                .debug("[Method Exit][CBKCustomerTransportBuilder:populateStartLocation]");
    }

    /**
     * Function to populate Start LocationIdentifier
     *
     * @param keBRLocationDetailsType
     * @param bkHarmStartLocationType
     */
    private void populateStartLocationLocationIdentifier(
            PIBRLocationDetailsType keBRLocationDetailsType,
            LocationType bkHarmStartLocationType) {

        log
                .debug("[Method Entry][CBKCustomerTransportBuilder:populateStartLocationLocationIdentifier]");
        List<StringAttributeTypeType> bkHarmStartLocationIdentifierList = bkHarmStartLocationType
                .getLocationIdentifier();
        if (null != bkHarmStartLocationIdentifierList
                && bkHarmStartLocationIdentifierList.size() > 0) {
            PILocationIdentifierType keLocationIdentifierType = new PILocationIdentifierType();
            for (StringAttributeTypeType bkHarmStartLocationIdentifier : bkHarmStartLocationIdentifierList) {
                String startType = bkHarmStartLocationIdentifier.getType();
                String startValue = bkHarmStartLocationIdentifier.getValue();
                if (null != startType && null != startValue) {
                    keLocationIdentifierType.setValue(startValue);
                    if (IBookingFeedConstants.EXPORT_BR_BK_HARM_LOCATION_IDENTIFIER_CODE
                            .equals(startType)) {
                        keLocationIdentifierType
                                .setType(PILocationIdentifierTypeValues.UNLOC);
                    }
                }
            }
            keBRLocationDetailsType
                    .setLocationIdentifier(keLocationIdentifierType);
        }
        log
                .debug("[Method Exit][CBKCustomerTransportBuilder:populateStartLocationLocationIdentifier]");

    }

    /**
     * Function to populate Start LocationCity
     *
     * @param keBRLocationDetailsType
     * @param bkHarmStartLocationType
     */
    private void populateStartLocationCity(
            PIBRLocationDetailsType keBRLocationDetailsType,
            LocationType bkHarmStartLocationType) {

        log
                .debug("[Method Entry][CBKCustomerTransportBuilder:populateStartLocationCity]");
        String bkHarmStartLocationCity = bkHarmStartLocationType.getCity();
        if (null != bkHarmStartLocationCity) {
            keBRLocationDetailsType.setCity(bkHarmStartLocationCity);
        }
        log
                .debug("[Method Exit][CBKCustomerTransportBuilder:populateStartLocationCity]");
    }

    /**
     * Function to populate Start LocationSubDivision
     *
     * @param keBRLocationDetailsType
     * @param bkHarmStartLocationType
     */
    private void populateStartLocationSubDivision(
            PIBRLocationDetailsType keBRLocationDetailsType,
            LocationType bkHarmStartLocationType) {

        log
                .debug("[Method Entry][CBKCustomerTransportBuilder:populateStartLocationSubDivision]");
        String bkHarmStartLocationSubDivision = bkHarmStartLocationType
                .getState();
        if (null != bkHarmStartLocationSubDivision) {
            keBRLocationDetailsType
                    .setSubDivision(bkHarmStartLocationSubDivision);
        }
        log
                .debug("[Method Exit][CBKCustomerTransportBuilder:populateStartLocationSubDivision]");

    }

    /**
     * Function to populate Start LocationCountry.
     *
     * @param keBRLocationDetailsType the ke br location details type
     * @param bkHarmStartLocationType the bk harm start location type
     */
    private void populateStartLocationCountry(
            PIBRLocationDetailsType keBRLocationDetailsType,
            LocationType bkHarmStartLocationType) {

        log
                .debug("[Method Entry][CBKCustomerTransportBuilder:populateStartLocationCountry]");
        if (null != bkHarmStartLocationType.getCountry()) {

            if (null != bkHarmStartLocationType.getCountry().getCode()
                    && !bkHarmStartLocationType.getCountry().getCode().isEmpty()
                    ) {
                PICountryType keCountryType = new PICountryType();
                List<StringAttributeTypeType> bkHarmStartLocationCodeList = bkHarmStartLocationType
                        .getCountry().getCode();
                PICountryCodeType keCountryCodeType = new PICountryCodeType();
                for (StringAttributeTypeType bkHarmStartLocationCode : bkHarmStartLocationCodeList) {
                    if (!CBKFeedUtil.isEmpty(bkHarmStartLocationCode.getType())
                            && !CBKFeedUtil.isEmpty(bkHarmStartLocationCode
                            .getValue())) {
                        keCountryCodeType.setValue(bkHarmStartLocationCode
                                .getValue());
                        if (IBookingFeedConstants.EXPORT_BR_BK_HARM_COUNTRY_CODE_ISO
                                .equals(bkHarmStartLocationCode.getType())) {
                            keCountryCodeType
                                    .setType(PICountryCodeTypeValues.ISO);
                        }
                    }
                }
                keCountryType.setCode(keCountryCodeType);
                if (!CBKFeedUtil.isEmpty(bkHarmStartLocationType.getCountry().getName())) {
                    keCountryType.setName(bkHarmStartLocationType.getCountry()
                            .getName());
                }

                keBRLocationDetailsType.setCountry(keCountryType);
            }

        }

        log
                .debug("[Method Exit][CBKCustomerTransportBuilder:populateStartLocationCountry]");
    }

    /**
     * Function to populate Start Location LocationSystemLiteral
     */
    private void populateLocationLocationSystemLiteral(
            PIBRCarriageType keBRCarriageType, CBookingVO bookingVO) {

        log
                .debug("[Method Entry][CBKCustomerTransportBuilder:populateLocationLocationSystemLiteral]");
        try {
            if (bookingVO.getTransportLocationMap() != null
                    && !bookingVO.getTransportLocationMap().isEmpty()
                    && !CBKFeedUtil.isEmpty(keBRCarriageType.getSequenceNo())) {
                Integer seqNumber = Integer.parseInt(
                        keBRCarriageType.getSequenceNo());
                if (!CBKFeedUtil.isEmpty(bookingVO.getTransportLocationMap()
                        .get(seqNumber))) {
                    CTransportLocationVO cTransportLocationVO = bookingVO
                            .getTransportLocationMap().get(seqNumber);

                    if (!CBKFeedUtil.isEmpty(cTransportLocationVO
                            .getStartLocationLiteral())) {
                        if (null != keBRCarriageType.getLocations()
                                && null != keBRCarriageType.getLocations()
                                .getStartLocation()) {
                            if (keBRCarriageType.getLocations()
                                    .getStartLocation().getCity() != IBookingFeedConstants.CITY_NOT_PROVIDED) {
                                keBRCarriageType
                                        .getLocations()
                                        .getStartLocation()
                                        .setLocationSystemLiteral(
                                                cTransportLocationVO
                                                        .getStartLocationLiteral());
                            }

                        }
                    }
                    if (!CBKFeedUtil.isEmpty(cTransportLocationVO
                            .getEndLocationLiteral())) {
                        if (null != keBRCarriageType.getLocations()
                                && null != keBRCarriageType.getLocations()
                                .getEndLocation()) {
                            if (keBRCarriageType.getLocations()
                                    .getEndLocation().getCity() != IBookingFeedConstants.CITY_NOT_PROVIDED) {
                                keBRCarriageType
                                        .getLocations()
                                        .getEndLocation()
                                        .setLocationSystemLiteral(
                                                cTransportLocationVO
                                                        .getEndLocationLiteral());
                            }
                        }
                    }

                }
            }
        } catch (NumberFormatException ex) {
            log.error("Exception caught inside CBKCustomerTransportBuilder:populateLocationLocationSystemLiteral "
                    + CUtil.getStackTrace(ex));
        }
        log
                .debug("[Method Exit][CBKCustomerTransportBuilder:populateLocationLocationSystemLiteral]");
    }

    /**
     * Function to populate Start LocationDates
     *
     * @param keBRLocationDetailsType
     * @param bkHarmStartLocation
     */
    private void populateStartLocationDates(
            PIBRLocationDetailsType keBRLocationDetailsType,
            LocationDetailsType bkHarmStartLocation) {

        log
                .debug("[Method Entry][CBKCustomerTransportBuilder:populateStartLocationDates]");
        if (null != bkHarmStartLocation.getDate() && bkHarmStartLocation.getDate().size() > 0) {
            for (DateType startDateType : bkHarmStartLocation.getDate()) {
                String startDateFormat = startDateType.getFormat();
                String startDate = startDateType.getType();
                String startDateValue = startDateType.getValue();
                if (null != startDateFormat && null != startDate
                        && null != startDateValue) {
                    PIBRLegDateType keBRLegDateType = new PIBRLegDateType();
                    if (IBookingFeedConstants.EXPORT_BR_LOCATION_DATE_ESTIMATED_DEPARTURE_DATE
                            .equals(startDate)) {
                        keBRLegDateType
                                .setType(PIBRLegDateTypeValues.ESTIMATED_DEPARTURE_DATE);
                    }
                    keBRLegDateType.setValue(startDateValue);
                    if (IBookingFeedConstants.EXPORT_BR_DATE_FORMAT_CCYYMMDDHHMM
                            .equals(startDateFormat)) {
                        keBRLegDateType
                                .setFormat(PIDateFormatValues.CCYYMMDDHHMM);
                    } else if (IBookingFeedConstants.EXPORT_BR_DATE_FORMAT_CCYYMMDD
                            .equals(startDateFormat)) {
                        keBRLegDateType.setFormat(PIDateFormatValues.CCYYMMDD);
                    }

                    keBRLocationDetailsType.setDates(keBRLegDateType);
                }
            }
        }
        log
                .debug("[Method Exit][CBKCustomerTransportBuilder:populateStartLocationDates]");
    }

    /**
     * Function to populate EndLocation
     *
     * @param keBRLegLocationsType
     * @param bkHarmEndLocation
     */

    private void populateEndLocation(PIBRLegLocationsType keBRLegLocationsType,
                                     LocationDetailsType bkHarmEndLocation) {

        log.debug("[Method Entry][CBKCustomerTransportBuilder:populateEndLocation]");
        LocationType bkHarmEndLocationType = bkHarmEndLocation.getLocation();
        if (null != bkHarmEndLocationType) {
            PIBRLocationDetailsType keBRLocationDetailsType = new PIBRLocationDetailsType();
            populateEndLocationLocationIdentifier(keBRLocationDetailsType,
                    bkHarmEndLocationType);
            populateEndLocationCity(keBRLocationDetailsType,
                    bkHarmEndLocationType);
            populateEndLocationSubDivision(keBRLocationDetailsType,
                    bkHarmEndLocationType);
            populateEndLocationCountry(keBRLocationDetailsType,
                    bkHarmEndLocationType);
            keBRLegLocationsType.setEndLocation(keBRLocationDetailsType);
        }

        log.debug("[Method Exit][CBKCustomerTransportBuilder:populateEndLocation]");

    }

    /**
     * Function to populate End Location LocationIdentifier
     *
     * @param keBRLocationDetailsType
     * @param bkHarmEndLocationType
     */
    private void populateEndLocationLocationIdentifier(
            PIBRLocationDetailsType keBRLocationDetailsType,
            LocationType bkHarmEndLocationType) {

        log
                .debug("[Method Entry][CBKCustomerTransportBuilder:populateEndLocationLocationIdentifier]");
        List<StringAttributeTypeType> bkHarmEndLocationIdentifierList = bkHarmEndLocationType
                .getLocationIdentifier();
        if (null != bkHarmEndLocationIdentifierList
                && bkHarmEndLocationIdentifierList.size() > 0) {
            PILocationIdentifierType keLocationIdentifierType = new PILocationIdentifierType();
            for (StringAttributeTypeType bkHarmEndLocationIdentifier : bkHarmEndLocationIdentifierList) {
                String endType = bkHarmEndLocationIdentifier.getType();
                String endValue = bkHarmEndLocationIdentifier.getValue();
                if (null != endType && null != endValue) {
                    keLocationIdentifierType.setValue(endValue);
                    if (IBookingFeedConstants.EXPORT_BR_BK_HARM_LOCATION_IDENTIFIER_CODE
                            .equals(endType)) {
                        keLocationIdentifierType
                                .setType(PILocationIdentifierTypeValues.UNLOC);
                    }
                }
            }
            keBRLocationDetailsType
                    .setLocationIdentifier(keLocationIdentifierType);
        }
        log
                .debug("[Method Exit][CBKCustomerTransportBuilder:populateEndLocationLocationIdentifier]");

    }

    /**
     * Function to populate End Location City
     *
     * @param keBRLocationDetailsType
     * @param bkHarmEndLocationType
     */

    private void populateEndLocationCity(
            PIBRLocationDetailsType keBRLocationDetailsType,
            LocationType bkHarmEndLocationType) {

        log
                .debug("[Method Entry][CBKCustomerTransportBuilder:populateEndLocationCity]");
        String bkHarmEndLocationCity = bkHarmEndLocationType.getCity();
        if (null != bkHarmEndLocationCity) {
            keBRLocationDetailsType.setCity(bkHarmEndLocationCity);
        }
        log
                .debug("[Method Exit][CBKCustomerTransportBuilder:populateEndLocationCity]");
    }

    /**
     * Function to populate End Location SubDivision
     *
     * @param keBRLocationDetailsType
     * @param bkHarmEndLocationType
     */
    private void populateEndLocationSubDivision(
            PIBRLocationDetailsType keBRLocationDetailsType,
            LocationType bkHarmEndLocationType) {

        log
                .debug("[Method Entry][CBKCustomerTransportBuilder:populateEndLocationSubDivision]");
        String bkHarmEndLocationSubDivision = bkHarmEndLocationType.getState();
        if (null != bkHarmEndLocationSubDivision) {
            keBRLocationDetailsType
                    .setSubDivision(bkHarmEndLocationSubDivision);
        }
        log
                .debug("[Method Exit][CBKCustomerTransportBuilder:populateEndLocationSubDivision]");
    }

    /**
     * Function to populate End Location Country
     *
     * @param keBRLocationDetailsType
     * @param bkHarmEndLocationType
     */

    private void populateEndLocationCountry(
            PIBRLocationDetailsType keBRLocationDetailsType,
            LocationType bkHarmEndLocationType) {

        log
                .debug("[Method Entry][CBKCustomerTransportBuilder:populateEndLocationCountry]");

        CountryType bkHarmEndLocationCountryType = bkHarmEndLocationType
                .getCountry();
        if (null != bkHarmEndLocationCountryType) {
            PICountryType keCountryType = new PICountryType();
            if (null != bkHarmEndLocationCountryType.getCode()
                    && bkHarmEndLocationCountryType.getCode().size() > 0
                    ) {
                PICountryCodeType keCountryCodeType = new PICountryCodeType();
                for (StringAttributeTypeType bkHarmEndLocationCode : bkHarmEndLocationCountryType.getCode()) {
                    String type = bkHarmEndLocationCode.getType();
                    String value = bkHarmEndLocationCode.getValue();
                    if (null != type && null != value) {
                        keCountryCodeType.setValue(value);
                        if (IBookingFeedConstants.EXPORT_BR_BK_HARM_COUNTRY_CODE_ISO
                                .equals(type)) {
                            keCountryCodeType
                                    .setType(PICountryCodeTypeValues.ISO);
                        }
                    }
                }
                keCountryType.setCode(keCountryCodeType);
                if (!CBKFeedUtil.isEmpty(bkHarmEndLocationCountryType.getName())) {
                    keCountryType.setName(bkHarmEndLocationCountryType.getName());
                }

            }
            keBRLocationDetailsType.setCountry(keCountryType);

        }
        log
                .debug("[Method Exit][CBKCustomerTransportBuilder:populateEndLocationCountry]");

    }

    /**
     * Function to populate End Location Dates
     *
     * @param keBRLegLocationsType
     * @param bkHarmEndLocation
     */
    private void populateEndLocationDates(
            PIBRLegLocationsType keBRLegLocationsType,
            LocationDetailsType bkHarmEndLocation) {

        log
                .debug("[Method Entry][CBKCustomerTransportBuilder:populateEndLocationDates]");
        if (null != bkHarmEndLocation.getDate() && bkHarmEndLocation.getDate().size() > 0) {
            for (DateType endDateType : bkHarmEndLocation.getDate()) {
                if (null != endDateType.getFormat()
                        && null != endDateType.getType()
                        && null != endDateType.getValue()) {
                    PIBRLegDateType keBRLegDateType = new PIBRLegDateType();
                    if (IBookingFeedConstants.EXPORT_BR_LOCATION_DATE_ESTIMATED_ARRIVAL_DATE
                            .equals(endDateType.getType())) {
                        keBRLegDateType
                                .setType(PIBRLegDateTypeValues.ESTIMATED_ARRIVAL_DATE);
                    } else { //other types need not be mapped in kewill payload
                        continue;
                    }
                    if (IBookingFeedConstants.EXPORT_BR_DATE_FORMAT_CCYYMMDDHHMM
                            .equals(endDateType.getFormat())) {
                        keBRLegDateType
                                .setFormat(PIDateFormatValues.CCYYMMDDHHMM);
                    } else if (IBookingFeedConstants.EXPORT_BR_DATE_FORMAT_CCYYMMDD
                            .equals(endDateType.getFormat())) {
                        keBRLegDateType.setFormat(PIDateFormatValues.CCYYMMDD);
                    } else { //other types need not be mapped in kewill payload
                        continue;
                    }

                    keBRLegDateType.setValue(endDateType.getValue());
                    keBRLegLocationsType.getEndLocation().setDates(
                            keBRLegDateType);
                }
            }
        }
        log
                .debug("[Method Exit][CBKCustomerTransportBuilder:populateEndLocationDates]");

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
