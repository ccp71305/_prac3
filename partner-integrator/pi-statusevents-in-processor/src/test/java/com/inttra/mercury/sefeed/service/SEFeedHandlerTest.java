package com.inttra.mercury.sefeed.service;

import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.common.schema.visibility.export.v1.PIPartyIdentifierRoleValues;
import com.inttra.mercury.sefeed.dao.SERepository;
import com.inttra.mercury.sefeed.dao.StatusEventHeaderInfo;
import com.inttra.mercury.sefeed.util.CContentVO;
import com.inttra.mercury.sefeed.util.CPartiesWithAccessVO;
import org.assertj.core.api.Assertions;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@RunWith(org.mockito.junit.MockitoJUnitRunner.class)
public class SEFeedHandlerTest {
    @Mock
    private SERepository repository;

    private SEFeedService seFeedService;

    @Test
    public void shouldMatchCompanyInLatestCustomerVersion() throws Exception {
        HashSet<String> carrierId = new HashSet<>();
        carrierId.add("1000");
        when(repository.getCarrierForAccess(any())).thenReturn(Optional.of(carrierId));
        seFeedService = new SEFeedService(null, repository, null, null);

        List<BookingDetail> details = new ArrayList<>();
        details.add(buildBookingDetail(BookingState.AMEND,
                "m_1635321543479_AMEND_2015065733",
                Arrays.asList(buildTransactionParty("1000", "Carrier"),
                        buildTransactionParty("2000", "Booker"),
                        buildTransactionParty("3000", "Shipper"))));
        details.add(buildBookingDetail(BookingState.CONFIRM,
                "m_1635495524683_CONFIRM_2015065733",
                Arrays.asList(buildTransactionParty("1000", "Carrier"),
                        buildTransactionParty("2000", "Booker"),
                        buildTransactionParty("3000", "Shipper"))));
        details.add(buildBookingDetail(BookingState.AMEND,
                "m_1635509467434_AMEND_2015065733",
                Arrays.asList(buildTransactionParty("1000", "Carrier"),
                        buildTransactionParty("2000", "Booker"),
                        buildTransactionParty("6000", "MainNotifyParty"),
                        buildTransactionParty("3000", "Shipper"))));
        details.add(buildBookingDetail(BookingState.CONFIRM,
                "m_1635763797710_CONFIRM_2015065733",
                Arrays.asList(buildTransactionParty("1000", "Carrier"),
                        buildTransactionParty("2000", "Booker"),
                        buildTransactionParty("3000", "Shipper"))));
        CContentVO contentVO = seFeedService.getContent(null, new Booking(details), new StatusEventHeaderInfo());
        CPartiesWithAccessVO mainNotifyParty = null;
        for (CPartiesWithAccessVO partiesWithAccess : contentVO.getProperties().getParties()) {
            if (partiesWithAccess.getRole() == PIPartyIdentifierRoleValues.MainNotifyParty) {
                mainNotifyParty = partiesWithAccess;
            }
        }
        Assertions.assertThat(mainNotifyParty.getPartyIdentifierValue()).isEqualTo("6000");
        Assertions.assertThat(contentVO.getProperties().getParties().size()).isEqualTo(4);
    }

    @Test
    public void shouldMatchCompanyInLatestCarrierVersion() throws Exception {
        HashSet<String> carrierId = new HashSet<>();
        carrierId.add("1000");
        when(repository.getCarrierForAccess(any())).thenReturn(Optional.of(carrierId));
        seFeedService = new SEFeedService(null, repository, null, null);

        List<BookingDetail> details = new ArrayList<>();
        details.add(buildBookingDetail(BookingState.CONFIRM,
                "m_1623302525100_CONFIRM_177816477",
                Arrays.asList(buildTransactionParty("1000", "Carrier"),
                        buildTransactionParty("2000", "Booker"),
                        buildTransactionParty("3000", "Shipper"))));
        details.add(buildBookingDetail(BookingState.CONFIRM,
                "m_1623766816262_CONFIRM_177816477",
                Arrays.asList(buildTransactionParty("1000", "Carrier"),
                        buildTransactionParty("2000", "Booker"),
                        buildTransactionParty("3000", "Shipper"))));
        details.add(buildBookingDetail(BookingState.CONFIRM,
                "m_1623921942772_CONFIRM_177816477",
                Arrays.asList(buildTransactionParty("1000", "Carrier"),
                        buildTransactionParty("2000", "Booker"),
                        buildTransactionParty("7000", "Consignee"),
                        buildTransactionParty("3000", "Shipper"))));
        CContentVO contentVO = seFeedService.getContent(null, new Booking(details), new StatusEventHeaderInfo());
        CPartiesWithAccessVO mainNotifyParty = null;
        for (CPartiesWithAccessVO partiesWithAccess : contentVO.getProperties().getParties()) {
            if (partiesWithAccess.getRole() == PIPartyIdentifierRoleValues.Consignee) {
                mainNotifyParty = partiesWithAccess;
            }
        }
        Assertions.assertThat(mainNotifyParty.getPartyIdentifierValue()).isEqualTo("7000");
        Assertions.assertThat(contentVO.getProperties().getParties().size()).isEqualTo(4);
    }

