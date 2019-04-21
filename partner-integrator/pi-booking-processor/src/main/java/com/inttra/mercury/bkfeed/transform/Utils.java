package com.inttra.mercury.bkfeed.transform;

import com.google.common.base.Strings;
import com.inttra.mercury.bkfeed.vo.CBookingVO;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.Country;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Common.Artifacts.Volume;
import com.inttra.mercury.booking.model.Common.Artifacts.Weight;
import com.inttra.mercury.booking.model.Common.Types.ContactType;
import com.inttra.mercury.booking.model.Common.Types.CountryCodeType;
import com.inttra.mercury.booking.model.Common.Types.DateFormat;
import com.inttra.mercury.booking.model.Common.Types.VolumeType;
import com.inttra.mercury.booking.model.Common.Types.WeightType;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.MoveType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.ServiceType;
import com.inttra.mercury.common.schema.visibility.core.v1.IndicatorTypeValues;
import com.inttra.mercury.common.schema.visibility.core.v1.MoveTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportBCPartInt;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportBRPartInt;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCContentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBCPropertiesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBKLocationType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRContentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIBRPropertiesType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIContactType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIContactTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PICountryType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIHdrDateDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISIHdrDateTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PISOServiceTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PITransactionIdentifierTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PITransactionIdentifiersType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIVolumeType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIWeightType;

import java.util.List;
import java.util.Objects;

public class Utils {

    public static BookingState getBookingState(ExportBRPartInt exportBRPartInt) {

        if(exportBRPartInt.getTransactions() != null && exportBRPartInt.getTransactions().getTransaction() != null
                && exportBRPartInt.getTransactions().getTransaction().getContent() != null) {
            PIBRContentType content = exportBRPartInt.getTransactions().getTransaction().getContent();
            if (content.getProperties() != null) {
                PIBRPropertiesType properties = content.getProperties();
                switch (properties.getBRTransactionState()) {
                    case BOOKING_REQUEST:
                        return BookingState.REQUEST;

                    case BOOKING_AMENDMENT:
                        return BookingState.AMEND;

                    case BOOKING_CANCELLATION:
                        return BookingState.CANCEL;

                        default:
                            return null;
                }
            }

        }

        return null;
    }

    public static BookingState getBookingState(ExportBCPartInt exportBCPartInt) {
        if(exportBCPartInt.getTransactions() != null && exportBCPartInt.getTransactions().getTransaction() != null
                && exportBCPartInt.getTransactions().getTransaction().getContent() != null) {
            PIBCContentType content = exportBCPartInt.getTransactions().getTransaction().getContent();
            if (content.getProperties() != null) {
                PIBCPropertiesType properties = content.getProperties();
                switch (properties.getBCTransactionState()) {
                    case BOOKING_CONFIRMATION:
                        return BookingState.CONFIRM;

                    case BOOKING_PENDING:
                        return BookingState.PENDING;

                    case BOOKING_DECLINATION:
                        return BookingState.DECLINE;

                    case BOOKING_REPLACE:
                        return BookingState.REPLACE;

                    default:
                        return null;
                }
            }

        }

        return null;
    }

    public static BookingState getBookingState(CBookingVO bookingVO) {
        switch (bookingVO.getProceesorType()) {
            case BOOKING_CUSTOMER:
                ExportBRPartInt exportBRPartInt = (ExportBRPartInt) bookingVO.getPartnerObj();
                return getBookingState(exportBRPartInt);

            case BOOKING_CARRIER:
                ExportBCPartInt exportBCPartInt = (ExportBCPartInt) bookingVO.getPartnerObj();
                return getBookingState(exportBCPartInt);

            default:
                return null;

        }
    }

    public static String getInttraReferenceNumber(List<PITransactionIdentifiersType> transactionIdentifiers) {
        if(transactionIdentifiers != null && !transactionIdentifiers.isEmpty())  {
            return transactionIdentifiers.stream().filter(identifier -> PITransactionIdentifierTypeValues.INTTRA_REFERENCE.equals(identifier.getType()))
                    .filter(Objects::nonNull).map(PITransactionIdentifiersType::getValue).findFirst().orElse("");
        }

        return null;
    }

    public static String getCurrentVersionIdentifier(List<PITransactionIdentifiersType> transactionIdentifiers) {
        if(transactionIdentifiers != null && !transactionIdentifiers.isEmpty())  {
            return transactionIdentifiers.stream().filter(identifier -> PITransactionIdentifierTypeValues.CURRENT_VERSION_IDENTIFIER.equals(identifier.getType()))
                    .filter(Objects::nonNull).map(PITransactionIdentifiersType::getValue).findFirst().orElse("");
        }

        return null;
    }

