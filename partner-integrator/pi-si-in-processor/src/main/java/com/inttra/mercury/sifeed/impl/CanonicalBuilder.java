package com.inttra.mercury.sifeed.impl;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.inttra.mercury.common.schema.sivalidate.v1.ChannelTypeValues;
import com.inttra.mercury.common.schema.sivalidate.v1.ValidateSI;
import com.inttra.mercury.common.schema.sivalidate.v1.ValidateSITransactionType;
import com.inttra.mercury.common.schema.visibility.core.v1.BillOfLadingStatusTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.BillOfLadingTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.EquipmentSupplierTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.IndicatorTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.ManifestFilerTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.MoveTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.PackingGroupCodeTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.SITypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.SealingPartyTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportSIPartInt;
import com.inttra.mercury.common.schema.visibility.export.v1.PIAddressType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIAirFlowType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIAmountsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PICommodityClassificationTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PICommunicationDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIComplianceDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIContactType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIContactTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIContactsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIControlTotalsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PICountryCodeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PICountryCodeTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PICurrencyCodeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIDateFormatValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIDocumentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEquipmentCodeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEquipmentSealType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEquipmentTypeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIGoodsComplianceDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIHazardousGoodsContactType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIHazardousGoodsContactsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIHdrDateDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PILocationIdentifierType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIPackageMarksType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIPartyIdentifierType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIPartyIdentifierTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIRequestedDocumentsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIAmountType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIAmountTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIBLClauseType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISICargoType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIChargeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIClassificationType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIContentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIEquipmentCommentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIEquipmentCommentTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIEquipmentLocTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIEquipmentLocationType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIEquipmentRefTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIEquipmentReferenceType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIEquipmentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIEquipmentsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIExportDecTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIGoodsHouseBillDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIGoodsPartiesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIGoodsPartyType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIGoodsPartyTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIGoodsReferenceType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIGoodsReferenceTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIHazardousDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIHazardousGoodsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIHdrCommentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIHdrCommentTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIHdrDateTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIHdrLocDateDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIHdrLocDateTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIHdrLocationType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIHdrLocationTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIHdrLocationsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIHdrPartiesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIHdrPartyType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIHdrPartyTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIHdrReferenceType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIHdrReferenceTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIHdrReferencesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIInnerInnerPackageType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIInnerPackageType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIManifestFilingStatusType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIMessageStateTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIOuterPackageType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIPackageDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIPropertiesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIReeferDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIRegulatoryIdTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIRegulatoryIdentifiersType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIServiceTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIStructuredAddressType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIUnstructuredAddressType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIShortLocationCCType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIShortLocationType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISplitGoodsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PITemperatureType;
import com.inttra.mercury.common.schema.visibility.export.v1.PITransLocLocationType;
import com.inttra.mercury.common.schema.visibility.export.v1.PITransLocLocationsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PITransLocType;
import com.inttra.mercury.common.schema.visibility.export.v1.PITransactionIdentifierTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PITransactionIdentifiersType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIVolumeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIWeightType;
import com.inttra.mercury.common.schema.visibility.export.v1.SITransLocLocationTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.TransLocCarriageType;
import com.inttra.mercury.common.schema.visibility.export.v1.TransLocModeTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.TransLocStageTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.TransLocVesselType;
import com.inttra.mercury.shippinginstruction.model.Common.Artifacts.Address;
import com.inttra.mercury.shippinginstruction.model.Common.Artifacts.Charge;
import com.inttra.mercury.shippinginstruction.model.Common.Artifacts.Contact;
import com.inttra.mercury.shippinginstruction.model.Common.Artifacts.Country;
import com.inttra.mercury.shippinginstruction.model.Common.Artifacts.Date;
import com.inttra.mercury.shippinginstruction.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.shippinginstruction.model.Common.Types.ContactType;
import com.inttra.mercury.shippinginstruction.model.Common.Types.CountryCodeType;
import com.inttra.mercury.shippinginstruction.model.Common.Types.DateFormat;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Artifacts.Amount;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Artifacts.Document;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Artifacts.EquipmentSize;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Artifacts.GoodsClassification;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Artifacts.LocationDate;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Artifacts.Measurement;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.AirFlowUomType;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.BillOfLadingStatusType;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.BillOfLadingType;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.ChargeType;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.CurrencyCodeType;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.EquipmentSizeCodeType;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.GoodsClassificationType;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.LocationDateType;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.LocationIdentifierType;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.MoveType;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.PaymentTermType;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.ServiceType;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.TemperatureUomType;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.TransportModeType;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.TransportStageType;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.VolumeUomType;
import com.inttra.mercury.shippinginstruction.model.INTTRACommon.Types.WeightUomType;
import com.inttra.mercury.shippinginstruction.model.SIContract;
import com.inttra.mercury.shippinginstruction.model.request.artifacts.SIAdditionalDetails;
import com.inttra.mercury.shippinginstruction.model.request.artifacts.SIBillOfLadingClause;
import com.inttra.mercury.shippinginstruction.model.request.artifacts.SICargo;
import com.inttra.mercury.shippinginstruction.model.request.artifacts.SICarriage;
import com.inttra.mercury.shippinginstruction.model.request.artifacts.SIControlTotal;
import com.inttra.mercury.shippinginstruction.model.request.artifacts.SIEquipment;
import com.inttra.mercury.shippinginstruction.model.request.artifacts.SIGoodsDetail;
import com.inttra.mercury.shippinginstruction.model.request.artifacts.SIHazardousGoodsDetail;
import com.inttra.mercury.shippinginstruction.model.request.artifacts.SIHouseBillDetail;
import com.inttra.mercury.shippinginstruction.model.request.artifacts.SIManifestFilingDetail;
import com.inttra.mercury.shippinginstruction.model.request.artifacts.SIReeferDetail;
import com.inttra.mercury.shippinginstruction.model.request.artifacts.SIReference;
import com.inttra.mercury.shippinginstruction.model.request.artifacts.SISeal;
import com.inttra.mercury.shippinginstruction.model.request.artifacts.SISplitGoods;
import com.inttra.mercury.shippinginstruction.model.request.artifacts.SISubscriptionDetail;
import com.inttra.mercury.shippinginstruction.model.request.artifacts.SITransport;
import com.inttra.mercury.shippinginstruction.model.request.types.Channel;
import com.inttra.mercury.shippinginstruction.model.request.types.DataSource;
import com.inttra.mercury.shippinginstruction.model.request.types.SIBillOfLadingClauseType;
import com.inttra.mercury.shippinginstruction.model.request.types.SIContainerSupplierType;
import com.inttra.mercury.shippinginstruction.model.request.types.SIExportDeclarationType;
import com.inttra.mercury.shippinginstruction.model.request.types.SIFilerType;
import com.inttra.mercury.shippinginstruction.model.request.types.SIHazardousPackingGroupCodeType;
import com.inttra.mercury.shippinginstruction.model.request.types.SIPackageLevelType;
import com.inttra.mercury.shippinginstruction.model.request.types.SIReferenceType;
import com.inttra.mercury.shippinginstruction.model.request.types.SISealType;
import com.inttra.mercury.shippinginstruction.model.request.types.SIStateType;
import com.inttra.mercury.shippinginstruction.model.request.types.SIType;
import com.inttra.mercury.sifeed.util.CSIBuilderVO;
import com.inttra.mercury.sifeed.util.CSIReportDetails;
import com.inttra.mercury.sifeed.util.CSISubscriptionDetail;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Slf4j
public class CanonicalBuilder {
    private static final String XML_DATE_TIME_PATTERN = "yyyyMMddHHmmss";
    private static final String DATE_TIME_NO_SECONDS_PATTERN = "yyyyMMddHHmm";
    private static final String DATE_PATTERN = "yyyyMMdd";
    private static final DateTimeFormatter XML_DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern(XML_DATE_TIME_PATTERN);
    private static final DateTimeFormatter DATE_TIME_NO_SECONDS_FORMATTER = DateTimeFormatter.ofPattern(DATE_TIME_NO_SECONDS_PATTERN);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern(DATE_PATTERN);
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper().setSerializationInclusion(JsonInclude.Include.NON_NULL);
    private static final String CARGO_LINE_ERROR_PREFIX = "Partner Integrator SI Cargo Line '%s'";

    /**
     * Map Partner Integrator SI Enum to SI Contract Enum, by enum value
     * @param siContractEnumClass SI Contract Enum Class
     * @param enumValue PI Enum value (as string)
     * @param element Description of element to be mapped
     * @param <E> Type of SI Contract Enum
     * @return SI Contract Enum of type E
     */
    private <E extends Enum<E>> E getSIContractEnumByValue(Class<E> siContractEnumClass, String enumValue, String element) {
        E siContractType = EnumUtils.getEnum(siContractEnumClass, enumValue);
        if (siContractType == null) {
            throw new SIContractMappingException(String.format("Could not map Partner Integrator Enum Type '%s' to SI Contract Enum Type for element '%s'", enumValue, element));
        }
        return siContractType;
    }

