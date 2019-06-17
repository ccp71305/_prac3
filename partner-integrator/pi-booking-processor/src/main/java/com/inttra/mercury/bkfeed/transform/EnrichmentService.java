package com.inttra.mercury.bkfeed.transform;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.bkfeed.service.PartyLocator;
import com.inttra.mercury.booking.model.Common.Artifacts.Charge;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Artifacts.TransportLeg;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Types.EquipmentSizeCodeType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType;
import com.inttra.mercury.booking.networkservices.geography.model.Country;
import com.inttra.mercury.booking.networkservices.geography.model.CountryIdentifierType;
import com.inttra.mercury.booking.networkservices.geography.model.Geography;
import com.inttra.mercury.booking.networkservices.referencedata.model.ContainerType;
import com.inttra.mercury.booking.networkservices.referencedata.model.PackageType;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.common.networkservices.geography.GeographyService;
import com.inttra.mercury.common.networkservices.referencedata.ReferenceDataService;
import com.inttra.mercury.common.networkservices.referencedata.model.PackageTypeCodeType;
import com.inttra.mercury.util.JsonSupport;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

public class EnrichmentService {

    private GeographyService geographyService;
    private ReferenceDataService referenceDataService;
    private PartyLocator partyLocator;

    private static final String INTTRA_ALIAS_OWNER = "1000";

    @Inject
    public EnrichmentService(GeographyService geographyService, ReferenceDataService referenceDataService, PartyLocator partyLocator) {
        this.geographyService = geographyService;
        this.referenceDataService = referenceDataService;
        this.partyLocator = partyLocator;
    }

    public EnrichedAttributes getEnrichedAttributes(Contract messageContract) {
        EnrichedAttributes enrichedAttributes = new EnrichedAttributes();
        enrichedAttributes.setBookingWithMigratedParties(false); // Todo : Needs validation
        enrichedAttributes.setTransactionPartyList(getResolvedParties(messageContract));
        enrichedAttributes.setTransactionLocationInfoList(getEnrichedLocationsForContract(messageContract));
        enrichedAttributes.setContainerTypeList(collectContainerTypes(messageContract)); //Todo: Needs Update;
        enrichedAttributes.setPackageTypeList(collectPackageTypes(messageContract)); // Todo: Needs Update.

        return enrichedAttributes;
    }

    private List<TransactionParty> getResolvedParties(Contract messageContract) {
        TransactionParty bookerParty;
        TransactionParty carrierParty;
        TransactionParty resolvedOwnerParty;

        if (messageContract.getBookingStateValue().isCarrierStatus()) {
            // Carrier Validation
            carrierParty = partyLocator.resolveParty(messageContract.getCarrier(), INTTRA_ALIAS_OWNER);
            resolvedOwnerParty = carrierParty;

        } else {
            // Booker & Carrier Validation with Booker as Owner
            bookerParty = partyLocator.resolveParty(messageContract.getBooker(), INTTRA_ALIAS_OWNER);
            carrierParty = partyLocator.resolveParty(messageContract.getCarrier(), bookerParty.getPartyId());
            resolvedOwnerParty = bookerParty;
        }

        List<TransactionParty> resolvedParties = messageContract.getParties().stream()
                .filter(p -> p != null && p.calcPartyRole() != null && p.calcPartyRole() != resolvedOwnerParty.calcPartyRole())
                .map(p -> partyLocator.resolveParty(p, resolvedOwnerParty.getPartyId()))
                .filter(p -> p != null && p.getPartyId() != null)
                .collect(Collectors.toList());
        resolvedParties.add(resolvedOwnerParty);

        //Get HaulageParty
        messageContract.calcEquipment().stream().filter(Objects::nonNull)
                .forEach(equipment -> {
                    if (equipment.getHaulage() != null && equipment.getHaulage().getPoints() != null) {
                        equipment.getHaulage().getPoints().stream().filter(Objects::nonNull)
                                .forEach(haulagePoint -> {
                                    TransactionParty resolvedParty = partyLocator.resolveParty(haulagePoint.getHaulageParty(), resolvedOwnerParty.getPartyId());
                                    if (resolvedParty != null && !Strings.isNullOrEmpty(resolvedParty.getPartyId())) {
                                        resolvedParties.add(resolvedParty);
                                    }
                                });
                    }
                });
        return resolvedParties.stream().filter(Objects::nonNull).collect(Collectors.toList());
    }

