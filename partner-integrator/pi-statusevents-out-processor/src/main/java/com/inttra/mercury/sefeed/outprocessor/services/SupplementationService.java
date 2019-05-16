package com.inttra.mercury.sefeed.outprocessor.services;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionReference;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Types.ReferenceType;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportPISETransactionType;
import com.inttra.mercury.common.schema.visibility.export.v1.ExportSEPartInt;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEventDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEventReferenceType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIEventReferenceTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIMatchedCoreTransactionType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIMatchedCoreTransactionsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIMatchedTransactionIdentifierTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PIMatchedTransactionIdentifiersType;
import com.inttra.mercury.common.schema.visibility.export.v1.PIMatchedTransactionTypeValues;
import com.inttra.mercury.common.schema.visibility.export.v1.PISETransactionContentType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISETransactionDetailsType;
import com.inttra.mercury.common.schema.visibility.export.v1.PISETransactionPropertiesType;
import com.inttra.mercury.sefeed.outprocessor.dao.BookingDao;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class SupplementationService {

    private BookingDao bookingDao;

    @Inject
    public SupplementationService(BookingDao bookingDao) {
        this.bookingDao = bookingDao;
    }

    public void SupplementStatusEventsExport(ExportSEPartInt exportSEPartInt) {
        if(exportSEPartInt != null) {

            PISETransactionContentType content = Optional.ofNullable(exportSEPartInt).map(ExportSEPartInt::getTransactions)
                    .map(ExportSEPartInt.Transactions::getTransaction)
                    .map(ExportPISETransactionType::getContent).orElse(null);

            if(content != null) {
                List<PIMatchedCoreTransactionType> transactionTypeList = Optional.ofNullable(content).map(PISETransactionContentType::getProperties)
                         .map(PISETransactionPropertiesType::getMatchedCoreTransactions)
                        .map(PIMatchedCoreTransactionsType::getTransaction).orElse(Collections.emptyList());


                // get inttrareference number -- BOOKING
                String bookingInttraReferenceNumber = getInttraReferenceNumber(transactionTypeList, PIMatchedTransactionTypeValues.BOOKING);
                Booking booking = getBooking(bookingInttraReferenceNumber);
                Contract latestCustomerContract = booking.getLatestCustomerContract();
                if (latestCustomerContract != null) {
                    String frieghtForwarderReferenceNumber = getReferenceValue(ReferenceType.FreightForwarderRefNumber, latestCustomerContract.calcTransactionReferences());

                    if(!Strings.isNullOrEmpty(frieghtForwarderReferenceNumber)) {
                        List<PIEventReferenceType> referenceList =  Optional.ofNullable(content).map(PISETransactionContentType::getDetails)
                                .map(PISETransactionDetailsType::getEventDetails).map(PIEventDetailsType::getEventReferences)
                                .map(PIEventDetailsType.EventReferences::getReference).orElse(Collections.emptyList());

                        if(referenceList != null) {
                            PIEventReferenceType frieghtForwarderReference = referenceList.stream().filter(Objects::nonNull)
                                    .filter(ref -> PIEventReferenceTypeValues.FREIGHT_FORWARDER_REF_NUMBER.equals(ref.getType()))
                                    .findFirst().orElse(null);

                            if(frieghtForwarderReference != null) {
                                frieghtForwarderReference.setValue(frieghtForwarderReferenceNumber);
                            }
                            else {
                                frieghtForwarderReference = new PIEventReferenceType();
                                frieghtForwarderReference.setType(PIEventReferenceTypeValues.FREIGHT_FORWARDER_REF_NUMBER);
                                frieghtForwarderReference.setValue(frieghtForwarderReferenceNumber);
                                referenceList.add(frieghtForwarderReference);
                            }
                        }
                    }
                }

            }

        }
    }


    private String getInttraReferenceNumber(List<PIMatchedCoreTransactionType> transactionTypeList, PIMatchedTransactionTypeValues transactionType) {
        if(transactionTypeList != null && !transactionTypeList.isEmpty()) {
            return transactionTypeList.stream().filter(Objects::nonNull).filter(txn -> transactionType.equals(txn.getType()))
                    .filter(Objects::nonNull).map(PIMatchedCoreTransactionType::getIdentifiers).filter(Objects::nonNull)
                    .filter(identfier -> PIMatchedTransactionIdentifierTypeValues.INTTRA_REFERENCE.equals(identfier.getType()))
                    .filter(Objects::nonNull).map(PIMatchedTransactionIdentifiersType::getValue).findFirst().orElse(null);
        }
        return null;
    }

    private Booking getBooking(String inttraReferenceNumber) {
        if(!Strings.isNullOrEmpty(inttraReferenceNumber)) {
            List<BookingDetail> bookingDetailList =  bookingDao.findByInttraReferenceNumber(inttraReferenceNumber);
            if(bookingDetailList != null && !bookingDetailList.isEmpty()) {
                return new Booking(bookingDetailList);
            }
        }
        return null;
    }

    private String getReferenceValue(ReferenceType referenceType , List<TransactionReference> referenceList) {
        if(referenceList != null && !referenceList.isEmpty() && referenceType != null) {
            return referenceList.stream().filter(Objects::nonNull).filter(ref -> ref.calcReferenceType().equals(referenceType.name()))
                    .map(TransactionReference::getReferenceValue).findFirst().orElse(null);
        }
        return null;
    }

}