    private <E extends Enum<E>> Measurement<E> createMeasurement(Class<E> siContractUomEnum, String pisiUom, BigDecimal pisiValue, String element) {
        if (Strings.isNullOrEmpty(pisiUom)) {
            throw new SIContractMappingException(String.format("Partner Integrator SI '%s' UOM Type is null or missing", element));
        }
        E measurementUom = getSIContractEnumByValue(siContractUomEnum, pisiUom, element);
        return new Measurement<>(pisiValue, measurementUom);
    }

    private Measurement<WeightUomType> getWeightMeasurement(PIWeightType pssiWeightType, String element) {
        if (pssiWeightType != null) {
            String pisiUom = (pssiWeightType.getUOM() == null) ? null : pssiWeightType.getUOM().value();
            return createMeasurement(WeightUomType.class, pisiUom, pssiWeightType.getValue(), element);
        }
        return null;
    }

    private Measurement<VolumeUomType> getVolumeMeasurement(PIVolumeType pisiVolumeType, String element) {
        if (pisiVolumeType != null) {
            String pisiUom = (pisiVolumeType.getUOM() == null) ? null : pisiVolumeType.getUOM().value();
            return createMeasurement(VolumeUomType.class, pisiUom, pisiVolumeType.getValue(), element);
        }
        return null;
    }

    private Measurement<TemperatureUomType> getTemperatureMeasurement(PITemperatureType pisiTempType, String element) {
        if (pisiTempType != null) {
            String pisiUom = (pisiTempType.getUOM() == null) ? null : pisiTempType.getUOM().value();
            return createMeasurement(TemperatureUomType.class, pisiUom, pisiTempType.getValue(), element);
        }
        return null;
    }

    private Measurement<AirFlowUomType> getAirFlowMeasurement(PIAirFlowType pisiAitFlowType, String element) {
        if (pisiAitFlowType != null) {
            String pisiUom = (pisiAitFlowType.getUOM() == null) ? null : pisiAitFlowType.getUOM().value();
            return createMeasurement(AirFlowUomType.class, pisiUom, pisiAitFlowType.getValue(), element);
        }
        return null;
    }

    private DateFormat getDateFormat(PIDateFormatValues pisiLocationDateFormat, String element) {
        return (pisiLocationDateFormat == null) ? null : getSIContractEnumByValue(DateFormat.class, pisiLocationDateFormat.value(), element + " - Date Format");
    }

    private LocationType getLocationTypeFromHeaderLocation(PISIHdrLocationTypeValues pisiHdrLocationType, String element) {
        return (pisiHdrLocationType == null) ? null : getSIContractEnumByValue(LocationType.class, pisiHdrLocationType.value().value(), element + " - Location Type");
    }

    private LocationIdentifierType getLocationIdentifierType(PILocationIdentifierType pisiLocationIdentifierType, String element) {
        return (pisiLocationIdentifierType == null) ? null : getSIContractEnumByValue(LocationIdentifierType.class, pisiLocationIdentifierType.getType().value(), element + " - Location Identifier Type");
    }

    private String getLocationIdentifierValue(PILocationIdentifierType pisiLocationIdentifierType) {
        return (pisiLocationIdentifierType == null) ? null : pisiLocationIdentifierType.getValue();
    }

    private Country getLocationCountryByName(String countryName) {
        return (countryName == null) ? null : new Country(null, null, countryName);
    }

    private LocationDateType getLocationDateType(PISIHdrLocDateTypeValues pisiLocationDateType, String element) {
        return (pisiLocationDateType == null) ? null : getSIContractEnumByValue(LocationDateType.class, pisiLocationDateType.value(), element + " - Location Date Type");
    }

    private LocationDate getHeaderLocationDate(PISIHdrLocDateDetailsType pisiLocationDateDetails, String element) {
        element += " - Location Date";
        if (pisiLocationDateDetails == null) {
            return null;
        }
        LocationDateType locationDateType = getLocationDateType(pisiLocationDateDetails.getType(), element);
        DateFormat dateFormat =  getDateFormat(pisiLocationDateDetails.getFormat(), "Header Location");
        return new LocationDate(locationDateType, pisiLocationDateDetails.getValue(), dateFormat);
    }

    private void setChannel(SIContract siContract, ValidateSITransactionType siTransactionType) {
        ChannelTypeValues channelType = siTransactionType.getChannel();
        if (ChannelTypeValues.I_ACT == channelType) {
            siContract.setChannel(Channel.WEB);
        } else if (ChannelTypeValues.I_LINK == channelType) {
            siContract.setChannel(Channel.EDI);
        } else if (ChannelTypeValues.I_DESKTOP == channelType) {
            siContract.setChannel(Channel.DESKTOP);
        } else if (ChannelTypeValues.I_WEBSERVICE == channelType) {
            siContract.setChannel(Channel.API);
        } else {
            throw new SIContractMappingException(String.format("Could not map Validate SI Channel '%s' to SI Contract Channel", channelType));
        }
    }

    private void setSiType(SIContract siContract, SITypeValues  pisiSITypeValues) {
        if (pisiSITypeValues != null) {
            SIType siType = getSIContractEnumByValue(SIType.class, pisiSITypeValues.value(), "SITypeValues");
            siContract.setSiType(siType);
        }
    }

    private void setIdentifiers(SIContract siContract, List<PITransactionIdentifiersType> pisiTransactionIdentifiersType) {
        if (pisiTransactionIdentifiersType != null) {
            for (PITransactionIdentifiersType identifier : pisiTransactionIdentifiersType) {
                if (identifier != null) {
                    if (PITransactionIdentifierTypeValues.INTTRA_REFERENCE == identifier.getType()) {
                        siContract.setInttraReference(identifier.getValue());
                    } else if (PITransactionIdentifierTypeValues.CURRENT_VERSION_IDENTIFIER == identifier.getType()) {
                        siContract.setVersionId(identifier.getValue());
                    } else {
                        log.warn("Partner Integrator SI has an unknown transaction identifier type '{}'", identifier.getType());
                    }
                }
            }
        }
    }

    private void setSequence(SIContract siContract, int pisiTransactionSequence ) {
        siContract.setSequence(pisiTransactionSequence);
    }

    private void setSiStateType(SIContract siContract, PISIMessageStateTypeValues pisiMessageStateTypeValues) {
        if (pisiMessageStateTypeValues != null) {
            switch (pisiMessageStateTypeValues) {
                case SI_REPLACE:
                    siContract.setSiStateType(SIStateType.REPLACE);
                    break;
                case SI_ORIGINAL:
                    siContract.setSiStateType(SIStateType.ORIGINAL);
                    break;
                default:
                    throw new SIContractMappingException(String.format("Partner Integrator SI State Type '%s' is not valid", pisiMessageStateTypeValues));
            }
        }
    }

    private void setSIContractDates(SIContract siContract, List<PIHdrDateDetailsType> pisiHeaderDateDetailsType) {
        if (pisiHeaderDateDetailsType != null) {
            for (PIHdrDateDetailsType date : pisiHeaderDateDetailsType) {
                if (date != null) {
                    if (PISIHdrDateTypeValues.CREATION_DATE == date.getType()) {
                        DateFormat dateFormat = getDateFormat(date.getFormat(), "Transaction Creation Date");
                        siContract.setCreationDatetime(new Date(date.getValue(), dateFormat));
                    } else if (PISIHdrDateTypeValues.MESSAGE_DATE == date.getType()) {
                        DateFormat dateFormat = getDateFormat(date.getFormat(), "Transaction Message Date");
                        siContract.setMessageDatetime(new Date(date.getValue(), dateFormat));
                    }
                }
            }
        }
    }

    private void setComments(SIContract siContract, PISIPropertiesType.Comments psisComments) {
        if (psisComments != null && psisComments.getComment() != null) {
            List<String> siComments = new ArrayList<>();
            for (PISIHdrCommentType pisiComment: psisComments.getComment()) {
                if (pisiComment != null) {
                    if (PISIHdrCommentTypeValues.GENERAL_COMMENTS != pisiComment.getType()) {
                        throw new SIContractMappingException(String.format("Partner Integrator SI Comment Type '%s' is invalid", pisiComment.getType()));
                    }
                    siComments.add(pisiComment.getValue());
                }
            }
            siContract.setComments(siComments);
        }
    }

    private void setSiControlTotal(SIContract siContract, PIControlTotalsType psisControlTotalType) {
        if (psisControlTotalType != null) {
            SIControlTotal controlTotal = new SIControlTotal();
            controlTotal.setTotalEquipmentCount(psisControlTotalType.getTotalEquipmentCount());
            controlTotal.setTotalPackageCount(psisControlTotalType.getTotalPackageCount());
            controlTotal.setTotalGrossVolume(getVolumeMeasurement(psisControlTotalType.getTotalGrossVolume(), "Control Total-Total Gross Volume"));
            controlTotal.setTotalGrossWeight(getWeightMeasurement(psisControlTotalType.getTotalGrossWeight(), "Control Total-Total Gross Weight"));
            siContract.setControlTotal(controlTotal);
        }
    }