    private List<LocationAdditionalInfo> getEnrichedLocationsForContract(Contract messageContract) {
        List<LocationAdditionalInfo> locationAdditionalInfos = new ArrayList<>();

        // enrich header locations.
        if(messageContract.getTransactionLocations() != null) {
            locationAdditionalInfos.addAll(messageContract.getTransactionLocations().stream()
                    .filter(Objects::nonNull).map(this::getEnrichedLocation)
                    .filter(Objects::nonNull).collect(Collectors.toList()));
        }


        // enrich leg locations.
        locationAdditionalInfos.addAll(messageContract.calcTrasnportLegs().stream().filter(Objects::nonNull)
                .map(TransportLeg::getStartLocation).filter(Objects::nonNull)
                .map(startLocation -> getEnrichedLocation(startLocation))
                .filter(Objects::nonNull).collect(Collectors.toList()));

        locationAdditionalInfos.addAll(messageContract.calcTrasnportLegs().stream().filter(Objects::nonNull)
                .map(TransportLeg::getEndLocation).filter(Objects::nonNull)
                .map(endLocation -> getEnrichedLocation(endLocation))
                .filter(Objects::nonNull).collect(Collectors.toList()));


        // enrich chargelocations
        if(messageContract.getTransactionParties() != null) {
            locationAdditionalInfos.addAll(messageContract.getTransactionParties().stream().filter(Objects::nonNull).map(TransactionParty::getCharges).filter(Objects::nonNull)
                    .flatMap(List::stream).map(Charge::getChargeLocation).filter(Objects::nonNull).map(this::getEnrichedLocation)
                    .filter(Objects::nonNull).collect(Collectors.toList()));
        }

        return locationAdditionalInfos;

    }


    private LocationAdditionalInfo getEnrichedLocation(Location location) {
        if(location != null) {
            Geography geography = null;
            Country country = null;
            String countryCode = null;
            geography = getGeography(location);
            if(geography != null) {
                country = getCountry(geography.getCountryId());
                countryCode = getCountryCodeFromCountry(country);
                geography.setCountryCode(countryCode);
            }
            return new LocationAdditionalInfo(location.getLocationType(), geography, country, location.getIdentifierValue(), countryCode, location.getIdentifierType());
        }
        return null;
    }

    private Geography getGeography(Location location) {
        if(location != null) {
            com.inttra.mercury.common.networkservices.geography.model.Geography geography = null;
            if (location.getIdentifierType() != null && !StringUtils.isEmpty(location.getIdentifierValue())
                    && location.getIdentifierType().equals(LocationIdentifierType.UNLOC)) {
                geography = geographyService.getByLocationCode(location.getIdentifierValue()).orElse(null);
            }
            return getFromBookingClass(geography, Geography.class);
        }
        return null;
    }

    private Country getCountry(int countryId) {
        com.inttra.mercury.common.networkservices.geography.model.Country country = geographyService.getCountryById(countryId).orElse(null);
        return getFromBookingClass(country, Country.class);
    }

    private String getCountryCodeFromCountry(Country country) {
            if(country != null && country.getIdentifiers() != null) {
                String countryCode =  country.getIdentifiers().stream().filter(x -> CountryIdentifierType.ISOAlpha2.equals(x.getType()))
                        .map(x -> x.getValue()).findFirst().orElse("");
                return countryCode;
            }
        return null;
    }

    private List<PackageType> collectPackageTypes(Contract contract) {

       List<String> packageValueTypeValueList = new ArrayList<>();

        contract.calcPackageDetails().stream().filter(Objects::nonNull).forEach(pkg -> {
            if(pkg.getPackageType() != null) {
                switch (pkg.getPackageType()) {
                    case OUTER:
                    case SINGLELINE:
                        packageValueTypeValueList.add(pkg.getTypeValue());
                        break;

                    case INNER:
                        packageValueTypeValueList.add(pkg.getInTypeValue());
                        break;

                    case INNERINNER:
                        packageValueTypeValueList.add(pkg.getInInTypeValue());
                        break;

                        default:
                            break;
                }
            }
        });

        return packageValueTypeValueList.stream()
                .filter(entry -> !Strings.isNullOrEmpty(entry))
                .map(entry -> getPackageType(entry))
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
    }

    private PackageType getPackageType(String packageTypeCodeValue) {
        for (PackageTypeCodeType packageTypeCodeTypeValue: Arrays.asList(PackageTypeCodeType.EDI, PackageTypeCodeType.X12, PackageTypeCodeType.Xml)) {
            Optional<com.inttra.mercury.common.networkservices.referencedata.model.PackageType> packageType =
                    referenceDataService.getPackageType(packageTypeCodeTypeValue, packageTypeCodeValue);
            if(packageType.isPresent()) {
                return  getFromBookingClass(packageType.get(), PackageType.class);
            }
        }
        return null;
    }

    private List<ContainerType> collectContainerTypes(Contract contract) {
        return contract.calcEquipment().stream().filter(Objects::nonNull)
                .map(Equipment::getEquipmentSizeCode).filter(Objects::nonNull)
                .filter(equipmentSizeCode -> EquipmentSizeCodeType.ISO.equals(equipmentSizeCode.getSizeCodeType()))
                .map(equipmentSizeCode -> referenceDataService.getContainerGroupType(equipmentSizeCode.getSizeCodeValue()))
                .filter(containerType -> containerType.isPresent())
                .map(containerType -> getFromBookingClass(containerType.get(), ContainerType.class))
                .distinct()
                .collect(Collectors.toList());
    }

    private <T> T getFromBookingClass(Object objectVal, Class<T> convertToClass) {
        String strValue = JsonSupport.toJson(objectVal);
        return (T) JsonSupport.fromJson(strValue, convertToClass);
    }
}
