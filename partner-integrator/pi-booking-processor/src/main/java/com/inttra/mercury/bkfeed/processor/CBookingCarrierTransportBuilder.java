package com.inttra.mercury.bkfeed.processor;


import com.inttra.mercury.bkfeed.util.CBKFeedUtil;
import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.bkfeed.vo.CTransportLocationVO;
import com.inttra.mercury.common.schema.bkws.core.v1.CarriageType;
import com.inttra.mercury.common.schema.bkws.core.v1.CountryType;
import com.inttra.mercury.common.schema.bkws.core.v1.DateType;
import com.inttra.mercury.common.schema.bkws.core.v1.LocationDetailsType;
import com.inttra.mercury.common.schema.bkws.core.v1.LocationType;
import com.inttra.mercury.common.schema.bkws.core.v1.TransportType;
import com.inttra.mercury.common.schema.bkws.core.v1.VesselType;
import com.inttra.mercury.common.schema.bkws.validate.v1.DetailsType;
import com.inttra.mercury.common.schema.shared.v3.StringAttributeTypeType;
import com.inttra.mercury.common.schema.visibility.core.v1.TransportMeansTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.TransportModeTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.TransportStageTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCCarriageType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCLegDateType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCLegDateTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCLegLocationsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCLocationDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCTransportType;
import com.inttra.mercury.common.schema.visibility.export.v1.PICountryCodeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PICountryCodeTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PICountryType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIDateFormatValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PILocationIdentifierType;
import com.inttra.mercury.common.schema.visibility.export.v1.PILocationIdentifierTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.TransLocVesselType;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;

/**
 * This processor class is responsible for
 * populating the ExportBCKewill object (Transport details) with
 * values from harmonization payload and missing
 * details fetched from database
 *
 * @author sni002
 * @version last updated : Jul 26, 2013
 * @since Jul 7,2013
 */
@Slf4j
public class CBookingCarrierTransportBuilder {
    final String DELIMITER = " ";
    final int MAX_LENGTH = 1024;

    /**
     * Function to populate Transport
     *
     * @param piBCDetailsType
     * @param bkHarmDetailsType
     * @param bookingVO
     */

    public static void populateTransport(PIBCDetailsType piBCDetailsType,
                                         DetailsType bkHarmDetailsType, CBookingVO bookingVO) {

        log
                .debug("[Method Entry][CBookingCarrierTransportBuilder:populateTransport]");
        if (null != bkHarmDetailsType.getTransport()) {
            TransportType bkHarmTransportType = bkHarmDetailsType.getTransport();
            if (null != bkHarmDetailsType.getTransport().getCarriage() && !bkHarmDetailsType.getTransport().getCarriage().isEmpty()) {
                PIBCTransportType piBCTransportType = new PIBCTransportType();
                populateLeg(piBCTransportType, bkHarmTransportType, bookingVO);
                piBCDetailsType.setTransport(piBCTransportType);
            }

        }
        log
                .debug("[Method Exit][CBookingCarrierTransportBuilder:populateTransport]");

    }

    /**
     * Function to populate Leg
     *
     * @param piBCTransportType
     * @param bkHarmTransportType
     */
    private static void populateLeg(PIBCTransportType piBCTransportType,
                                    TransportType bkHarmTransportType, CBookingVO bookingVO) {

        log.debug("[Method Entry][CBookingCarrierTransportBuilder:populateLeg]");

        if (null != bkHarmTransportType.getCarriage()
                && !bkHarmTransportType.getCarriage().isEmpty()) {
            List<CarriageType> bkHarmCarriageTypeList = bkHarmTransportType
                    .getCarriage();

            for (CarriageType bkHarmCarriageType : bkHarmCarriageTypeList) {
                if (!CBKFeedUtil.isEmpty(bkHarmCarriageType.getTransportStage())) {

                    if (!CBKFeedUtil.isEmpty(bkHarmCarriageType.getSequenceNo())) {
                        PIBCCarriageType piBCCarriageType = new PIBCCarriageType();
                        piBCCarriageType.setSequenceNo(bkHarmCarriageType
                                .getSequenceNo());
                        populateTransportStage(piBCCarriageType, bkHarmCarriageType);
                        if (null != piBCCarriageType.getTransportStage()) {
                            populateCarrierSCAC(piBCCarriageType, bkHarmCarriageType);
                            populateMode(piBCCarriageType, bkHarmCarriageType);
                            populateMeans(piBCCarriageType, bkHarmCarriageType);
                            populateVessel(piBCCarriageType, bkHarmCarriageType);
                            populateConveyanceNumber(piBCCarriageType, bkHarmCarriageType);
                            populateTransportLocations(piBCCarriageType,
                                    bkHarmCarriageType, bookingVO);
                            piBCTransportType.getLeg().add(piBCCarriageType);
                        }

                    }
                }

            }
        }
        log.debug("[Method Exit][CBookingCarrierTransportBuilder:populateLeg]");
    }