    private void setMoveType(SIContract siContract, MoveTypeValues psisMoveTypeValues) {
        if (psisMoveTypeValues != null) {
            MoveType moveType = getSIContractEnumByValue(MoveType.class, psisMoveTypeValues.value(), "Move Type");
            siContract.setMoveType(moveType);
        }
    }

    private void setServiceType(SIContract siContract, PISIServiceTypeValues pisiServiceTypeValues) {
        if (pisiServiceTypeValues != null) {
            ServiceType serviceType = getSIContractEnumByValue(ServiceType.class, pisiServiceTypeValues.value(), "Service Type");
            siContract.setServiceType(serviceType);
        }
    }

    private void setTransactionLocations(SIContract siContract, PISIHdrLocationsType psisHeaderLocationType) {
        if (psisHeaderLocationType != null && psisHeaderLocationType.getLocationDetails() != null) {
            String element = "Transaction Header Location";
            List<Location> siTransactionLocations = new ArrayList<>();
            for (PISIHdrLocationType pisiHeaderLocation : psisHeaderLocationType.getLocationDetails()) {
                if (pisiHeaderLocation != null) {
                    Location siTransactionLocation = new Location();
                    siTransactionLocation.setLocationType(getLocationTypeFromHeaderLocation(pisiHeaderLocation.getLocationType(), element));

                    PIShortLocationType pisiLocationDetails = pisiHeaderLocation.getLocation();
                    if (pisiLocationDetails != null) {
                        siTransactionLocation.setIdentifierType(getLocationIdentifierType(pisiLocationDetails.getLocationIdentifier(), element));
                        siTransactionLocation.setIdentifierValue(getLocationIdentifierValue(pisiLocationDetails.getLocationIdentifier()));
                        siTransactionLocation.setCountry(getLocationCountryByName(pisiLocationDetails.getCountry()));
                        siTransactionLocation.setCity(pisiLocationDetails.getCity());
                        siTransactionLocation.setLocationSystemLiteral(pisiLocationDetails.getLocationSystemLiteral());
                    }
                    siTransactionLocation.setLocationDates(Lists.newArrayList(getHeaderLocationDate(pisiHeaderLocation.getLocationDate(), element)));
                    siTransactionLocations.add((siTransactionLocation));
                }
            }
            siContract.setTransactionLocations(siTransactionLocations);
        }
    }

    private void setCharges(SIContract siContract, PISIPropertiesType.Charges pisiCharges) {
        if (pisiCharges != null && pisiCharges.getCharge() != null) {
            List<Charge> siCharges = new ArrayList<>();
            for (PISIChargeType pisiCharge : pisiCharges.getCharge()) {
                if (pisiCharge != null) {
                    ChargeType chargeType = pisiCharge.getChargeType() == null ? null : getSIContractEnumByValue(ChargeType.class, pisiCharge.getChargeType().value().value(), "Charge Type");
                    PaymentTermType paymentTermType = pisiCharge.getPaymentTerm() == null ? null : getSIContractEnumByValue(PaymentTermType.class, pisiCharge.getPaymentTerm().value(), "Payment Term Type");
                    siCharges.add(new Charge(chargeType, paymentTermType, null));
                }
            }
            siContract.setCharges(siCharges);
        }
    }

    private CurrencyCodeType getCurrencyCodeType(PICurrencyCodeType pisiCurrencyCodeType) {
        return pisiCurrencyCodeType == null || pisiCurrencyCodeType.getType() == null ? null :
                getSIContractEnumByValue(CurrencyCodeType.class, pisiCurrencyCodeType.getType().value(), "Amount Currency Code Type");
    }

    private String getCurrencyCodeValue(PICurrencyCodeType pisiCurrencyCodeType) {
        return pisiCurrencyCodeType == null ? null : pisiCurrencyCodeType.getValue();
    }

    private void setShipmentDeclaredValue(SIContract siContract, PIAmountsType pisiAmountsType) {
        if (pisiAmountsType != null && pisiAmountsType.getAmount() != null) {
            PISIAmountType pisiAmountType = pisiAmountsType.getAmount();

            if (PISIAmountTypeValues.SHIPMENT_DECLARED_VALUE != pisiAmountType.getType()) {
                throw new SIContractMappingException(String.format("Amount Type '%s' is invalid", pisiAmountType.getType()));
            }

            CurrencyCodeType currencyCodeType = getCurrencyCodeType(pisiAmountType.getCurrency());
            String currencyCodeValue = getCurrencyCodeValue(pisiAmountType.getCurrency());
            siContract.setShipmentDeclaredValue(new Amount(pisiAmountType.getValue(), currencyCodeType, currencyCodeValue));
        }
    }

    private List<SIManifestFilingDetail> getManifestFilingDetails(List<PISIManifestFilingStatusType> pisiSIManifestFilingDetails, String element) {
        if (pisiSIManifestFilingDetails == null) {
            return null;
        }
        List<SIManifestFilingDetail> manifestFilingDetails = new ArrayList<>();
        for (PISIManifestFilingStatusType pisiManifestFiling : pisiSIManifestFilingDetails) {
            if (pisiManifestFiling != null) {
                SIManifestFilingDetail siManifestFiling = new SIManifestFilingDetail();
                siManifestFiling.setFilerId(pisiManifestFiling.getFilerID());
                siManifestFiling.setFiler(getManifestFiler(pisiManifestFiling.getFiler(), element));
                if (pisiManifestFiling.getFilingCountry() != null) {
                    siManifestFiling.setFilingCountryCodeType(getCountryCodeType(pisiManifestFiling.getFilingCountry().getType(), element));
                    siManifestFiling.setFilingCountryCode(pisiManifestFiling.getFilingCountry().getValue());
                }
                manifestFilingDetails.add(siManifestFiling);
            }
        }
        return manifestFilingDetails;
    }

    private void setComplianceDetails(SIContract siContract, PIComplianceDetailsType pisiComplianceDetailsType) {
        if (pisiComplianceDetailsType != null) {
            siContract.setManifestFilingDetails(getManifestFilingDetails(pisiComplianceDetailsType.getManifestFilingStatus(), "Header Compliance Details"));
        }


    }
    private SIBillOfLadingClauseType getBLClauseType(PISIBLClauseType pisiblClauseType) {
        SIBillOfLadingClauseType siBillOfLadingClauseType = null;
        if (pisiblClauseType != null && pisiblClauseType.getType() != null) {
            siBillOfLadingClauseType = SIBillOfLadingClauseType.getById(pisiblClauseType.getType());
            if (siBillOfLadingClauseType == null) {
                throw new SIContractMappingException(String.format("BL Clause Type '%s' is invalid", pisiblClauseType.getType()));
            }
        }
        return siBillOfLadingClauseType;
    }

    private void setSiBillOfLadingClauses(SIContract siContract, PISIPropertiesType.BLClauses blClauses) {
        if (blClauses != null && blClauses.getClause() != null) {
            List<SIBillOfLadingClause> siBillOfLadingClauses = new ArrayList<>();
            for (PISIBLClauseType pisiblClauseType : blClauses.getClause()) {
                if (pisiblClauseType != null) {
                    siBillOfLadingClauses.add(new SIBillOfLadingClause(pisiblClauseType.getType(), pisiblClauseType.getValue()));
                }
            }
            siContract.setBillOfLadingClauses(siBillOfLadingClauses);
        }
    }

    private SIReferenceType getHeaderReferenceType(PISIHdrReferenceTypeValues pisiHeaderReferenceType, String element) {
        return (pisiHeaderReferenceType == null) ? null : getSIContractEnumByValue(SIReferenceType.class, pisiHeaderReferenceType.value().value(), element + " - Reference Type");
    }

    private void setReferences(SIContract siContract, PISIHdrReferencesType pisiHdrReferencesType) {
        if (pisiHdrReferencesType != null && pisiHdrReferencesType.getReference() != null) {
            String element = "Transaction Header Reference";
            List<SIReference> siTransactionReferences = new ArrayList<>();
            for (PISIHdrReferenceType pisiHeaderReference : pisiHdrReferencesType.getReference()) {
                if (pisiHeaderReference != null) {
                    SIReference siTransactionReference = new SIReference();
                    siTransactionReference.setReferenceType( getHeaderReferenceType(pisiHeaderReference.getType(), element));
                    siTransactionReference.setReferenceValue(pisiHeaderReference.getValue());
                    siTransactionReference.setDateFormat(getDateFormat(pisiHeaderReference.getDateFormat(), element));
                    siTransactionReference.setIssueDate(pisiHeaderReference.getIssueDate());
                    siTransactionReference.setExpiryDate(pisiHeaderReference.getExpiryDate());

                    siTransactionReferences.add(siTransactionReference);
                }
            }
            siContract.setReferences(siTransactionReferences);
        }
    }

