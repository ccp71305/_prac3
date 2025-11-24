package com.inttra.mercury.rates.networkservices.subscription;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TargetTypeTest {

    @Test
    void convertEnum_shouldReturnCargoType_whenDescriptionMatches() {
        // When
        TargetType result = TargetType.convertEnum("CargoType");

        // Then
        assertThat(result).isEqualTo(TargetType.CARGO_TYPE);
    }

    @Test
    void convertEnum_shouldReturnCargoType_whenDescriptionMatchesCaseInsensitive() {
        // When
        TargetType result = TargetType.convertEnum("cargoTYPE");

        // Then
        assertThat(result).isEqualTo(TargetType.CARGO_TYPE);
    }

    @Test
    void convertEnum_shouldReturnPlaceOfReceipt_whenDescriptionMatches() {
        // When
        TargetType result = TargetType.convertEnum("Place Of Receipt");

        // Then
        assertThat(result).isEqualTo(TargetType.PLACE_OF_RECEIPT);
    }

    @Test
    void convertEnum_shouldReturnPortOfLoad_whenDescriptionMatches() {
        // When
        TargetType result = TargetType.convertEnum("Port Of Load");

        // Then
        assertThat(result).isEqualTo(TargetType.PORT_OF_LOAD);
    }

    @Test
    void convertEnum_shouldReturnBookingOffice_whenDescriptionMatches() {
        // When
        TargetType result = TargetType.convertEnum("Booking Office");

        // Then
        assertThat(result).isEqualTo(TargetType.BOOKING_OFFICE);
    }

    @Test
    void convertEnum_shouldReturnBookersLocation_whenDescriptionMatches() {
        // When
        TargetType result = TargetType.convertEnum("Bookers Location");

        // Then
        assertThat(result).isEqualTo(TargetType.BOOKERS_LOCATION);
    }

    @Test
    void convertEnum_shouldReturnShipper_whenDescriptionMatches() {
        // When
        TargetType result = TargetType.convertEnum("Shipper");

        // Then
        assertThat(result).isEqualTo(TargetType.SHIPPER);
    }

    @Test
    void convertEnum_shouldReturnBooker_whenDescriptionMatches() {
        // When
        TargetType result = TargetType.convertEnum("Booker");

        // Then
        assertThat(result).isEqualTo(TargetType.BOOKER);
    }

    @Test
    void convertEnum_shouldReturnNotifyParty_whenDescriptionMatches() {
        // When
        TargetType result = TargetType.convertEnum("Notify Party");

        // Then
        assertThat(result).isEqualTo(TargetType.NOTIFY_PARTY);
    }

    @Test
    void convertEnum_shouldReturnContextCode_whenDescriptionMatches() {
        // When
        TargetType result = TargetType.convertEnum("Context Code");

        // Then
        assertThat(result).isEqualTo(TargetType.CONTEXT_CODE);
    }

    @Test
    void convertEnum_shouldReturnPortPairCombination_whenDescriptionMatches() {
        // When
        TargetType result = TargetType.convertEnum("Port_Pair_Combination");

        // Then
        assertThat(result).isEqualTo(TargetType.PORT_PAIR_COMBINATION);
    }

    @Test
    void convertEnum_shouldReturnBookingState_whenDescriptionMatches() {
        // When
        TargetType result = TargetType.convertEnum("Booking State");

        // Then
        assertThat(result).isEqualTo(TargetType.BOOKING_STATE);
    }

    @Test
    void convertEnum_shouldReturnIsDgsBooking_whenDescriptionMatches() {
        // When
        TargetType result = TargetType.convertEnum("Is DGS Booking");

        // Then
        assertThat(result).isEqualTo(TargetType.IS_DGS_BOOKING);
    }

    @Test
    void convertEnum_shouldReturnBookingSource_whenDescriptionMatches() {
        // When
        TargetType result = TargetType.convertEnum("Booking Source");

        // Then
        assertThat(result).isEqualTo(TargetType.BOOKING_SOURCE);
    }

    @Test
    void convertEnum_shouldReturnTransactionParty_whenDescriptionMatches() {
        // When
        TargetType result = TargetType.convertEnum("Transaction Party");

        // Then
        assertThat(result).isEqualTo(TargetType.TRANSACTION_PARTY);
    }

    @Test
    void convertEnum_shouldReturnTransactionPartyWo4F_whenDescriptionMatches() {
        // When
        TargetType result = TargetType.convertEnum("Transaction Party WO 4F");

        // Then
        assertThat(result).isEqualTo(TargetType.TRANSACTION_PARTY_WO_4F);
    }

    @Test
    void convertEnum_shouldReturnBookingOriginatedChannel_whenDescriptionMatches() {
        // When
        TargetType result = TargetType.convertEnum("Booking Originated Channel");

        // Then
        assertThat(result).isEqualTo(TargetType.BOOKING_ORIGINATED_CHANNEL);
    }

    @Test
    void convertEnum_shouldReturnCarrier_whenDescriptionMatches() {
        // When
        TargetType result = TargetType.convertEnum("Carrier");

        // Then
        assertThat(result).isEqualTo(TargetType.CARRIER);
    }

    @Test
    void convertEnum_shouldReturnRequester_whenDescriptionMatches() {
        // When
        TargetType result = TargetType.convertEnum("Requester");

        // Then
        assertThat(result).isEqualTo(TargetType.REQUESTER);
    }

    @Test
    void convertEnum_shouldReturnIdpProvider_whenDescriptionMatches() {
        // When
        TargetType result = TargetType.convertEnum("IDP Provider");

        // Then
        assertThat(result).isEqualTo(TargetType.IDP_PROVIDER);
    }

    @Test
    void convertEnum_shouldReturnEventCode_whenDescriptionMatches() {
        // When
        TargetType result = TargetType.convertEnum("EVENT CODE");

        // Then
        assertThat(result).isEqualTo(TargetType.EVENT_CODE);
    }

    @Test
    void convertEnum_shouldThrowException_whenDescriptionDoesNotMatch() {
        // When/Then
        assertThatThrownBy(() -> TargetType.convertEnum("Invalid Description"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    
    @Test
    void convertEnum_shouldThrowException_whenDescriptionIsEmpty() {
        // When/Then
        assertThatThrownBy(() -> TargetType.convertEnum(""))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void getDescription_shouldReturnCorrectDescription_forCargoType() {
        // When
        String description = TargetType.CARGO_TYPE.getDescription();

        // Then
        assertThat(description).isEqualTo("CargoType");
    }

    @Test
    void getDescription_shouldReturnCorrectDescription_forPlaceOfReceipt() {
        // When
        String description = TargetType.PLACE_OF_RECEIPT.getDescription();

        // Then
        assertThat(description).isEqualTo("Place Of Receipt");
    }

    @Test
    void getDescription_shouldReturnCorrectDescription_forPortOfLoad() {
        // When
        String description = TargetType.PORT_OF_LOAD.getDescription();

        // Then
        assertThat(description).isEqualTo("Port Of Load");
    }

    @Test
    void getDescription_shouldReturnCorrectDescription_forBookingOffice() {
        // When
        String description = TargetType.BOOKING_OFFICE.getDescription();

        // Then
        assertThat(description).isEqualTo("Booking Office");
    }

    @Test
    void getDescription_shouldReturnCorrectDescription_forBookersLocation() {
        // When
        String description = TargetType.BOOKERS_LOCATION.getDescription();

        // Then
        assertThat(description).isEqualTo("Bookers Location");
    }

    @Test
    void getDescription_shouldReturnCorrectDescription_forShipper() {
        // When
        String description = TargetType.SHIPPER.getDescription();

        // Then
        assertThat(description).isEqualTo("Shipper");
    }

    @Test
    void getDescription_shouldReturnCorrectDescription_forBooker() {
        // When
        String description = TargetType.BOOKER.getDescription();

        // Then
        assertThat(description).isEqualTo("Booker");
    }

    @Test
    void getDescription_shouldReturnCorrectDescription_forNotifyParty() {
        // When
        String description = TargetType.NOTIFY_PARTY.getDescription();

        // Then
        assertThat(description).isEqualTo("Notify Party");
    }

    @Test
    void getDescription_shouldReturnCorrectDescription_forContextCode() {
        // When
        String description = TargetType.CONTEXT_CODE.getDescription();

        // Then
        assertThat(description).isEqualTo("Context Code");
    }

    @Test
    void getDescription_shouldReturnCorrectDescription_forPortPairCombination() {
        // When
        String description = TargetType.PORT_PAIR_COMBINATION.getDescription();

        // Then
        assertThat(description).isEqualTo("Port_Pair_Combination");
    }

    @Test
    void getDescription_shouldReturnCorrectDescription_forBookingState() {
        // When
        String description = TargetType.BOOKING_STATE.getDescription();

        // Then
        assertThat(description).isEqualTo("Booking State");
    }

    @Test
    void getDescription_shouldReturnCorrectDescription_forIsDgsBooking() {
        // When
        String description = TargetType.IS_DGS_BOOKING.getDescription();

        // Then
        assertThat(description).isEqualTo("Is DGS Booking");
    }

    @Test
    void getDescription_shouldReturnCorrectDescription_forBookingSource() {
        // When
        String description = TargetType.BOOKING_SOURCE.getDescription();

        // Then
        assertThat(description).isEqualTo("Booking Source");
    }

    @Test
    void getDescription_shouldReturnCorrectDescription_forTransactionParty() {
        // When
        String description = TargetType.TRANSACTION_PARTY.getDescription();

        // Then
        assertThat(description).isEqualTo("Transaction Party");
    }

    @Test
    void getDescription_shouldReturnCorrectDescription_forTransactionPartyWo4F() {
        // When
        String description = TargetType.TRANSACTION_PARTY_WO_4F.getDescription();

        // Then
        assertThat(description).isEqualTo("Transaction Party WO 4F");
    }

    @Test
    void getDescription_shouldReturnCorrectDescription_forBookingOriginatedChannel() {
        // When
        String description = TargetType.BOOKING_ORIGINATED_CHANNEL.getDescription();

        // Then
        assertThat(description).isEqualTo("Booking Originated Channel");
    }

    @Test
    void getDescription_shouldReturnCorrectDescription_forCarrier() {
        // When
        String description = TargetType.CARRIER.getDescription();

        // Then
        assertThat(description).isEqualTo("Carrier");
    }

    @Test
    void getDescription_shouldReturnCorrectDescription_forRequester() {
        // When
        String description = TargetType.REQUESTER.getDescription();

        // Then
        assertThat(description).isEqualTo("Requester");
    }

    @Test
    void getDescription_shouldReturnCorrectDescription_forIdpProvider() {
        // When
        String description = TargetType.IDP_PROVIDER.getDescription();

        // Then
        assertThat(description).isEqualTo("IDP Provider");
    }

    @Test
    void getDescription_shouldReturnCorrectDescription_forEventCode() {
        // When
        String description = TargetType.EVENT_CODE.getDescription();

        // Then
        assertThat(description).isEqualTo("EVENT CODE");
    }

    @Test
    void values_shouldReturnAllEnumValues() {
        // When
        TargetType[] values = TargetType.values();

        // Then
        assertThat(values).hasSize(20);
        assertThat(values).contains(
                TargetType.CARGO_TYPE,
                TargetType.PLACE_OF_RECEIPT,
                TargetType.PORT_OF_LOAD,
                TargetType.BOOKING_OFFICE,
                TargetType.BOOKERS_LOCATION,
                TargetType.SHIPPER,
                TargetType.BOOKER,
                TargetType.NOTIFY_PARTY,
                TargetType.CONTEXT_CODE,
                TargetType.PORT_PAIR_COMBINATION,
                TargetType.BOOKING_STATE,
                TargetType.IS_DGS_BOOKING,
                TargetType.BOOKING_SOURCE,
                TargetType.TRANSACTION_PARTY,
                TargetType.TRANSACTION_PARTY_WO_4F,
                TargetType.BOOKING_ORIGINATED_CHANNEL,
                TargetType.CARRIER,
                TargetType.REQUESTER,
                TargetType.IDP_PROVIDER,
                TargetType.EVENT_CODE
        );
    }

    @Test
    void valueOf_shouldReturnCorrectEnum_whenValidNameProvided() {
        // When
        TargetType result = TargetType.valueOf("CARGO_TYPE");

        // Then
        assertThat(result).isEqualTo(TargetType.CARGO_TYPE);
    }

    @Test
    void valueOf_shouldThrowException_whenInvalidNameProvided() {
        // When/Then
        assertThatThrownBy(() -> TargetType.valueOf("INVALID_NAME"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
