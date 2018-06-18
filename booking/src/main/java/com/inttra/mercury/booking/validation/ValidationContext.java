package com.inttra.mercury.booking.validation;

import com.google.common.base.Strings;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Condition;
import com.inttra.mercury.booking.model.ConditionOperator;
import com.inttra.mercury.booking.model.ConditionTarget;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.model.Common.Artifacts.LocationNetworkInfo;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.networkservices.geography.model.Country;
import com.inttra.mercury.booking.networkservices.geography.model.Geography;
import com.inttra.mercury.util.CollectionSupport;

import lombok.Getter;
import lombok.NoArgsConstructor;

/** Only Getters and Adders */
@NoArgsConstructor
public class ValidationContext {

	private static final Logger logger = LoggerFactory.getLogger(ValidationContext.class);
	
	@Getter
	private InttraPrincipal actor;

	@Getter
	private Booking booking;

	@Getter
	private Map<PartyRole, TransactionParty> resolvedParties = new HashMap<>();

	@Getter
	private Set<LocationAdditionalInfo> transactionLocationAddInfoList = new HashSet<>();

	@Getter
	private List<ValidationRule> validationRules = new ArrayList<>();

	@Getter
	private List<ValidationError> validationErrors = new ArrayList<>();

	@Getter
	private Channel channel;

    @Getter
    private LocationNetworkInfo locationNetworkInfo = new LocationNetworkInfo();

	public ValidationContext(final InttraPrincipal actor, final Booking booking,
			final Set<TransactionParty> resolvedParties, final Set<LocationAdditionalInfo> transactionLocationAddInfoList,
			final Channel channel, final LocationNetworkInfo locationNetworkInfo) {
		this.actor = actor;
		this.booking = booking;
		this.resolvedParties = Optional.ofNullable(resolvedParties).orElse(Collections.emptySet())
				.stream().collect(Collectors.toMap(Party::calcPartyRole, p -> p, (p1, p2) -> p1));
		this.transactionLocationAddInfoList = transactionLocationAddInfoList;
		this.locationNetworkInfo = locationNetworkInfo;
		this.channel = channel;
	}

    public ValidationContext(final InttraPrincipal actor, final Booking booking,
        final Set<TransactionParty> resolvedParties, final Set<LocationAdditionalInfo> transactionLocationAddInfoList,
        final Channel channel) {
        this.actor = actor;
        this.booking = booking;
        this.resolvedParties = Optional.ofNullable(resolvedParties).orElse(Collections.emptySet())
                .stream().collect(Collectors.toMap(Party::calcPartyRole, p -> p, (p1, p2) -> p1));
        this.transactionLocationAddInfoList = transactionLocationAddInfoList;
        this.channel = channel;
    }

	public Party getCarrier() {
		return resolvedParties.getOrDefault(PartyRole.Carrier, null);
	}

	public Party getBooker() {
		return resolvedParties.getOrDefault(PartyRole.Booker, null);
	}

	public Party getShipper(Contract contract) {
		return getResolvedPartyOrFallback(PartyRole.Shipper, contract);
	}

	public Party getForwarder(Contract contract) {
		return getResolvedPartyOrFallback(PartyRole.Forwarder, contract);
	}
	
	/**
	 * Return a resolved party of the supplied role, or attempt to find one from
	 * the contract.
	 */
	Party getResolvedPartyOrFallback(PartyRole partyRole, Contract contract) {
		TransactionParty party = resolvedParties.getOrDefault(partyRole, null);
		if (party != null) {
			return party;
		}
		else {
			return contract.getParty(partyRole);
		}
	}

	public Party getConsignee(Contract contract) {
		return getResolvedPartyOrFallback(PartyRole.Consignee, contract);
	}

	public Party getContractParty(Contract contract) {
		return getResolvedPartyOrFallback(PartyRole.ContractParty, contract);
	}

	public void addValidationRule(ValidationRule validationRule) {
		validationRules.add(validationRule);
	}

	public void addAllValidationError(List<ValidationError> validationErrors) {
		this.validationErrors.addAll(validationErrors);
	}

	public void addValidationError(ValidationError validationError) {
		this.validationErrors.add(validationError);
	}

	public boolean hasValidationError() {
		return !this.validationErrors.isEmpty();
	}

	boolean isActivated(List<Condition> conditions) {
		return conditions == null
				? true
						: conditions.stream().map(this::isActivated).reduce(true, (a, b) -> a && b);
	}

