package com.inttra.mercury.watermill.bookingaperak.transformer;

import com.e2open.watermill.proto.logistics.AperakEvent;
import com.e2open.watermill.proto.logistics.BookingAperak;
import com.e2open.watermill.proto.logistics.ExternalPartyIdentifiers;
import com.e2open.watermill.proto.logistics.Reference;
import com.e2open.watermill.proto.logistics.SubscriptionType;
import com.google.inject.Inject;
import com.inttra.mercury.booking.model.Common.Artifacts.Error;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.request.artifacts.BRReference;
import com.inttra.mercury.booking.outbound.model.AperakMessage;
import com.inttra.mercury.watermill.bookingaperak.type.BRReferenceTypeMap;
import com.inttra.mercury.watermill.bookingaperak.type.BookingStateMap;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Slf4j
public class BKAperakTransformer {

    private final BKAperakPartyTransformer bkAperakPartyTransformer;

    @Inject
    public BKAperakTransformer(BKAperakPartyTransformer bkAperakPartyTransformer) {
        this.bkAperakPartyTransformer = bkAperakPartyTransformer;
    }

    public AperakEvent transform(AperakMessage aperakMessage, Map<String, Set<String>> externalIdentifiers) {
        String payloadId = UUID.randomUUID().toString();
        BookingAperak bookingAperak = buildBookingAperakTransaction(aperakMessage,payloadId,externalIdentifiers);
        return AperakEvent.newBuilder()
                .setMessageId(payloadId)
                .addUpserts(bookingAperak).
                build();
    }

    private BookingAperak buildBookingAperakTransaction(AperakMessage aperakMessage, String payloadId, Map<String, Set<String>> externalIdentifiers) {
        BookingAperak.Builder bookingAperakBuilder = BookingAperak.newBuilder()
                .setBookingState(BookingStateMap.resolve(aperakMessage.getBookingState()));
        if (StringUtils.isNotBlank(aperakMessage.getInttraReference())) {
            bookingAperakBuilder.setInttraReference(aperakMessage.getInttraReference());
            bookingAperakBuilder.setVersion(aperakMessage.getInttraReference());
        }else{
            bookingAperakBuilder.setVersion(payloadId);
        }
        if(externalIdentifiers !=null && !externalIdentifiers.isEmpty()) {
            externalIdentifiers.forEach((duns, maps) -> {
                ExternalPartyIdentifiers externalPartyIdentifiers = ExternalPartyIdentifiers.newBuilder().
                        setDuns(duns).
                        setSubscriptionType(SubscriptionType.SUBSCRIPTION_TYPE_E2NET).addAllMaps(maps).build();
                bookingAperakBuilder.addExternalPartyIdentifiers(externalPartyIdentifiers);
            });
        }
        buildBookingAperak(aperakMessage, bookingAperakBuilder);
        return bookingAperakBuilder.setPayloadId(payloadId).build();
    }

    private void buildBookingAperak(AperakMessage aperakMessage, BookingAperak.Builder bookingAperakBuilder) {

        if (aperakMessage.getShipmentId() != null) {
            bookingAperakBuilder.setShipmentId(aperakMessage.getShipmentId());
        }
        if (aperakMessage.getCreationDate() != null && aperakMessage.getCreationDate().getLocalDateTime() != null) {
            bookingAperakBuilder.setCreationDate(TransformerHelper.buildDateTime(aperakMessage.getCreationDate().getLocalDateTime()));
        }
        if (aperakMessage.getCreationDate() != null && aperakMessage.getCreationDate().getLocalDateTime() != null) {
            bookingAperakBuilder.setCreationDate(TransformerHelper.buildDateTime(aperakMessage.getCreationDate().getLocalDateTime()));
        }


        List<TransactionParty> parties = aperakMessage.getParties();
        if (parties != null) {
            bkAperakPartyTransformer.transform(bookingAperakBuilder, parties);
        }


        List<BRReference> references = aperakMessage.getReferences();
        if (references != null) {
            transformReferences(bookingAperakBuilder, references);
        }

        if (aperakMessage.getErrors() != null && !aperakMessage.getErrors().isEmpty()) {
            transformErrors(bookingAperakBuilder, aperakMessage.getErrors());
        }

    }

    private void transformErrors(BookingAperak.Builder bookingAperakBuilder, List<Error> errors) {

        for (Error error : errors) {

            if (StringUtils.isNotBlank(error.getCode()) && StringUtils.isNotBlank(error.getDescription())) {
                com.e2open.watermill.proto.logistics.Error.Builder errorBuilder = com.e2open.watermill.proto.logistics.Error.newBuilder()
                        .setCode(error.getCode()).setDescription(error.getDescription());
                bookingAperakBuilder.addErrors(errorBuilder.build());
            }

        }
    }

    private void transformReferences(BookingAperak.Builder bookingAperakBuilder, List<BRReference> references) {
        for (BRReference reference : references) {
            if (reference.getReferenceType() != null && reference.getReferenceValue() != null) {
                Reference.Builder refBuilder = Reference.newBuilder()
                        .setReferenceType(BRReferenceTypeMap.resolve(reference.getReferenceType()))
                        .setReferenceValue(reference.getReferenceValue());
                if (reference.getIssueDateLocalDateTime() != null) {
                    refBuilder.setIssueDate(TransformerHelper.buildDateTime(reference.getIssueDateLocalDateTime()));
                }
                if (reference.getExpiryDateLocalDateTime() != null) {
                    refBuilder.setExpiryDate(TransformerHelper.buildDateTime(reference.getExpiryDateLocalDateTime()));
                }
                bookingAperakBuilder.addReferences(refBuilder.build());
            }
        }
    }

}