    private PartyRole getHeaderPartyRole(PISIHdrPartyTypeValues pisiPartyRole, String element) {
        return (pisiPartyRole == null) ? null : getSIContractEnumByValue(PartyRole.class, pisiPartyRole.value().value(), element + " - Party Role Type");
    }

    private CountryCodeType getCountryCodeType(PICountryCodeTypeValues pisiCountryCodeType, String element) {
        return (pisiCountryCodeType == null) ? null : getSIContractEnumByValue(CountryCodeType.class, pisiCountryCodeType.value(), element + " - Country Code Identifier Type");
    }

    private Country getCountryByCode(PICountryCodeType pisiCountry, String element) {
        return (pisiCountry == null) ? null : new Country(getCountryCodeType(pisiCountry.getType(), element), pisiCountry.getValue(), null);
    }

    private void setUnstructuredAddress(Address siPartyAddress, PISIUnstructuredAddressType pisiUnstructuredAddressType) {
        if (siPartyAddress != null && pisiUnstructuredAddressType != null) {
            List<String> unstructuredAddress = pisiUnstructuredAddressType.getAddressLine();
            switch (unstructuredAddress == null ? 0 : unstructuredAddress.size()) {
                case 4:
                    siPartyAddress.setUnstructuredAddress04(unstructuredAddress.get(3));
                case 3:
                    siPartyAddress.setUnstructuredAddress03(unstructuredAddress.get(2));
                case 2:
                    siPartyAddress.setUnstructuredAddress02(unstructuredAddress.get(1));
                case 1:
                    siPartyAddress.setUnstructuredAddress01(unstructuredAddress.get(0));
            }
        }
    }

    private void setStructuredAddress(Address siPartyAddress, PISIStructuredAddressType pisiStructuredAddressType, String element) {
        if (siPartyAddress != null && pisiStructuredAddressType != null) {
            siPartyAddress.setCity(pisiStructuredAddressType.getCity());
            siPartyAddress.setPostalCode(pisiStructuredAddressType.getPostalCode());
            siPartyAddress.setState(pisiStructuredAddressType.getState());
            switch (pisiStructuredAddressType.getStreet() == null ? 0 : pisiStructuredAddressType.getStreet().size()) {
                case 2:
                    siPartyAddress.setStreet02(pisiStructuredAddressType.getStreet().get(1));
                case 1:
                    siPartyAddress.setStreet01(pisiStructuredAddressType.getStreet().get(0));
            }
            siPartyAddress.setCountry(getCountryByCode(pisiStructuredAddressType.getCountry(), element));
        }
    }

    private Address getPartyAddress(PIAddressType pisiPartyAddress, String element) {
        Address siPartyAddress = null;
        if (pisiPartyAddress != null) {
            siPartyAddress = new Address();
            setUnstructuredAddress(siPartyAddress, pisiPartyAddress.getUnstructuredAddress());
            setStructuredAddress(siPartyAddress, pisiPartyAddress.getStructuredAddress(), element);
        }
        return siPartyAddress;
    }

    private String getPartyIdentifierValue(PIPartyIdentifierType pisiPartyIdentifier, String element) {
        element += " - Identifier Type";
        if (pisiPartyIdentifier == null) {
            return null;
        } else if (PIPartyIdentifierTypeValues.INTTRA_COMPANY_ID == pisiPartyIdentifier.getType()) {
            return pisiPartyIdentifier.getValue();
        } else {
            throw new SIContractMappingException(String.format("Partner Integrator SI '%s' has an invalid value '%s'", element, pisiPartyIdentifier.getType()));
        }
    }

    private ContactType getContactType(PIContactTypeValues pisiContactType, String element) {
        return (pisiContactType == null) ? null : getSIContractEnumByValue(ContactType.class, pisiContactType.value().value(), element + " - Contact Type");
    }

    private List<Contact> getContacts(PIContactsType pisiContacts, String element) {
        List<Contact> siContacts = null;
        if (pisiContacts != null && pisiContacts.getContact() != null) {
            siContacts = new ArrayList<>();
            for (PIContactType pisiContact : pisiContacts.getContact()) {
                if (pisiContact != null) {
                    Contact siContact = new Contact();
                    siContact.setContactType(getContactType(pisiContact.getType(), element));
                    siContact.setName(pisiContact.getName());

                    PICommunicationDetailsType pisiCommunications = pisiContact.getCommunicationDetails();
                    if (pisiCommunications != null) {
                        siContact.setEmails(pisiCommunications.getEmail());
                        siContact.setFaxes(pisiCommunications.getFax());
                        siContact.setPhones(pisiCommunications.getPhone());
                    }
                    siContacts.add(siContact);
                }
            }
        }
        return siContacts;
    }

    private BillOfLadingType getBillOfLadingType(BillOfLadingTypeValues pisiBLType, String element) {
        return (pisiBLType == null) ? null : getSIContractEnumByValue(BillOfLadingType.class, pisiBLType.value(), element + " - BL Type");
    }

    private BillOfLadingStatusType getBillOfLadingStatusType(BillOfLadingStatusTypeValues pisiBLStatusType, String element) {
        return (pisiBLStatusType == null) ? null : getSIContractEnumByValue(BillOfLadingStatusType.class, pisiBLStatusType.value(), element + " - BL Status Type");
    }

    private List<Document> getRequestedDocuments(PIRequestedDocumentsType pisiRequestedDocuments, String element) {
        List<Document> siRequestedDocuments = null;
        if (pisiRequestedDocuments != null && pisiRequestedDocuments.getDocument() != null) {
            siRequestedDocuments = new ArrayList<>();
            for (PIDocumentType pisiDocument : pisiRequestedDocuments.getDocument()) {
                if (pisiDocument != null) {
                    Document siDocument = new Document();
                    siDocument.setBlType( getBillOfLadingType(pisiDocument.getBLType(), element));
                    siDocument.setBlStatusType( getBillOfLadingStatusType(pisiDocument.getBLStatus(), element));
                    siDocument.setQuantity(pisiDocument.getQuantity());
                    siDocument.setHouseBillNumber(pisiDocument.getHouseBillNumber());

                    siRequestedDocuments.add(siDocument);
                }
            }
        }
        return siRequestedDocuments;
    }

    private String getTaxId(PISIRegulatoryIdentifiersType pisiTaxIdIdentifier, String element) {
        element += " - Regulatory Identifier Type";
        if (pisiTaxIdIdentifier == null || pisiTaxIdIdentifier.getRegulatoryIdentifier() == null ) {
            return null;
        } else if (PISIRegulatoryIdTypeValues.TAX_ID_NUMBER == pisiTaxIdIdentifier.getRegulatoryIdentifier().getType()) {
            return pisiTaxIdIdentifier.getRegulatoryIdentifier().getValue();
        } else {
            throw new SIContractMappingException(String.format("Partner Integrator SI '%s' has an invalid value '%s'", element, pisiTaxIdIdentifier.getRegulatoryIdentifier().getType()));
        }
    }

    private void setParties(SIContract contract, PISIHdrPartiesType pisiHdrPartiesType) {
        if (pisiHdrPartiesType != null && pisiHdrPartiesType.getParty() != null) {
            String element =  "Transaction Header Party";
            List<TransactionParty> siTransactionParties = new ArrayList<>();
            for (PISIHdrPartyType pisiParty : pisiHdrPartiesType.getParty()) {
                if (pisiParty != null) {
                    TransactionParty siTransactionParty = new TransactionParty();
                    siTransactionParty.setRole( getHeaderPartyRole(pisiParty.getRole(), element) );
                    siTransactionParty.setPartyINTTRACompanyId(getPartyIdentifierValue(pisiParty.getPartyIdentifier(), element));

                    switch (pisiParty.getPartyName() == null ? 0 : pisiParty.getPartyName().size()) {
                        case 2:
                            siTransactionParty.setPartyName2(pisiParty.getPartyName().get(1));
                        case 1:
                            siTransactionParty.setPartyName1(pisiParty.getPartyName().get(0));
                    }

                    siTransactionParty.setAddress( getPartyAddress(pisiParty.getAddress(), element) );
                    siTransactionParty.setContacts( getContacts(pisiParty.getContacts(), element) );
                    siTransactionParty.setRequestedDocuments( getRequestedDocuments(pisiParty.getRequestedDocuments(), element) );
                    siTransactionParty.setTaxIdNumber( getTaxId(pisiParty.getRegulatoryIdentifiers(), element) );

                    siTransactionParties.add(siTransactionParty);
                }
            }
            contract.setParties(siTransactionParties);
        }
    }

    private TransportStageType getTransportStage(TransLocStageTypeValues pisiTransportStageType, String element) {
        return (pisiTransportStageType == null) ? null :getSIContractEnumByValue(TransportStageType.class, pisiTransportStageType.value().value(), element + " - Stage Type");
    }

    private TransportModeType getTransportMode(TransLocModeTypeValues pisiTransportModeType, String element) {
        return (pisiTransportModeType == null) ? null :getSIContractEnumByValue(TransportModeType.class, pisiTransportModeType.value().value(), element + " - Mode Type");
    }

