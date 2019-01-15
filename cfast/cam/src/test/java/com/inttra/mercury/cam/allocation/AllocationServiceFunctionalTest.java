package com.inttra.mercury.cam.allocation;

import com.fasterxml.jackson.core.type.TypeReference;
import com.inttra.atlantida.id.RandomIdFactory;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.HttpResponse;
import com.inttra.mercury.cam.TestDataContext;
import com.inttra.mercury.cam.allocation.model.AllocationDetails;
import com.inttra.mercury.cam.allocation.resources.AllocationResource;
import com.inttra.mercury.cam.core.SocketUtils;
import com.inttra.mercury.cam.core.model.Audit;
import com.inttra.mercury.cam.core.model.RateType;
import com.inttra.mercury.cam.core.model.Seaport;
import com.inttra.mercury.cam.customer.model.Address;
import com.inttra.mercury.cam.customer.model.Customer;
import com.inttra.mercury.cam.customer.service.CustomerService;
import com.inttra.mercury.cam.forecast.model.AllocationPreference;
import com.inttra.mercury.cam.forecast.model.Forecast;
import com.inttra.mercury.cam.forecast.model.ForecastDetails;
import com.inttra.mercury.cam.forecast.service.ForecastSaveService;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.model.SupplyBy;
import com.inttra.mercury.cam.supply.model.SupplyDetails;
import com.inttra.mercury.cam.supply.service.SupplySaveService;
import io.dropwizard.auth.AuthValueFactoryProvider;
import io.dropwizard.auth.oauth.OAuthCredentialAuthFilter;
import io.dropwizard.testing.junit.ResourceTestRule;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import javax.ws.rs.client.Entity;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static com.inttra.mercury.cam.CarrierServiceResourceStubs.MAERSK_PARTICIPANT_ID;
import static com.inttra.mercury.cam.CarrierServiceResourceStubs.MAERSK_SERVICE_ID;
import static com.inttra.mercury.cam.NetworkParticipantResourceStubs.CUSTOMER_1_NAME;
import static com.inttra.mercury.cam.NetworkParticipantResourceStubs.GLOBAL_PARTICIPANT_ID;
import static com.inttra.mercury.cam.TestUtil.executeRequest;
import static com.inttra.mercury.cam.TestUtil.fromJson;
import static org.assertj.core.api.Assertions.assertThat;

public class AllocationServiceFunctionalTest extends TestDataContext {

    @Rule
    public final ResourceTestRule resources = ResourceTestRule.builder()
            .setTestContainerFactory(SocketUtils.createTestContainerFactory())
            .addProvider(new AuthValueFactoryProvider.Binder<>(User.class))
            .addProvider(new OAuthCredentialAuthFilter.Builder<User>()
                    .setAuthenticator(credentials -> Optional.of(user))
                    .setPrefix("Bearer")
                    .buildAuthFilter())
            .addResource(injector.getInstance(AllocationResource.class))
            .build();

    private ForecastSaveService forecastSaveService = injector.getInstance(ForecastSaveService.class);
    private SupplySaveService supplySaveService = injector.getInstance(SupplySaveService.class);
    private CustomerService customerService = injector.getInstance(CustomerService.class);

    @Before
    public void setUp() throws Exception {
        super.setUp();
        setUpCustomer();
    }

    @Test
    public void shouldAllocateAndRetrieveAllocations() throws Exception {
        //given
        Forecast forecast1 = createNewForecast("42R1");
        Forecast forecast2 = createNewForecast("45G0");
        Forecast forecast3 = createNewForecast("22U0");
        forecastSaveService.saveOrUpdateQuantity(tenant, forecast1);
        forecastSaveService.saveOrUpdateQuantity(tenant, forecast2);
        forecastSaveService.saveOrUpdateQuantity(tenant, forecast3);

        Supply supply1 = createNewSupply("EU-NA");
        Supply supply2 = createNewSupply("NA-AF");
        Supply supply3 = createNewSupply("AF-EU");
        supplySaveService.saveOrUpdateQuantity(tenant, supply1);
        supplySaveService.saveOrUpdateQuantity(tenant, supply2);
        supplySaveService.saveOrUpdateQuantity(tenant, supply3);

        final int quantity = 100;

        //when
        String forecast2UniqueId = forecast2.getUniqueId();
        String supply3UniqueId = supply3.getUniqueId();

        updateAllocations(quantity, forecast2UniqueId, supply3UniqueId);
        HttpResponse allocationResponse = updateAllocations(quantity, forecast2UniqueId, supply3UniqueId);

        HttpResponse readyToBookResponse = getAllocations();

        //then
        assertThat(allocationResponse.getStatus()).isEqualTo(200);
        assertThat(readyToBookResponse.getStatus()).isEqualTo(200);

        List<AllocationDetails> allocationDetailsList = fromJson(readyToBookResponse.getBody(), new TypeReference<List<AllocationDetails>>() {
        });


        //then
        assertThat(allocationDetailsList).isNotEmpty().hasSize(1);
        AllocationDetails allocationDetails = allocationDetailsList.get(0);
        assertThat(allocationDetails.getAllocatedTeu()).isEqualTo(quantity);

        assertThat(allocationDetails.getAudit()).isNotNull();

        assertThat(allocationDetails.getForecastId()).isEqualTo(forecast2.getUniqueId());
        assertThat(allocationDetails.getYearAndWeek()).isEqualTo(YEARANDWEEK);

        assertThat(allocationDetails.getSupplyId()).isEqualTo(supply3.getUniqueId());
        assertThat(allocationDetails.getYearAndWeek()).isEqualTo(YEARANDWEEK);
    }

