import com.e2open.watermill.proto.logistics.AperakEvent;
import com.e2open.watermill.proto.logistics.BookingState;
import com.googlecode.protobuf.format.JsonFormat;
import com.inttra.mercury.booking.outbound.model.AperakMessage;
import com.inttra.mercury.watermill.bookingaperak.transformer.BKAperakPartyTransformer;
import com.inttra.mercury.watermill.bookingaperak.transformer.BKAperakTransformer;
import com.inttra.mercury.watermill.commons.support.Json;
import lombok.extern.slf4j.Slf4j;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;


@RunWith(org.mockito.junit.MockitoJUnitRunner.class)
@Slf4j
public class BKAperakTransformerTest {
    private final Helper helper = new Helper();
    private BKAperakTransformer bkAperakTransformer;
    String fileContent;
    private JsonFormat jsonFormat;


    @Before
    public void setUp() throws Exception {
        BKAperakPartyTransformer partyTransformer = new BKAperakPartyTransformer();
        bkAperakTransformer = new BKAperakTransformer(partyTransformer);
        fileContent = helper.getFileContents("aperak.json");
        jsonFormat = new JsonFormat();

    }

    @Test
    public void shouldMatchBookingState() {
        AperakMessage aperakMessage = Json.fromJsonString(fileContent, AperakMessage.class);
        AperakEvent transaction = bkAperakTransformer.transform(aperakMessage, null);
        log.info(jsonFormat.printToString(transaction));
        Assert.assertEquals(BookingState.BOOKING_STATE_REQUEST, transaction.getUpserts(0).getBookingState());
    }


}