    private SICarriage getCarriage(TransLocCarriageType pisiCarriage, String element) {
        SICarriage siCarriage = null;
        if (pisiCarriage != null) {
            element += " - Carriage";
            siCarriage = new SICarriage();
            siCarriage.setCarrierScac(pisiCarriage.getCarrierSCAC());
            siCarriage.setConveyanceNumber(pisiCarriage.getConveyanceNumber());

            TransLocVesselType pisiVessel = pisiCarriage.getVessel();
            if (pisiVessel != null) {
                siCarriage.setLloydsCode(pisiVessel.getLloydsCode());
                siCarriage.setVesselName(pisiVessel.getVesselName());
            }

            siCarriage.setStage(getTransportStage(pisiCarriage.getTransportStage(), element));
            siCarriage.setMode(getTransportMode(pisiCarriage.getMode(), element));
        }
        return siCarriage;
    }

    private LocationType getTransportLocationType(SITransLocLocationTypeValues pisiLocationType, String element) {
        return (pisiLocationType == null) ? null : getSIContractEnumByValue(LocationType.class, pisiLocationType.value().value(), element + " - Location Type");
    }

    private List<Location> getTransportLocations(PITransLocLocationsType pisiTransportLocations, String element) {
        List<Location> siTransportLocations = null;
        if (pisiTransportLocations != null && pisiTransportLocations.getLocationDetails() != null) {
            element += " - Location";
            siTransportLocations = new ArrayList<>();
            for (PITransLocLocationType pisiTransportLocation : pisiTransportLocations.getLocationDetails()) {
                if (pisiTransportLocation != null) {
                    Location siTransportLocation = new Location();
                    siTransportLocation.setLocationType(getTransportLocationType(pisiTransportLocation.getLocationType(), element));

                    PIShortLocationType pisiLocationDetails = pisiTransportLocation.getLocation();
                    if (pisiLocationDetails != null) {
                        siTransportLocation.setIdentifierType(getLocationIdentifierType(pisiLocationDetails.getLocationIdentifier(), element));
                        siTransportLocation.setIdentifierValue(getLocationIdentifierValue(pisiLocationDetails.getLocationIdentifier()));
                        siTransportLocation.setCountry(getLocationCountryByName(pisiLocationDetails.getCountry()));
                        siTransportLocation.setCity(pisiLocationDetails.getCity());
                        siTransportLocation.setLocationSystemLiteral(pisiLocationDetails.getLocationSystemLiteral());
                    }
                    siTransportLocations.add(siTransportLocation);
                }
            }
        }
        return siTransportLocations;
    }

    private void setTransport(SIContract siContract, PITransLocType pisiTransport) {
        if (pisiTransport != null) {
            String element = "Transport";
            SITransport siTransport = new SITransport();
            siTransport.setCarriage(getCarriage(pisiTransport.getCarriage() , element));
            siTransport.setLocations(getTransportLocations(pisiTransport.getLocations() , element + " - Location" ));
            siContract.setTransport(siTransport);
        }
    }

    private GoodsClassificationType getGoodsClassificationType(PICommodityClassificationTypeValues pisiGoodsClassificationType, String element) {
        return (pisiGoodsClassificationType == null) ? null : getSIContractEnumByValue(GoodsClassificationType.class, pisiGoodsClassificationType.value().value(), element + " - Goods Classification Type");
    }

    private List<GoodsClassification> getGoodsClassifications(PISIPackageDetailsType.GoodsClassification pisiGoodsClassification, String element) {
        List<GoodsClassification> siGoodsClassifications = null;
        if (pisiGoodsClassification != null && pisiGoodsClassification.getClassification() != null) {
            siGoodsClassifications = new ArrayList<>();
            for (PISIClassificationType pisiClassification : pisiGoodsClassification.getClassification()) {
                if (pisiClassification != null) {
                    GoodsClassification siGoodsClassification = new GoodsClassification();
                    siGoodsClassification.setClassificationId(pisiClassification.getValue());
                    siGoodsClassification.setClassificationType(getGoodsClassificationType(pisiClassification.getType(), element));
                    siGoodsClassifications.add(siGoodsClassification);
                }
            }
        }
        return siGoodsClassifications;
    }

    private SIReferenceType getGoodsReferenceType(PISIGoodsReferenceTypeValues pisiGoodsReferenceType, String element) {
        return (pisiGoodsReferenceType == null) ? null : getSIContractEnumByValue(SIReferenceType.class, pisiGoodsReferenceType.value().value(), element + " - Reference Type");
    }

    private List<SIReference> getGoodsReferences(PISIPackageDetailsType.GoodsReferences pisiGoodsReferences, String element) {
        List<SIReference> siGoodsReferences = null;
        if (pisiGoodsReferences != null && pisiGoodsReferences.getReference() != null) {
            siGoodsReferences = new ArrayList<>();
            for (PISIGoodsReferenceType pisiReference : pisiGoodsReferences.getReference()) {
                if (pisiReference != null) {
                    SIReference siGoodsReference = new SIReference();
                    siGoodsReference.setReferenceType( getGoodsReferenceType(pisiReference.getType(), element));
                    siGoodsReference.setReferenceValue(pisiReference.getValue());
                    siGoodsReferences.add(siGoodsReference);
                }
            }
        }
        return siGoodsReferences;
    }

    private List<String> getPackageMarks(PIPackageMarksType pisiPackageMarks) {
        return (pisiPackageMarks == null || pisiPackageMarks.getMarks() == null) ? null : pisiPackageMarks.getMarks();
    }

    private List<SISplitGoods> getSplitGoods(PISIPackageDetailsType.SplitGoodsDetails pisiSplitGoodsList, String element) {
        List<SISplitGoods> siSplitGoodsList = null;
        if (pisiSplitGoodsList != null && pisiSplitGoodsList.getSplitGoods() != null) {
            element += " - Split Goods";
            siSplitGoodsList = new ArrayList<>();
            for (PISplitGoodsType pisiSplitGoods : pisiSplitGoodsList.getSplitGoods()) {
                if (pisiSplitGoods != null) {
                    SISplitGoods siSplitGoods = new SISplitGoods();
                    siSplitGoods.setContainerNumber(pisiSplitGoods.getEquipmentIdentifier());
                    siSplitGoods.setPackageCount(pisiSplitGoods.getPackageCount());
                    siSplitGoods.setGrossWeight(getWeightMeasurement(pisiSplitGoods.getGrossWeight(), element + " - Gross Weight"));
                    siSplitGoods.setGrossVolume(getVolumeMeasurement(pisiSplitGoods.getGrossVolume(), element + " - Gross Volume"));
                    siSplitGoodsList.add(siSplitGoods);
                }
            }
        }
        return siSplitGoodsList;
    }

    private SIHazardousPackingGroupCodeType getHazardousPackingGroupCode(PackingGroupCodeTypeValues pisiPackingGroupCode, String element) {
        return (pisiPackingGroupCode == null) ? null : getSIContractEnumByValue(SIHazardousPackingGroupCodeType.class, pisiPackingGroupCode.value(), element + " - Hazardous Packing Group Code");
    }

    private List<Contact> getHazardousContacts(PIHazardousGoodsContactsType pisiHazardousContacts, String element) {
        List<Contact> siHazardousContacts = null;
        if (pisiHazardousContacts != null && pisiHazardousContacts.getContact() != null) {
            siHazardousContacts = new ArrayList<>();
            PIHazardousGoodsContactType pisiHazardousContact = pisiHazardousContacts.getContact();
            Contact siHazardousContact = new Contact();
            siHazardousContact.setContactType(ContactType.EmergencyDangerousGoodsContact);
            siHazardousContact.setName(pisiHazardousContact.getName());
            siHazardousContact.setPhones(Lists.newArrayList(pisiHazardousContact.getPhone()));
            siHazardousContacts.add(siHazardousContact);
        }
        return siHazardousContacts;
    }

