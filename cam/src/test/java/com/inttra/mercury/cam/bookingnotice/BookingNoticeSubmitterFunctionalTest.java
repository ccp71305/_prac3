package com.inttra.mercury.cam.bookingnotice;

import com.fasterxml.jackson.core.type.TypeReference;
import com.inttra.mercury.cam.HttpResponse;
import com.inttra.mercury.cam.bookingnotice.model.BookingNoticeResponse;
import org.junit.Test;

import javax.ws.rs.client.Entity;

import static com.inttra.mercury.cam.TestUtil.executeRequest;
import static com.inttra.mercury.cam.TestUtil.fromJson;
import static com.inttra.mercury.cam.TestUtil.readFile;
import static com.inttra.mercury.cam.TestUtil.toJson;
import static org.assertj.core.api.Assertions.assertThat;

public class BookingNoticeSubmitterFunctionalTest extends BookingNoticeTestFixture {

    @Test
    public void shouldRespondWithSuccessForSingleRequest() throws Exception {
        execute("success_submit_single_booking_notice_request.json",
                "success_submit_single_booking_notice_response.json",
                200);
    }

    @Test
    public void shouldRespondWithErrorForSingleRequest() throws Exception {
        execute("error_submit_single_booking_notice_request.json",
                "error_submit_single_booking_notice_response.json",
                400);
    }

    @Test
    public void shouldRespondWithSuccessForBatchRequest() throws Exception {
        execute("success_submit_batch_booking_notice_request.json",
                "success_submit_single_booking_notice_response.json",
                200);
    }


    protected void execute(String requestFileName, String responseFileName, int statusCode) throws Exception {
        // given
        String request = readFile(requestFileName, getClass());
        String expectedResponse = readFile(responseFileName, getClass());

        //when
        HttpResponse response = executeRequest(() -> resources.target("/booking-notices").request()
                .header("Authorization", "Bearer TOKEN")
                .post(Entity.json(request)));

        //then
        assertThat(response.getStatus()).isEqualTo(statusCode);

        BookingNoticeResponse actual = fromJson(response.getBody(), new TypeReference<BookingNoticeResponse>() {
        });

        actual = ignoreUniqueIds(actual);
        assertThat(toJson(actual)).isEqualTo(expectedResponse);
    }

    private BookingNoticeResponse ignoreUniqueIds(BookingNoticeResponse response) {
        response.setTrackingId("$IGNORED$");
        return response;
    }
}
