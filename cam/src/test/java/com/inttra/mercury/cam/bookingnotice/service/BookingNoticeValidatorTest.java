package com.inttra.mercury.cam.bookingnotice.service;

import com.inttra.mercury.cam.bookingnotice.model.*;
import com.inttra.mercury.cam.core.service.external.GeographyClient;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

@RunWith(MockitoJUnitRunner.class)
public class BookingNoticeValidatorTest {

    @Mock
    private BookingNotice bookingNotice;

    @Mock
    private FirstMainCarriage firstMainCarriage;

    @Mock
    private LastMainCarriage lastMainCarriage;

    @Mock
    private NetworkParticipantServiceClient networkParticipantClient;

    @Mock
    private GeographyClient geographyClient;

    @InjectMocks
    private BookingNoticeValidator bookingNoticeValidator;

    @Test
    public void shouldCreateBookingNoticeErrorForInvalidState() {
        //given
        List<BookingNoticeError> errors = new ArrayList<>();

        //when
        bookingNoticeValidator.validateStateAndAddErrors("state", 1, errors);

        //then
        BookingNoticeError error = errors.get(0);
        assertThat(error.getCode()).isEqualTo("InvalidState");
    }

    @Test
    public void shouldCreateBookingNoticeErrorForInvalidCarrier() {
        //given
        List<BookingNoticeError> errors = new ArrayList<>();
        Carrier carrier = new Carrier();
        carrier.setScac("AAAA");

        //when
        bookingNoticeValidator.validateCarrierAndAddErrors(carrier, 1, errors);

        //then
        BookingNoticeError error = errors.get(0);
        assertThat(error.getCode()).isEqualTo("InvalidCarrierSCAC");
    }

    @Test
    public void shouldCreateBookingNoticeErrorForInvalidPortOfLoad() {
        //given
        given(bookingNotice.getFirstMainCarriage()).willReturn(firstMainCarriage);
        given(bookingNotice.getFirstMainCarriage().getPortOfLoadUNLoc()).willReturn("AAAA");
        List<BookingNoticeError> errors = new ArrayList<>();
        given(geographyClient.getByUnlocCode(any())).willReturn(Optional.empty());

        //when
        bookingNoticeValidator.validatePortOfLoadUNLocAndAddErrors(bookingNotice, 1, errors);

        //then
        BookingNoticeError error = errors.get(0);
        assertThat(error.getCode()).isEqualTo("InvalidPortOfLoad");
    }

    @Test
    public void shouldCreateBookingNoticeErrorForInvalidPortOfDischarge() {
        //given
        given(bookingNotice.getLastMainCarriage()).willReturn(lastMainCarriage);
        given(bookingNotice.getLastMainCarriage().getPortOfDischargeUNLoc()).willReturn("AAAA");
        List<BookingNoticeError> errors = new ArrayList<>();
        given(geographyClient.getByUnlocCode(any())).willReturn(Optional.empty());

        //when
        bookingNoticeValidator.validatePortOfDischargeUNLocAndAddErrors(bookingNotice, 1, errors);

        //then
        BookingNoticeError error = errors.get(0);
        assertThat(error.getCode()).isEqualTo("InvalidPortOfDischarge");
    }

}