    private List<SIHazardousGoodsDetail> getHazardousGoodsDetails(PISIHazardousDetailsType pisiHazardousGoodsDetails, String element) {
        List<SIHazardousGoodsDetail> siHazardousGoodsDetails = null;
        if (pisiHazardousGoodsDetails != null && pisiHazardousGoodsDetails.getHazardousGoods() != null) {
            element += " - Hazardous Goods Details";
            siHazardousGoodsDetails = new ArrayList<>();
            for (PISIHazardousGoodsType pisiHazardousGoodsDetail : pisiHazardousGoodsDetails.getHazardousGoods()) {
                if (pisiHazardousGoodsDetail != null) {
                    SIHazardousGoodsDetail siHazardousGoodsDetail = new SIHazardousGoodsDetail();
                    siHazardousGoodsDetail.setImoClassCode(pisiHazardousGoodsDetail.getIMOClassCode());
                    siHazardousGoodsDetail.setImdgPageNumber(pisiHazardousGoodsDetail.getIMDGPageNumber());
                    siHazardousGoodsDetail.setPackingGroupCode(getHazardousPackingGroupCode(pisiHazardousGoodsDetail.getPackingGroupCode(), element));
                    if (pisiHazardousGoodsDetail.getUNDGNumber() != null) {
                        siHazardousGoodsDetail.setUndgNumber(pisiHazardousGoodsDetail.getUNDGNumber().intValue());
                    }
                    siHazardousGoodsDetail.setProperShippingName(Lists.newArrayList(pisiHazardousGoodsDetail.getProperShippingName()));
                    siHazardousGoodsDetail.setFlashPointTemperature(getTemperatureMeasurement(pisiHazardousGoodsDetail.getFlashpointTemperature(), element + " - Hazardous Flash Point"));
                    siHazardousGoodsDetail.setEmsNumber(pisiHazardousGoodsDetail.getEMSNumber());
                    siHazardousGoodsDetail.setPlacardInformation(pisiHazardousGoodsDetail.getPlacardInformation());
                    siHazardousGoodsDetail.setComments(pisiHazardousGoodsDetail.getHazardousGoodsComments());
                    siHazardousGoodsDetail.setContacts(getHazardousContacts((pisiHazardousGoodsDetail.getContacts()), element));
                    siHazardousGoodsDetails.add(siHazardousGoodsDetail);
                }
            }
        }
        return siHazardousGoodsDetails;
    }

    private SIExportDeclarationType getGoodsExportDeclarationType(PISIExportDecTypeValues pisiExportDeclarationType, String element) {
        return (pisiExportDeclarationType == null) ? null : getSIContractEnumByValue(SIExportDeclarationType.class, pisiExportDeclarationType.value(), element + " - Export Declaration Type");
    }

    private SIFilerType getManifestFiler(ManifestFilerTypeValues pisiManifestFilerType, String element) {
        return (pisiManifestFilerType == null) ? null : getSIContractEnumByValue(SIFilerType.class, pisiManifestFilerType.value(), element + " - Filer Type");
    }

    private List<SIManifestFilingDetail> getGoodsManifestFiling(PIGoodsComplianceDetailsType pisiGoodsManifestFilingDetails, String element) {
        if (pisiGoodsManifestFilingDetails != null) {
            element += " - Manifest Filing Details";
            return getManifestFilingDetails(pisiGoodsManifestFilingDetails.getManifestFilingStatus(), element);
        }
        return null;
    }

    private PartyRole getGoodsPartyRole(PISIGoodsPartyTypeValues pisiGoodsPartyRole, String element) {
        return (pisiGoodsPartyRole == null) ? null : getSIContractEnumByValue(PartyRole.class, pisiGoodsPartyRole.value().value(), element + " - Party Role Type");
    }

    private Address getGoodsPartyAddress(PISIUnstructuredAddressType pisiGoodsPartyAddress) {
        Address siGoodsPartyAddress = null;
        if (pisiGoodsPartyAddress != null) {
            siGoodsPartyAddress = new Address();
            setUnstructuredAddress(siGoodsPartyAddress, pisiGoodsPartyAddress);
        }
        return siGoodsPartyAddress;
    }

    private List<TransactionParty> getGoodsHouseBillParties(PISIGoodsPartiesType pisiGoodsHouseBillParties, String element) {
        List<TransactionParty> siGoodshouseBillParties = null;
        if (pisiGoodsHouseBillParties != null && pisiGoodsHouseBillParties.getParty() != null) {
            element += " - House Bill Parties";
            siGoodshouseBillParties = new ArrayList<>();
            for (PISIGoodsPartyType pisiGoodsParty : pisiGoodsHouseBillParties.getParty()) {
                if (pisiGoodsParty != null) {
                    TransactionParty siGoodsHouseBillParty = new TransactionParty();
                    siGoodsHouseBillParty.setRole(getGoodsPartyRole(pisiGoodsParty.getRole(), element));
                    siGoodsHouseBillParty.setPartyINTTRACompanyId(getPartyIdentifierValue(pisiGoodsParty.getPartyIdentifier(), element));

                    //Set Party name
                    switch (pisiGoodsParty.getPartyName() == null ? 0 : pisiGoodsParty.getPartyName().size()) {
                        case 2:
                            siGoodsHouseBillParty.setPartyName2(pisiGoodsParty.getPartyName().get(1));
                        case 1:
                            siGoodsHouseBillParty.setPartyName1(pisiGoodsParty.getPartyName().get(0));
                    }
                    siGoodsHouseBillParty.setAddress(getGoodsPartyAddress(pisiGoodsParty.getAddress()));
                    siGoodshouseBillParties.add(siGoodsHouseBillParty);
                }
            }
        }
        return siGoodshouseBillParties;
    }

    private SIGoodsDetail getGoodsDetails(PISIPackageDetailsType pisiPackageDetails,
                                          PISIGoodsHouseBillDetailsType pisiHouseBillDetails,
                                          SIPackageLevelType packageLevel,
                                          String element) {
        SIGoodsDetail siPackage = new SIGoodsDetail();
        siPackage.setPackageLevel(packageLevel);
        element += " Package Level "  + packageLevel.name();

        if (pisiPackageDetails != null) {
            siPackage.setPackageCount(pisiPackageDetails.getPackageCount());
            if (pisiPackageDetails.getPackageType() != null) {
                siPackage.setPackageTypeCode(pisiPackageDetails.getPackageType().getCode());
                siPackage.setPackageTypeDescription(pisiPackageDetails.getPackageType().getValue());
            }
            siPackage.setGoodsDescription(pisiPackageDetails.getGoodsDescription());
            siPackage.setClassifications(getGoodsClassifications(pisiPackageDetails.getGoodsClassification(), element));
            siPackage.setGrossWeight(getWeightMeasurement(pisiPackageDetails.getGoodsGrossWeight(), element + " - Gross Weight"));
            siPackage.setGrossVolume(getVolumeMeasurement(pisiPackageDetails.getGoodsGrossVolume(), element + " - Gross Volume"));
            siPackage.setReferences(getGoodsReferences(pisiPackageDetails.getGoodsReferences(), element));
            siPackage.setMarks(getPackageMarks(pisiPackageDetails.getPackageMarks()));
            siPackage.setSplitGoods(getSplitGoods(pisiPackageDetails.getSplitGoodsDetails(), element));
            siPackage.setHazardousDetails(getHazardousGoodsDetails(pisiPackageDetails.getHazardousDetails(), element));
            siPackage.setExportDeclarationType(getGoodsExportDeclarationType(pisiPackageDetails.getExportDeclarationType(), element));
        }

        if (pisiHouseBillDetails != null) {
            SIHouseBillDetail siHouseBillDetail = new SIHouseBillDetail();
            siHouseBillDetail.setHouseBillNumber(pisiHouseBillDetails.getHouseBillNumber());
            siHouseBillDetail.setCarrierBookingNumber(pisiHouseBillDetails.getCarrierBookingNumber());
            siHouseBillDetail.setManifestFilingDetails(getGoodsManifestFiling(pisiHouseBillDetails.getComplianceDetails(), element));
            siHouseBillDetail.setParties(getGoodsHouseBillParties(pisiHouseBillDetails.getGoodsParties(), element));
            siPackage.setHouseBillDetail(siHouseBillDetail);
        }

        return siPackage;
    }

    private List<SIGoodsDetail> getInnerInnerPackages(List<PISIInnerInnerPackageType> psisInnerInnerPackageTypes, String element) {
        List<SIGoodsDetail> siInnerInnerPackages = null;
        if (psisInnerInnerPackageTypes != null) {
            siInnerInnerPackages = new ArrayList<>();
            for (PISIInnerInnerPackageType pisiInnerInnerPackage : psisInnerInnerPackageTypes) {
                if (pisiInnerInnerPackage != null) {
                    SIGoodsDetail siInnerPackage = getGoodsDetails(pisiInnerInnerPackage.getPackageDetails(), pisiInnerInnerPackage.getHouseBillDetails(), SIPackageLevelType.INNER_INNER, element);
                    siInnerInnerPackages.add(siInnerPackage);
                }
            }
        }
        return siInnerInnerPackages;
    }

    private List<SIGoodsDetail> getInnerPackages(List<PISIInnerPackageType> psisInnerPackageTypes, String element) {
        List<SIGoodsDetail> siInnerPackages = null;
        if (psisInnerPackageTypes != null) {
            siInnerPackages = new ArrayList<>();
            for (PISIInnerPackageType pisiInnerPackage : psisInnerPackageTypes) {
                if (pisiInnerPackage != null) {
                    SIGoodsDetail siInnerPackage = getGoodsDetails(pisiInnerPackage.getPackageDetails(), pisiInnerPackage.getHouseBillDetails(), SIPackageLevelType.INNER, element);
                    siInnerPackage.setInnerGoodsDetails(getInnerInnerPackages(pisiInnerPackage.getInnerInnerPackage(), element));
                    siInnerPackages.add(siInnerPackage);
                }
            }
        }
        return siInnerPackages;
    }

