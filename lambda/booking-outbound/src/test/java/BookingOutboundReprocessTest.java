import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.LambdaLogger;
import com.amazonaws.services.lambda.runtime.events.SNSEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.partnerintegration.Authorizer;

import com.inttra.mercury.bookingoutbound.reprocess.BookingOutboundReprocess;
import com.inttra.mercury.bookingoutbound.reprocess.BookingOutboundService;
import com.inttra.mercury.partnerintegration.Token;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import javax.ws.rs.core.Response;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.Charset;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class BookingOutboundReprocessTest {

  private BookingOutboundReprocess processor;
  private Context lambdaContext;
  private LambdaLogger lambdaLogger;

  private static final String BOOKING_SERVICE_ENV_VAR = "bookingServiceUri";
  private static final String BOOKING_SERVICE_URI = "http://localhost";

  private Authorizer authorizer;
  private Token token;
  private BookingOutboundService outboundService;
  private ObjectMapper om;

  @BeforeEach
  public void setUp() throws Exception {
    processor = new BookingOutboundReprocess(authorizer);
    outboundService = Mockito.mock(BookingOutboundService.class);
    lambdaContext = mock(Context.class);
    lambdaLogger = mock(LambdaLogger.class);
    authorizer = mock(Authorizer.class);
    authorizer = Mockito.mock(Authorizer.class);
    token = new Token();
    token.setAccessToken(UUID.randomUUID().toString());
    token.setTokenType("client_credentials");
    om = new ObjectMapper();
    Map<String,String> env = new HashMap<String, String>();
    env.put(BOOKING_SERVICE_ENV_VAR, BOOKING_SERVICE_URI);
    System.out.println(System.getenv("bookingServiceUri"));
    when(lambdaContext.getLogger()).thenReturn(lambdaLogger);
  }

  @Test
  public void handleRequest() throws IOException {
      SNSEvent snsEvent = om.readValue(getResourceAsString("bookingoutbound_reprocess.json"), SNSEvent.class);
      ObjectMapper objectMapper = new ObjectMapper();
      System.out.println(objectMapper.writeValueAsString(snsEvent));
      Mockito.when(outboundService.postReprocessRequest(any(), any(), any(), any(), any())).thenReturn(Response.Status.OK.getStatusCode());
      Boolean handleResponse = processor.handleRequest(snsEvent, lambdaContext);
      Assertions.assertTrue(handleResponse);
  }

  private static final String getResourceAsString(String resource) throws IOException {
    try (InputStream inputStream = BookingOutboundReprocessTest.class.getClassLoader().getResourceAsStream(resource);
         Scanner scanner = new Scanner(inputStream, Charset.defaultCharset().name()).useDelimiter("\\A")) {
      return scanner.hasNext() ? scanner.next() : "";
    }
  }

  private static Map<String, String> getModifiableEnvironment() throws Exception {
    Class<?> pe = Class.forName("java.lang.ProcessEnvironment");
    Method getenv = pe.getDeclaredMethod("getenv", String.class);
    getenv.setAccessible(true);
    Field props = pe.getDeclaredField("theCaseInsensitiveEnvironment");
    props.setAccessible(true);
    return (Map<String, String>) props.get(null);
  }
}