    private void setUpCustomer() {
        customerService.addCustomer(Customer.builder()
                .globalManagingParticipantId(GLOBAL_PARTICIPANT_ID)
                .customerKey(CUSTOMER_1_KEY)
                .name(CUSTOMER_1_NAME)
                .alias("my_customer_1")
                .address(Address.builder().build())
                .build());
    }

    @Test
    public void shouldUpdateAllocation() throws Exception {
        //given
        Forecast forecast1 = createNewForecast("42R1");
        forecastSaveService.saveOrUpdateQuantity(tenant, forecast1);

        Supply supply1 = createNewSupply("EU-NA");
        supplySaveService.saveOrUpdateQuantity(tenant, supply1);

        //when
        HttpResponse createAllocationResponse = updateAllocations(100, forecast1.getUniqueId(), supply1.getUniqueId());

        int allocatedTeu = 500;
        int containerQuantity = allocatedTeu / 2; //1 container is 2 TEU
        HttpResponse updateAllocationResponse = updateAllocations(allocatedTeu, forecast1.getUniqueId(), supply1.getUniqueId());

        HttpResponse readyToBookResponse = getAllocations();

        //then
        assertThat(createAllocationResponse.getStatus()).isEqualTo(200);
        assertThat(updateAllocationResponse.getStatus()).isEqualTo(200);
        assertThat(readyToBookResponse.getStatus()).isEqualTo(200);

        List<AllocationDetails> allocationDetailsList = fromJson(readyToBookResponse.getBody(), new TypeReference<List<AllocationDetails>>() {
        });

        //then
        assertThat(allocationDetailsList).isNotEmpty().hasSize(1);
        AllocationDetails allocationDetails = allocationDetailsList.get(0);
        assertThat(allocationDetails.getAllocatedTeu()).isEqualTo(allocatedTeu);
        assertThat(allocationDetails.getContainerQuantity()).isEqualTo(containerQuantity);

        Audit audit = allocationDetails.getAudit();
        assertThat(audit).isNotNull();
        assertThat(audit.getCreatedDateUtc()).isNotNull();
        assertThat(audit.getLastModifiedDateUtc()).isNotNull();

        assertThat(allocationDetails.getForecastId()).isEqualTo(forecast1.getUniqueId());
        assertThat(allocationDetails.getYearAndWeek()).isEqualTo(YEARANDWEEK);

        assertThat(allocationDetails.getSupplyId()).isEqualTo(supply1.getUniqueId());
        assertThat(allocationDetails.getYearAndWeek()).isEqualTo(YEARANDWEEK);
    }

    @Test
    public void shouldDeleteAllocation() throws Exception {
        //given
        Forecast forecast1 = createNewForecast("42R1");
        forecastSaveService.saveOrUpdateQuantity(tenant, forecast1);

        Supply supply1 = createNewSupply("EU-NA");
        supplySaveService.saveOrUpdateQuantity(tenant, supply1);

        //when
        HttpResponse createAllocationResponse = updateAllocations(100, forecast1.getUniqueId(), supply1.getUniqueId());
        HttpResponse deleteAllocationResponse = updateAllocations(0, forecast1.getUniqueId(), supply1.getUniqueId());

        HttpResponse readyToBookResponse = getAllocations();

        //then
        assertThat(createAllocationResponse.getStatus()).isEqualTo(200);
        assertThat(deleteAllocationResponse.getStatus()).isEqualTo(200);
        assertThat(readyToBookResponse.getStatus()).isEqualTo(200);

        List<AllocationDetails> allocationDetailsList = fromJson(readyToBookResponse.getBody(), new TypeReference<List<AllocationDetails>>() {
        });

        //then
        assertThat(allocationDetailsList).isEmpty();
    }

    private HttpResponse getAllocations() throws Exception {
        return executeRequest(() -> resources.target("/allocations")
                .queryParam("from", YEARANDWEEK)
                .queryParam("to", YEARANDWEEK + 1)
                .request()
                .header("Authorization", "Bearer TOKEN")
                .get());
    }

    private HttpResponse updateAllocations(int quantity, String forecastUniqueId, String supplyUniqueId) throws Exception {
        return executeRequest(() -> resources.target("/allocations/allocate-teu")
                .queryParam("forecastId", forecastUniqueId)
                .queryParam("supplyId", supplyUniqueId)
                .queryParam("quantity", quantity)
                .request()
                .header("Authorization", "Bearer TOKEN")
                .put(Entity.json("")));
    }

    private Supply createNewSupply(String tradeLane) {
        return Supply.builder()
                .uniqueId(new RandomIdFactory().get())
                .port(new Seaport(1))
                .rateType(RateType.FAK)
                .teuQuantity(100)
                .yearAndWeek(YEARANDWEEK)
                .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                .details(SupplyDetails.builder()
                        .supplyBy(SupplyBy.PORT)
                        .contractId("190|123||")
                        .serviceId(MAERSK_SERVICE_ID)
                        .carrierParticipantId(MAERSK_PARTICIPANT_ID)
                        .tradeLane(tradeLane)
                        .build())
                .build();
    }

    private Forecast createNewForecast(String containerType) {
        return Forecast.builder()
                .uniqueId(new RandomIdFactory().get())
                .yearAndWeek(YEARANDWEEK)
                .globalParticipantId(GLOBAL_PARTICIPANT_ID)
                .quantity(10)
                .details(ForecastDetails.builder()
                        .containerType(containerType)
                        .portOfLoad(new Seaport(1))
                        .portOfDischarge(new Seaport(2))
                        .customerKey(CUSTOMER_1_KEY)
                        .allocationPreferences(Collections.singletonList(
                                AllocationPreference.builder()
                                        .rateType(RateType.FAK)
                                        .build()))
                        .build())
                .build();
    }
}
