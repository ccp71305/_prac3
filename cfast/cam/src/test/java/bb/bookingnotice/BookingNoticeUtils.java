package bb.bookingnotice;

import com.inttra.mercury.cam.TestUtil;
import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.allocation.model.AllocationDetails;
import com.inttra.mercury.cam.bookingnotice.model.BookingNoticeResponse;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.customer.model.Customer;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.model.MultiForecast;
import com.inttra.mercury.cam.forecast.service.ForecastSaveResult;
import com.inttra.mercury.cam.forecast.service.MultiForecastSaveResult;
import com.inttra.mercury.cam.supply.model.MultiSupply;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.service.MultiSupplySaveResult;
import com.inttra.mercury.cam.supply.service.SupplySaveResult;
import io.restassured.RestAssured;

import javax.ws.rs.core.HttpHeaders;
import java.io.File;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public final class BookingNoticeUtils {
    private final String payloadDir;
    private final String accessToken;

    BookingNoticeUtils(String payloadDir, String accessToken) {
        this.payloadDir = payloadDir;
        this.accessToken = accessToken;
    }

    public Contract saveContract(String contractFile) {
        return RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, accessToken)
                .body(new File(payloadDir + contractFile))
                .when().post("/cam/contracts")
                .then().statusCode(200).extract().body().as(Contract.class);
    }

    public Customer saveCustomer(String customerFile) {
        return RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, accessToken)
                .body(new File(payloadDir + customerFile))
                .when().post("/cam/customers")
                .then().statusCode(200).extract().body().as(Customer.class);
    }

    public List<Supply> saveSupplies(Contract contract, String supplyFile) {
        MultiSupply multiSupply = TestUtil.fromJson(new File(payloadDir + supplyFile), MultiSupply.class);
        multiSupply.getDetails().setContractId(contract.getUniqueId());
        MultiSupplySaveResult multiSupplySaveResult = RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, accessToken)
                .body(multiSupply)
                .when().post("/cam/supplies")
                .then().statusCode(200)
                .extract().body().as(MultiSupplySaveResult.class);
        return multiSupplySaveResult.getResults().stream()
                .map(SupplySaveResult::getSupply)
                .collect(Collectors.toList());
    }

    public List<Forecast> saveForecasts(Customer customer, String forecastFile) {
        MultiForecast multiForecast = TestUtil.fromJson(new File(payloadDir + forecastFile), MultiForecast.class);
        multiForecast.getDetails().setCustomerKey(customer.getCustomerKey());

        MultiForecastSaveResult multiForecastSaveResult = RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, accessToken)
                .body(multiForecast)
                .when().post("/cam/forecasts")
                .then().statusCode(200)
                .extract().body().as(MultiForecastSaveResult.class);
        return multiForecastSaveResult.getResults().stream()
                .map(ForecastSaveResult::getForecast)
                .collect(Collectors.toList());
    }

    public Allocation allocate(Forecast forecast, Supply supply, int teuQuantity) {
        Allocation[] allocations = RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, accessToken)
                .param("forecastId", forecast.getUniqueId())
                .param("supplyId", supply.getUniqueId())
                .param("quantity", teuQuantity)
                .when().put("/cam/allocations/allocate-teu")
                .then().statusCode(200).extract().body().as(Allocation[].class);
        return Arrays.stream(allocations)
                .filter(allocation -> allocation.getForecastId().equals(forecast.getUniqueId())
                        && allocation.getSupplyId().equals(supply.getUniqueId()))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Allocation not created/found."));
    }

    public BookingNoticeResponse saveBookingNotice(String bnRequestFile) {
        final File file = new File(payloadDir + bnRequestFile);
        return RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, accessToken)
                .body(file)
                .when().post("/cam/booking-notices?sync=true")
                .then().statusCode(200)
                .extract().body().as(BookingNoticeResponse.class);
    }

    public String getBookingNoticeByTrackingId(String trackingId) {
        return RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, accessToken)
                .when().get("/cam/booking-notices/track/" + trackingId)
                .then().statusCode(200).extract().response().prettyPrint();
    }

    public String getBookingNoticeByDate(String dateFrom, String dateTo) {
        return RestAssured.given()
                .contentType("application/json")
                .header(HttpHeaders.AUTHORIZATION, accessToken)
                .when().get("/cam/booking-notices/date?from=" + dateFrom + "&to=" + dateTo)
                .then().extract().response().prettyPrint();
    }

    public List<Contract> getContracts() {
        return Arrays.asList(
                RestAssured.given()
                        .contentType("application/json")
                        .header(HttpHeaders.AUTHORIZATION, accessToken)
                        .when().get("/cam/contracts").as(Contract[].class)
        );
    }

    public List<AllocationDetails> getAllocations(int yearAndWeekFrom, int yearAndWeekTo) {
        return Arrays.asList(
                RestAssured.given()
                        .contentType("application/json")
                        .header(HttpHeaders.AUTHORIZATION, accessToken)
                        .param("from", yearAndWeekFrom)
                        .param("to", yearAndWeekTo)
                        .when().get("/cam/allocations")
                        .then().statusCode(200).extract().body().as(AllocationDetails[].class)
        );
    }

    public List<Supply> getSupplies(int yearAndWeekFrom, int yearAndWeekTo) {
        return Arrays.asList(
                RestAssured.given()
                        .contentType("application/json")
                        .header(HttpHeaders.AUTHORIZATION, accessToken)
                        .param("from", yearAndWeekFrom)
                        .param("to", yearAndWeekTo)
                        .when().get("/cam/supplies")
                        .then().statusCode(200).extract().body().as(Supply[].class)
        );
    }
}