    @Test
    public void shouldMatchCompanyInLatestCustomerCarrierVersion() throws Exception {
        HashSet<String> carrierId = new HashSet<>();
        carrierId.add("1000");
        when(repository.getCarrierForAccess(any())).thenReturn(Optional.of(carrierId));
        seFeedService = new SEFeedService(null, repository, null, null);

        List<BookingDetail> details = new ArrayList<>();
        details.add(buildBookingDetail(BookingState.AMEND,
                "m_1635321543479_AMEND_2015065733",
                Arrays.asList(buildTransactionParty("1000", "Carrier"),
                        buildTransactionParty("2000", "Booker"),
                        buildTransactionParty("3000", "Shipper"))));
        details.add(buildBookingDetail(BookingState.CONFIRM,
                "m_1635495524683_CONFIRM_2015065733",
                Arrays.asList(buildTransactionParty("1000", "Carrier"),
                        buildTransactionParty("2000", "Booker"),
                        buildTransactionParty("3000", "Shipper"))));
        details.add(buildBookingDetail(BookingState.AMEND,
                "m_1635509467434_AMEND_2015065733",
                Arrays.asList(buildTransactionParty("1000", "Carrier"),
                        buildTransactionParty("2000", "Booker"),
                        buildTransactionParty("6000", "MainNotifyParty"),
                        buildTransactionParty("3000", "Shipper"))));
        details.add(buildBookingDetail(BookingState.CONFIRM,
                "m_1635763797710_CONFIRM_2015065733",
                Arrays.asList(buildTransactionParty("1000", "Carrier"),
                        buildTransactionParty("2000", "Booker"),
                        buildTransactionParty("7000", "MainNotifyParty"),
                        buildTransactionParty("3000", "Shipper"))));
        CContentVO contentVO = seFeedService.getContent(null, new Booking(details), new StatusEventHeaderInfo());
        CPartiesWithAccessVO mainNotifyParty = null;
        for (CPartiesWithAccessVO partiesWithAccess : contentVO.getProperties().getParties()) {
            if (partiesWithAccess.getRole() == PIPartyIdentifierRoleValues.MainNotifyParty) {
                mainNotifyParty = partiesWithAccess;
            }
        }
        CPartiesWithAccessVO partyWithOutRole = null;
        for (CPartiesWithAccessVO partiesWithAccess : contentVO.getProperties().getParties()) {
            if (partiesWithAccess.getRole() == null) {
                partyWithOutRole = partiesWithAccess;
            }
        }

        Assertions.assertThat(mainNotifyParty.getPartyIdentifierValue()).isEqualTo("6000");
        Assertions.assertThat(partyWithOutRole.getPartyIdentifierValue()).isEqualTo("7000");
        Assertions.assertThat(contentVO.getProperties().getParties().size()).isEqualTo(5);
    }

    private BookingDetail buildBookingDetail(BookingState state, String sequenceNumber,
                                             List<TransactionParty> transactionPartyList) {
        BookingDetail bookingDetail = new BookingDetail();
        bookingDetail.setState(state);
        bookingDetail.setSequenceNumber(sequenceNumber);
        EnrichedAttributes enrichedAttributes = new EnrichedAttributes();
        enrichedAttributes.setTransactionPartyList(transactionPartyList);
        bookingDetail.setEnrichedAttributes(enrichedAttributes);
        return bookingDetail;
    }

    private TransactionParty buildTransactionParty(String companyId, String partyType) {
        TransactionParty transactionParty = new TransactionParty();
        transactionParty.setPartyINTTRACompanyId(companyId);
        transactionParty.setPartyRole(partyType);
        return transactionParty;
    }
}