	public boolean isActivated(Condition condition) {
		Set<LocationAdditionalInfo> addInfo = getTransactionLocationAddInfoList();
		ConditionTarget target = condition.getTarget();
		switch (target) {
		case BOOKER_COMPANY_ID:
			Party booker = getBooker();
			if (booker != null) {
				return test(
						condition.getOperator(),
						CollectionSupport.set(booker.getPartyId()),
						condition.getValues());
			} else {
				return false;
			}
		case PLACE_OF_RECEIPT_COUNTRY_ID:
			if (addInfo != null) {
				Set<String> countryIds =
						addInfo
						.stream()
						.filter(x -> x.getCountry() != null && LocationType.PlaceOfReceipt == x.getLocationType())
						.map(x -> String.valueOf(x.getCountry().getId()))
						.collect(Collectors.toSet());
				return test(condition.getOperator(), countryIds, condition.getValues());
			} else {
				return false;
			}
		case PLACE_OF_RECEIPT_LOCATION_ID:
			if (addInfo != null) {
				Set<String> locationIds =
						addInfo
						.stream()
						.filter(x -> x.getGeography() != null && LocationType.PlaceOfReceipt == x.getLocationType())
						.map(x -> String.valueOf(x.getGeography().getLocationId()))
						.collect(Collectors.toSet());
				return test(condition.getOperator(), locationIds, condition.getValues());
			} else {
				return false;
			}
		case CHANNEL:
			if (channel != null) {
				return test(
						condition.getOperator(),
						CollectionSupport.set(String.valueOf(channel)),
						condition.getValues());
			} else {
				return false;
			}
		default:
			throw new IllegalArgumentException(String.format("Unknown target %s", target));
		}
	}

	static final boolean test(ConditionOperator op, Set<?> actual, Set<?> configured) {
		Set<?> actualFiltered = actual.stream().filter(x -> x != null).collect(Collectors.toSet());
		Set<?> configuredFiltered =
				configured.stream().filter(x -> x != null).collect(Collectors.toSet());
		boolean result;
		if (actualFiltered.isEmpty() || configuredFiltered.isEmpty()) {
			result = false;
		} else if (op == ConditionOperator.IN) {
			result = !Collections.disjoint(actualFiltered, configuredFiltered);
		} else {
			result = Collections.disjoint(actualFiltered, configuredFiltered);
		}
		logger.debug(String.format("%s %s %s: %s", actualFiltered, op, configuredFiltered, result));
		return result;
	}

	public Locale getLocale() {
		// XXX obtain correct locale for actor for message resolution
		return Locale.getDefault();
	}

    public Optional<Geography> getResolvedGeography(Location location) {
        if(locationNetworkInfo != null){
            return this.locationNetworkInfo.getResolvedGeographyForLocation(location);
        }
        return Optional.empty();
    }

    public Optional<Country> getResolvedCountry(Location location) {
        if(locationNetworkInfo != null){
            return this.locationNetworkInfo.getResolvedCountryForLocation(location);
        }
        return Optional.empty();
    }

    public Optional<LocationAdditionalInfo> getLocationAdditionalInfoForLocation(Location location) {
        if(transactionLocationAddInfoList != null && !transactionLocationAddInfoList.isEmpty()) {
            return transactionLocationAddInfoList.stream().filter(locationAdditionalInfo -> matchLocationAdditionalInfo(locationAdditionalInfo, location))
                .findFirst();
        }
        return Optional.empty();
    }

    private boolean matchLocationAdditionalInfo(LocationAdditionalInfo locationAdditionalInfo, Location location) {
	    String countryCodeValue = null;
	    if(locationAdditionalInfo != null && location != null) {
	        countryCodeValue = location.getCountry() == null ? "" : location.getCountry().getCountryCodeValue();
	        return Strings.nullToEmpty(locationAdditionalInfo.getIdentifierValue()).equals(Strings.nullToEmpty(location.getIdentifierValue()))
                    && compareLocationIdentifierType(locationAdditionalInfo.getLocationIdentifierType(), location.getIdentifierType())
                    && locationAdditionalInfo.getLocationType() == location.getLocationType()
                    && Strings.nullToEmpty(locationAdditionalInfo.getCountryIdentifierValue()).equals(Strings.nullToEmpty(countryCodeValue));

        }
        return false;
    }

    private boolean compareLocationIdentifierType(LocationIdentifierType sourceLocationIdentifierType, LocationIdentifierType destLocationIdentifierType) {
	    if(sourceLocationIdentifierType == null && destLocationIdentifierType == null){
	        return  true;
        }
        return sourceLocationIdentifierType == destLocationIdentifierType;
    }


}