    private void setCargo(SIContract siContract, PISICargoType pisiCargoType) {
        if (pisiCargoType != null && pisiCargoType.getCargoLine() != null) {
            List<SICargo> siCargoList = new ArrayList<>();
            for (PISICargoType.CargoLine pisiCargo : pisiCargoType.getCargoLine()) {
                if (pisiCargo != null) {
                    SICargo siCargo = new SICargo();
                    siCargo.setLineNumber(pisiCargo.getLineNumber());
                    PISIOuterPackageType pisiOuterPackge = pisiCargo.getOuterPackage();
                    if (pisiOuterPackge != null) {
                        String element = String.format(CARGO_LINE_ERROR_PREFIX, siCargo.getLineNumber());
                        SIGoodsDetail siOuterPackage = getGoodsDetails(pisiOuterPackge.getPackageDetails(), pisiOuterPackge.getHouseBillDetails(), SIPackageLevelType.OUTER, element);
                        siOuterPackage.setInnerGoodsDetails(getInnerPackages(pisiOuterPackge.getInnerPackage(), element));
                        siCargo.setGoodsDetails(siOuterPackage);
                    }
                    siCargoList.add(siCargo);
                }
            }
            siContract.setCargo(siCargoList);
        }
    }

    private EquipmentSizeCodeType getEquipmentSizeCodeType(PIEquipmentCodeType pisiEquipmentCodeType, String element) {
        return (pisiEquipmentCodeType == null || pisiEquipmentCodeType.getType() == null) ? null : getSIContractEnumByValue(EquipmentSizeCodeType.class, pisiEquipmentCodeType.getType().value(), element + " - Equipment Size Code Type");
    }

    private String getEquipmentSizeCode(PIEquipmentCodeType pisiEquipmentCodeType) {
        return (pisiEquipmentCodeType == null) ? null : pisiEquipmentCodeType.getValue();
    }

    private List<String> getEquipmentComments(PISIEquipmentType.Comments pisiEquipmentComments, String element) {
        List<String> comments = null;
        if (pisiEquipmentComments != null && pisiEquipmentComments.getComment() != null) {
            comments = new ArrayList<>();
            for ( PISIEquipmentCommentType comment : pisiEquipmentComments.getComment()) {
                if (PISIEquipmentCommentTypeValues.EQUIPMENT_COMMENTS == comment.getType()) {
                    comments.add(comment.getValue());
                }
            }
        }
        return comments;
    }

    private EquipmentSize getEquipmentSizeType(PIEquipmentTypeType pisiEquipmentSizeType, String element) {
        EquipmentSize siEquipmentSize = null;
        if (pisiEquipmentSizeType != null) {
            siEquipmentSize = new EquipmentSize();
            siEquipmentSize.setEquipmentSizeCodeType(getEquipmentSizeCodeType(pisiEquipmentSizeType.getCode(), element));
            siEquipmentSize.setEquipmentSizeCode(getEquipmentSizeCode(pisiEquipmentSizeType.getCode()));
            siEquipmentSize.setDescription(Lists.newArrayList(pisiEquipmentSizeType.getDescription()));
        }
        return siEquipmentSize;
    }

    private SIContainerSupplierType getEquipmentContainerSupplier(EquipmentSupplierTypeValues pisiEquipmentSupplierType, String element) {
        return (pisiEquipmentSupplierType == null) ? null : getSIContractEnumByValue(SIContainerSupplierType.class, pisiEquipmentSupplierType.value(), element + " - Equipment Supplier Type");
    }

    private SIReferenceType getEquipmentReferenceType(PISIEquipmentRefTypeValues pisiEquipmentReferenceType, String element) {
        return (pisiEquipmentReferenceType == null) ? null : getSIContractEnumByValue(SIReferenceType.class, pisiEquipmentReferenceType.value().value(), element + " - Reference Type");
    }

    private List<SIReference> getEquipmentReferences(PISIEquipmentType.EquipmentReferences pisiEquipmentReferences, String element) {
        List<SIReference> siEquipmentReferences = null;
        if (pisiEquipmentReferences != null && pisiEquipmentReferences.getReference() != null) {
            siEquipmentReferences = new ArrayList<>();
            for (PISIEquipmentReferenceType pisiEquipmentReference : pisiEquipmentReferences.getReference()) {
                if (pisiEquipmentReference != null) {
                    SIReference siEquipmentReference = new SIReference();
                    siEquipmentReference.setReferenceType( getEquipmentReferenceType(pisiEquipmentReference.getType(), element));
                    siEquipmentReference.setReferenceValue(pisiEquipmentReference.getValue());
                    siEquipmentReferences.add(siEquipmentReference);
                }
            }
        }
        return siEquipmentReferences;
    }

    private SISealType getEquipmentSealType(SealingPartyTypeValues pisiEquipmentSealType, String element) {
        return (pisiEquipmentSealType == null) ? null : getSIContractEnumByValue(SISealType.class, pisiEquipmentSealType.value(), element + " - Seal Type");
    }

    private List<SISeal> getEquipmentSeals(PISIEquipmentType.EquipmentSeals pisiEquipmentSeals, String element) {
        List<SISeal> siEquipmentSeals = null;
        if (pisiEquipmentSeals != null && pisiEquipmentSeals.getEquipmentSeal() != null) {
            siEquipmentSeals = new ArrayList<>();
            for (PIEquipmentSealType pisiEquipmentSeal : pisiEquipmentSeals.getEquipmentSeal()) {
                if (pisiEquipmentSeal != null) {
                    SISeal siEquipmentSeal = new SISeal();
                    siEquipmentSeal.setSealType(getEquipmentSealType(pisiEquipmentSeal.getSealingParty(), element));
                    siEquipmentSeal.setValue(pisiEquipmentSeal.getValue());
                    siEquipmentSeals.add(siEquipmentSeal);
                }
            }
        }
        return siEquipmentSeals;
    }

    private LocationType getEquipmentLocationType(PISIEquipmentLocTypeValues pisiEquipmentLocationType, String element) {
        return (pisiEquipmentLocationType == null) ? null : getSIContractEnumByValue(LocationType.class, pisiEquipmentLocationType.value().value(), element + " - Location Type");
    }

    private List<Location> getEquipmentLocations(PISIEquipmentType.EquipmentLocations pisiEquipmentLocations, String element) {
        List<Location> siEquipmentLocations = null;
        if (pisiEquipmentLocations != null && pisiEquipmentLocations.getLocation() != null) {
            PISIEquipmentLocationType pisiEquipmentLocationType = pisiEquipmentLocations.getLocation();
            siEquipmentLocations = new ArrayList<>();
            Location siEquipmentLocation = new Location();
            siEquipmentLocation.setLocationType(getEquipmentLocationType(pisiEquipmentLocationType.getLocationType(), element));

            PIShortLocationCCType pisiEquipmentLocationDetails = pisiEquipmentLocationType.getLocation();
            if (pisiEquipmentLocationDetails != null) {
                siEquipmentLocation.setIdentifierType(getLocationIdentifierType(pisiEquipmentLocationDetails.getLocationIdentifier(), element));
                siEquipmentLocation.setIdentifierValue(getLocationIdentifierValue(pisiEquipmentLocationDetails.getLocationIdentifier()));
                siEquipmentLocation.setCountry(getCountryByCode(pisiEquipmentLocationDetails.getCountry(), element));
                siEquipmentLocation.setCity(pisiEquipmentLocationDetails.getCity());
                siEquipmentLocation.setLocationSystemLiteral(pisiEquipmentLocationDetails.getLocationSystemLiteral());
            }
            siEquipmentLocations.add(siEquipmentLocation);
        }
        return siEquipmentLocations;
    }

    private Boolean getReeferStatus(IndicatorTypeValues pisiReeferStatus, String element) {
        Boolean siReeferStatus = null;
        if (pisiReeferStatus != null) {
            if (IndicatorTypeValues.TRUE == pisiReeferStatus) {
                siReeferStatus = true;
            } else if (IndicatorTypeValues.FALSE == pisiReeferStatus) {
                siReeferStatus = false;
            } else {
                throw new SIContractMappingException(String.format("Partner Integrator SI '%s' has an invalid value '%s'", element, pisiReeferStatus));
            }
        }
        return siReeferStatus;
    }

    private SIReeferDetail getReeferDetails(PISIReeferDetailsType pisiReeferDetailsType, String element) {
        SIReeferDetail siReeferDetail = null;
        if (pisiReeferDetailsType != null) {
            siReeferDetail = new SIReeferDetail();
            siReeferDetail.setAirFlow(getAirFlowMeasurement(pisiReeferDetailsType.getAirFlow(), element + " - Reefer Air Flow"));
            siReeferDetail.setTemperature(getTemperatureMeasurement(pisiReeferDetailsType.getTemperature(), "Reefer Temperature"));
            siReeferDetail.setTemperatureControlInstructions(pisiReeferDetailsType.getTemperatureControlInstructions());
            siReeferDetail.setInactive(getReeferStatus(pisiReeferDetailsType.getInactiveReeferIndicator(), element + " - Reefer Status Indicator"));
        }
        return siReeferDetail;
    }

