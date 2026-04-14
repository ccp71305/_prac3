package com.inttra.mercury.booking.dynamodb;

import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.decline.DeclineMessage;
import com.inttra.mercury.booking.inbound.decline.DeclineReplaceMessage;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.request.artifacts.BRReference;
import com.inttra.mercury.booking.model.request.types.BRReferenceType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import software.amazon.awssdk.enhanced.dynamodb.AttributeValueType;
import software.amazon.awssdk.enhanced.dynamodb.EnhancedType;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("ContractAttributeConverter")
class ContractAttributeConverterTest {

    private ContractAttributeConverter converter;

    @BeforeEach
    void setUp() {
        converter = new ContractAttributeConverter();
    }

    @Nested
    @DisplayName("transformFrom")
    class TransformFrom {

        @Test
        @DisplayName("should return null attribute for null input")
        void nullInput() {
            AttributeValue result = converter.transformFrom(null);
            assertThat(result.nul()).isTrue();
        }

        @Test
        @DisplayName("should serialize BookingRequestContract to className:json format")
        void bookingRequestContract() {
            BookingRequestContract contract = new BookingRequestContract();
            contract.setBookingState(BookingState.REQUEST);

            AttributeValue result = converter.transformFrom(contract);

            assertThat(result.s()).isNotNull();
            assertThat(result.s()).startsWith(BookingRequestContract.class.getName() + ":");
        }

        @Test
        @DisplayName("should serialize ConfirmPendingMessage to className:json format")
        void confirmPendingMessage() {
            ConfirmPendingMessage confirm = new ConfirmPendingMessage();

            AttributeValue result = converter.transformFrom(confirm);

            assertThat(result.s()).isNotNull();
            assertThat(result.s()).startsWith(ConfirmPendingMessage.class.getName() + ":");
        }

        @Test
        @DisplayName("should compress large contracts exceeding 300KB")
        void largeContractCompressed() {
            BookingRequestContract contract = new BookingRequestContract();
            contract.setBookingState(BookingState.REQUEST);
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 400_000; i++) sb.append("x");
            contract.setReferences(List.of(BRReference.builder()
                    .referenceType(BRReferenceType.ContractNumber)
                    .referenceValue(sb.toString())
                    .build()));

            AttributeValue result = converter.transformFrom(contract);

            assertThat(result.s()).isNotNull();
            assertThat(result.s()).contains("|" + BookingRequestContract.class.getName() + ":");
        }

        @Test
        @DisplayName("should handle contract with null fields")
        void contractWithNullFields() {
            BookingRequestContract contract = new BookingRequestContract();

            AttributeValue result = converter.transformFrom(contract);

            assertThat(result.s()).isNotNull();
        }
    }

    @Nested
    @DisplayName("transformTo")
    class TransformTo {

        @Test
        @DisplayName("should return null for null attribute")
        void nullAttribute() {
            assertThat(converter.transformTo(null)).isNull();
        }

        @Test
        @DisplayName("should return null for nul attribute")
        void nulAttribute() {
            AttributeValue av = AttributeValue.builder().nul(true).build();
            assertThat(converter.transformTo(av)).isNull();
        }

        @Test
        @DisplayName("should return null for empty string")
        void emptyString() {
            AttributeValue av = AttributeValue.builder().s("").build();
            assertThat(converter.transformTo(av)).isNull();
        }

        @Test
        @DisplayName("should map DeclineMessage class to DeclineReplaceMessage")
        void declineMessageMappedToDeclineReplace() {
            DeclineReplaceMessage decline = new DeclineReplaceMessage();
            AttributeValue av = converter.transformFrom(decline);

            // Replace class name with DeclineMessage to simulate legacy data
            String modified = av.s().replace(DeclineReplaceMessage.class.getName(), DeclineMessage.class.getName());
            AttributeValue modifiedAv = AttributeValue.builder().s(modified).build();

            Contract result = converter.transformTo(modifiedAv);

            assertThat(result).isInstanceOf(DeclineReplaceMessage.class);
        }

        @Test
        @DisplayName("should throw for invalid class name")
        void invalidClassName() {
            AttributeValue av = AttributeValue.builder().s("invalid.ClassName:{\"key\":\"value\"}").build();

            assertThatThrownBy(() -> converter.transformTo(av))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Nested
    @DisplayName("round-trip")
    class RoundTrip {

        @Test
        @DisplayName("should preserve BookingRequestContract through round-trip")
        void bookingRequestRoundTrip() {
            BookingRequestContract original = new BookingRequestContract();
            original.setBookingState(BookingState.REQUEST);

            AttributeValue av = converter.transformFrom(original);
            Contract restored = converter.transformTo(av);

            assertThat(restored).isInstanceOf(BookingRequestContract.class);
            assertThat(restored).isEqualTo(original);
        }

        @Test
        @DisplayName("should preserve ConfirmPendingMessage through round-trip")
        void confirmPendingRoundTrip() {
            ConfirmPendingMessage original = new ConfirmPendingMessage();

            AttributeValue av = converter.transformFrom(original);
            Contract restored = converter.transformTo(av);

            assertThat(restored).isInstanceOf(ConfirmPendingMessage.class);
            assertThat(restored).isEqualTo(original);
        }

        @Test
        @DisplayName("should preserve compressed contract through round-trip")
        void compressedRoundTrip() {
            BookingRequestContract original = new BookingRequestContract();
            original.setBookingState(BookingState.REQUEST);
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 400_000; i++) sb.append("x");
            original.setReferences(List.of(BRReference.builder()
                    .referenceType(BRReferenceType.ContractNumber)
                    .referenceValue(sb.toString())
                    .build()));

            AttributeValue av = converter.transformFrom(original);
            Contract restored = converter.transformTo(av);

            assertThat(restored).isInstanceOf(BookingRequestContract.class);
            assertThat(restored).isEqualTo(original);
        }
    }

    @Nested
    @DisplayName("type and attributeValueType")
    class TypeInfo {

        @Test
        @DisplayName("should return Contract enhanced type")
        void type() {
            assertThat(converter.type()).isEqualTo(EnhancedType.of(Contract.class));
        }

        @Test
        @DisplayName("should return String attribute value type")
        void attributeValueType() {
            assertThat(converter.attributeValueType()).isEqualTo(AttributeValueType.S);
        }
    }
}
