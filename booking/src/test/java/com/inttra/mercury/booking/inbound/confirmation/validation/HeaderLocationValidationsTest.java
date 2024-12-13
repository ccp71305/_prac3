package com.inttra.mercury.booking.inbound.confirmation.validation;

import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.Country;
import com.inttra.mercury.booking.model.Common.Types.CountryCodeType;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.service.BookingServiceTest;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class HeaderLocationValidationsTest {
    private HeaderLocationValidations validations;
    private ConfirmPendingMessage confirmPendingMessage;
    private ValidationContext validationContext;
    private BookingServiceTest bookingServiceTest;

    @BeforeEach
    public void setUp() {
        validations = new HeaderLocationValidations();
        confirmPendingMessage = new ConfirmPendingMessage();
        validationContext = Mockito.mock(ValidationContext.class);
        bookingServiceTest = new BookingServiceTest();
    }

    @Test
    public void invalidUNLOC() throws Exception {
        String locationIdentifier = "111111";
        Location pcTransactionLocation = Location.builder()
                .locationType(LocationType.FirstForeignPortOfAcceptance)
                .identifierType(LocationIdentifierType.UNLOC)
                .identifierValue(locationIdentifier)
                .build();
        List<Location> pcTransactionLocations = new ArrayList<>();
        pcTransactionLocations.add(pcTransactionLocation);
        confirmPendingMessage.setBookingState(BookingState.PENDING);
        confirmPendingMessage.setTransactionLocations(pcTransactionLocations);
        validationContext = bookingServiceTest.getContext(BookingState.PENDING,LocationType.FirstForeignPortOfAcceptance,null,locationIdentifier,null,null);
        List<ValidationError> errors =
                validations.executeHeaderLocationRules(confirmPendingMessage,validationContext);
        Assertions.assertNotNull(errors);
        errors = errors.stream().filter(p -> p.getCode().equals(HeaderLocationValidations.ERROR_215020)).collect(Collectors.toList());
        Assertions.assertEquals(errors.size(), 1);
    }

    @Test
    public void validUNLOC() throws Exception {
        String locationIdentifier = "111111";
        Location pcTransactionLocation = Location.builder()
                .locationType(LocationType.FirstForeignPortOfAcceptance)
                .identifierType(LocationIdentifierType.UNLOC)
                .identifierValue(locationIdentifier)
                .build();
        List<Location> pcTransactionLocations = new ArrayList<>();
        pcTransactionLocations.add(pcTransactionLocation);
        confirmPendingMessage.setBookingState(BookingState.PENDING);
        confirmPendingMessage.setTransactionLocations(pcTransactionLocations);
        validationContext = bookingServiceTest.getContext(BookingState.PENDING,LocationType.FirstForeignPortOfAcceptance,802441,locationIdentifier,null,null);
        List<ValidationError> errors =
                validations.executeHeaderLocationRules(confirmPendingMessage,validationContext);
        Assertions.assertNotNull(errors);
        errors = errors.stream().filter(p -> p.getCode().equals(HeaderLocationValidations.ERROR_215020)).collect(Collectors.toList());
        Assertions.assertEquals(errors.size(), 0);
    }

    @Test
    public void invalidAlias() throws Exception {
        String locationIdentifier = "111111";
        Location pcTransactionLocation = Location.builder()
                .locationType(LocationType.FirstForeignPortOfAcceptance)
                .identifierType(LocationIdentifierType.PartnerAlias)
                .identifierValue(locationIdentifier)
                .build();
        List<Location> pcTransactionLocations = new ArrayList<>();
        pcTransactionLocations.add(pcTransactionLocation);
        confirmPendingMessage.setBookingState(BookingState.PENDING);
        confirmPendingMessage.setTransactionLocations(pcTransactionLocations);
        validationContext = bookingServiceTest.getContext(BookingState.PENDING,LocationType.FirstForeignPortOfAcceptance,null,locationIdentifier,null,null);
        List<ValidationError> errors =
                validations.executeHeaderLocationRules(confirmPendingMessage,validationContext);
        Assertions.assertNotNull(errors);
        errors = errors.stream().filter(p -> p.getCode().equals(HeaderLocationValidations.ERROR_224075)).collect(Collectors.toList());
        Assertions.assertEquals(errors.size(), 1);
    }

    @Test
    public void validAlias() throws Exception {
        String locationIdentifier = "111111";
        Location pcTransactionLocation = Location.builder()
                .locationType(LocationType.FirstForeignPortOfAcceptance)
                .identifierType(LocationIdentifierType.PartnerAlias)
                .identifierValue(locationIdentifier)
                .build();
        List<Location> pcTransactionLocations = new ArrayList<>();
        pcTransactionLocations.add(pcTransactionLocation);
        confirmPendingMessage.setBookingState(BookingState.PENDING);
        confirmPendingMessage.setTransactionLocations(pcTransactionLocations);
        validationContext = bookingServiceTest.getContext(BookingState.PENDING,LocationType.FirstForeignPortOfAcceptance,802441,locationIdentifier,null,null);
        List<ValidationError> errors =
                validations.executeHeaderLocationRules(confirmPendingMessage,validationContext);
        Assertions.assertNotNull(errors);
        errors = errors.stream().filter(p -> p.getCode().equals(HeaderLocationValidations.ERROR_224075)).collect(Collectors.toList());
        Assertions.assertEquals(errors.size(), 0);
    }

    @Test
    public void invalidCountry() throws Exception {
        String locationIdentifier = "111111";
        Location pcTransactionLocation = Location.builder()
                .locationType(LocationType.FirstForeignPortOfAcceptance)
                .identifierType(LocationIdentifierType.UNLOC)
                .identifierValue(locationIdentifier)
                .build();
        Country country = Country.builder().countryCodeType(CountryCodeType.ISO).countryCodeValue("ADO").build();
        List<Location> pcTransactionLocations = new ArrayList<>();
        pcTransactionLocation.setCountry(country);
        pcTransactionLocations.add(pcTransactionLocation);
        confirmPendingMessage.setBookingState(BookingState.PENDING);
        confirmPendingMessage.setTransactionLocations(pcTransactionLocations);
        validationContext = bookingServiceTest.getContext(BookingState.PENDING,LocationType.FirstForeignPortOfAcceptance,null,locationIdentifier,null,null);
        List<ValidationError> errors =
                validations.executeHeaderLocationRules(confirmPendingMessage,validationContext)
                        .stream().filter(p -> p.getCode().equals(HeaderLocationValidations.ERROR_215023)).collect(Collectors.toList());
        Assertions.assertNotNull(errors);
        Assertions.assertEquals(errors.size(), 1);
    }

    @Test
    public void validCountry() throws Exception {
        String locationIdentifier = "111111";
        Location pcTransactionLocation = Location.builder()
                .locationType(LocationType.FirstForeignPortOfAcceptance)
                .identifierType(LocationIdentifierType.UNLOC)
                .identifierValue(locationIdentifier)
                .build();
        Country country = Country.builder().countryCodeType(CountryCodeType.ISO).countryCodeValue("ADO").build();
        List<Location> pcTransactionLocations = new ArrayList<>();
        pcTransactionLocation.setCountry(country);
        pcTransactionLocations.add(pcTransactionLocation);
        confirmPendingMessage.setBookingState(BookingState.PENDING);
        confirmPendingMessage.setTransactionLocations(pcTransactionLocations);
        validationContext = bookingServiceTest.getContext(BookingState.PENDING,LocationType.FirstForeignPortOfAcceptance,
                802441,locationIdentifier,18,"ADO");
        List<ValidationError> errors = validations.executeHeaderLocationRules(confirmPendingMessage,validationContext)
                .stream().filter(p -> p.getCode().equals(HeaderLocationValidations.ERROR_215023)).collect(Collectors.toList());
        Assertions.assertNotNull(errors);
        Assertions.assertEquals(errors.size(), 0);
    }
}