    public static Date getBookingDate(List<PIHdrDateDetailsType> transactionDateList, PISIHdrDateTypeValues dateType) {
        if(transactionDateList != null && !transactionDateList.isEmpty()) {
            return transactionDateList.stream().filter(date -> dateType.equals(date.getType())).filter(Objects::nonNull)
                    .map(date -> Date.builder().dateValue(date.getValue()).dateFormat(DateFormat.valueOf(date.getFormat().value())).build())
                    .findFirst().orElse(null);
        }

        return null;
    }

    public static Contact getTransactionContact(PIContactType piContact) {
        if(piContact != null) {
            return Contact.builder()
                    .name(Strings.nullToEmpty(piContact.getName()))
                    .contactType(getContactType(piContact.getType()))
                    .phones(piContact.getCommunicationDetails() != null ? piContact.getCommunicationDetails().getPhone() : null)
                    .emails(piContact.getCommunicationDetails() != null ? piContact.getCommunicationDetails().getEmail() : null)
                    .faxes(piContact.getCommunicationDetails() != null ? piContact.getCommunicationDetails().getFax() : null)
                    .build();
        }

        return null;

    }

    private static ContactType getContactType(PIContactTypeValues contactTypeValue) {
        if(contactTypeValue != null) {
            switch (contactTypeValue) {
                case INFORMATION_CONTACT:
                    return ContactType.InformationContact;

                case ALTERNATE_CONTACT:
                    return ContactType.AlternateContact;

                case NOTIFICATION_CONTACT:
                    return ContactType.NotificationContact;

                    default:
                        return null;
            }
        }

        return null;
    }

    public static Location getPartialLocation(PIBKLocationType pibkLocation) {
        if(pibkLocation != null && pibkLocation.getLocationIdentifier() != null) {
            return Location.builder()
                    .identifierValue(pibkLocation.getLocationIdentifier().getValue())
                    .identifierType(LocationIdentifierType.valueOf(pibkLocation.getLocationIdentifier().getType().value()))
                    .city(pibkLocation.getCity())
                    .subdivision(pibkLocation.getSubDivision())
                    .locationSystemLiteral(pibkLocation.getLocationSystemLiteral())
                    .country(getCountry(pibkLocation.getCountry()))
                    .build();
        }
        return null;
    }

    private static Country getCountry(PICountryType piCountry) {
        if(piCountry != null) {
            return Country.builder()
                    .countryName(piCountry.getName())
                    .countryCodeType(CountryCodeType.ISO)
                    .countryCodeValue(piCountry.getCode() != null ? piCountry.getCode().getValue() : null)
                    .build();
        }
        return null;
    }

    public static Volume getVolume(PIVolumeType piVolume) {
        if(piVolume  != null) {
            return Volume.builder()
                    .volumeValue(piVolume.getValue().toPlainString())
                    .volumeType(VolumeType.valueOf(piVolume.getUOM().value()))
                    .build();
        }
        return null;
    }

    public static Weight getWeight(PIWeightType piWeight) {
        if(piWeight != null) {
            return Weight.builder()
                    .weightValue(piWeight.getValue().toPlainString())
                    .weightType(WeightType.valueOf(piWeight.getUOM().value()))
                    .build();
        }
        return null;
    }

    public static Boolean getBooleanFromIndicatorValues(IndicatorTypeValues indicatorTypeValues) {
        if(indicatorTypeValues != null) {
            return Boolean.valueOf(indicatorTypeValues.toString().toLowerCase());
        }
        return null;
    }

    public static MoveType getMoveType(MoveTypeValues moveTypeValues) {
        if(moveTypeValues != null) {
            switch (moveTypeValues)  {
                case DOOR_TO_DOOR:
                    return MoveType.DoorToDoor;
                case DOOR_TO_PORT:
                    return MoveType.DoorToPort;
                case PORT_TO_DOOR:
                    return MoveType.PortToDoor;
                case PORT_TO_PORT:
                    return MoveType.PortToPort;
                    default:
                        return null;
            }
        }
        return null;
    }

    public static ServiceType getServiceType(PISOServiceTypeValues serviceTypeValues) {
        if(serviceTypeValues != null) {
            switch (serviceTypeValues) {
                case FCLFCL:
                    return ServiceType.FCLFCL;

                case LCLLCL:
                    return ServiceType.FCLLCL;

                    default:
                        return null;
            }
        }
        return null;
    }
}
