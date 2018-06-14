package bb.bookingnotice;

import bb.BlackBoxRule;
import com.inttra.mercury.cam.TestUtil;
import com.inttra.mercury.cam.bookingnotice.model.BookingNotice;
import com.inttra.mercury.cam.bookingnotice.model.BookingNoticeResponse;
import io.restassured.RestAssured;
import io.restassured.parsing.Parser;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import java.io.File;

import static com.inttra.mercury.cam.TestUtil.prettify;
import static org.assertj.core.api.Assertions.assertThat;

public class BookingNoticesSearchBBTest {
    public static final String PAYLOAD_DIR = "src/test/java/bb/bookingnotice/bookingnoticesearch/";
    private static final BookingNoticeUtils bookingNoticeUtils =
            new BookingNoticeUtils(PAYLOAD_DIR,
                    "Bearer {{user_access_token}}");


    @Rule
    public BlackBoxRule bbRule = new BlackBoxRule("/bookingnotice/wiremock");

    @Before
    public void setUp() {
        RestAssured.baseURI = bbRule.getAppUrl();
        RestAssured.defaultParser = Parser.JSON;
    }

    @Test
    public void shouldReturnBookingsByTrackingId() {
        //given
        BookingNoticeResponse responseConfirm = bookingNoticeUtils.saveBookingNotice("booking-notice-confirm.json");

        //when
        String bookingNoticeByConfirmTracking = bookingNoticeUtils.getBookingNoticeByTrackingId(responseConfirm.getTrackingId());

        //then
        assertThat(prettify(bookingNoticeByConfirmTracking))
                .isEqualTo(TestUtil.readFile(new File(PAYLOAD_DIR + "search-by-tracking-response.json")));
    }

    @Test
    public void shouldReturnBookingsByDate() {
        //given
        BookingNoticeResponse response = bookingNoticeUtils.saveBookingNotice("booking-notice-request.json");

        //when
        String bookingNoticeRequestByTracking = bookingNoticeUtils.getBookingNoticeByTrackingId(response.getTrackingId());
        BookingNotice bookingNoticeRequest[] = TestUtil.fromJson(bookingNoticeRequestByTracking, BookingNotice[].class);

        String bookingNoticeByDate = bookingNoticeUtils.getBookingNoticeByDate("2018-04-09", "2018-04-09T10:15:30");

        //then
        assertThat(bookingNoticeRequest[0].getSubmittedDateUtc().toString()).isEqualTo("2018-04-09T10:15:30");
        assertThat(prettify(bookingNoticeByDate)).isEqualTo(TestUtil.readFile(new File(PAYLOAD_DIR + "search-by-date-response.json")));
    }
}