    private void setEquipment(SIContract siContract, PISIEquipmentsType pisiEquipmentsType) {
        if (pisiEquipmentsType != null && pisiEquipmentsType.getEquipment() != null) {
            List<SIEquipment> siEquipmentList = new ArrayList<>();
            for (PISIEquipmentType pisiEquipment : pisiEquipmentsType.getEquipment()) {
                if (pisiEquipment != null) {
                    String element = "Equipment Identifier " + pisiEquipment.getEquipmentIdentifier();
                    SIEquipment siEquipment = new SIEquipment();
                    siEquipment.setEquipmentIdentifier(pisiEquipment.getEquipmentIdentifier());
                    siEquipment.setEquipmentSizeType(getEquipmentSizeType(pisiEquipment.getEquipmentSizeType(), element));
                    siEquipment.setComments(getEquipmentComments(pisiEquipment.getComments(), element));
                    siEquipment.setContainerSupplier(getEquipmentContainerSupplier(pisiEquipment.getEquipmentSupplier(), element));
                    siEquipment.setTareWeight(getWeightMeasurement(pisiEquipment.getEquipmentTareWeight(), element + " - Tare Weight"));
                    siEquipment.setGrossWeight(getWeightMeasurement(pisiEquipment.getEquipmentGrossWeight(), element + " - Gross Weight"));
                    siEquipment.setGrossVolume(getVolumeMeasurement(pisiEquipment.getEquipmentGrossVolume(), element + " - Gross Volume"));
                    siEquipment.setReferences(getEquipmentReferences(pisiEquipment.getEquipmentReferences(), element));
                    siEquipment.setSeals(getEquipmentSeals(pisiEquipment.getEquipmentSeals(), element));
                    siEquipment.setLocations(getEquipmentLocations(pisiEquipment.getEquipmentLocations(), element));
                    siEquipment.setReeferDetail(getReeferDetails(pisiEquipment.getReeferDetails(), element));
                    siEquipmentList.add(siEquipment);
                }
            }
            siContract.setEquipment(siEquipmentList);
        }
    }

    private void setDataSource(SIContract siContract, String dataSource) {
        if (StringUtils.isNotBlank(dataSource)) {
            siContract.setDataSource(getSIContractEnumByValue(DataSource.class, dataSource, "data source"));
        }
    }

    private void setShipmentId(SIContract siContract, String shipmentId) {
        siContract.setShipmentId(shipmentId);
    }

    private void setIssueDate(SIContract siContract, CSIReportDetails reportDetails) {
        if (StringUtils.isNotBlank(reportDetails.getIssueDatetime()) && StringUtils.isNotBlank(reportDetails.getIssueDatetimeFormat())) {
            DateFormat dateFormat = getSIContractEnumByValue(DateFormat.class, reportDetails.getIssueDatetimeFormat(), "Issue Date");
            siContract.setIssueDatetime(new Date(reportDetails.getIssueDatetime(), dateFormat));
        }
    }

    private void setAdditionalDetails(SIContract siContract, CSIReportDetails reportDetails) {
        SIAdditionalDetails additionalDetails = new SIAdditionalDetails();
        additionalDetails.setRoutingInstructions(reportDetails.getRoutingInstructions());
        additionalDetails.setCreationMethod(reportDetails.getCreationMethod());
        additionalDetails.setProductVersion(reportDetails.getProductVersion());
        additionalDetails.setTransactionFormat(reportDetails.getTransactionFormat());
        additionalDetails.setTransactionFormatVersion(reportDetails.getTransactionFormatVersion());
        additionalDetails.setTransactionVersion(reportDetails.getTransactionVersion());

        CSISubscriptionDetail csiSubscriptionDetail = reportDetails.getCsiSubscriptionDetail();
        if (csiSubscriptionDetail != null) {
            SISubscriptionDetail subscriptionDetail = new SISubscriptionDetail();
            subscriptionDetail.setId(csiSubscriptionDetail.getId());
            subscriptionDetail.setInttraCompanyId(csiSubscriptionDetail.getInttraCompanyId());
            subscriptionDetail.setInttraCompanyName(csiSubscriptionDetail.getInttraCompanyName());
            subscriptionDetail.setSenderDetail(csiSubscriptionDetail.getSenderDetail());
            subscriptionDetail.setSenderEdiId(csiSubscriptionDetail.getSenderEdiId());

            additionalDetails.setSubscriptionDetail(subscriptionDetail);
        }
        
        siContract.setAdditionalDetails(additionalDetails);
    }

    public SIContract buildContract(ExportSIPartInt exportSIPartInt, ValidateSI validateSI, CSIBuilderVO csiBuilderVO) throws Exception {
        if (exportSIPartInt == null) {
            throw new IllegalArgumentException("ExportSIPartInt is required");
        }
        if (exportSIPartInt.getTransactions() == null) {
            throw new IllegalArgumentException("Transactions object (ExportSIPartInt.getTransactions()) is missing");
        }
        if (exportSIPartInt.getTransactions().getTransaction() == null) {
            throw new IllegalArgumentException("Transaction object (ExportSIPartInt.getTransactions().getTransaction()) is missing");
        }

        PISIContentType content = exportSIPartInt.getTransactions().getTransaction().getContent();
        if (content == null) {
            throw new IllegalArgumentException("Content object (ExportSIPartInt.getTransactions().getTransaction().getContent()) is missing");
        }

        PISIPropertiesType properties = content.getProperties();
        if (properties == null) {
            throw new IllegalArgumentException("Properties object (ExportSIPartInt.getTransactions().getTransaction().getContent().getProperties()) is missing");
        }

        PISIDetailsType details = content.getDetails();
        if (details == null) {
            throw new IllegalArgumentException("Details object (ExportSIPartInt.getTransactions().getTransaction().getContent().getDetails()) is missing");
        }

        if (validateSI == null ) {
            throw new IllegalArgumentException("ValidateSI is required");
        } else if (validateSI.getIPayloadBody() == null) {
            throw new IllegalArgumentException("Missing ValidateSI.PayloadBody");
        } else if (validateSI.getIPayloadBody().getTransactions() == null) {
            throw new IllegalArgumentException("Missing ValidateSI.PayloadBody.Transactions");
        } else if (validateSI.getIPayloadBody().getTransactions().getTransaction() == null ||
                validateSI.getIPayloadBody().getTransactions().getTransaction().isEmpty()) {
            throw new IllegalArgumentException("Missing ValidateSI.PayloadBody.Transactions.Transaction");
        }

        if (csiBuilderVO == null || csiBuilderVO.getReportDetails() == null) {
            throw new IllegalArgumentException("Missing report details");
        }

        ValidateSITransactionType siTransactionType = validateSI.getIPayloadBody().getTransactions().getTransaction().get(0);
        if (siTransactionType == null) {
            throw new IllegalArgumentException("Missing ValidateSI.PayloadBody.Transactions.Transaction.get(0)");
        }

        SIContract siContract = new SIContract();
        setSiType(siContract, properties.getSIType());
        setIdentifiers(siContract, properties.getSITransactionIdentifiers());
        setSequence(siContract, properties.getSITransactionSequence());
        setSiStateType(siContract, properties.getSITransactionState());
        setSIContractDates(siContract, properties.getSITransactionDate());
        setComments(siContract, properties.getComments());
        setSiControlTotal(siContract, properties.getControlTotals());
        setMoveType(siContract, properties.getMoveType());
        setServiceType(siContract, properties.getServiceType());
        setTransactionLocations(siContract, properties.getLocations());
        setCharges(siContract, properties.getCharges());
        setShipmentDeclaredValue(siContract, properties.getAmounts());
        setComplianceDetails(siContract, properties.getComplianceDetails());
        setSiBillOfLadingClauses(siContract, properties.getBLClauses());
        setReferences(siContract, details.getReferences());
        setParties(siContract, details.getParties());
        setTransport(siContract, details.getTransport());
        setCargo(siContract, details.getCargo());
        setEquipment(siContract, details.getEquipments());

        setChannel(siContract, siTransactionType);

        setDataSource(siContract, csiBuilderVO.getReportDetails().getDataSource());
        setShipmentId(siContract, csiBuilderVO.getReportDetails().getShipmentId());
        setIssueDate(siContract, csiBuilderVO.getReportDetails());
        setAdditionalDetails(siContract, csiBuilderVO.getReportDetails());

        return siContract;
    }

    public String buildContractAsString(ExportSIPartInt exportSIPartInt, ValidateSI validateSI, CSIBuilderVO csiBuilderVO) throws Exception {
        SIContract siContract = buildContract(exportSIPartInt, validateSI, csiBuilderVO);
        return OBJECT_MAPPER.writeValueAsString(siContract);
    }

}