    /**
     * Function to populate TransportStage
     *
     * @param piBCCarriageType
     * @param bkHarmCarriageType
     */
    private static void populateTransportStage(PIBCCarriageType piBCCarriageType,
                                               CarriageType bkHarmCarriageType) {
        log
                .debug("[Method Entry][CBookingCarrierTransportBuilder:populateTransportStage]");

        if (!CBKFeedUtil.isEmpty(bkHarmCarriageType.getTransportStage())) {
            if (IBookingFeedConstants.EXPORT_BC_BK_HARM_TRANSPORT_MAIN_CARRIAGE
                    .equals(bkHarmCarriageType.getTransportStage())) {
                piBCCarriageType
                        .setTransportStage(TransportStageTypeValues.MAIN_CARRIAGE);
            } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_TRANSPORT_PRE_CARRIAGE
                    .equals(bkHarmCarriageType.getTransportStage())) {
                piBCCarriageType
                        .setTransportStage(TransportStageTypeValues.PRE_CARRIAGE);
            } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_TRANSPORT_ON_CARRIAGE
                    .equals(bkHarmCarriageType.getTransportStage())) {
                piBCCarriageType
                        .setTransportStage(TransportStageTypeValues.ON_CARRIAGE);
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierTransportBuilder:populateTransportStage]");
    }

    /**
     * Function to populate CarrierSCAC
     *
     * @param piBCCarriageType
     * @param bkHarmCarriageType
     */

    private static void populateCarrierSCAC(PIBCCarriageType piBCCarriageType,
                                            CarriageType bkHarmCarriageType) {

        log
                .debug("[Method Entry][CBookingCarrierTransportBuilder:populateCarrierSCAC]");

        if (!CBKFeedUtil.isEmpty(bkHarmCarriageType.getCarrierSCAC())) {
            piBCCarriageType
                    .setCarrierSCAC(bkHarmCarriageType.getCarrierSCAC());
        }
        log
                .debug("[Method Exit][CBookingCarrierTransportBuilder:populateCarrierSCAC]");
    }

    /**
     * Function to populate Mode
     *
     * @param piBCCarriageType
     * @param bkHarmCarriageType
     */
    private static void populateMode(PIBCCarriageType piBCCarriageType,
                                     CarriageType bkHarmCarriageType) {

        log.debug("[Method Entry][CBookingCarrierTransportBuilder:populateMode]");

        if (null != bkHarmCarriageType.getMode()) {
            if (null != bkHarmCarriageType.getMode().getCode()) {
                if (IBookingFeedConstants.EXPORT_BC_BK_HARM_TRANSPORT_MODE_MARITIME_TRANSPORT
                        .equals(bkHarmCarriageType.getMode().getCode())) {
                    piBCCarriageType
                            .setMode(TransportModeTypeValues.MARITIME_TRANSPORT);
                } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_TRANSPORT_MODE_INLANDWATER_TRANSPORT
                        .equals(bkHarmCarriageType.getMode().getCode())) {
                    piBCCarriageType
                            .setMode(TransportModeTypeValues.INLAND_WATER_TRANSPORT);
                } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_TRANSPORT_MODE_RAIL_ROAD_TRANSPORT
                        .equals(bkHarmCarriageType.getMode().getCode())) {
                    piBCCarriageType
                            .setMode(TransportModeTypeValues.RAIL_ROAD_TRANSPORT);
                } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_TRANSPORT_MODE_RAIL_TRANSPORT
                        .equals(bkHarmCarriageType.getMode().getCode())) {
                    piBCCarriageType
                            .setMode(TransportModeTypeValues.RAIL_TRANSPORT);
                } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_TRANSPORT_MODE_RAIL_WATER_TRANSPORT
                        .equals(bkHarmCarriageType.getMode().getCode())) {
                    piBCCarriageType
                            .setMode(TransportModeTypeValues.RAIL_WATER_TRANSPORT);
                } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_TRANSPORT_MODE_ROAD_TRANSPORT
                        .equals(bkHarmCarriageType.getMode().getCode())) {
                    piBCCarriageType
                            .setMode(TransportModeTypeValues.ROAD_TRANSPORT);
                } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_TRANSPORT_MODE_ROAD_WATER_TRANSPORT
                        .equals(bkHarmCarriageType.getMode().getCode())) {
                    piBCCarriageType
                            .setMode(TransportModeTypeValues.ROAD_WATER_TRANSPORT);
                }
            }
        }
        log.debug("[Method Exit][CBookingCarrierTransportBuilder:populateMode]");
    }

    /**
     * Function to populate Means
     *
     * @param piBCCarriageType
     * @param bkHarmCarriageType
     */
    private static void populateMeans(PIBCCarriageType piBCCarriageType,
                                      CarriageType bkHarmCarriageType) {

        log.debug("[Method Entry][CBookingCarrierTransportBuilder:populateMeans]");

        if (null != bkHarmCarriageType.getMeans()) {
            if (null != bkHarmCarriageType.getMeans().getCode()) {
                if (IBookingFeedConstants.EXPORT_BC_BK_HARM_TRANSPORT_MEAN_BARGE
                        .equals(bkHarmCarriageType.getMeans().getCode())) {
                    piBCCarriageType.setMeans(TransportMeansTypeValues.BARGE);
                } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_TRANSPORT_MEAN_CONTAINER_SHIP
                        .equals(bkHarmCarriageType.getMeans().getCode())) {
                    piBCCarriageType
                            .setMeans(TransportMeansTypeValues.CONTAINER_SHIP);
                } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_TRANSPORT_MEAN_OCEAN_VESSEL
                        .equals(bkHarmCarriageType.getMeans().getCode())) {
                    piBCCarriageType
                            .setMeans(TransportMeansTypeValues.OCEAN_VESSEL);
                } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_TRANSPORT_MEAN_SHIP
                        .equals(bkHarmCarriageType.getMeans().getCode())) {
                    piBCCarriageType.setMeans(TransportMeansTypeValues.SHIP);
                } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_TRANSPORT_MEAN_RAIL
                        .equals(bkHarmCarriageType.getMeans().getCode())) {
                    piBCCarriageType.setMeans(TransportMeansTypeValues.RAIL);
                } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_TRANSPORT_MEAN_ROAD
                        .equals(bkHarmCarriageType.getMeans().getCode())) {
                    piBCCarriageType.setMeans(TransportMeansTypeValues.ROAD);
                } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_TRANSPORT_MEAN_FEEDER_VESSEL
                        .equals(bkHarmCarriageType.getMeans().getCode())) {
                    piBCCarriageType.setMeans(TransportMeansTypeValues.FEEDER_VESSEL);
                } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_TRANSPORT_MEAN_RAIL_OR_ROAD
                        .equals(bkHarmCarriageType.getMeans().getCode())) {
                    piBCCarriageType.setMeans(TransportMeansTypeValues.RAIL_OR_ROAD);
                } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_TRANSPORT_MEAN_BULK_CARRIER
                        .equals(bkHarmCarriageType.getMeans().getCode())) {
                    piBCCarriageType.setMeans(TransportMeansTypeValues.BULK_CARRIER);
                }

            }

        }
        log.debug("[Method Exit][CBookingCarrierTransportBuilder:populateMeans]");
    }

    /**
     * Function to populate Vessel
     *
     * @param piBCCarriageType
     * @param bkHarmCarriageType
     */
    private static void populateVessel(PIBCCarriageType piBCCarriageType,
                                       CarriageType bkHarmCarriageType) {

        log.debug("[Method Entry][CBookingCarrierTransportBuilder:populateVessel]");

        if (null != bkHarmCarriageType.getVessel()) {
            if (!CBKFeedUtil.isEmpty(bkHarmCarriageType.getVessel().getVesselName())) {
                TransLocVesselType transLocVesselType = new TransLocVesselType();
                VesselType bkHarmVesselType = bkHarmCarriageType.getVessel();

                populateVesselName(transLocVesselType, bkHarmVesselType);
                populateLloydsCode(transLocVesselType, bkHarmVesselType);
                populateVesselFlagCountryCode(transLocVesselType, bkHarmVesselType);
                piBCCarriageType.setVessel(transLocVesselType);
            }
        }
        log.debug("[Method Exit][CBookingCarrierTransportBuilder:populateVessel]");
    }

    /**
     * Function to populate Vessel Name
     *
     * @param transLocVesselType
     * @param bkHarmVesselType
     */
    private static void populateVesselName(TransLocVesselType transLocVesselType,
                                           VesselType bkHarmVesselType) {

        log
                .debug("[Method Entry][CBookingCarrierTransportBuilder:populateVesselName]");
        if (!CBKFeedUtil.isEmpty(bkHarmVesselType.getVesselName())) {
            transLocVesselType.setVesselName(bkHarmVesselType.getVesselName());
        }
        log
                .debug("[Method Exit][CBookingCarrierTransportBuilder:populateVesselName]");
    }

    /**
     * Function to populate LloydsCode
     *
     * @param transLocVesselType
     * @param bkHarmVesselType
     */
    private static void populateLloydsCode(TransLocVesselType transLocVesselType,
                                           VesselType bkHarmVesselType) {

        log
                .debug("[Method Entry][CBookingCarrierTransportBuilder:populateLloydsCode]");
        if (!CBKFeedUtil.isEmpty(bkHarmVesselType.getLloydsCode())) {
            transLocVesselType.setLloydsCode(bkHarmVesselType.getLloydsCode());
        }
        log
                .debug("[Method Exit][CBookingCarrierTransportBuilder:populateLloydsCode]");

    }

    /**
     * Function to populate VesselflagCountryCode
     *
     * @param transLocVesselType
     * @param bkHarmVesselType
     */
    private static void populateVesselFlagCountryCode(
            TransLocVesselType transLocVesselType, VesselType bkHarmVesselType) {

        log
                .debug("[Method Entry][CBookingCarrierTransportBuilder:populateVesselFlagCountryCode]");

        if (null != bkHarmVesselType.getCountry()) {
            PICountryCodeType piCountryCodeType = new PICountryCodeType();
            if (null != bkHarmVesselType.getCountry().getCode()
                    && !bkHarmVesselType.getCountry().getCode().isEmpty()
                    && null != bkHarmVesselType.getCountry()) {
                List<StringAttributeTypeType> bkHarmVesselCountryCodeList = bkHarmVesselType
                        .getCountry().getCode();
                for (StringAttributeTypeType bkHarmVesselCountryCode : bkHarmVesselCountryCodeList) {

                    if (!CBKFeedUtil.isEmpty(bkHarmVesselCountryCode.getType())
                            && !CBKFeedUtil.isEmpty(bkHarmVesselCountryCode
                            .getValue())) {
                        piCountryCodeType.setValue(bkHarmVesselCountryCode
                                .getValue());
                        if (IBookingFeedConstants.EXPORT_BC_BK_HARM_LOCATION_COUNTRY_CODE
                                .equals(bkHarmVesselCountryCode.getType())) {
                            piCountryCodeType
                                    .setType(PICountryCodeTypeValues.ISO);
                        }

                    }
                }
                transLocVesselType.setVesselFlagCountryCode(piCountryCodeType);
            }

        }
        log
                .debug("[Method Exit][CBookingCarrierTransportBuilder:populateVesselFlagCountryCode]");
    }

    /**
     * Function to populate Conveyance Number
     */
    private static void populateConveyanceNumber(PIBCCarriageType piBCCarriageType,
                                                 CarriageType bkHarmCarriageType) {

        log
                .debug("[Method Entry][CBookingCarrierTransportBuilder:populateConveyanceNumber]");

        if (!CBKFeedUtil.isEmpty(bkHarmCarriageType.getConveyanceNumber())) {
            piBCCarriageType.setConveyanceNumber(bkHarmCarriageType
                    .getConveyanceNumber());
        }
        log
                .debug("[Method Exit][CBookingCarrierTransportBuilder:populateConveyanceNumber]");
    }

    /**
     * Function to populate Locations in Transport
     */

    private static void populateTransportLocations(PIBCCarriageType piBCCarriageType,
                                                   CarriageType bkHarmCarriageType, CBookingVO bookingVO) {
        log
                .debug("[Method Entry][CBookingCarrierTransportBuilder:populateTransportLocations]");

        if (null != bkHarmCarriageType.getLocations()) {
            PIBCLegLocationsType piBCLegLocationsType = new PIBCLegLocationsType();

            if (null != bkHarmCarriageType
                    .getLocations().getStartLocation()) {
                LocationDetailsType bkHarmStartLocation = bkHarmCarriageType
                        .getLocations().getStartLocation();
                populateStartLocation(piBCLegLocationsType,
                        bkHarmStartLocation, bookingVO);

            }

            if (null != bkHarmCarriageType
                    .getLocations().getEndLocation()) {
                LocationDetailsType bkHarmEndLocation = bkHarmCarriageType
                        .getLocations().getEndLocation();
                populateEndLocation(piBCLegLocationsType, bkHarmEndLocation);
                populateEndLocationDates(piBCLegLocationsType,
                        bkHarmEndLocation);
            }
            if (null == piBCLegLocationsType.getStartLocation() && null != piBCLegLocationsType.getEndLocation()) {
                PIBCLocationDetailsType piBCLocationDetailsType = new PIBCLocationDetailsType();
                piBCLocationDetailsType.setCity(IBookingFeedConstants.CITY_NOT_PROVIDED);
                piBCLegLocationsType.setStartLocation(piBCLocationDetailsType);
            }
            if (null != piBCLegLocationsType.getStartLocation() && null == piBCLegLocationsType.getEndLocation()) {
                PIBCLocationDetailsType piBCLocationDetailsType = new PIBCLocationDetailsType();
                piBCLocationDetailsType.setCity(IBookingFeedConstants.CITY_NOT_PROVIDED);
                piBCLegLocationsType.setEndLocation(piBCLocationDetailsType);
            }
            piBCCarriageType.setLocations(piBCLegLocationsType);
            populateLocationLocationSystemLiteral(piBCCarriageType,
                    bookingVO);
        }
        log
                .debug("[Method Exit][CBookingCarrierTransportBuilder:populateTransportLocations]");
    }

    /**
     * Function to populate StartLocation
     *
     * @param piBCLegLocationsType
     * @param bkHarmStartLocation
     */
    private static void populateStartLocation(
            PIBCLegLocationsType piBCLegLocationsType,
            LocationDetailsType bkHarmStartLocation, CBookingVO bookingVO) {

        log
                .debug("[Method Entry][CBookingCarrierTransportBuilder:populateStartLocation]");

        if (null != bkHarmStartLocation.getLocation()) {
            LocationType bkHarmStartLocationType = bkHarmStartLocation
                    .getLocation();
            PIBCLocationDetailsType piBCLocationDetailsType = null;
            PILocationIdentifierType piLocationIdentifierType = getStartLocationLocationIdentifier(bkHarmStartLocationType);
            if (null != piLocationIdentifierType) {
                piBCLocationDetailsType = getObject(PIBCLocationDetailsType.class, piBCLocationDetailsType);
                piBCLocationDetailsType.setLocationIdentifier(piLocationIdentifierType);
            }
            String startLocationCity = getStartLocationCity(bkHarmStartLocationType);
            if (null != startLocationCity) {
                piBCLocationDetailsType = getObject(PIBCLocationDetailsType.class, piBCLocationDetailsType);
                piBCLocationDetailsType.setCity(startLocationCity);
            }
            String startLocationSubDivision = getStartLocationSubDivision(bkHarmStartLocationType);
            if (null != startLocationSubDivision) {
                piBCLocationDetailsType = getObject(PIBCLocationDetailsType.class, piBCLocationDetailsType);
                piBCLocationDetailsType.setSubDivision(startLocationSubDivision);
            }

            PICountryType piCountryType = getStartLocationCountry(bkHarmStartLocationType);
            if (null != piCountryType) {
                piBCLocationDetailsType = getObject(PIBCLocationDetailsType.class, piBCLocationDetailsType);
                piBCLocationDetailsType.setCountry(piCountryType);
            }
            List<PIBCLegDateType> piBCLegDateType = getStartLocationDates(bkHarmStartLocation);
            if (null != piBCLegDateType && !piBCLegDateType.isEmpty()) {
                piBCLocationDetailsType = getObject(PIBCLocationDetailsType.class, piBCLocationDetailsType);
                piBCLocationDetailsType.getDates().addAll(piBCLegDateType);
            }
            if (null != piBCLocationDetailsType) {
                piBCLegLocationsType.setStartLocation(piBCLocationDetailsType);
            }

        }

        log
                .debug("[Method Exit][CBookingCarrierTransportBuilder:populateStartLocation]");
    }

    /**
     * Function to get Start LocationIdentifier
     *
     * @param bkHarmStartLocationType
     * @return
     */
    private static PILocationIdentifierType getStartLocationLocationIdentifier(LocationType bkHarmStartLocationType) {
        log
                .debug("[Method Entry][CBookingCarrierTransportBuilder:populateStartLocationLocationIdentifier]");
        PILocationIdentifierType piLocationIdentifierType = null;
        if (null != bkHarmStartLocationType.getLocationIdentifier()
                && !bkHarmStartLocationType.getLocationIdentifier().isEmpty()) {
            List<StringAttributeTypeType> bkHarmStartLocationIdentifierList = bkHarmStartLocationType
                    .getLocationIdentifier();
            piLocationIdentifierType = new PILocationIdentifierType();
            for (StringAttributeTypeType bkHarmStartLocationIdentifier : bkHarmStartLocationIdentifierList) {
                if (!CBKFeedUtil.isEmpty(bkHarmStartLocationIdentifier
                        .getType())
                        && !CBKFeedUtil.isEmpty(bkHarmStartLocationIdentifier
                        .getValue())) {
                    if (IBookingFeedConstants.EXPORT_BC_BK_HARM_UNLOC
                            .equals(bkHarmStartLocationIdentifier.getType())) {
                        piLocationIdentifierType
                                .setType(PILocationIdentifierTypeValues.UNLOC);
                    }
                    if (null != piLocationIdentifierType.getType()) {
                        piLocationIdentifierType
                                .setValue(bkHarmStartLocationIdentifier.getValue());
                    }
                }
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierTransportBuilder:getStartLocationLocationIdentifier]");
        return piLocationIdentifierType;

    }

    /**
     * Function to get Start LocationCity
     *
     * @param bkHarmStartLocationType
     */
    private static String getStartLocationCity(LocationType bkHarmStartLocationType) {

        log
                .debug("[Method Entry][CBookingCarrierTransportBuilder:getStartLocationCity]");
        String startLocationCity = null;
        if (!CBKFeedUtil.isEmpty(bkHarmStartLocationType.getCity())) {
            startLocationCity = bkHarmStartLocationType.getCity();
        }
        log
                .debug("[Method Exit][CBookingCarrierTransportBuilder:getStartLocationCity]");
        return startLocationCity;
    }

    /**
     * Function to get Start LocationSubDivision
     *
     * @param bkHarmStartLocationType
     * @return
     */
    private static String getStartLocationSubDivision(
            LocationType bkHarmStartLocationType) {

        log
                .debug("[Method Entry][CBookingCarrierTransportBuilder:getStartLocationSubDivision]");
        String startLocationSubDivision = null;
        if (!CBKFeedUtil.isEmpty(bkHarmStartLocationType.getState())) {
            startLocationSubDivision = bkHarmStartLocationType
                    .getState();
        }
        log
                .debug("[Method Exit][CBookingCarrierTransportBuilder:getStartLocationSubDivision]");
        return startLocationSubDivision;

    }

    /**
     * Function to populate Start LocationCountry
     */
    private static PICountryType getStartLocationCountry(LocationType bkHarmStartLocationType) {

        log
                .debug("[Method Entry][CBookingCarrierTransportBuilder:populateStartLocationCountry]");
        PICountryType piCountryType = null;
        if (null != bkHarmStartLocationType.getCountry()) {

            if (null != bkHarmStartLocationType.getCountry().getCode()
                    && !bkHarmStartLocationType.getCountry().getCode().isEmpty()) {
                piCountryType = new PICountryType();
                List<StringAttributeTypeType> bkHarmStartLocationCodeList = bkHarmStartLocationType
                        .getCountry().getCode();
                PICountryCodeType piCountryCodeType = new PICountryCodeType();
                for (StringAttributeTypeType bkHarmStartLocationCode : bkHarmStartLocationCodeList) {
                    if (!CBKFeedUtil.isEmpty(bkHarmStartLocationCode.getType())
                            && !CBKFeedUtil.isEmpty(bkHarmStartLocationCode
                            .getValue())) {
                        if (IBookingFeedConstants.EXPORT_BC_BK_HARM_LOCATION_COUNTRY_CODE
                                .equals(bkHarmStartLocationCode.getType())) {
                            piCountryCodeType
                                    .setType(PICountryCodeTypeValues.ISO);
                        }
                        if (null != piCountryCodeType.getType()) {
                            piCountryCodeType.setValue(bkHarmStartLocationCode
                                    .getValue());
                            piCountryType.setCode(piCountryCodeType);
                            if (!CBKFeedUtil.isEmpty(bkHarmStartLocationType.getCountry().getName())) {
                                piCountryType.setName(bkHarmStartLocationType.getCountry()
                                        .getName());
                            }

                        }
                    }
                }
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierTransportBuilder:getStartLocationCountry]");
        return piCountryType;
    }

    /**
     * Function to get Start LocationDates
     *
     * @param bkHarmStartLocation
     * @return
     */
    private static List<PIBCLegDateType> getStartLocationDates(LocationDetailsType bkHarmStartLocation) {

        log
                .debug("[Method Entry][CBookingCarrierTransportBuilder:getStartLocationDates]");
        List<PIBCLegDateType> piBCLegDateTypelist = new ArrayList<PIBCLegDateType>();
        PIBCLegDateType piBCLegDateType = null;
        if (null != bkHarmStartLocation.getDate()
                && !bkHarmStartLocation.getDate().isEmpty()) {
            List<DateType> startDateTypeList = bkHarmStartLocation.getDate();
            for (DateType startDateType : startDateTypeList) {

                if (!CBKFeedUtil.isEmpty(startDateType.getFormat())
                        && !CBKFeedUtil.isEmpty(startDateType.getType())
                        && !CBKFeedUtil.isEmpty(startDateType.getValue())) {
                    piBCLegDateType = new PIBCLegDateType();
                    if (IBookingFeedConstants.EXPORT_BC_BK_HARM_ESTIMATED_DEPARTURE_DATE
                            .equals(startDateType.getType())) {
                        piBCLegDateType
                                .setType(PIBCLegDateTypeValues.ESTIMATED_DEPARTURE_DATE);
                    }
                    if (IBookingFeedConstants.EXPORT_BC_BK_HARM_CLOSING_DATE
                            .equals(startDateType.getType())) {
                        piBCLegDateType
                                .setType(PIBCLegDateTypeValues.CLOSING_DATE);
                    }
                    if (IBookingFeedConstants.EXPORT_BC_BK_HARM_ESTIMATED_ARRIVAL_DATE
                            .equals(startDateType.getType())) {
                        piBCLegDateType
                                .setType(PIBCLegDateTypeValues.ESTIMATED_ARRIVAL_DATE);
                    }
                    if (null != piBCLegDateType.getType()) {
                        if (IBookingFeedConstants.EXPORT_BC_BK_HARM_DATE_FORMAT_CCYYMMDDHHMM
                                .equals(startDateType.getFormat())) {
                            piBCLegDateType
                                    .setFormat(PIDateFormatValues.CCYYMMDDHHMM);
                        } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_DATE_FORMAT_CCYYMMDD
                                .equals(startDateType.getFormat())) {
                            piBCLegDateType.setFormat(PIDateFormatValues.CCYYMMDD);
                        }
                        if (null != piBCLegDateType.getFormat()) {
                            piBCLegDateType.setValue(startDateType.getValue());
                            piBCLegDateTypelist.add(piBCLegDateType);
                        }
                    }
                }
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierTransportBuilder:getStartLocationDates]");
        return piBCLegDateTypelist;
    }

    /**
     * Function to populate EndLocation
     *
     * @param piBCLegLocationsType
     * @param bkHarmEndLocation
     */

    private static void populateEndLocation(PIBCLegLocationsType piBCLegLocationsType,
                                            LocationDetailsType bkHarmEndLocation) {

        log
                .debug("[Method Entry][CBookingCarrierTransportBuilder:populateEndLocation]");

        if (null != bkHarmEndLocation.getLocation()) {
            LocationType bkHarmEndLocationType = bkHarmEndLocation
                    .getLocation();
            PIBCLocationDetailsType piBCLocationDetailsType = null;
            PILocationIdentifierType piLocationIdentifierType = getEndLocationLocationIdentifier(bkHarmEndLocationType);
            if (null != piLocationIdentifierType) {
                piBCLocationDetailsType = getObject(PIBCLocationDetailsType.class, piBCLocationDetailsType);
                piBCLocationDetailsType.setLocationIdentifier(piLocationIdentifierType);
            }
            String endLocationCity = getEndLocationCity(bkHarmEndLocationType);
            if (null != endLocationCity) {
                piBCLocationDetailsType = getObject(PIBCLocationDetailsType.class, piBCLocationDetailsType);
                piBCLocationDetailsType.setCity(endLocationCity);
            }
            String endLocationSubDivision = getEndLocationSubDivision(bkHarmEndLocationType);
            if (null != endLocationSubDivision) {
                piBCLocationDetailsType = getObject(PIBCLocationDetailsType.class, piBCLocationDetailsType);
                piBCLocationDetailsType.setSubDivision(endLocationSubDivision);
            }
            PICountryType piCountryType = getEndLocationCountry(bkHarmEndLocationType);
            if (null != piCountryType) {
                piBCLocationDetailsType = getObject(PIBCLocationDetailsType.class, piBCLocationDetailsType);
                piBCLocationDetailsType.setCountry(piCountryType);
            }
            if (null != piBCLocationDetailsType) {
                piBCLegLocationsType.setEndLocation(piBCLocationDetailsType);
            }
        }

        log
                .debug("[Method Exit][CBookingCarrierTransportBuilder:populateEndLocation]");

    }

    /**
     * Function to get End Location LocationIdentifier
     *
     * @param bkHarmEndLocationType
     * @return
     */
    private static PILocationIdentifierType getEndLocationLocationIdentifier(LocationType bkHarmEndLocationType) {
        log
                .debug("[Method Entry][CBookingCarrierTransportBuilder:populateEndLocationLocationIdentifier]");
        PILocationIdentifierType piLocationIdentifierType = null;
        if (null != bkHarmEndLocationType.getLocationIdentifier()
                && !bkHarmEndLocationType.getLocationIdentifier().isEmpty()) {
            List<StringAttributeTypeType> bkHarmEndLocationIdentifierList = bkHarmEndLocationType
                    .getLocationIdentifier();
            piLocationIdentifierType = new PILocationIdentifierType();
            for (StringAttributeTypeType bkHarmEndLocationIdentifier : bkHarmEndLocationIdentifierList) {

                if (!CBKFeedUtil.isEmpty(bkHarmEndLocationIdentifier.getType())
                        && !CBKFeedUtil.isEmpty(bkHarmEndLocationIdentifier
                        .getValue())) {
                    if (IBookingFeedConstants.EXPORT_BC_BK_HARM_UNLOC
                            .equals(bkHarmEndLocationIdentifier.getType())) {
                        piLocationIdentifierType
                                .setType(PILocationIdentifierTypeValues.UNLOC);
                    }
                    if (null != piLocationIdentifierType.getType()) {
                        piLocationIdentifierType
                                .setValue(bkHarmEndLocationIdentifier.getValue());
                    }
                }
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierTransportBuilder:populateEndLocationLocationIdentifier]");

        return piLocationIdentifierType;
    }

    /**
     * Function to populate End Location City
     *
     * @param bkHarmEndLocationType
     * @return
     */

    private static String getEndLocationCity(LocationType bkHarmEndLocationType) {
        log
                .debug("[Method Entry][CBookingCarrierTransportBuilder:populateEndLocationCity]");
        String endLocationCity = null;
        if (!CBKFeedUtil.isEmpty(bkHarmEndLocationType.getCity())) {
            endLocationCity = bkHarmEndLocationType.getCity();
        }
        log
                .debug("[Method Exit][CBookingCarrierTransportBuilder:populateEndLocationCity]");
        return endLocationCity;
    }

    /**
     * Function to get End Location SubDivision
     *
     * @param bkHarmEndLocationType
     * @return
     */
    private static String getEndLocationSubDivision(LocationType bkHarmEndLocationType) {

        log
                .debug("[Method Entry][CBookingCarrierTransportBuilder:getEndLocationSubDivision]");
        String endLocationSubDivision = null;
        if (!CBKFeedUtil.isEmpty(bkHarmEndLocationType.getState())) {
            endLocationSubDivision = bkHarmEndLocationType
                    .getState();
        }
        log
                .debug("[Method Exit][CBookingCarrierTransportBuilder:getEndLocationSubDivision]");
        return endLocationSubDivision;
    }

    /**
     * Function to get End Location Country
     */

    private static PICountryType getEndLocationCountry(LocationType bkHarmEndLocationType) {

        log
                .debug("[Method Entry][CBookingCarrierTransportBuilder:getEndLocationCountry]");
        PICountryType piCountryType = null;
        if (null != bkHarmEndLocationType.getCountry()) {
            CountryType bkHarmEndLocationCountryType = bkHarmEndLocationType
                    .getCountry();
            if (null != bkHarmEndLocationCountryType.getCode()
                    && !bkHarmEndLocationCountryType.getCode().isEmpty()
                    ) {
                List<StringAttributeTypeType> bkHarmEndLocationCodeList = bkHarmEndLocationCountryType
                        .getCode();
                piCountryType = new PICountryType();
                PICountryCodeType piCountryCodeType = new PICountryCodeType();
                for (StringAttributeTypeType bkHarmEndLocationCode : bkHarmEndLocationCodeList) {
                    if (!CBKFeedUtil.isEmpty(bkHarmEndLocationCode.getType())
                            && !CBKFeedUtil.isEmpty(bkHarmEndLocationCode
                            .getValue())) {

                        if (IBookingFeedConstants.EXPORT_BC_BK_HARM_LOCATION_COUNTRY_CODE
                                .equals(bkHarmEndLocationCode.getType())) {
                            piCountryCodeType
                                    .setType(PICountryCodeTypeValues.ISO);
                        }
                        if (null != piCountryCodeType.getType()) {
                            piCountryCodeType.setValue(bkHarmEndLocationCode
                                    .getValue());
                            piCountryType.setCode(piCountryCodeType);
                            if (!CBKFeedUtil.isEmpty(bkHarmEndLocationCountryType.getName())) {
                                piCountryType.setName(bkHarmEndLocationCountryType.getName());
                            }

                        }
                    }
                }
            }

        }
        log
                .debug("[Method Exit][CBookingCarrierTransportBuilder:getEndLocationCountry]");
        return piCountryType;

    }

    /**
     * Function to populate End Location Dates
     *
     * @param piBCLegLocationsType
     * @param bkHarmEndLocation
     */
    private static void populateEndLocationDates(
            PIBCLegLocationsType piBCLegLocationsType,
            LocationDetailsType bkHarmEndLocation) {
        log
                .debug("[Method Entry][CBookingCarrierTransportBuilder:populateEndLocationDates]");

        if (null != bkHarmEndLocation.getDate()
                && !bkHarmEndLocation.getDate().isEmpty()) {
            List<DateType> endDateTypeList = bkHarmEndLocation.getDate();
            for (DateType endDateType : endDateTypeList) {

                if (!CBKFeedUtil.isEmpty(endDateType.getFormat())
                        && !CBKFeedUtil.isEmpty(endDateType.getType())
                        && !CBKFeedUtil.isEmpty(endDateType.getValue())) {
                    PIBCLegDateType piBCLegDateType = new PIBCLegDateType();
                    if (IBookingFeedConstants.EXPORT_BC_BK_HARM_ESTIMATED_ARRIVAL_DATE
                            .equals(endDateType.getType())) {
                        piBCLegDateType
                                .setType(PIBCLegDateTypeValues.ESTIMATED_ARRIVAL_DATE);
                    }
                    if (IBookingFeedConstants.EXPORT_BC_BK_HARM_CLOSING_DATE
                            .equals(endDateType.getType())) {
                        piBCLegDateType
                                .setType(PIBCLegDateTypeValues.CLOSING_DATE);
                    }
                    if (IBookingFeedConstants.EXPORT_BC_BK_HARM_ESTIMATED_DEPARTURE_DATE
                            .equals(endDateType.getType())) {
                        piBCLegDateType
                                .setType(PIBCLegDateTypeValues.ESTIMATED_DEPARTURE_DATE);
                    }
                    if (null != piBCLegDateType.getType()) {
                        if (IBookingFeedConstants.EXPORT_BC_BK_HARM_DATE_FORMAT_CCYYMMDDHHMM
                                .equals(endDateType.getFormat())) {
                            piBCLegDateType
                                    .setFormat(PIDateFormatValues.CCYYMMDDHHMM);
                        } else if (IBookingFeedConstants.EXPORT_BC_BK_HARM_DATE_FORMAT_CCYYMMDD
                                .equals(endDateType.getFormat())) {
                            piBCLegDateType.setFormat(PIDateFormatValues.CCYYMMDD);
                        }
                        if (null != piBCLegDateType.getFormat()) {
                            piBCLegDateType.setValue(endDateType.getValue());
                        }
                    }
                    piBCLegDateType.setValue(endDateType.getValue());
                    piBCLegLocationsType.getEndLocation().getDates().add(
                            piBCLegDateType);
                }
            }
        }
        log
                .debug("[Method Exit][CBookingCarrierTransportBuilder:populateEndLocationDates]");

    }

    /**
     * Function to populate Start Location LocationSystemLiteral
     */
    private static void populateLocationLocationSystemLiteral(
            PIBCCarriageType piBCCarriageType, CBookingVO bookingVO) {

        log
                .debug("[Method Entry][CBookingCarrierProcessor:populateStartLocationLocationSystemLiteral]");
        if (bookingVO.getTransportLocationMap() != null
                && !bookingVO.getTransportLocationMap().isEmpty()
                && !CBKFeedUtil.isEmpty(piBCCarriageType.getSequenceNo())) {
            Integer seqNumber = Integer.parseInt(piBCCarriageType.getSequenceNo());
            //Integer seqNumber = new Integer(piBCCarriageType.getSequenceNo());
            if (!CBKFeedUtil.isEmpty(bookingVO.getTransportLocationMap().get(seqNumber))) {
                CTransportLocationVO cTransportLocationVO = bookingVO
                        .getTransportLocationMap().get(seqNumber);

                if (!CBKFeedUtil.isEmpty(cTransportLocationVO
                        .getStartLocationLiteral())) {
                    if (null != piBCCarriageType.getLocations()
                            && null != piBCCarriageType.getLocations()
                            .getStartLocation()) {
                        if (piBCCarriageType.getLocations().getStartLocation().getCity() != IBookingFeedConstants.CITY_NOT_PROVIDED) {
                            piBCCarriageType.getLocations().getStartLocation()
                                    .setLocationSystemLiteral(
                                            cTransportLocationVO
                                                    .getStartLocationLiteral());
                        }

                    }
                }
                if (!CBKFeedUtil.isEmpty(cTransportLocationVO
                        .getEndLocationLiteral())) {
                    if (null != piBCCarriageType.getLocations()
                            && null != piBCCarriageType.getLocations()
                            .getEndLocation()) {
                        if (piBCCarriageType.getLocations().getEndLocation().getCity() != IBookingFeedConstants.CITY_NOT_PROVIDED) {
                            piBCCarriageType.getLocations().getEndLocation()
                                    .setLocationSystemLiteral(
                                            cTransportLocationVO
                                                    .getEndLocationLiteral());
                        }

                    }
                }

            }
        }
        log
                .debug("[Method Exit][CBookingCarrierProcessor:populateStartLocationLocationSystemLiteral]");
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
